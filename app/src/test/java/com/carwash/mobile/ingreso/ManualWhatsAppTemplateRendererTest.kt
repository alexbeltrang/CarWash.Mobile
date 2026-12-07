package com.carwash.mobile.ingreso

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class ManualWhatsAppTemplateRendererTest {
    @Test
    fun rendersConfiguredMarkersWithoutLeavingPlaceholders() {
        assertEquals(
            "Hola Ana, placa ABC123. Total \$17.500.",
            renderManualWhatsAppTemplate(
                "Hola {NombreCliente}, placa {Placa}. Total {Total}.",
                mapOf("NombreCliente" to "Ana", "Placa" to "ABC123", "Total" to "$17.500"),
            ),
        )
    }

    @Test
    fun rejectsMissingValuesAndMalformedMarkers() {
        for (template in listOf("Hola {NombreCliente}", "Hola {NombreCliente")) {
            try {
                renderManualWhatsAppTemplate(template, emptyMap())
                fail("Expected invalid template to be rejected")
            } catch (_: ManualWhatsAppTemplateException) {
            }
        }
    }

    @Test
    fun rejectsBlankValueForConfiguredMarker() {
        try {
            renderManualWhatsAppTemplate("Placa {Placa}", mapOf("Placa" to " "))
            fail("Expected blank marker value to be rejected")
        } catch (_: ManualWhatsAppTemplateException) {
        }
    }
}
