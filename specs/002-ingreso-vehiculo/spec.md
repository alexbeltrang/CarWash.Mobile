# Feature Specification: Ingreso de vehiculos

**Feature Branch**: Sin crear rama; directorio 002-ingreso-vehiculo.
**Created**: 2026-10-28
**Status**: Ingreso y edición de turnos en proceso implementados. El comando atómico de API y la migración Android están implementados; API, pruebas JVM, build y lint pasan. Las pruebas instrumentadas pasan en el teléfono Android 17/API 37 con AndroidX Test y Espresso actualizados.
**Input**: Reproducir el ingreso de FrmIngresoVehiculo del sistema existente,
consumiendo su API y permitiendo conexion desde la misma red Wi-Fi.

**Evolución**: La especificación 013 hace opcional el correo y limita su notificación
a los ingresos confirmados que tienen una dirección válida.

**Evolucion**: La funcionalidad 003-captura-placa agrega captura/revision y respaldo
manual sobre este formulario. No cambia guardado ni reglas; confirmar otra placa
limpia datos del vehiculo previo antes de buscar para evitar mezclas ante fallo.

## Clarifications

### Session 2026-11-29

- Q: ¿Autoriza que el arreglo incluya un cambio en el API además de la app móvil para habilitar, de forma auditada y con caja abierta, la actualización de servicios y valores del turno? → A: Sí, API y móvil; añadir una operación auditada que exija caja abierta.
- Q: ¿La actualización del turno, sus valores y sus servicios debe aplicarse como una sola operación, sin cambios parciales si algo falla? → A: Sí, todo o nada.
- Q: Si otra persona modifica el mismo turno después de que el móvil lo cargó, ¿el API debe rechazar este guardado para evitar sobrescribir cambios más recientes? → A: Rechazar y revisar; conservar el formulario para revisar y volver a cargar el turno.

## User Scenarios & Testing

### User Story 1 - Registrar ingreso (Priority: P1)

El recepcionista registra placa, tipo, cliente, celular y marca,
servicios, valor, base de comision y observaciones sin volver al computador.

**Why this priority**: Es la operacion principal del formulario original.
**Independent Test**: Con servidor simulado y caja activa, seleccionar servicios
y guardar; comprobar los datos y confirmacion, sin escribir en la base real.

**Acceptance Scenarios**:
1. **Given** catalogos disponibles, **When** cambia el tipo, **Then** se muestran
   solo sus servicios y se reinician seleccion y valores anteriores.
2. **Given** varios servicios seleccionados, **When** cambia la seleccion,
   **Then** valor y base se recalculan con las tarifas del catalogo; son editables.
3. **Given** placa, tipo y servicios validos y caja activa, **When** guarda,
   **Then** se registran turno y servicios y se confirma solo al completar todos.
4. **Given** un campo obligatorio ausente o sin caja activa, **When** guarda,
   **Then** no se inicia el registro y se indica el problema.
5. **Given** formulario editado, **When** cancela, **Then** limpia ingreso e historial.
6. **Given** turno y todos sus servicios confirmados por el servidor, **When**
  finaliza guardar, **Then** limpia el formulario y permite el siguiente ingreso
  sin mostrar advertencia de registro incompleto.
7. **Given** los demás datos válidos y el correo vacío, **When** guarda, **Then**
  completa el ingreso sin solicitar una notificación de email.
8. **Given** correo válido, **When** el ingreso y todos sus servicios se confirman,
  **Then** solicita la notificación de email a la dirección proporcionada.
9. **Given** un ingreso nuevo válido, **When** Android lo registra, **Then** envía
   una sola operación identificada por `idOperacion`; la API asigna la fecha y el
   consecutivo operativos y persiste el consecutivo, el turno y todos sus servicios
   como una unidad atómica.
10. **Given** la misma operación confirmada enviada de nuevo con el mismo contenido,
    **When** la API recibe el mismo `idOperacion`, **Then** devuelve el resultado
    original sin crear otro consecutivo, turno, servicio ni auditoría.
11. **Given** la misma operación enviada con contenido distinto, **When** la API
    recibe el `idOperacion` ya usado, **Then** rechaza la solicitud como conflicto
    de idempotencia sin modificar datos.
12. **Given** un fallo de validación o persistencia antes de confirmar la operación,
    **When** se procesa el ingreso, **Then** no quedan cambios parciales en el
    consecutivo, turno, servicios, revisión de caja ni auditoría.

### User Story 2 - Buscar por placa (Priority: P2)

El recepcionista recupera datos e historial del vehiculo antes de registrar.

**Why this priority**: Reduce errores y digitacion repetida.
**Independent Test**: Buscar una placa simulada y una inexistente.

**Acceptance Scenarios**:
1. **Given** placa existente, **When** busca, **Then** recupera tipo, cliente,
   celular y marca y muestra historial disponible ordenado como lo entrega el sistema.
2. **Given** placa inexistente, **When** busca, **Then** permite un ingreso nuevo
   sin conservar datos del vehiculo anterior.
