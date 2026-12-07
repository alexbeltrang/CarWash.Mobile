package com.carwash.mobile.ingreso

class ManualWhatsAppTemplateException(message: String) : IllegalArgumentException(message)

fun renderManualWhatsAppTemplate(template: String, values: Map<String, String>): String {
    if (template.isBlank()) throw ManualWhatsAppTemplateException("The template is empty.")
    val rendered = Regex("\\{([^{}]+)\\}").replace(template) { match ->
        val name = match.groupValues[1]
        values[name]?.takeIf { it.isNotBlank() }
            ?: throw ManualWhatsAppTemplateException("The template contains a marker without a value.")
    }
    if ('{' in rendered || '}' in rendered) {
        throw ManualWhatsAppTemplateException("The template contains an invalid marker.")
    }
    return rendered
}
