# Contrato API verificado - 2026-10-28

Fuente: OpenAPI del servidor en puerto 5197 y controladores de CarWashApi.
La edición de turnos en proceso usa autenticación existente y una operación
auditada de caja; no cambia el flujo de ingreso nuevo.

La captura de 003-captura-placa no agrega endpoints ni envia fotografias:
solo una placa revisada alimenta las lecturas por placa aqui descritas.
Confirmar una lectura no inicia la secuencia de escrituras.

## Lecturas

- GET `/api/TipoVehiculo/GetAll`: lista {idTipoVehiculo, nombre, isDelete}.
  Excluir isDelete=true.
- GET `/api/Servicios/GetListaCompletaServicios`: lista {idServicio, nombre,
  idTipoVehiculo, precio, precioBaseComision}. Precios nulos equivalen a cero.
- GET `/api/CajaDiaria/getCajaActiva`: {idCaja, estado, ...}; 404 sin caja.
  El servidor usa estado=true, sin comprobar fecha; el movil respeta este criterio.
  Desde spec010 requiere Bearer del login existente, incluida la reconsulta
  previa al guardado. HTTP401 requiere nuevo login y no significa fallo de red.
  El formulario autenticado usa solo el servidor emisor, sin alternos ni redirects.
- GET `/api/Turnos/BuscarPorPlaca?placa=...`: ultimo vehiculo
  {idTipoVehiculo, nombreCliente, numeroCelular, marca, ...}; 404 si no existe.
- GET `/api/Turnos/EnProcesoPorPlaca?placa=...`: turno abierto y servicios activos,
  incluidos `idCaja`, `revisionCaja` y `versionTurno`. Esta versión opaca representa
  los datos editables y los servicios al momento de la consulta.
- GET `/api/Turnos/HistorialPorPlaca?placa=...`: lista {idTurno,
  fechaHoraIngreso, nombreCliente, placa, tipoVehiculo, valorPagado, marca}.
  404 equivale a historial vacio. Este servidor no entrega servicio; mostrarlo
  solo si aparece, sin inventar ni consultar otros registros.
- GET `/api/TurnosDiarios/ByFecha?fecha=yyyy-MM-dd`: lista de {id, fecha,
  consecutivo}. La consulta sin `fecha` usa la fecha operativa del servidor y
  devuelve `X-Server-Date: yyyy-MM-dd`; el móvil debe usar esa fecha para el
  consecutivo y `fechaHoraIngreso`, evitando diferencias de zona horaria.

## Escrituras existentes

1. Reconsultar caja; si no existe no escribir.
2. Consultar el consecutivo del día operativo del servidor, no el día local del
   dispositivo, usando `X-Server-Date` de la consulta sin `fecha`.
3. Sin fila: POST `/api/TurnosDiarios/RegistrarTurnoDiario` con
   {id:0, fecha: fecha local a medianoche, consecutivo:1}; devuelve 201 y entidad.
4. Con fila: PUT `/api/TurnosDiarios/ActualizarTurnoDiario/{id}` con id, fecha
   del dia y consecutivo+1; devuelve 204.
5. POST `/api/Turnos/RegistrarTurno` con numeroTurno T-yyyyMMdd-NNN,
   nombreCliente, numeroCelular, correoElectronico opcional, placa, fechaHoraIngreso local ISO, marca,
   numeroOrden, valor, valorBaseComision, observaciones, idTipoVehiculo,
   idCajaDiaria, pagado=false, estado=false y operadorOcupado=false.
   Devuelve 201 y objeto {idTurno, numeroTurno, ...}.
  numeroOrden siempre es la cadena "0": el formulario no lo muestra ni lo exige.
  Se mantiene el tipo y nombre del contrato, sin cambios en API o base por esta
  simplificacion solicitada el 2026-10-28.
6. Por servicio POST `/api/TurnoServicios/RegistrarTurnoServicio` con
   {idServicios, idTurno, isDeleted:false}; devuelve 201.

Importes JSON numericos decimales, no cadenas con formato monetario.
El registro solo es completo despues de todos los pasos.

## Notificación de email

- POST `/api/Turnos/{idTurno}/notificacion-email` usa el correo guardado en el turno.
- El cliente móvil solo invoca esta ruta después de confirmar turno y servicios, y
  solo si se proporcionó un correo válido. Si el campo está vacío, no solicita
  el endpoint ni presenta un estado de envío.
- GET de estado y POST de reintento conservan su comportamiento actual para los
  ingresos que sí tienen correo.

## Actualización de turno en proceso

- POST `/api/Turnos/{idTurno}/actualizacion-en-proceso` requiere Bearer y recibe
  `idOperacion`, `confirmar`, `idCaja`, `revisionEsperada`, `versionTurnoEsperada`,
  los campos editables del formulario, `idTipoVehiculo`, `valor`,
  `valorBaseComision` e `idServicios`.