3. **Given** edicion mientras hay consulta pendiente, **When** llega una respuesta
   anterior, **Then** no reemplaza los datos de la placa actual.

### User Story 3 - Actualizar turno en proceso (Priority: P1)

El recepcionista puede corregir los datos de un vehículo en proceso y agregar
o quitar servicios desde el formulario móvil.

**Why this priority**: Permite corregir el ingreso operativo sin repetirlo en el computador.
**Independent Test**: Con API simulada y caja abierta, modificar datos y servicios
de un turno en proceso; comprobar la actualización y su confirmación.

**Acceptance Scenarios**:
1. **Given** un turno en proceso encontrado por placa y caja abierta, **When**
   modifica sus datos, servicios o valores y guarda, **Then** el API registra
   los cambios mediante una operación auditada y el móvil confirma solo al recibir
   el resultado completo.
2. **Given** la caja está cerrada o la API rechaza la actualización, **When**
   guarda, **Then** no muestra éxito y conserva los datos editados para corregir
   la causa o reintentar explícitamente; si la operación falla, no persiste cambios
   parciales.
3. **Given** otra persona modificó el turno desde la consulta móvil, **When**
   el recepcionista guarda, **Then** el API rechaza el conflicto sin aplicar cambios
   y el móvil conserva el formulario para revisar los datos más recientes.

### User Story 4 - Conectar al computador por Wi-Fi (Priority: P1)

El usuario configura y comprueba la direccion del computador que presta el servicio.

**Why this priority**: Sin conexion al servidor no hay catalogos ni registros.
**Independent Test**: Cambiar de servidor, comprobar conexion y reabrir la app.

**Acceptance Scenarios**:
1. **Given** una direccion alcanzable, **When** conecta, **Then** carga catalogos
   y caja y recuerda esa direccion para el siguiente inicio.
2. **Given** servidor inaccesible, **When** conecta, **Then** informa el fallo,
   permite corregir direccion o reintentar y no muestra catalogos de otro servidor.
3. **Given** celular en la misma Wi-Fi y servidor accesible en la red local,
   **When** configura su direccion local, **Then** accede sin usar localhost del celular.

### Edge Cases

- Caja cerrada entre la carga de pantalla y guardar: volver a consultar antes de escribir.
- Interrupcion durante un registro móvil: consultar el resultado por `idOperacion`;
  si no se puede confirmar, conservar el marcador y bloquear otro ingreso hasta
  verificarlo. No reintentar escrituras automáticamente.
- Las rutas antiguas de creación de turno y asociación de servicios siguen
  disponibles para clientes de escritorio; Android deja de usarlas para ingresos nuevos.
- La atomicidad e idempotencia aplican al nuevo comando móvil. Los clientes de
  escritorio conservan sus rutas legacy y su comportamiento previo.
- Cero servicios o tarifas nulas: no seleccionar automaticamente; nulo equivale a
  cero como en el formulario original. No aceptar valores negativos ni no numericos.
- Respuesta vacia/404 de placa o historial: estado vacio, no error de conectividad.
- Cambiar servidor descarta catalogos y formulario anteriores para no mezclar IDs.
- Un timeout durante guardar no confirma exito ni implica que nada se registro.
- Si el estado de la operación no se puede consultar, conservar el mismo
  `idOperacion`, bloquear otro ingreso y permitir únicamente un reintento explícito
  con el mismo formulario mientras siga disponible; al reiniciar, consultar primero
  el estado y exigir revisión antes de limpiar el marcador.
- Un turno visible no garantiza que todos los servicios se confirmaron. Corregir
  el fallo del servidor, no ocultar HTTP 500 ni declarar exito de forma anticipada.

## Requirements

### Functional Requirements

- **FR-001**: Mostrar los campos del formulario original excepto numero de orden, seleccion multiple
  de servicios y acciones guardar/cancelar.
- **FR-002**: Placa, tipo real, al menos un servicio y valores
  numericos no negativos son obligatorios. Cliente, celular, correo electrónico,
  marca y observaciones son opcionales segun las etiquetas del disenador original.
- **FR-003**: Normalizar placa, cliente, marca y observaciones a mayusculas.
- **FR-004**: Cargar tipos no eliminados, servicios por tipo, tarifa y base.
- **FR-005**: Consultar y exigir caja activa antes de registrar; no abrir cajas.
- **FR-006**: Conservar formato diario del turno, estados iniciales y relaciones
  de servicios del flujo original, sin incorporar pagos ni asignar operarios.
- **FR-007**: Buscar datos e historial por placa, sin mezclar consultas obsoletas. El historial muestra solo los 5 servicios mas recientes (limite en API y app).
- **FR-007a**: Los campos del vehiculo (tipo, cliente, contacto, marca, servicios, valores, observaciones) y el boton Guardar permanecen ocultos/deshabilitados hasta buscar la placa (manual o por camara); cambiar la placa o limpiar el formulario los oculta de nuevo.
- **FR-008**: Conservar datos ante fallos de lectura y evitar doble envio o reintentos
  de escritura automaticos; distinguir guardado completo de parcial o incierto.
