# Quickstart: validar la asignación de operario

## Prerrequisitos
- API actualizado con el comando auditado `POST api/Turnos/{id}/operario`, incluida la operación de liberación (por ejemplo en `http://localhost:5197/`) sobre una **copia** de la base, no la real.
- Caja operativa abierta; el comando requiere su revision vigente pero no registra un movimiento de dinero.
- Usuario administrador y un usuario recepcionista de prueba; al menos dos operarios activos.
- Teléfono conectado y desbloqueado.

## Comandos
```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot'; $env:ANDROID_HOME='C:\Android'
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:installDebug
```

## Escenarios
1. Inicio de sesión del administrador: aparece la lista y la acción de asignar. Credenciales erróneas: error genérico y reintento.
2. Asignar un operario libre a un turno sin operario: la lista lo muestra asignado; el WinForm lo ve igual (US1).
3. Intentar asignar un operario ocupado o un turno cerrado: mensaje de conflicto y lista refrescada.
4. Sin operarios disponibles: aviso y botón de confirmar deshabilitado.
5. Reasignar: el operario anterior vuelve a aparecer como disponible (US3).
6. Recepcionista: ve ingreso y lista, sin acción de asignar. Llamar al endpoint con su `idUsuario` devuelve 403.
7. Cerrar y abrir la app: pide inicio de sesión; no queda contraseña ni sesión guardadas.
8. Sin conexión: error recuperable; nunca se muestra éxito sin 2xx.
9. Asignación con sesión vigente: la app obtiene caja activa y revisión, luego envía `Authorization: Bearer <accessToken>` al comando `POST`; token vencido o ausente informa que se debe iniciar sesión nuevamente.
10. Sin caja operativa abierta: la app informa el requisito y no envía el comando de asignación.
11. Error 409: `INVALID_SOURCE_DATA` identifica comisión inválida; `STALE_REVISION`/`INVALID_COMMAND` se muestran como conflicto, no como error de comisión.
12. Resultado incierto por red: reintentar usa el mismo UUID y el mismo cuerpo; solo mostrar éxito tras validar el sobre confirmado.
13. Liberar al operario de un turno en proceso: confirmar que la app presenta el resultado solo después del sobre 201, el turno permanece en proceso con su operario/comisión, y el operario aparece disponible para asignarlo a un segundo turno. El historial de caja registra la operación sin un movimiento monetario.
14. Intentar liberar sin caja abierta, con turno cerrado o con nómina pagada: mostrar el error o conflicto del servidor sin afirmar éxito. Recepcionista: no mostrar la acción.

## Resultados reales
- Unit tests (cifrado vs .NET, login, asignación, repositorio con MockWebServer), `assembleDebug` y `lintDebug`: BUILD SUCCESSFUL.
- `connectedDebugAndroidTest` en el teléfono 25100RA69G (Android 16): 19/19. Un test existente falló una vez al cerrar la actividad (pantalla del equipo) y pasó al repetirlo; no es un fallo funcional.
- Endpoint contra copia temporal de la base (API en 127.0.0.1:5299): escenarios 2, 3, 5 y 6 (204 / 409 ocupado, sin comisión y cerrado / reasignar libera al anterior / 403 no admin) y login con `esAdministrador` verificados.
- Escenarios 1, 4, 7 y 8: cubiertos por pruebas unitarias y Compose (fake); no recorridos manualmente en el teléfono contra el API con una caja de prueba. La validación real requiere el API actualizado y una base de pruebas.
- Nota histórica: el `PUT api/Turnos/{id}/Operario` y las pruebas 204/409 descritas arriba pertenecen a la versión anterior; el API actual lo bloquea con `CLIENT_UPDATE_REQUIRED`. La app debe probar el `POST` auditado descrito en este quickstart.

Registrar resultados reales; documentar como bloqueo cualquier prueba no ejecutada.

### Corrección de autorización de asignación
- `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug`: BUILD SUCCESSFUL.
- `:app:connectedDebugAndroidTest`: BUILD SUCCESSFUL en el teléfono 25100RA69G (Android 16); 72 pruebas reportadas, 1 omitida (`ReporteVentasIntegrationTest`) y 0 fallidas.
- APK `app-debug.apk` instalado y paquete `com.carwash.mobile` verificado en el teléfono.
- La asignación real contra el API no se ejecutó. La integración vigente usa el `POST api/Turnos/{id}/operario` auditado, descrito en la siguiente sección; requiere una caja operativa abierta.

### Migración al comando auditado del escritorio (2026-11-28)
- `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug`: BUILD SUCCESSFUL.
- MockWebServer verifica caja activa/resumen, `POST api/Turnos/{id}/operario`, Bearer, revisión y sobre 201; cubre caja ausente, comisión inválida, conflictos y `CLIENT_UPDATE_REQUIRED`.
- Reintento tras desconexión conserva el mismo UUID y contenido; no se informa éxito antes de validar la confirmación del API.
- `:app:connectedDebugAndroidTest`: BUILD SUCCESSFUL en 25100RA69G (Android 16); 73 pruebas reportadas, 1 omitida (`ReporteVentasIntegrationTest`) y 0 fallidas.
- APK actualizado instalado y paquete `com.carwash.mobile` verificado.
- No se hizo una asignación real contra el API. Para probarla, despliegue la versión actual del API y use una caja de pruebas abierta; sin caja abierta, la app bloquea la solicitud intencionalmente.

### Liberar operario desde el móvil (2026-11-28)
- `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug`: BUILD SUCCESSFUL.
- MockWebServer verifica Bearer, `liberar=true`, respuesta confirmada con `OperadorOcupado=false` y `idOperario` preservado, además del reintento con el mismo UUID y cuerpo.
- Pruebas JVM y Compose instrumentadas se compilaron. `:app:connectedDebugAndroidTest` se intentó dos veces en 25100RA69G (Android 16), pero ambos intentos terminaron antes de iniciar tests (0 ejecutados) con `INSTALL_FAILED_USER_RESTRICTED` al instalar `app-debug-androidTest.apk`. Android requiere permitir la instalación del APK de pruebas por USB.
- El APK móvil recién compilado se instaló con `adb install -r`; el paquete `com.carwash.mobile` se verificó en el teléfono y se abrió. El APK de pruebas instrumentadas no se pudo instalar por la restricción indicada.
- No se ejecutó una liberación real contra el API; validar con una caja y turno de prueba después de confirmar que corre el API actualizado.
