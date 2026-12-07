# Validación rápida: Mensajes parametrizados

## Requisitos

- API, WinForms y Android disponibles desde sus repositorios locales:
  `D:\WorkGitHub\CarWashApi`, `D:\WorkGitHub\CarWash` y
  `D:\WorkGitHub\CarWash.Mobile`.
- Base de datos SQLite de prueba o copia aislada; no apuntar pruebas a la base
  real.
- Sesión de administrador para editar plantillas; sesión autenticada de
  operador para comprobar la lectura de plantillas.
- Emulador/dispositivo Android conectado solo para pruebas instrumentadas.
- No se necesita ni debe usarse un cliente real para enviar mensajes.

## Escenarios de aceptación

1. Iniciar la API con SQLite temporal. Confirmar que crea las tres plantillas
   iniciales y que reiniciarla conserva el texto editado.
2. Leer plantillas con sesión autenticada. Confirmar que el catálogo de uso
   devuelve activas y que el catálogo administrativo incluye las inactivas.
   Confirmar `401` sin sesión y `403` al intentar editar con un perfil no
   administrador.
3. Como administrador, editar y guardar la plantilla de ingreso. Preparar un
   ingreso manual en Android y otro en WinForms; ambos deben reflejar el texto
   nuevo, la misma placa, servicios autorizados y total confirmado.
4. Probar cada marcador obligatorio y opcional; al faltar un dato de un
   marcador incluido, confirmar un error visible y que no se abra WhatsApp con
   llaves o marcadores sin resolver.
5. En una base recién inicializada, confirmar que el recordatorio predeterminado
   incluye el saludo cordial, cliente y placa, y no fija una hora de cierre.
   Seleccionar un vehículo aún pendiente y solicitar el borrador; confirmar
   cliente y placa correctos. Marcar o simular el vehículo como entregado y
   confirmar que no se prepara otro recordatorio para ese estado.
6. Desactivar una plantilla; confirmar que el consumidor indica que el tipo no
   está disponible y no usa una copia local antigua.
7. Confirmar que la preparación manual no ejecuta la notificación automática,
   no cambia correo y no presenta el borrador como enviado o entregado.

## Comandos de verificación previstos

Desde `D:\WorkGitHub\CarWashApi`:

```powershell
dotnet build .\Carwash.API.csproj --artifacts-path "$env:TEMP\CarWashApi-build"
.\Database\Repairs\Test-WhatsAppManualTemplates.ps1
dotnet test ..\CarWashApi.Tests\Carwash.API.Tests.csproj --filter FullyQualifiedName~PlantillasWhatsAppManualTests
```

Desde `D:\WorkGitHub\CarWash`:

```powershell
dotnet run --project .\CarWash.ActionRouting.Tests
```

Desde `D:\WorkGitHub\CarWash.Mobile`:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

La prueba instrumentada se ejecuta únicamente con emulador o dispositivo
conectado. Registrar bloqueos de entorno y no marcar como exitoso un comando no
ejecutado. Los contratos API deben probarse con base SQLite temporal y
autenticación simulada, sin contacto con WhatsApp.

## Evidencia de ejecución

- API: compilación aislada aprobada; el smoke test SQLite aprobó códigos
  iniciales, la redacción y marcadores del recordatorio predeterminado sin hora
  fija, reinicialización y conservación de personalización.
- API tests: se corrigió la llamada de autenticación truncada en
  `D:\WorkGitHub\CarWashApi.Tests\RetiroVehiculosTests.cs:22`. El arranque de
  las pruebas reveló que `ExecuteSqlRaw` interpretaba las llaves de los
  marcadores de plantilla como formato; las llaves de las semillas ahora se
  escapan para conservar los marcadores literales en SQLite. Ejecutado
  `dotnet test .\Carwash.API.Tests.csproj --filter "FullyQualifiedName~PlantillasWhatsAppManualTests"`:
  2 aprobadas, 0 fallidas.
- WinForms: `dotnet run --project .\CarWash.ActionRouting.Tests` aprobó 397
  verificaciones; `dotnet build .\CarWash.csproj` terminó correctamente con
  advertencias existentes.
- Android: se configuró JDK 17 en el perfil del usuario y se verificó el
  instalador con el SHA-256 publicado por Eclipse Adoptium.
  `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug`
  terminó correctamente. Lint reportó dos usos existentes del `menuAnchor()`
  obsoleto y Gradle avisó de varias sesiones Kotlin.
- Android instrumentado: el teléfono físico `25100RA69G` permitió instalar el
  APK. `.\gradlew.bat :app:connectedDebugAndroidTest
  -P android.testInstrumentationRunnerArguments.class=com.carwash.mobile.MainActivityTest`
  aprobó los 29 casos de `MainActivityTest`. La ejecución completa reportó 74
  pruebas, 1 omitida y 0 fallos en la ejecución final. La prueba de corrección
  del teléfono se sincronizó con el callback de apertura y usa una lista segura
  entre hilos; también se alineó la expectativa de `AsignacionScreenTest` con
  el recurso visible. Durante el diagnóstico se corrigió el escape de cierre
  `}` del renderer, requerido por el motor regex del dispositivo Android.
