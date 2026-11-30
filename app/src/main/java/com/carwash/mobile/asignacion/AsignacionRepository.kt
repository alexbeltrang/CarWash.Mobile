package com.carwash.mobile.asignacion

import okhttp3.OkHttpClient
import com.carwash.mobile.auth.Session
import com.carwash.mobile.ingreso.CashRegister
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.POST
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

fun buildRetrofit(url: String): Retrofit {
    val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()
    return Retrofit.Builder().baseUrl(url).client(client).addConverterFactory(GsonConverterFactory.create()).build()
}

data class VehicleInProcess(
    val idTurno: Int = 0,
    val placa: String? = null,
    val marca: String? = null,
    val nombreCliente: String? = null,
    val numeroTurno: String? = null,
    val tipoVehiculo: String? = null,
    val operadorAsignado: String? = null,
    val idOperario: Int? = null,
    val operadorOcupado: Boolean? = null,
) {
    val operatorName: String? get() = operadorAsignado?.trim()?.takeIf { idOperario != null && it.isNotEmpty() }
    val canReleaseOperator: Boolean get() = idOperario != null && operadorOcupado == true
}

data class Operator(val idOperario: Int = 0, val nombres: String? = null, val apellidos: String? = null) {
    val fullName: String get() = listOfNotNull(nombres, apellidos).joinToString(" ").trim()
}

data class CashSummary(val idCaja: Int = 0, val estado: String? = null, val revision: Long = -1)
data class CajaOperarioRequest(
    val idOperacion: String,
    val confirmar: Boolean,
    val idCaja: Int,
    val revisionEsperada: Long,
    val idOperario: Int?,
    val liberar: Boolean,
)
data class CajaOperarioResult(
    val idTurno: Int = 0,
    val idCaja: Int = 0,
    val idOperario: Int? = null,
    val operadorOcupado: Boolean = false,
)
data class CajaOperationResult(
    val idOperacion: String? = null,
    val httpStatus: Int = 0,
    val resultado: CajaOperarioResult? = null,
    val revisiones: Map<String, Long>? = null,
    val confirmadaEnUtc: String? = null,
)

interface AsignacionApi {
    @GET("api/Turnos/VehiculosEnProceso")
    suspend fun vehicles(): List<VehicleInProcess>

    @GET("api/Operarios/OperadoresDisponibles")
    suspend fun operators(): List<Operator>

    @GET("api/CajaDiaria/getCajaActiva")
    suspend fun activeCash(@Header("Authorization") authorization: String): Response<CashRegister>

    @GET("api/CajaDiaria/{id}/resumen")
    suspend fun cashSummary(
        @Header("Authorization") authorization: String,
        @Path("id") cashId: Int,
    ): Response<CashSummary>

    @POST("api/Turnos/{id}/operario")
    suspend fun assign(
        @Header("Authorization") authorization: String,
        @Path("id") turnId: Int,
        @Body request: CajaOperarioRequest,
    ): Response<CajaOperationResult>
}

enum class AssignResult {
    OK,
    SESSION_REQUIRED,
    FORBIDDEN,
    NOT_FOUND,
    NO_OPEN_CASH,
    COMMISSION_REQUIRED,
    API_UPDATE_REQUIRED,
    CONFLICT,
    OPERATION_UNKNOWN,
    ERROR,
}

interface AsignacionRepository {
    suspend fun vehicles(): List<VehicleInProcess>
    suspend fun availableOperators(): List<Operator>
    suspend fun assign(turnId: Int, operatorId: Int): AssignResult
    suspend fun release(turnId: Int, operatorId: Int): AssignResult
}

