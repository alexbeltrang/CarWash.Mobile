# Implementation Plan: Mensajes parametrizados y recordatorio de recogida

**Branch**: `017-mensajes-parametrizados` (identificador lógico; no se creó rama) | **Date**: 2026-12-06 | **Spec**: [spec.md](./spec.md)

**Input**: `specs/017-mensajes-parametrizados/spec.md`

## Summary

Persistir en la API central las tres plantillas de borradores manuales de
WhatsApp (ingreso, vehículo listo y recordatorio de fin de jornada), con valores
iniciales insertados sin sobrescribir personalizaciones. La API autentica las
lecturas y limita administración/edición a administradores. WinForms y Android
obtienen la plantilla vigente y la interpolan con una lista común de marcadores;
el borrador sigue requiriendo revisión y envío manual. El dashboard agrega una
acción explícita de recordatorio para el turno seleccionado que aún no ha sido
entregado.

## Technical Context

**Language/Version**: C# con ASP.NET Core/.NET 9 para API y WinForms; Kotlin con
JDK 17 y Android SDK 35 para Android.

**Primary Dependencies**: EF Core y SQLite en la API; Retrofit/Gson y
Jetpack Compose/Material 3 en Android; reutilizar clientes HTTP, formularios,
estilos y rutas existentes de WinForms.

**Storage**: SQLite central de la API. Android y WinForms no mantendrán copias
persistentes de las plantillas.

**Testing**: Pruebas Kotlin existentes con JUnit y MockWebServer; comprobaciones
del enrutamiento WinForms en `CarWash.ActionRouting.Tests`; verificaciones API
con SQLite aislada; compilación .NET, pruebas unitarias Android, lint y
`connectedDebugAndroidTest` cuando haya dispositivo/emulador.

**Target Platform**: API .NET 9; escritorio Windows; Android API 26 o superior.

**Project Type**: Funcionalidad integrada en API, aplicación WinForms y
aplicación Android existentes, documentada desde este repositorio móvil.

**Performance Goals**: Obtener la plantilla vigente al preparar cada borrador;
no conservar una caché que impida que un cambio administrativo aplique al
siguiente borrador.

**Constraints**:
- Solo borradores manuales; no activar envíos automáticos ni modificar las
  notificaciones aprobadas de WhatsApp Business o los correos.
- Lecturas con sesión autenticada; consulta administrativa completa y cambios
  solo con sesión de administrador.
- Semillas idempotentes que no sobrescriban plantillas ya editadas.
- No guardar mensajes preparados, teléfonos ni datos de clientes en la tabla de
  configuración o en logs.
- Pruebas con base SQLite temporal y transportes simulados, nunca con envíos a
  clientes.

**Scale/Scope**: Tres tipos fijos de plantilla, un administrador/editor
WinForms, dos consumidores de borradores (WinForms y Android) y una acción
manual de recordatorio en el dashboard.

## Constitution Check

| Principio | Resultado | Aplicación |
|---|---|---|
| I. Especificación antes de funcionalidad | PASS | La especificación aprobada y esta planificación preceden a la implementación. La fase de tareas actualizará los artefactos afectados. |
| II. Android nativo y simplicidad | PASS | Se reutilizan Kotlin, Compose, Material 3 y Retrofit existentes; no se agregan capas ni dependencias al cliente sin necesidad. |
| III. Calidad verificable | PASS | Se definen pruebas de interpolación/autorización y comandos de build, lint y pruebas móviles; se reportarán resultados ejecutados. |
| IV. Privacidad y seguridad | PASS | No se persisten datos de clientes ni se registran cuerpos de mensajes; el acceso administrativo queda protegido y las pruebas usan almacenamiento aislado. |
| V. Experiencia móvil accesible | PASS | Textos de interfaz y errores permanecen en recursos Android; solo el contenido editable del borrador proviene de la plantilla central. |

No hay gates bloqueados ni excepciones a la constitución.

## Project Structure

### Documentation (this feature)

```text
specs/017-mensajes-parametrizados/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── plantillas-whatsapp-manual.md
└── tasks.md                 # Se genera en la fase de tareas
```

### Source Code (repositories existentes)

```text
CarWashApi/
├── Context/AppDbContext.cs
├── Modelos/
├── DTOs/
├── Controllers/
└── Program.cs

CarWash/
├── Presentacion/Principal/FrmDashboard.cs
├── Presentacion/Principal/DashboardActionRouting.cs
├── Presentacion/Principal/FrmPrincipal.cs
├── Presentacion/Operacion/FrmMensajeWhatsApp.cs
└── Controladores/

CarWash.Mobile/
├── app/src/main/java/com/carwash/mobile/ingreso/
│   ├── IngresoRepository.kt
│   ├── IngresoModels.kt
│   ├── IngresoViewModel.kt
│   └── IngresoScreen.kt
├── app/src/main/res/values/strings.xml
└── app/src/test/java/com/carwash/mobile/ingreso/
```

**Structure Decision**: Mantener la persistencia, validación de contratos y
autorización en `CarWashApi`; añadir el formulario bajo el menú Sistema de la
aplicación WinForms; ampliar el flujo existente de ingreso Android para leer y
renderizar la misma plantilla central. No se crea un cuarto servicio ni una
base local nueva.

## Complexity Tracking

No se solicitan excepciones. El catálogo queda limitado a tres códigos fijos
para evitar administración de tipos arbitrarios y cambios de contrato.