- El cliente envía `idCaja`, `revisionCaja` y `versionTurno` obtenidos al cargar
  el turno; los IDs de servicio se envían ordenados y sin duplicados.
- Respuesta 200: `CajaResultadoOperacion`. El servidor persiste turno, servicios,
  cancelaciones de servicios retirados y auditoría en una sola transacción.
- La caja debe seguir abierta y en la revisión enviada. Una versión del turno
  desactualizada se rechaza sin cambios parciales; el cliente conserva el formulario
  y requiere revisar el turno antes de volver a guardar.
- Conflictos: `CAJA_CERRADA`, `STALE_SUMMARY`, `STALE_TURN`, `PAYMENT_EXISTS` o
  `SERVICE_NOT_AVAILABLE`. No reintentar automáticamente.
- No llamar al legacy PUT `/api/Turnos/{idTurno}/EnProceso`: está bloqueado y
  responde `409 CLIENT_UPDATE_REQUIRED`.

## Correccion de identidad de servicios - 2026-10-28

El usuario reporto turno visible con advertencia de envio incompleto. La tabla
SQLite TurnoServicios tenia idTunoServicios sin PRIMARY KEY y 395 IDs NULL.
EF espera una clave generada al insertar: la asociacion puede persistirse pero
fallar la lectura de INSERT RETURNING; GET de servicios devolvia HTTP 500.
El usuario autorizo corregir API/base, respaldar y reiniciar si es necesario.

Reparacion externa completada en CarWashApi/Database/Repairs mediante SQL y prueba
PowerShell aislada. Tras respaldo SQLite consistente fuera de Git, se reconstruyo
la tabla con INTEGER PRIMARY KEY AUTOINCREMENT y el indice TurnoServicios_IdTurno.
Se conservaron las 395 asociaciones, sin IDs nulos; sus campos de negocio y
cantidades coinciden con el respaldo. PRAGMA quick_check devolvio ok.
La prueba aislada conserva IDs existentes, genera IDs mediante INSERT RETURNING
y rechaza una segunda reparacion. API reiniciada con perfil wifi: GET de servicios
devuelve HTTP 200 y 395 IDs validos en localhost y en la direccion LAN.
No se enviaron ingresos ficticios ni se modificaron endpoints o codigo productivo
Android. Pruebas JVM y Compose verifican dos guardados completos consecutivos,
limpieza del formulario y del marcador; los fallos reales conservan la proteccion.

La reparacion no agrega servicios que un envio interrumpido no alcanzo a enviar.
Revisar el turno anterior y sus servicios en el computador antes de limpiar
explicitamente el marcador pendiente; no reenviar ese ingreso desde el movil.
El movil mantiene limpieza al completar todas las respuestas correctas y mensajes
solo de error/incompleto cuando hay fallo real; no esconder errores del servidor.

## Riesgos heredados y seguridad

- El registro nuevo (escrituras existentes 1-6) no tiene transacción ni
  idempotencia entre solicitudes; pueden quedar consecutivos consumidos, turnos
  parciales o duplicados por clientes concurrentes.
- No reintentar automáticamente el registro nuevo ni borrar datos como compensación.
  Ante fallo posterior a inicio de escritura, bloquear envio hasta revision por
  el usuario y limpieza explicita; guardar marcador local para reinicio del proceso.
- No seguir redirecciones HTTP: el servidor debe responder directamente en la URL configurada.
- Guardados de pruebas solo en servidor simulado. No escribir en base real.
- HTTP local no cifra datos personales. Usar solo red privada confiable.
  La actualización auditada de turnos en proceso es atómica e idempotente por
  `idOperacion`; el registro nuevo conserva las limitaciones heredadas.

## Red

- localhost:5197 funciona solo en el computador servidor.
- 10.0.2.2:5197 representa el host desde Android Emulator.
- Celular: URL con IP Wi-Fi del servidor, mismo segmento y sin aislamiento AP.
- Servidor inicialmente en loopback. Tras autorizacion del usuario se agrego
  perfil wifi (localhost y 192.168.1.15:5197) y se reinicio la API existente.
  Ambas direcciones devolvieron 200; Android conecto usando la direccion LAN.
- El perfil de la Wi-Fi era Publico durante el diagnostico; el agente no modifico
  perfil ni firewall. El usuario posteriormente confirmo JSON desde el navegador
  del celular y un turno registrado desde la app. No se certifica el estado actual
  del firewall o perfil; mantener acceso limitado a red privada confiable.
- Configuracion manual persistida, no descubrimiento automatico ni barrido de red.