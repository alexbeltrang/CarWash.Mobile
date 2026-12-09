package com.carwash.mobile.ingreso

import com.carwash.mobile.auth.Session
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

const val HISTORY_LIMIT = 5

interface CarWashApi {
    @GET("api/TipoVehiculo/GetAll")
    suspend fun types(): List<VehicleType>

    @GET("api/Servicios/GetListaCompletaServicios")
    suspend fun services(): List<VehicleService>

    @GET("api/CajaDiaria/getCajaActiva")
    suspend fun cash(): Response<CashRegister>

    @GET("api/Turnos/BuscarPorPlaca")
    suspend fun vehicle(@Query("placa") plate: String): Response<VehicleInfo>

    @GET("api/Turnos/HistorialPorPlaca")
    suspend fun history(@Query("placa") plate: String): Response<List<HistoryEntry>>

    @GET("api/Turnos/EnProcesoPorPlaca")
    suspend fun inProcess(@Query("placa") plate: String): Response<InProcessTurn>

    @POST("api/Turnos/{idTurno}/actualizacion-en-proceso")
    suspend fun updateInProcess(
        @Path("idTurno") idTurno: Int,
        @Body update: InProcessUpdate,
    ): Response<CajaOperationResult>

    @POST("api/Turnos/RegistrarIngresoMovil")
    suspend fun registerMobileIntake(@Body request: MobileIntakeRequest): Response<CajaOperationResult>

    @GET("api/CajaDiaria/operaciones/{id}")
    suspend fun operation(@Path("id") id: String): Response<CajaOperationResult>

    @GET("api/TurnosDiarios/ByFecha")
    suspend fun daily(@Query("fecha") date: String? = null): Response<List<DailyTurn>>

    @POST("api/TurnosDiarios/RegistrarTurnoDiario")
    suspend fun createDaily(@Body daily: DailyTurn): DailyTurn

    @PUT("api/TurnosDiarios/ActualizarTurnoDiario/{id}")
    suspend fun updateDaily(@Path("id") id: Int, @Body daily: DailyTurn): Response<Unit>

    @POST("api/Turnos/RegistrarTurno")
    suspend fun createTurn(@Body turn: TurnRequest): SavedTurn

    @POST("api/TurnoServicios/RegistrarTurnoServicio")
    suspend fun createTurnService(@Body service: TurnServiceRequest): Response<Unit>

    @POST("api/Turnos/{idTurno}/notificacion-email")
    suspend fun notifyEmail(@Path("idTurno") idTurno: Int): Response<EmailNotificationResult>

    @GET("api/Turnos/{idTurno}/notificacion-email")
    suspend fun emailStatus(@Path("idTurno") idTurno: Int): Response<EmailNotificationResult>

    @POST("api/Turnos/{idTurno}/notificacion-email/reintentar")
    suspend fun retryEmail(@Path("idTurno") idTurno: Int): Response<EmailNotificationResult>

    @POST("api/Turnos/{idTurno}/notificacion-whatsapp")
    suspend fun notifyWhatsApp(@Path("idTurno") idTurno: Int): Response<WhatsAppNotificationResult>

    @POST("api/Turnos/{idTurno}/notificacion-whatsapp/reintentar")
    suspend fun retryWhatsApp(@Path("idTurno") idTurno: Int): Response<WhatsAppNotificationResult>

    @GET("api/PlantillasWhatsAppManual")
    suspend fun manualTemplates(): List<ManualWhatsAppTemplate>
}

interface IngresoRepository {
    suspend fun load(): Catalog
    suspend fun lookup(plate: String): PlateLookup
    suspend fun register(
        form: IngresoForm,
        operationId: String = UUID.randomUUID().toString(),
        beforeWrite: (String) -> Unit,
    ): SavedTurn
    suspend fun findRegistration(operationId: String): SavedTurn? = null
    suspend fun updateInProcess(
        idTurno: Int,
        idCaja: Int,
        revisionCaja: Long,
        versionTurno: String,
        form: IngresoForm,
    ) {
        throw UnsupportedOperationException()
    }
    suspend fun notifyEmail(idTurno: Int): EmailNotificationResult? = null
    suspend fun retryEmail(idTurno: Int): EmailNotificationResult? = null
    suspend fun notifyWhatsApp(idTurno: Int): WhatsAppNotificationResult? = null
    suspend fun retryWhatsApp(idTurno: Int): WhatsAppNotificationResult? = null
    suspend fun manualTemplate(): ManualWhatsAppTemplate? = null
}

class CashClosedException : IOException()
class IngresoSessionRequiredException : IOException()
class InProcessUpdateConflictException : IOException()
enum class RegistrationStage { DAILY, TURN, SERVICES, OPERATION }
class RegistrationException(
    val uncertain: Boolean,
    val turnNumber: String?,
    cause: Exception,
    val stage: RegistrationStage? = null,
    val operationId: String? = null,
) : IOException(cause)

