package com.carwash.mobile.asignacion

import com.carwash.mobile.auth.ApiAuthRepository
import com.carwash.mobile.auth.AuthApi
import com.carwash.mobile.auth.AuthRepository
import com.carwash.mobile.auth.CredentialEncoder
import com.carwash.mobile.auth.LoginError
import com.carwash.mobile.auth.LoginOutcome
import com.carwash.mobile.auth.LoginRequest
import com.carwash.mobile.auth.LoginResponse
import com.carwash.mobile.auth.LoginUser
import com.carwash.mobile.auth.LoginViewModel
import com.carwash.mobile.auth.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AsignacionTest {
    private val dispatcher = StandardTestDispatcher()
    private val admin = Session(1, "Admin", true, "http://a/")
    private val recep = Session(2, "Recep", false, "http://a/")

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeRepo(var result: AssignResult = AssignResult.OK) : AsignacionRepository {
        var vehicles = listOf(VehicleInProcess(10, "ABC123"))
        val assigned = mutableListOf<Pair<Int, Int>>()
        val released = mutableListOf<Pair<Int, Int>>()
        override suspend fun vehicles() = vehicles
        var operators = listOf(Operator(5, "Ana", "Paz"))
        override suspend fun availableOperators() = operators
        override suspend fun assign(turnId: Int, operatorId: Int): AssignResult {
            assigned += turnId to operatorId
            return result
        }
        override suspend fun release(turnId: Int, operatorId: Int): AssignResult {
            released += turnId to operatorId
            if (result == AssignResult.OK) {
                vehicles = vehicles.map {
                    if (it.idTurno == turnId) it.copy(operadorOcupado = false) else it
                }
            }
            return result
        }
    }

    @Test fun adminAssignsAndListRefreshes() = runTest(dispatcher) {
        val repo = FakeRepo()
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        repo.vehicles = listOf(VehicleInProcess(10, "ABC123", operadorAsignado = "Ana Paz", idOperario = 5))
        model.assign(model.state.operators[0]); runCurrent()
        assertEquals(listOf(10 to 5), repo.assigned)
        assertEquals(AsignacionMessage.ASSIGNED, model.state.message)
        assertNull(model.state.selected)
        assertEquals("Ana Paz", model.state.vehicles[0].operatorName)
    }

    @Test fun reassignmentSendsSameRequest() = runTest(dispatcher) {
        val repo = FakeRepo()
        repo.vehicles = listOf(VehicleInProcess(10, "ABC123", operadorAsignado = "Luis Gil", idOperario = 7))
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        model.assign(model.state.operators[0]); runCurrent()
        assertEquals(10 to 5, repo.assigned.single())
    }

    @Test fun releasingKeepsOperatorOnOriginalTurnAndRefreshesAvailability() = runTest(dispatcher) {
        val repo = FakeRepo()
        repo.vehicles = listOf(VehicleInProcess(10, "ABC123", operadorAsignado = "Luis Gil", idOperario = 7, operadorOcupado = true))
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        model.release(); runCurrent()

        assertEquals(listOf(10 to 7), repo.released)
        assertEquals(AsignacionMessage.RELEASED, model.state.message)
        assertNull(model.state.selected)
        assertEquals(7, model.state.vehicles.single().idOperario)
        assertEquals("Luis Gil", model.state.vehicles.single().operatorName)
        assertEquals(false, model.state.vehicles.single().operadorOcupado)
    }

    @Test fun reopeningScreenReloadsVehiclesAndOperatorsSortedByName() = runTest(dispatcher) {
        val repo = FakeRepo()
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        assertEquals(1, model.state.vehicles.size)
        repo.vehicles = repo.vehicles + VehicleInProcess(12, "NEW001")
        repo.operators = listOf(Operator(8, "zoe", "Ruiz"), Operator(6, "Beto", "Lara"), Operator(5, "Ana", "Paz"))
        model.refresh(); runCurrent()
        assertEquals(2, model.state.vehicles.size)
        model.select(model.state.vehicles[0]); runCurrent()
        assertEquals(listOf("Ana Paz", "Beto Lara", "zoe Ruiz"), model.state.operators.map { it.fullName })
    }
    @Test fun nonAdminCannotAssign() = runTest(dispatcher) {
        val repo = FakeRepo()
        val model = AsignacionViewModel(repo, recep)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        assertNull(model.state.selected)
        assertTrue(repo.assigned.isEmpty())
    }

    @Test fun conflictKeepsDialogAndReportsMessage() = runTest(dispatcher) {
        val repo = FakeRepo(AssignResult.CONFLICT)
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        model.assign(model.state.operators[0]); runCurrent()
        assertEquals(AsignacionMessage.CONFLICT, model.state.message)
        assertNotNull(model.state.selected)
    }

    @Test fun uncertainAssignmentCanBeRetriedForTheSameSelection() = runTest(dispatcher) {
        val repo = FakeRepo(AssignResult.OPERATION_UNKNOWN)
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        val operator = model.state.operators[0]
        model.assign(operator); runCurrent()
        assertEquals(AsignacionMessage.OPERATION_UNKNOWN, model.state.message)
        assertNotNull(model.state.retryableChange)

        repo.result = AssignResult.OK
        model.assign(operator); runCurrent()
        assertEquals(listOf(10 to 5, 10 to 5), repo.assigned)
        assertEquals(AsignacionMessage.ASSIGNED, model.state.message)
        assertNull(model.state.retryableChange)
    }

    @Test fun noOpenCashHasItsOwnMessage() = runTest(dispatcher) {
        val repo = FakeRepo(AssignResult.NO_OPEN_CASH)
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        model.assign(model.state.operators[0]); runCurrent()
        assertEquals(AsignacionMessage.NO_OPEN_CASH, model.state.message)
    }

    @Test fun repositoryPostsAuthenticatedAuditedCajaCommand() = runTest {
        MockWebServer().use { server ->
            server.start()
            val token = "A".repeat(43)
            val idOperation = "4e4b7e26-7929-4c46-935e-1cb191e81859"
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), token),
            ) { idOperation }
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"ABIERTA","revision":7}"""))
            server.enqueue(MockResponse().setResponseCode(201).setBody(operationResponse(idOperation, 8)))

            assertEquals(AssignResult.OK, repo.assign(10, 5))

            val active = server.takeRequest()
            assertEquals("/api/CajaDiaria/getCajaActiva", active.path)
            assertEquals("GET", active.method)
            assertEquals("Bearer $token", active.getHeader("Authorization"))
            val summary = server.takeRequest()
            assertEquals("/api/CajaDiaria/50/resumen", summary.path)
            assertEquals("Bearer $token", summary.getHeader("Authorization"))
            val assignment = server.takeRequest()
            assertEquals("/api/Turnos/10/operario", assignment.path)
            assertEquals("POST", assignment.method)
            assertEquals("Bearer $token", assignment.getHeader("Authorization"))
            assertEquals(
                """{"idOperacion":"$idOperation","confirmar":true,"idCaja":50,"revisionEsperada":7,"idOperario":5,"liberar":false}""",
                assignment.body.readUtf8(),
            )
        }
    }

    @Test fun repositoryPostsAuditedReleaseAndValidatesPreservedOperator() = runTest {
        MockWebServer().use { server ->
            server.start()
            val token = "A".repeat(43)
            val operationId = "4e4b7e26-7929-4c46-935e-1cb191e81859"
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), token),
            ) { operationId }
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"ABIERTA","revision":7}"""))
            server.enqueue(MockResponse().setResponseCode(201).setBody(operationResponse(operationId, 8, 7, false)))

            assertEquals(AssignResult.OK, repo.release(10, 7))

            server.takeRequest()
            server.takeRequest()
            val release = server.takeRequest()
            assertEquals("/api/Turnos/10/operario", release.path)
            assertEquals("POST", release.method)
            assertEquals("Bearer $token", release.getHeader("Authorization"))
            assertEquals(
                """{"idOperacion":"$operationId","confirmar":true,"idCaja":50,"revisionEsperada":7,"liberar":true}""",
                release.body.readUtf8(),
            )
        }
    }

    @Test fun repositoryDistinguishesCashCommissionAndOutdatedApiErrors() = runTest {
        MockWebServer().use { server ->
            server.start()
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), "A".repeat(43)),
            )
            for ((code, error, expected) in listOf(
                Triple(401, "SESSION_REQUIRED", AssignResult.SESSION_REQUIRED),
                Triple(403, "ADMIN_REQUIRED", AssignResult.FORBIDDEN),
                Triple(404, "NOT_FOUND", AssignResult.NOT_FOUND),
                Triple(409, "INVALID_COMMAND", AssignResult.CONFLICT),
                Triple(409, "INVALID_SOURCE_DATA", AssignResult.COMMISSION_REQUIRED),
                Triple(409, "CLIENT_UPDATE_REQUIRED", AssignResult.API_UPDATE_REQUIRED),
            )) {
                server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
                server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"ABIERTA","revision":7}"""))
                server.enqueue(MockResponse().setResponseCode(code).setBody("""{"code":"$error"}"""))
                assertEquals(expected, repo.assign(10, 5))
                assertEquals("/api/CajaDiaria/getCajaActiva", server.takeRequest().path)
                assertEquals("/api/CajaDiaria/50/resumen", server.takeRequest().path)
                assertEquals("/api/Turnos/10/operario", server.takeRequest().path)
            }
        }
    }

    @Test fun repositoryRequiresAnOpenCashBoxBeforePosting() = runTest {
        MockWebServer().use { server ->
            server.start()
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), "A".repeat(43)),
            )
            server.enqueue(MockResponse().setResponseCode(404).setBody("""{"code":"NOT_FOUND"}"""))
            assertEquals(AssignResult.NO_OPEN_CASH, repo.assign(10, 5))
            assertEquals("/api/CajaDiaria/getCajaActiva", server.takeRequest().path)
            assertEquals(1, server.requestCount)

            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"EN_REVISION","revision":7}"""))
            assertEquals(AssignResult.NO_OPEN_CASH, repo.assign(10, 5))
            assertEquals("/api/CajaDiaria/getCajaActiva", server.takeRequest().path)
            assertEquals("/api/CajaDiaria/50/resumen", server.takeRequest().path)
            assertEquals(3, server.requestCount)
        }
    }

    @Test fun retryAfterUncertainResponseReusesTheExactCommand() = runTest {
        MockWebServer().use { server ->
            server.start()
            val operationId = "4e4b7e26-7929-4c46-935e-1cb191e81859"
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), "A".repeat(43)),
            ) { operationId }
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"ABIERTA","revision":7}"""))
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            server.enqueue(MockResponse().setResponseCode(201).setBody(operationResponse(operationId, 8)))

            assertEquals(AssignResult.OPERATION_UNKNOWN, repo.assign(10, 5))
            assertEquals(AssignResult.OK, repo.assign(10, 5))

            server.takeRequest()
            server.takeRequest()
            val first = server.takeRequest().body.readUtf8()
            val retry = server.takeRequest().body.readUtf8()
            assertEquals(first, retry)
            assertEquals(4, server.requestCount)
        }
    }

    @Test fun retryAfterUncertainReleaseReusesTheExactCommand() = runTest {
        MockWebServer().use { server ->
            server.start()
            val operationId = "4e4b7e26-7929-4c46-935e-1cb191e81859"
            val repo = ApiAsignacionRepository.create(
                Session(1, "Admin", true, server.url("/").toString(), "A".repeat(43)),
            ) { operationId }
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":true}"""))
            server.enqueue(MockResponse().setBody("""{"idCaja":50,"estado":"ABIERTA","revision":7}"""))
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))
            server.enqueue(MockResponse().setResponseCode(201).setBody(operationResponse(operationId, 8, 7, false)))

            assertEquals(AssignResult.OPERATION_UNKNOWN, repo.release(10, 7))
            assertEquals(AssignResult.OK, repo.release(10, 7))

            server.takeRequest()
            server.takeRequest()
            val first = server.takeRequest().body.readUtf8()
            val retry = server.takeRequest().body.readUtf8()
            assertEquals(first, retry)
            assertTrue(first.contains("\"liberar\":true"))
            assertEquals(4, server.requestCount)
        }
    }

    @Test fun assignmentWithoutAccessTokenDoesNotSendRequest() = runTest {
        MockWebServer().use { server ->
            server.start()
            val session = Session(1, "Admin", true, server.url("/").toString())
            val repo = ApiAsignacionRepository.create(session)

            assertEquals(AssignResult.SESSION_REQUIRED, repo.assign(10, 5))
            assertEquals(0, server.requestCount)
        }
    }

    @Test fun expiredSessionIsReportedByViewModel() = runTest(dispatcher) {
        val repo = FakeRepo(AssignResult.SESSION_REQUIRED)
        val model = AsignacionViewModel(repo, admin)
        model.refresh(); runCurrent()
        model.select(repo.vehicles[0]); runCurrent()
        model.assign(model.state.operators[0]); runCurrent()

        assertEquals(AsignacionMessage.SESSION_REQUIRED, model.state.message)
    }

    @Test fun repositoryParsesVehiclesWithOperator() = runTest {
        MockWebServer().use { server ->
            server.start()
            server.enqueue(MockResponse().setBody("""[{"idTurno":1,"placa":"AAA111","operadorAsignado":"Ana Paz","idOperario":5,"operadorOcupado":true},{"idTurno":2,"placa":"BBB222","operadorAsignado":" ","idOperario":null,"operadorOcupado":false}]"""))
            val list = ApiAsignacionRepository.create(Session(1, "Admin", true, server.url("/").toString())).vehicles()
            assertEquals("Ana Paz", list[0].operatorName)
            assertTrue(list[0].canReleaseOperator)
            assertNull(list[1].operatorName)
            assertFalse(list[1].canReleaseOperator)
        }
    }

    private fun operationResponse(operationId: String, revision: Long, operatorId: Int = 5, operatorOccupied: Boolean = true) =
        """{"idOperacion":"$operationId","httpStatus":201,"resultado":{"idTurno":10,"idCaja":50,"idOperario":$operatorId,"operadorOcupado":$operatorOccupied,"porcentajeComision":20},"revisiones":{"50":$revision},"confirmadaEnUtc":"2026-11-28T14:00:00Z"}"""

    private class FakeAuthApi(val response: LoginResponse?, val failure: Boolean = false) : AuthApi {
        override suspend fun logout(authorization: String) = retrofit2.Response.success(Unit)
        var last: LoginRequest? = null
        override suspend fun login(request: LoginRequest): retrofit2.Response<LoginResponse> {
            last = request
            if (failure) throw IOException("down")
            return retrofit2.Response.success(response!!)
        }
    }

    private val encoder = CredentialEncoder { "enc:$it" }

    @Test fun loginEncodesPasswordAndFallsBackToBackup() = runTest {
        val apis = mapOf(
            "http://main/" to FakeAuthApi(null, failure = true),
            "http://backup/" to FakeAuthApi(LoginResponse(true, LoginUser(9, "Admin", 1, true))),
        )
        val repo = ApiAuthRepository({ listOf("http://main/", "http://backup/") }, encoder) { apis.getValue(it) }
        val outcome = repo.login(" admin ", "secret") as LoginOutcome.Success
        assertEquals(Session(9, "Admin", true, "http://backup/"), outcome.session)
        assertEquals(LoginRequest("enc:admin", "enc:secret"), apis.getValue("http://backup/").last)
    }

    @Test fun loginReportsBadCredentialsAndUnreachable() = runTest {
        val bad = ApiAuthRepository({ listOf("http://a/") }, encoder) { FakeAuthApi(LoginResponse(false, null)) }
        assertEquals(LoginOutcome.BadCredentials, bad.login("u", "p"))
        val down = ApiAuthRepository({ listOf("http://a/") }, encoder) { FakeAuthApi(null, failure = true) }
        assertEquals(LoginOutcome.Unreachable, down.login("u", "p"))
    }

    @Test fun loginViewModelValidatesClearsPasswordAndLogsOut() = runTest(dispatcher) {
        var outcome: LoginOutcome = LoginOutcome.BadCredentials
        val model = LoginViewModel(object : AuthRepository {
            override suspend fun login(userName: String, password: String) = outcome
        }, elapsedRealtime = { dispatcher.scheduler.currentTime })
        model.submit()
        assertEquals(LoginError.EMPTY, model.state.error)
        model.updateUser("u"); model.updatePassword("p"); model.submit(); runCurrent()
        assertEquals(LoginError.BAD_CREDENTIALS, model.state.error)
        assertEquals("", model.state.password)
        outcome = LoginOutcome.Success(admin)
        model.updatePassword("p"); model.submit(); runCurrent()
        assertEquals(admin, model.state.session)
        assertEquals("", model.state.password)
        model.logout()
        assertNull(model.state.session)
    }

    private class MemoryStore(var saved: Session? = null) : com.carwash.mobile.auth.SessionStore {
        override fun load() = saved
        override fun save(session: Session?) { saved = session }
    }

    @Test fun processRestartRequiresGeneralLoginBecauseCredentialIsNotPersisted() = runTest(dispatcher) {
        val store = MemoryStore()
        val repo = object : AuthRepository {
            override suspend fun login(userName: String, password: String) = LoginOutcome.Success(admin)
        }
        val first = LoginViewModel(repo, store, elapsedRealtime = { dispatcher.scheduler.currentTime })
        first.updateUser("u"); first.updatePassword("p"); first.submit(); runCurrent()
        assertEquals(admin, store.saved)

        val restarted = LoginViewModel(repo, store)
        assertNull(restarted.state.session)

        restarted.logout()
        assertNull(store.saved)
        assertNull(LoginViewModel(repo, store).state.session)
    }
}