class ApiAsignacionRepository(
    private val api: AsignacionApi,
    private val session: Session,
    private val operationId: () -> String = { UUID.randomUUID().toString() },
) : AsignacionRepository {
    private data class PendingOperatorChange(
        val turnId: Int,
        val operatorId: Int,
        val release: Boolean,
        val request: CajaOperarioRequest,
    )

    private sealed interface CashContext {
        data class Ready(val idCaja: Int, val revision: Long) : CashContext
        data class Failed(val result: AssignResult) : CashContext
    }

    private var pendingChange: PendingOperatorChange? = null

    override suspend fun vehicles() = api.vehicles()
    override suspend fun availableOperators() = api.operators()

    override suspend fun assign(turnId: Int, operatorId: Int) = changeOperator(turnId, operatorId, release = false)

    override suspend fun release(turnId: Int, operatorId: Int) = changeOperator(turnId, operatorId, release = true)

    private suspend fun changeOperator(turnId: Int, operatorId: Int, release: Boolean): AssignResult {
        val authorization = session.accessToken?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{43}")) }
            ?.let { "Bearer $it" }
            ?: return AssignResult.SESSION_REQUIRED

        val previous = pendingChange
        if (previous != null &&
            (previous.turnId != turnId || previous.operatorId != operatorId || previous.release != release)
        )
            return AssignResult.OPERATION_UNKNOWN

        val request = previous?.request ?: when (val context = cashContext(authorization)) {
            is CashContext.Failed -> return context.result
            is CashContext.Ready -> CajaOperarioRequest(
                idOperacion = operationId(),
                confirmar = true,
                idCaja = context.idCaja,
                revisionEsperada = context.revision,
                idOperario = operatorId.takeUnless { release },
                liberar = release,
            ).also { pendingChange = PendingOperatorChange(turnId, operatorId, release, it) }
        }

        val response = try {
            api.assign(authorization, turnId, request)
        } catch (_: IOException) {
            return AssignResult.OPERATION_UNKNOWN
        } catch (_: JsonParseException) {
            return AssignResult.OPERATION_UNKNOWN
        }

        if (!response.isSuccessful) {
            val result = try {
                mapFailure(response)
            } catch (_: IOException) {
                AssignResult.OPERATION_UNKNOWN
            }
            if (result != AssignResult.OPERATION_UNKNOWN) pendingChange = null
            return result
        }

        val body = response.body()
        val valid = response.code() == 201 &&
            body?.idOperacion == request.idOperacion &&
            body.httpStatus == 201 &&
            body.confirmadaEnUtc?.isNotBlank() == true &&
            body.resultado?.let {
                it.idTurno == turnId && it.idCaja == request.idCaja &&
                    it.idOperario == operatorId && it.operadorOcupado == !release
            } == true &&
            body.revisiones?.get(request.idCaja.toString()) == request.revisionEsperada + 1
        if (!valid) return AssignResult.OPERATION_UNKNOWN
        pendingChange = null
        return AssignResult.OK
    }

    private suspend fun cashContext(authorization: String): CashContext {
        val active = try {
            api.activeCash(authorization)
        } catch (_: IOException) {
            return CashContext.Failed(AssignResult.ERROR)
        } catch (_: JsonParseException) {
            return CashContext.Failed(AssignResult.ERROR)
        }
        if (!active.isSuccessful) return CashContext.Failed(mapCashFailure(active))
        val cash = active.body() ?: return CashContext.Failed(AssignResult.ERROR)
        if (cash.idCaja <= 0 || !cash.estado) return CashContext.Failed(AssignResult.NO_OPEN_CASH)

        val summary = try {
            api.cashSummary(authorization, cash.idCaja)
        } catch (_: IOException) {
            return CashContext.Failed(AssignResult.ERROR)
        } catch (_: JsonParseException) {
            return CashContext.Failed(AssignResult.ERROR)
        }
        if (!summary.isSuccessful) return CashContext.Failed(mapCashFailure(summary))
        val body = summary.body() ?: return CashContext.Failed(AssignResult.ERROR)
        if (body.idCaja != cash.idCaja || body.estado != "ABIERTA" || body.revision < 0)
            return CashContext.Failed(AssignResult.NO_OPEN_CASH)
        return CashContext.Ready(body.idCaja, body.revision)
    }

    private fun mapCashFailure(response: Response<*>): AssignResult {
        val code = responseCode(response)
        return when {
            response.code() == 401 -> AssignResult.SESSION_REQUIRED
            response.code() == 403 -> AssignResult.FORBIDDEN
            response.code() == 404 && code == "NOT_FOUND" -> AssignResult.NO_OPEN_CASH
            response.code() == 404 -> AssignResult.API_UPDATE_REQUIRED
            response.code() == 409 -> AssignResult.CONFLICT
            else -> AssignResult.ERROR
        }
    }

    private fun mapFailure(response: Response<*>): AssignResult {
        val code = responseCode(response)
        return when {
            response.code() == 401 -> AssignResult.SESSION_REQUIRED
            response.code() == 403 -> AssignResult.FORBIDDEN
            response.code() == 404 && code == "NOT_FOUND" -> AssignResult.NOT_FOUND
            response.code() == 404 -> AssignResult.API_UPDATE_REQUIRED
            response.code() == 409 && code == "INVALID_SOURCE_DATA" -> AssignResult.COMMISSION_REQUIRED
            response.code() == 409 && code == "CLIENT_UPDATE_REQUIRED" -> AssignResult.API_UPDATE_REQUIRED
            response.code() == 409 -> AssignResult.CONFLICT
            response.code() in 400..499 -> AssignResult.ERROR
            else -> AssignResult.OPERATION_UNKNOWN
        }
    }

    private fun responseCode(response: Response<*>): String? {
        val content = response.errorBody()?.use { it.string() } ?: return null
        return try {
            JsonParser.parseString(content).takeIf { it.isJsonObject }
                ?.asJsonObject?.get("code")?.takeIf { it.isJsonPrimitive }?.asString
        } catch (_: JsonParseException) {
            null
        } catch (_: IllegalStateException) {
            null
        }
    }

    companion object {
        fun create(session: Session, operationId: () -> String = { UUID.randomUUID().toString() }) = ApiAsignacionRepository(
            buildRetrofit(session.baseUrl).create(AsignacionApi::class.java),
            session,
            operationId,
        )
    }
}