class ApiIngresoRepository(
    private val api: CarWashApi,
) : IngresoRepository {
    override suspend fun manualTemplate(): ManualWhatsAppTemplate? =
        api.manualTemplates().firstOrNull { it.tipo == "INGRESO" && it.activa }

    override suspend fun load(): Catalog = Catalog(
        types = api.types().filterNot { it.isDelete },
        services = api.services(),
        cash = api.cash().optional()?.takeIf { it.estado && it.idCaja > 0 },
    )

    override suspend fun lookup(plate: String): PlateLookup = PlateLookup(
        vehicle = api.vehicle(plate).optional(),
        history = api.history(plate).optional().orEmpty().take(HISTORY_LIMIT),
        inProcess = api.inProcess(plate).optional(),
    )

    override suspend fun updateInProcess(
        idTurno: Int,
        idCaja: Int,
        revisionCaja: Long,
        versionTurno: String,
        form: IngresoForm,
    ) {
        val response = api.updateInProcess(
            idTurno,
            InProcessUpdate(
                idOperacion = java.util.UUID.randomUUID().toString(),
                confirmar = true,
                idCaja = idCaja,
                revisionEsperada = revisionCaja,
                versionTurnoEsperada = versionTurno,
                nombreCliente = form.customer.trim().uppercase(Locale.ROOT),
                numeroCelular = form.phone.trim(),
                correoElectronico = form.email.trim(),
                marca = form.brand.trim().uppercase(Locale.ROOT),
                observaciones = form.observations.trim().uppercase(Locale.ROOT),
                idTipoVehiculo = requireNotNull(form.typeId),
                valor = requireNotNull(parseAmount(form.value)),
                valorBaseComision = requireNotNull(parseAmount(form.baseValue)),
                idServicios = form.serviceIds.sorted(),
            ),
        )
        response.requireUpdateSuccess()
        val result = response.body()
        if (result?.idOperacion.isNullOrBlank() || result?.httpStatus != response.code()) {
            throw IOException("El API devolvió una confirmación de actualización inválida.")
        }
    }

    override suspend fun retryEmail(idTurno: Int): EmailNotificationResult? =
        api.retryEmail(idTurno).optional()

    override suspend fun notifyEmail(idTurno: Int): EmailNotificationResult? =
        api.notifyEmail(idTurno).optional()

    override suspend fun notifyWhatsApp(idTurno: Int): WhatsAppNotificationResult? =
        api.notifyWhatsApp(idTurno).optional()

    override suspend fun retryWhatsApp(idTurno: Int): WhatsAppNotificationResult? =
        api.retryWhatsApp(idTurno).optional()

    override suspend fun register(form: IngresoForm, operationId: String, beforeWrite: (String) -> Unit): SavedTurn {
        require(form.errors().isEmpty())
        val parsedOperationId = try {
            UUID.fromString(operationId)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("El identificador de operación debe ser un UUID.")
        }
        var started = false
        try {
            val cash = api.cash().optional()?.takeIf { it.estado && it.idCaja > 0 }
                ?: throw CashClosedException()
            val request = MobileIntakeRequest(
                idOperacion = parsedOperationId.toString(),
                confirmar = true,
                idCaja = cash.idCaja,
                nombreCliente = form.customer.trim().uppercase(Locale.ROOT),
                numeroCelular = form.phone.trim(),
                correoElectronico = form.email.trim(),
                placa = form.plate.trim().uppercase(Locale.ROOT),
                marca = form.brand.trim().uppercase(Locale.ROOT),
                observaciones = form.observations.trim().uppercase(Locale.ROOT),
                idTipoVehiculo = requireNotNull(form.typeId),
                valor = requireNotNull(parseAmount(form.value)),
                valorBaseComision = requireNotNull(parseAmount(form.baseValue)),
                idServicios = form.serviceIds.sorted(),
            )
            beforeWrite(parsedOperationId.toString())
            started = true
            val response = api.registerMobileIntake(request)
            return response.requireRegistrationSuccess(parsedOperationId.toString())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (closed: CashClosedException) {
            if (started) {
                throw RegistrationException(
                    uncertain = false,
                    turnNumber = null,
                    cause = closed,
                    stage = RegistrationStage.OPERATION,
                    operationId = parsedOperationId.toString(),
                )
            }
            throw closed
        } catch (failure: Exception) {
            if (started && failure !is CashClosedException) {
                val httpFailure = failure as? HttpException
                if (httpFailure == null || httpFailure.code() !in 400..499) {
                    try {
                        findRegistration(parsedOperationId.toString())?.let { return it }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                    }
                }
            }
            val httpFailure = failure as? HttpException
            val uncertain = started && when {
                failure is IngresoSessionRequiredException || failure is CashClosedException -> false
                httpFailure != null -> httpFailure.code() !in 400..499
                else -> true
            }
            throw RegistrationException(
                uncertain = uncertain,
                turnNumber = null,
                cause = failure,
                stage = RegistrationStage.OPERATION,
                operationId = parsedOperationId.toString(),
            )
        }
    }

    override suspend fun findRegistration(operationId: String): SavedTurn? {
        val parsedOperationId = try {
            UUID.fromString(operationId)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException("El identificador de operación debe ser un UUID.")
        }
        val response = api.operation(parsedOperationId.toString())
        if (response.code() == 404) return null
        if (response.code() == 401) throw IngresoSessionRequiredException()
        response.requireSuccess()
        return response.requireRegistrationResult(parsedOperationId.toString())
    }

    companion object {
        fun create(url: String): ApiIngresoRepository = create(url, null)

        fun create(session: Session): ApiIngresoRepository = create(session.baseUrl, session)

        private fun create(url: String, session: Session?): ApiIngresoRepository {
            val client = OkHttpClient.Builder()
                .retryOnConnectionFailure(false)
                .followRedirects(false)
                .followSslRedirects(false)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .callTimeout(30, TimeUnit.SECONDS)
                .apply {
                    if (session != null) addInterceptor { chain ->
                        val token = session.accessToken?.takeIf { it.isNotBlank() }
                            ?: throw IngresoSessionRequiredException()
                        val response = chain.proceed(chain.request().newBuilder()
                            .header("Authorization", "Bearer $token").build())
                        if (response.code() == 401) {
                            response.close()
                            throw IngresoSessionRequiredException()
                        }
                        response
                    }
                }
                .build()
            val api = Retrofit.Builder().baseUrl(url).client(client)
                .addConverterFactory(GsonConverterFactory.create()).build().create(CarWashApi::class.java)
            return ApiIngresoRepository(api)
        }
    }
}

enum class ProbeResult { OK, TIMEOUT, REFUSED, UNREACHABLE, API_ERROR }

// Solo lectura: consulta un catalogo existente para distinguir red, puerto y API.
suspend fun probeServer(url: String): ProbeResult {
    val client = OkHttpClient.Builder()
        .retryOnConnectionFailure(false)
        .followRedirects(false)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .build()
    val request = okhttp3.Request.Builder().url(url + "api/TipoVehiculo/GetAll").get().build()
    return try {
        runInterruptible(Dispatchers.IO) {
            client.newCall(request).execute().use { if (it.isSuccessful) ProbeResult.OK else ProbeResult.API_ERROR }
        }
    } catch (_: java.net.SocketTimeoutException) {
        ProbeResult.TIMEOUT
    } catch (failure: java.net.ConnectException) {
        val text = generateSequence<Throwable>(failure) { it.cause }.joinToString(" ") { it.message.orEmpty() }
        if (text.contains("refused", ignoreCase = true) || text.contains("ECONNREFUSED")) ProbeResult.REFUSED else ProbeResult.UNREACHABLE
    } catch (_: IOException) {
        ProbeResult.UNREACHABLE
    }
}

private fun <Value> Response<Value>.optional(): Value? = when {
    code() == 404 -> null
    isSuccessful -> body()
    else -> throw retrofit2.HttpException(this)
}

private fun Response<*>.requireSuccess() {
    if (!isSuccessful) throw retrofit2.HttpException(this)
}

private fun Response<*>.requireUpdateSuccess() {
    if (isSuccessful) return
    val failure = HttpException(this)
    val errorCode = errorBody()?.string()?.let { body ->
        try {
            JsonParser.parseString(body).takeIf { it.isJsonObject }
                ?.asJsonObject?.get("code")?.takeIf { it.isJsonPrimitive }
                ?.asString
        } catch (_: JsonParseException) {
            null
        }
    }
    when (errorCode) {
        "CAJA_CERRADA" -> throw CashClosedException()
        "STALE_TURN", "STALE_SUMMARY" -> throw InProcessUpdateConflictException()
        else -> throw failure
    }
}

private fun Response<CajaOperationResult>.requireRegistrationSuccess(operationId: String): SavedTurn {
    if (!isSuccessful) {
        when (errorCode()) {
            "CAJA_CERRADA" -> throw CashClosedException()
            "SESSION_REQUIRED" -> throw IngresoSessionRequiredException()
        }
        throw HttpException(this)
    }
    return requireRegistrationResult(operationId)
}

private fun Response<CajaOperationResult>.requireRegistrationResult(operationId: String): SavedTurn {
    val result = body() ?: throw IOException("El API no devolvió el resultado del ingreso.")
    val saved = result.resultado
    if (!result.idOperacion.equals(operationId, ignoreCase = true)
        || result.httpStatus !in 200..299
        || saved == null
        || saved.idTurno <= 0
        || saved.numeroTurno.isNullOrBlank()) {
        throw IOException("El API devolvió una confirmación de ingreso inválida.")
    }
    return SavedTurn(saved.idTurno, saved.numeroTurno)
}

private fun Response<*>.errorCode(): String? = errorBody()?.string()?.let { body ->
    try {
        JsonParser.parseString(body).takeIf { it.isJsonObject }
            ?.asJsonObject?.get("code")?.takeIf { it.isJsonPrimitive }
            ?.asString
    } catch (_: JsonParseException) {
        null
    }
}

private fun <Value> Response<Value>.requireBody(): Response<Value> {
    if (!isSuccessful) throw retrofit2.HttpException(this)
    return this
}