- **FR-009**: Permitir configurar, probar y recordar el servidor local.
- **FR-010**: Mostrar carga, falta de conexion, caja cerrada, vacios, errores y exito.
- **FR-011**: Funcionar con teclado, desplazamiento, fuentes del sistema y recreacion
  por rotacion sin perder el formulario durante la vida del proceso.
- **FR-012**: No mostrar ni solicitar numero de orden. Enviar siempre cero en ese
  campo al registrar, conservando el contrato existente y sin modificar la base.
- **FR-013**: Usar la fecha operativa informada por la API para generar el turno
  y el consecutivo, sin depender de la zona horaria del dispositivo.
- **FR-014**: Solicitar la notificación de email solo cuando se proporciona una
  dirección válida y el registro completo del turno y sus servicios fue confirmado;
  sin dirección, no llamar el servicio de notificación.
- **FR-015**: Actualizar un turno en proceso y sus servicios mediante una operación
  API dedicada y auditada que exige caja abierta; no usar la ruta legacy bloqueada.
- **FR-016**: Confirmar una edición solo cuando el API confirma la actualización
  completa; guardar los cambios como una sola operación, sin persistencia parcial.
  Ante caja cerrada, rechazo o fallo, conservar el formulario y mostrar el error.
- **FR-017**: Rechazar ediciones basadas en una versión desactualizada del turno
  sin aplicar cambios; conservar el formulario y solicitar revisar los datos más
  recientes antes de volver a guardar.
- **FR-018**: El registro móvil nuevo MUST enviar una sola solicitud autenticada
  con un identificador de operación estable. La API MUST asignar consecutivo,
  número de turno y fecha operativa del servidor, y persistir consecutivo, turno,
  servicios, revisión de caja e idempotencia/auditoría dentro de una transacción.
- **FR-019**: Repetir una solicitud con el mismo `idOperacion` y el mismo contenido
  MUST devolver el resultado confirmado original sin duplicar registros. Reutilizar
  el identificador con contenido distinto MUST responder conflicto. Ante respuesta
  incierta, Android MUST consultar la operación existente y conservar el marcador
  si no logra confirmar; no MUST reintentar escrituras automáticamente.

### Key Entities

- **Tipo de vehiculo**: identificador, nombre y marca de eliminacion.
- **Servicio por tipo**: servicio, tipo, tarifa y base de comision.
- **Ingreso**: placa, datos opcionales del cliente, orden fija en cero, valores, caja y servicios.
- **Historial**: fecha, placa, tipo, cliente, marca, valor pagado y servicio si existe.
- **Turno en proceso para edición**: turno existente, su versión consultada,
  servicios seleccionados y valores editables.
- **Servidor**: direccion persistida para este dispositivo; sin credenciales nuevas.

## Success Criteria

### Measurable Outcomes

- **SC-001**: Los campos de ingreso originales excepto numero de orden estan disponibles;
  el registro envia cero sin solicitarlo al usuario.
- **SC-002**: La seleccion de servicios produce exactamente la suma de las tarifas
  y bases obtenidas, incluida la eliminacion de una seleccion.
- **SC-003**: Los escenarios de validacion y caja cerrada producen cero escrituras.
- **SC-004**: Se muestra una sola confirmacion de ingreso completo y se limpia el
  formulario unicamente cuando finalizan todos los pasos.
- **SC-005**: La direccion configurada se conserva al volver a abrir la aplicacion.
- **SC-006**: El 100 % de las actualizaciones válidas con caja abierta confirma
  los datos, servicios y valores guardados por el API.
- **SC-007**: El 100 % de los fallos, incluidos caja cerrada y versión desactualizada,
  conserva el formulario y no deja cambios parciales en el turno ni sus servicios.
- **SC-008**: El registro móvil emite un solo POST de ingreso por intento y, tras
  una respuesta incierta, resuelve el resultado por `idOperacion` o conserva ese
  identificador para impedir duplicados.

## Assumptions

- Fuente funcional: FrmIngresoVehiculo.cs y su Designer; se corrigen las omisiones
  accidentales de validacion por recorrer solo controles superiores, no se cambian
  las reglas de negocio declaradas.
- El servidor existente no tiene autenticacion ni descubrimiento de red publicado;
  no se agregan mecanismos ficticios ni se escanea la red Wi-Fi.
- Encontrar el computador significa configurar su IP/nombre local alcanzable.
  Descubrimiento automatico requeriria una capacidad adicional del servidor.
- Compartir Wi-Fi no basta: el servidor debe escuchar en la interfaz LAN y permitir
  el puerto en firewall privado. El usuario autorizo configurar y reiniciar la
  API externa: solo se agrega perfil wifi, sin cambiar endpoints ni datos.
  No se modifica el firewall ni el perfil de red sin accion manual del usuario.
- No se enviaran ingresos ficticios a la base real para verificar el formulario.
- No incluye modo offline, apertura de caja, pagos ni usuarios.