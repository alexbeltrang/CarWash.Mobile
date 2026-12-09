package com.carwash.mobile.ingreso

import com.carwash.mobile.auth.Session
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.math.BigDecimal

class IngresoRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: ApiIngresoRepository
    private val operationId = "00000000-0000-0000-0000-000000000001"
    private val valid = IngresoForm(
        plate = " abc123 ",
        email = "cliente@example.com",
        typeId = 3,
        serviceIds = setOf(1, 2),
        value = "30000,50",
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = Retrofit.Builder().baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create()).build().create(CarWashApi::class.java)
        repository = ApiIngresoRepository(api)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun authenticatedCatalogAndCashRecheckSendLoginToken() = runTest {
        val authenticated = ApiIngresoRepository.create(Session(1, "Test", false, server.url("/").toString(), "test-token"))
        respond(200, "[]")
        respond(200, "[]")
        respond(200, """{"idCaja":30,"estado":true}""")
        assertEquals(30, authenticated.load().cash?.idCaja)
        repeat(3) { assertEquals("Bearer test-token", server.takeRequest().getHeader("Authorization")) }
        respond(404, "")
        try {
            authenticated.register(valid, operationId) { fail("No write expected") }
            fail("Expected closed cash")
        } catch (_: CashClosedException) {
            val request = server.takeRequest()
            assertEquals("/api/CajaDiaria/getCajaActiva", request.path)
            assertEquals("Bearer test-token", request.getHeader("Authorization"))
        }
        assertEquals(4, server.requestCount)
    }

    @Test
    fun authenticatedManualEntryTemplateUsesSharedEndpointAndLoginToken() = runTest {
        val authenticated = ApiIngresoRepository.create(Session(1, "Test", false, server.url("/").toString(), "test-token"))
        respond(200, """[{"tipo":"INGRESO","contenido":"Hola {NombreCliente}, placa {Placa}.","activa":true}]""")

        assertEquals(
            ManualWhatsAppTemplate("INGRESO", "Hola {NombreCliente}, placa {Placa}.", true),
            authenticated.manualTemplate(),
        )
        val request = server.takeRequest()
        assertEquals("/api/PlantillasWhatsAppManual", request.path)
        assertEquals("Bearer test-token", request.getHeader("Authorization"))
    }

    @Test
    fun unauthorizedManualTemplateRequiresLogin() = runTest {
        val authenticated = ApiIngresoRepository.create(Session(1, "Test", false, server.url("/").toString(), "test-token"))
        respond(401, "")
        try {
            authenticated.manualTemplate()
            fail("Expected session required")
        } catch (_: IngresoSessionRequiredException) {
            assertEquals(1, server.requestCount)
        }
    }

    @Test
    fun unauthorizedCashRequiresLoginInsteadOfNetworkFailure() = runTest {
        val authenticated = ApiIngresoRepository.create(Session(1, "Test", false, server.url("/").toString(), "test-token"))
        respond(200, "[]")
        respond(200, "[]")
        respond(401, "")
        try {
            authenticated.load()
            fail("Expected session required")
        } catch (_: IngresoSessionRequiredException) {
            assertEquals(3, server.requestCount)
        }
    }

    @Test
    fun authenticatedCatalogDoesNotFollowRedirectsOrSendAnonymousRequests() = runTest {
        val session = Session(1, "Test", false, server.url("/").toString(), "test-token")
        server.enqueue(MockResponse().setResponseCode(302).addHeader("Location", server.url("/other-server")))
        try {
            ApiIngresoRepository.create(session).load()
            fail("Expected redirect rejection")
        } catch (failure: retrofit2.HttpException) {
            assertEquals(302, failure.code())
            assertEquals(1, server.requestCount)
        }
        try {
            ApiIngresoRepository.create(session.copy(accessToken = null)).load()
            fail("Expected session required")
        } catch (_: IngresoSessionRequiredException) {
            assertEquals(1, server.requestCount)
        }
    }

    @Test
    fun validatesRequiredFieldsAndMoneyWithoutGuessingGrouping() {
        assertEquals(3, IngresoForm().errors().size)
        assertFalse(FormError.EMAIL in IngresoForm(email = "").errors())
        assertFalse(FormError.EMAIL in IngresoForm(email = "   ").errors())
        assertTrue(FormError.EMAIL in IngresoForm(email = "correo-invalido").errors())
        assertTrue(valid.errors().isEmpty())
        assertEquals(BigDecimal("20000.50"), parseAmount("20000,50"))
        assertNull(parseAmount("20.000"))
        assertNull(parseAmount("-1"))
        assertNull(parseAmount("NaN"))
    }

    @Test
    fun totalsOnlySelectedServicesForTheCurrentVehicleType() {
        val services = listOf(
            VehicleService(1, "Lavado", 3, BigDecimal("20.50"), BigDecimal("15.00")),
            VehicleService(2, "Motor", 3, BigDecimal("30"), null),
            VehicleService(1, "Moto", 1, BigDecimal("999"), BigDecimal("999")),
        )
        val selected = valid.withServices(setOf(1, 2), services)
        assertEquals("50.50", selected.value)
        assertEquals("15.00", selected.baseValue)
        assertEquals("30.00", selected.withServices(setOf(2), services).value)
        assertEquals("0.00", selected.withServices(emptySet(), services).value)
    }

    @Test
    fun probeDistinguishesOkApiErrorAndClosedPort() = runTest {
        val base = server.url("/").toString()
        server.enqueue(MockResponse().setBody("[]"))
        assertEquals(ProbeResult.OK, probeServer(base))
        assertEquals("/api/TipoVehiculo/GetAll", server.takeRequest().path)
        server.enqueue(MockResponse().setResponseCode(500))
        assertEquals(ProbeResult.API_ERROR, probeServer(base))
        server.shutdown()
        assertEquals(ProbeResult.REFUSED, probeServer(base))
    }

    @Test
    fun acceptsLocalHttpOrHttpsButRejectsUnsafeUrls() {
        assertEquals("http://10.0.2.2:5197/", normalizeServer("http://10.0.2.2:5197"))
        assertEquals("http://192.168.1.15:5197/", normalizeServer("http://192.168.1.15:5197/"))
        assertEquals("https://example.com/", normalizeServer("https://example.com"))
        for (invalid in listOf("http://example.com", "file:///x", "http://user:pass@localhost", "http://localhost/api", "http://localhost/?token=x")) {
            assertNull(invalid, normalizeServer(invalid))
        }
    }

    @Test
    fun notFoundPlateAndHistoryAreEmptyResults() = runTest {
        respond(404, "")
        respond(404, "")
        respond(404, "")
        assertEquals(PlateLookup(null, emptyList()), repository.lookup("ABC123"))
        assertTrue(server.takeRequest().path!!.contains("placa=ABC123"))
    }

    @Test
    fun lookupLoadsTurnInProcessWithItsServices() = runTest {
        respond(404, "")
        respond(404, "")
        respond(
            200,
            """{"idTurno":9,"numeroTurno":"T-1","nombreCliente":"ANA","numeroCelular":"3","correoElectronico":"a@b.co",
            "marca":"KIA","observaciones":"","idTipoVehiculo":3,"valor":50000,"valorBaseComision":40000,"idServicios":[1,2],
            "idCaja":30,"revisionCaja":7,"versionTurno":"version-1"}""",
        )
        val inProcess = repository.lookup("ABC123").inProcess
        assertEquals(9, inProcess?.idTurno)
        assertEquals(listOf(1, 2), inProcess?.idServicios)
        assertEquals(30, inProcess?.idCaja)
        assertEquals(7L, inProcess?.revisionCaja)
        assertEquals("version-1", inProcess?.versionTurno)
        assertTrue(server.takeRequest().path!!.contains("api/Turnos/BuscarPorPlaca"))
        assertTrue(server.takeRequest().path!!.contains("api/Turnos/HistorialPorPlaca"))
        assertTrue(server.takeRequest().path!!.contains("api/Turnos/EnProcesoPorPlaca?placa=ABC123"))
    }

    @Test
    fun updateInProcessUsesAuditedCommandWithVersionAndSelectedServices() = runTest {
        respond(200, """{"idOperacion":"00000000-0000-0000-0000-000000000001","httpStatus":200}""")
        repository.updateInProcess(9, 30, 7, "version-1", valid.copy(customer = " ana ", brand = "kia"))
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/Turnos/9/actualizacion-en-proceso", request.path)
        val body = request.body.readUtf8()
        assertTrue(body.contains("\"confirmar\":true"))
        assertTrue(body.contains("\"idCaja\":30"))
        assertTrue(body.contains("\"revisionEsperada\":7"))
        assertTrue(body.contains("\"versionTurnoEsperada\":\"version-1\""))
        assertTrue(body.contains("\"nombreCliente\":\"ANA\""))
        assertTrue(body.contains("\"idServicios\":[1,2]"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun updateInProcessMapsClosedCashAndStaleTurnCodesWithoutRetrying() = runTest {
        respond(409, """{"code":"CAJA_CERRADA"}""")
        try {
            repository.updateInProcess(9, 30, 7, "version-1", valid)
            fail("Expected closed cash")
        } catch (_: CashClosedException) {
            assertEquals(1, server.requestCount)
        }

        respond(409, """{"code":"STALE_TURN"}""")
        try {
            repository.updateInProcess(9, 30, 7, "version-1", valid)
            fail("Expected stale update")
        } catch (_: InProcessUpdateConflictException) {
            assertEquals(2, server.requestCount)
        }
    }


    @Test
    fun closedCashDoesNotWriteAnything() = runTest {
        respond(404, "")
        var notified = false
        try {
            repository.register(valid, operationId) { notified = true }
            fail("Expected closed cash")
        } catch (_: CashClosedException) {
            assertFalse(notified)
            assertEquals(1, server.requestCount)
            assertEquals("GET", server.takeRequest().method)
        }
    }

    @Test
    fun failedCashQueryIsNotClosedCashAndDoesNotStartOrRetryWrites() = runTest {
        respond(503, "PRIVATE_RESPONSE_BODY")
        var notified = false
        try {
            repository.register(valid, operationId) { notified = true }
            fail("Expected cash query failure")
        } catch (failure: RegistrationException) {
            assertFalse(failure.uncertain)
            assertNull(failure.turnNumber)
            assertEquals(503, (failure.cause as retrofit2.HttpException).code())
            assertFalse(notified)
            assertEquals(1, server.requestCount)
            val request = server.takeRequest()
            assertEquals("GET", request.method)
            assertEquals("/api/CajaDiaria/getCajaActiva", request.path)
        }
    }

    @Test
    fun historicalCashObjectDoesNotStartRegistration() = runTest {
        respond(200, """{"idCaja":30,"estado":false,"enRevision":true}""")
        var notified = false
        try {
            repository.register(valid, operationId) { notified = true }
            fail("Expected nonoperational cash")
        } catch (_: CashClosedException) {
            assertFalse(notified)
            assertEquals(1, server.requestCount)
            assertEquals("GET", server.takeRequest().method)
        }
    }

    @Test
    fun registersAllServicesWithOneIdempotentRequest() = runTest {
        respond(200, """{"idCaja":30,"estado":true}""")
        respond(200, """{"idOperacion":"$operationId","httpStatus":200,"resultado":{"idTurno":123,"numeroTurno":"T-20261028-001"}}""")
        var persistedOperation: String? = null
        val saved = repository.register(valid, operationId) { persistedOperation = it }

        assertEquals(SavedTurn(123, "T-20261028-001"), saved)
        assertEquals(operationId, persistedOperation)
        val requests = List(2) { server.takeRequest() }
        assertEquals("GET", requests[0].method)
        assertEquals("POST", requests[1].method)
        assertEquals("/api/Turnos/RegistrarIngresoMovil", requests[1].path)
        val payload = com.google.gson.JsonParser.parseString(requests[1].body.readUtf8()).asJsonObject
        assertEquals(operationId, payload["idOperacion"].asString)
        assertTrue(payload["confirmar"].asBoolean)
        assertEquals("ABC123", payload["placa"].asString)
        assertEquals(BigDecimal("30000.50"), payload["valor"].asBigDecimal)
        assertEquals(30, payload["idCaja"].asInt)
        assertEquals(listOf(1, 2), payload["idServicios"].asJsonArray.map { it.asInt })
    }

    @Test
    fun confirmsOperationAfterLostResponseWithoutRepeatingPost() = runTest {
        respond(200, """{"idCaja":30,"estado":true}""")
        respond(500, "PRIVATE_RESPONSE_BODY")
        respond(200, """{"idOperacion":"$operationId","httpStatus":200,"resultado":{"idTurno":124,"numeroTurno":"T-20261028-001"}}""")

        assertEquals(SavedTurn(124, "T-20261028-001"), repository.register(valid, operationId) {})
        val requests = List(3) { server.takeRequest() }
        assertEquals("/api/Turnos/RegistrarIngresoMovil", requests[1].path)
        assertEquals("GET", requests[2].method)
        assertEquals("/api/CajaDiaria/operaciones/$operationId", requests[2].path)
        assertEquals(1, requests.count { it.method == "POST" })
    }

    @Test
    fun keepsOperationIdWhenStatusCannotConfirmUncertainWrite() = runTest {
        respond(200, """{"idCaja":30,"estado":true}""")
        respond(500, "PRIVATE_RESPONSE_BODY")
        respond(404, "")

        try {
            repository.register(valid, operationId) {}
            fail("Expected uncertain registration")
        } catch (failure: RegistrationException) {
            assertTrue(failure.uncertain)
            assertEquals(operationId, failure.operationId)
            assertEquals(RegistrationStage.OPERATION, failure.stage)
            assertFalse(failure.message.orEmpty().contains("PRIVATE_RESPONSE_BODY"))
        }
        assertEquals(1, List(3) { server.takeRequest() }.count { it.method == "POST" })
    }

    @Test
    fun knownClientErrorDoesNotTriggerStatusLookup() = runTest {
        respond(200, """{"idCaja":30,"estado":true}""")
        respond(409, """{"code":"CAJA_CERRADA"}""")

        try {
            repository.register(valid, operationId) {}
            fail("Expected closed cash")
        } catch (failure: RegistrationException) {
            assertFalse(failure.uncertain)
            assertTrue(failure.cause is CashClosedException)
            assertEquals(2, server.requestCount)
        }
    }

    @Test
    fun operationLookupReturnsCommittedResultOrNotFound() = runTest {
        respond(200, """{"idOperacion":"$operationId","httpStatus":200,"resultado":{"idTurno":124,"numeroTurno":"T-1"}}""")
        assertEquals(SavedTurn(124, "T-1"), repository.findRegistration(operationId))
        assertEquals("/api/CajaDiaria/operaciones/$operationId", server.takeRequest().path)

        respond(404, "")
        assertNull(repository.findRegistration(operationId))
    }

    @Test
    fun configuredClientDoesNotFollowRedirects() = runTest {
        server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", "http://127.0.0.1:1/"))
        try {
            ApiIngresoRepository.create(server.url("/").toString()).load()
            fail("Expected redirect rejection")
        } catch (failure: retrofit2.HttpException) {
            assertEquals(302, failure.code())
            assertEquals(1, server.requestCount)
        }
    }

    @Test
    fun whatsappNotificationAndRetryUseOnlyTheirOwnEndpoints() = runTest {
        respond(200, """{"idTurno":123,"estado":"NOT_CONFIGURED","accion":"NONE"}""")
        assertEquals("NOT_CONFIGURED", repository.notifyWhatsApp(123)?.estado)
        val notify = server.takeRequest()
        assertEquals("POST", notify.method)
        assertEquals("/api/Turnos/123/notificacion-whatsapp", notify.path)

        respond(200, """{"idTurno":123,"estado":"ACCEPTED","accion":"NONE"}""")
        assertEquals("ACCEPTED", repository.retryWhatsApp(123)?.estado)
        val retry = server.takeRequest()
        assertEquals("POST", retry.method)
        assertEquals("/api/Turnos/123/notificacion-whatsapp/reintentar", retry.path)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun olderApiWithoutWhatsAppDoesNotChangeRegistrationContract() = runTest {
        respond(404, "")
        assertNull(repository.notifyWhatsApp(123))
        assertEquals(1, server.requestCount)
    }

    private fun respond(code: Int, body: String) {
        server.enqueue(MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body))
    }
}