# Tareas - Ingreso de vehiculos

- [x] T001 Revisar formulario original, Designer y API en ejecucion.
- [x] T002 Crear especificacion, plan y contrato verificable.
- [x] T003 Implementar modelos, validacion y repositorio HTTP con pruebas JVM.
- [x] T004 Implementar estado del formulario, conexion persistida y proteccion de envios.
- [x] T005 Crear formulario Compose, seleccion, busqueda, historial y mensajes.
- [x] T006 Probar formulario y estados con dobles de API, sin escrituras reales.
- [x] T007 Ejecutar build, lint y pruebas instrumentadas.
- [x] T008 Mostrar app con catalogos reales y capturar pantalla en emulador.
- [x] T009 Documentar configuracion Wi-Fi y limitaciones heredadas.
- [x] T010 Habilitar escucha LAN de la API con autorizacion explicita del usuario.
- [x] T011 Verificar conexion desde celular fisico en la misma Wi-Fi.
- [x] T012 Revisar visualmente rotacion, modo oscuro y fuente grande del nuevo formulario.
- [x] T013 Usuario revisa perfil de red confiable y permisos necesarios de firewall privado.
- [x] T014 Corregir desfase de zona horaria usando la fecha operativa de la API.

## Edicion de turnos en proceso

- [x] T015 Especificar y crear en API el comando autenticado de edición auditada, con caja abierta, versionado y transacción.
- [x] T016 Agregar pruebas API para actualización completa, caja cerrada y rechazo de versiones desactualizadas.
- [x] T017 Migrar el repositorio móvil al comando auditado y enviar la versión consultada del turno.
- [x] T018 Conservar el formulario y mostrar errores específicos ante caja cerrada o conflicto de edición.
- [x] T019 Validar pruebas JVM, instrumentadas, build y lint; actualizar evidencia documental.

## Registro móvil atómico e idempotente

- [x] T020 Especificar el comando único de creación, asignación server-side del consecutivo, idempotencia, recuperación y errores en contrato API.
- [x] T021 Implementar en API la creación transaccional del consecutivo, turno, servicios, revisión y auditoría, conservando las rutas legacy de escritorio.
- [x] T022 Agregar pruebas API de creación completa, replay idempotente, conflicto por contenido distinto y rollback ante fallo.
- [x] T023 Cambiar Android al comando único; persistir solo el identificador de operación y consultar su resultado ante respuesta incierta.
- [x] T024 Agregar pruebas JVM de request, confirmación por operación, estado incierto y ausencia de reintento automático.
- [x] T025 Actualizar README, contrato y evidencia; validar tests/build/lint Android y tests/build API.

## Evidencia

- OpenAPI y tres lecturas de catalogos/caja respondieron 200 en localhost:5197.
- Servidor activo: CarWashApi; inicialmente solo en loopback, luego LAN autorizada.
- IP Wi-Fi observada: 192.168.1.15 (dinamica, no fijar en la app).
- En la validacion inicial no se generaron ingresos ficticios en datos reales
	ni hubo celular fisico conectado.
- Constitucion ampliada a 1.1.0 para integracion de red y privacidad.
- `:app:testDebugUnitTest`: 14 pruebas sin fallos (8 dominio/HTTP y 6 ViewModel).
- `:app:assembleDebug :app:lintDebug :app:connectedDebugAndroidTest`: BUILD SUCCESSFUL.
- 7 pruebas instrumentadas en CarWash_API_35/API 35 sin fallos ni omisiones.
- Cobertura: campos obligatorios, totales/base, cambio de tipo, placa encontrada
	y ausente, caja cerrada, guardado completo/parcial, doble envio, respuesta
	obsoleta, persistencia de servidor, marcador de envio incierto y redirecciones.
- Capturas generadas en `app/build/reports/ingreso-vehiculo.png` e
	`app/build/reports/ingreso-servicios.png`, inspeccionadas sin solapamientos.
- Conexion real desde Android: Conectado y Caja abierta, catalogos reales.
- Tipo Automoviles y Lavado Exterior y Aspirado seleccionados localmente:
	tarifa y total $30.000,00, sin pulsar Guardar ni escribir datos reales.
- El usuario autorizo la configuracion LAN y reinicio de la API mediante pregunta
	de confirmacion. Solo se modifico launchSettings del proyecto externo:
	nuevo perfil wifi, perfiles anteriores conservados, sin endpoints nuevos.
- API reiniciada con `dotnet run --no-build --launch-profile wifi`.
- Escucha confirmada en 127.0.0.1, ::1 y 192.168.1.15, puerto 5197.
- GET tipos por localhost y direccion Wi-Fi: 200 y 6 tipos.
- Android se conecto usando la IP Wi-Fi; direccion persistida en el emulador.
- Captura adicional: `app/build/reports/ingreso-conexion-wifi.png`.
- En la validacion inicial, Wi-Fi clasificada Publica en Windows; no se modifico
	el perfil ni el firewall y quedaron por revisar T011 y T013.
- T011, T012 y T013 completadas: el usuario confirmo el 2026-11-03 que la conexion
	desde celular fisico, la revision visual y la revision de red/firewall ya fueron
	realizadas. No se ejecutaron nuevas pruebas ni cambios de red en esta
	actualizacion documental.
- La API devuelve `X-Server-Date` en `ByFecha` sin parámetro; el móvil usa esa fecha
  para evitar generar turnos del día UTC cuando el servidor aún está en el día local.
- API: `dotnet test Carwash.API.Tests.csproj --filter "FullyQualifiedName~TurnoInProcessUpdateTests|FullyQualifiedName~TurnoServicioCancellationTests"`: 9 pruebas, 0 fallos.
- Móvil: `:app:testDebugUnitTest`: 139 pruebas, 0 fallos.
- Móvil: `:app:assembleDebug :app:lintDebug :app:connectedDebugAndroidTest`: BUILD SUCCESSFUL; 73 resultados instrumentados en `25100RA69G` (Android 16), 1 omitido y 0 fallidos.
- Las pruebas API usan SQLite temporal y las pruebas móviles no escriben datos reales. No se reinició la API externa ni se ejecutó una actualización real de turnos.
- API: `dotnet test Carwash.API.Tests.csproj --filter "FullyQualifiedName~IngresoMovilAtomicoTests" --no-restore`: 4 pruebas, 0 fallos.
- API: `dotnet build Carwash.API.csproj --no-restore`: compilación correcta, 0 errores y 0 advertencias.
- Android: `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug`: BUILD SUCCESSFUL; 148 pruebas JVM aprobadas.
- Teléfono físico `25100RA69G` (Android 17/API 37): `:app:connectedDebugAndroidTest` se ejecutó, pero 73 pruebas fallaron antes de sus verificaciones por `NoSuchMethodException: android.hardware.input.InputManager.getInstance` en Espresso. La validación instrumentada queda bloqueada por incompatibilidad del runner con el sistema del teléfono; no se atribuye a un fallo funcional del ingreso.
- Runner actualizado en `app/build.gradle.kts`: Espresso 3.7.0, AndroidX Test JUnit 1.3.0 y runner 1.7.0. Espresso 3.7.0 elimina el acceso reflectivo a `InputManager.getInstance`, causa del bloqueo anterior.
- `:app:connectedDebugAndroidTest`: BUILD SUCCESSFUL en `25100RA69G` (Android 17/API 37), 73 pruebas reportadas, 1 omitida, 0 fallidas.
- `:app:testDebugUnitTest :app:assembleDebug :app:lintDebug`: BUILD SUCCESSFUL después de actualizar el runner.