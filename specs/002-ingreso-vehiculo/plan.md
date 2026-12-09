# Plan - Ingreso de vehiculos

- Mantener Kotlin/Compose/Material 3 y minSdk 26.
- Retrofit/Gson y OkHttp para contratos JSON existentes, BigDecimal para importes.
- ViewModel conserva formulario durante rotacion; coroutines para red fuera del hilo UI.
- Preferencias locales guardan solo direccion del servidor y marcador de envio incierto,
  no datos de clientes. Persistir `idOperacion` antes del POST; sin reintentos
  automaticos de escritura.
- Vista desplazable con placa/busqueda, tipo, datos, servicios, valores, notas,
  historial y barra inferior de guardar/cancelar. Ajustes de servidor en dialogo.
- INTERNET y HTTP local necesarios para la API existente; validar URL de red local
  o HTTPS sin credenciales embebidas. No registrar cuerpos HTTP en logs.
- Emulador: 10.0.2.2:5197. Celular: IP LAN/nombre del servidor configurable.
- El consecutivo y la fecha del turno usan la fecha operativa que informa la API,
  no la zona horaria local del dispositivo.
- Tras autorizacion explicita, agregar perfil wifi a launchSettings de la API
  externa y reiniciar su instancia; no cambiar endpoints, reglas ni datos.
  Lecturas reales para integracion; guardados solo contra MockWebServer.
- La edición de turnos en proceso agrega un comando API autenticado y auditado
  en CajaDiariaService, con caja/revisión y versión del turno para concurrencia.
  La actualización de datos, servicios y auditoría se confirma en una transacción;
  no requiere cambios de esquema ni usa la ruta legacy bloqueada.
- El ingreso nuevo desde Android usa un solo comando autenticado de API. La API
  genera la fecha y el consecutivo del negocio y guarda consecutivo, turno,
  servicios, revisión e idempotencia/auditoría en la misma transacción SQLite.
  `idOperacion` es estable para una operación y se conserva localmente solo como
  marcador; no se persiste el formulario ni datos de clientes. Ante resultado
  incierto, consultar `CajaDiaria/operaciones/{idOperacion}` y no repetir POST
  automáticamente.
- El móvil conserva el token de versión devuelto al consultar el turno y envía
  los valores editables y servicios seleccionados al comando; errores de caja
  cerrada o datos desactualizados conservan el formulario y no reintentan.

## Verificacion

1. Pruebas JVM de importes, validacion, contratos JSON, operación atómica,
   idempotencia y recuperación de respuesta incierta.
2. Pruebas de ViewModel de estados, doble envio y consultas obsoletas.
3. Pruebas Compose con repositorio simulado, sin escrituras reales.
4. assembleDebug, lintDebug y connectedDebugAndroidTest con AndroidX Test/Espresso compatibles con el dispositivo API 37.
5. Captura en emulador usando catalogos reales y ningun guardado de prueba real.