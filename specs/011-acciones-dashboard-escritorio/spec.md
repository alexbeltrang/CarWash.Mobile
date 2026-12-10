# Feature Specification: Acciones del dashboard de escritorio

**Feature Branch**: `011-acciones-dashboard-escritorio` (directorio de especificación; sin crear rama)

**Created**: 2026-11-25

**Status**: Draft

**Input**: User description: "En el dashboard del escritorio implementar el registro de cada vehículo como en la imagen, con botones para salida del vehículo (registro del pago, formulario ya llamado por el datagrid), actualizar la entrada del turno o servicio, cambiar el operario (formulario existente), imprimir el ticket de ingreso (ya implementado), mensaje de ingreso por WhatsApp (ya implementado en celular) y mensaje de salida para informar al dueño que el vehículo está listo. Crear un formulario de actualización si hace falta."

## Clarifications

### Session 2026-11-27

- Q: ¿Qué elementos superiores quieres quitar del dashboard para que la gestión se concentre en las fichas de vehículos? → A: Quitar solo los cuadros amarillos de operarios y conservar los indicadores blancos de servicios, vehículos en proceso y promedio.
- Q: ¿Cómo prefieres que se distribuyan las fichas cuando el dashboard tenga todo el ancho disponible? → A: Usar una cuadrícula adaptable que aumente el ancho de las fichas y muestre varias por fila según el espacio.
- Q: Al pulsar **Nuevo registro**, ¿cómo quieres que se abra el formulario de ingreso? → A: Abrir el formulario existente como ventana modal y volver al dashboard al guardar o cancelar.
- Q: ¿Cómo prefieres las fichas de vehículos en la cuadrícula del dashboard? → A: Verticales y más delgadas como la imagen inicial, con las acciones apiladas; mostrar cuatro por fila cuando el ancho lo permita.
- Aclaración del 2026-11-27 que reemplaza las decisiones anteriores de cancelación individual: cada tarjeta representa un turno y **Cancelar turno** cancela todos sus servicios, no uno seleccionado.
- El historial cuenta una entrada por turno cancelado, no una entrada por servicio.
- Se permite cancelar turnos con pagos. Los pagos y movimientos existentes se conservan exactamente, no se emiten devoluciones y el saldo pendiente se condona; la operación no modifica caja.
- También se permite cancelar un turno totalmente pagado (`Pagado=true`, `Estado=true`) si no tiene factura emitida ni nómina pagada.
- El dashboard conserva su filtro actual de vehículos en proceso (`Estado=false`); no añade una vista para turnos pagados que ya salieron de esa lista.
- La cancelación se inicia desde la tarjeta del turno y, tras confirmarse, la tarjeta sale del dashboard de vehículos en proceso.
- Antes de confirmar, el personal debe ingresar una observación o justificación no vacía. La observación queda auditada y visible en el historial.
- Se mantienen las protecciones para turnos finalizados sin pago completo, con nómina pagada o con factura emitida.

## User Scenarios & Testing

### User Story 1 - Consultar vehículos y sus acciones (Priority: P1)

El personal de escritorio consulta los vehículos registrados y reconoce cada turno por su información de ingreso. Desde la ficha puede acceder a las acciones correspondientes, incluida la cancelación del turno completo, sin buscar formularios en otra sección.

**Why this priority**: La ficha reúne la información necesaria para atender cada vehículo y es el punto de entrada a las acciones solicitadas.

**Independent Test**: Con varios vehículos registrados, comprobar que cada uno aparece con sus datos disponibles y que las acciones están asociadas al vehículo correcto.

**Acceptance Scenarios**:

1. **Given** vehículos registrados con información disponible, **When** el personal abre el dashboard de escritorio, **Then** cada vehículo aparece en una ficha distinguible con la información de ingreso disponible, incluido placa, fecha y ticket de ingreso, cliente, teléfono, operario, empresa y valor a pagar cuando esos datos existan.
2. **Given** un vehículo mostrado en el dashboard, **When** el personal selecciona una acción de su ficha, **Then** la acción corresponde a ese vehículo y no a otro registro de la lista.
3. **Given** que hay más fichas de las que caben en el área visible, **When** el personal recorre el dashboard, **Then** puede consultar y accionar las fichas restantes sin que queden inaccesibles.
4. **Given** una ficha con sus datos de ingreso y acciones, **When** se muestra en el dashboard, **Then** el valor y todas las acciones ocupan áreas separadas, visibles y sin superposición.
5. **Given** que abre el dashboard, **When** consulta la gestión de vehículos, **Then** se conservan los indicadores blancos de resumen, no se muestran las tarjetas amarillas de operarios y las fichas usan una cuadrícula adaptable en el área principal.
6. **Given** el dashboard con espacio para varias fichas, **When** se muestran los vehículos, **Then** cada ficha es vertical y angosta, con los datos arriba y todas las acciones apiladas en botones de ancho completo; caben cuatro fichas por fila cuando el área disponible lo permite.

### User Story 2 - Gestionar el ingreso, el operario y el pago (Priority: P1)

El personal actualiza los datos de entrada o el operario asignado, o inicia la salida del vehículo desde la ficha correspondiente. Cada acción continúa el flujo existente para esa tarea.

**Why this priority**: Son acciones operativas centrales del registro del vehículo; agruparlas reduce navegación y evita intervenir el registro equivocado.

**Independent Test**: Desde una ficha, abrir cada acción y verificar que se trabaja sobre el mismo vehículo; guardar cambios de entrada u operario y comprobar que se reflejan en la ficha. Iniciar la salida y comprobar que abre el flujo de registro de pago existente.

**Acceptance Scenarios**:

1. **Given** un vehículo con un ingreso registrado, **When** el personal elige actualizar entrada, **Then** puede modificar los datos permitidos del registro de entrada del turno o del servicio y, al guardar correctamente, ve los cambios asociados al mismo vehículo.
2. **Given** un vehículo con un operario asignado o sin operario, **When** el personal elige cambiar operario, **Then** puede asignar o cambiar al operario que trabaja en ese vehículo mediante el flujo existente y la ficha muestra la asignación vigente.
3. **Given** un vehículo cuya salida se va a registrar, **When** el personal elige salida del vehículo, **Then** se abre el formulario existente de registro del pago para ese vehículo, sin crear un segundo flujo de cobro.
4. **Given** que el personal cancela o no puede completar una edición, asignación o pago, **When** vuelve al dashboard, **Then** no se presentan cambios como guardados si no fueron confirmados.
5. **Given** el dashboard sin el formulario de registro abierto, **When** el personal selecciona el botón superior **Nuevo registro**, **Then** se abre el formulario existente como ventana modal; guardar crea el nuevo ingreso y muestra su ficha al volver al dashboard, mientras cancelar no crea un registro.

### User Story 3 - Imprimir el ticket y contactar al dueño (Priority: P2)

El personal imprime el recibo de ingreso o prepara los mensajes de WhatsApp de ingreso y salida desde la ficha del vehículo. El mensaje de salida informa que el vehículo está listo.

**Why this priority**: Permite completar la comunicación con el cliente desde el mismo lugar de trabajo sin confundir la notificación con el registro del vehículo, el pago o la entrega.

**Independent Test**: Para un vehículo, iniciar la impresión del ticket y preparar cada mensaje; comprobar que el recibo corresponde al ingreso y que los mensajes corresponden al cliente y vehículo seleccionados.

**Acceptance Scenarios**:

1. **Given** un vehículo con recibo de ingreso disponible, **When** el personal elige imprimir ticket, **Then** se utiliza la impresión existente del recibo de ingreso de ese vehículo.
2. **Given** un vehículo con información suficiente para el mensaje de ingreso, **When** el personal elige mensaje de ingreso, **Then** se prepara el mensaje de WhatsApp de recepción con la misma información y comportamiento disponible en el flujo móvil existente.
3. **Given** un vehículo que está listo para ser recogido, **When** el personal elige mensaje de salida, **Then** se prepara un mensaje de WhatsApp para informar al dueño que el vehículo está listo, dirigido al contacto disponible del vehículo.
4. **Given** que el personal prepara un mensaje, **When** lo revisa o cancela antes de enviarlo, **Then** el sistema no indica que el mensaje fue entregado ni cambia el estado de pago o del vehículo por haberlo preparado.

### User Story 4 - Cancelar turnos sin afectar caja (Priority: P1)

El personal inicia **Cancelar turno** desde la tarjeta que representa el turno, revisa todos sus servicios e ingresa una observación obligatoria antes de confirmar. Todos los servicios del turno quedan inactivos y la tarjeta desaparece de los vehículos en proceso. Los pagos existentes y los movimientos de caja permanecen intactos; no hay devoluciones y cualquier saldo pendiente se condona. El historial conserva un evento por turno cancelado, incluida la observación.

**Why this priority**: Permite corregir servicios que no se realizarán sin alterar la caja ni perder el rastro operativo.

**Independent Test**: En un turno con varios servicios, cancelar el turno completo con datos aislados; comprobar que desaparece de vehículos en proceso, sus servicios quedan inactivos, el historial cuenta un turno, el saldo pendiente se condona y los pagos/movimientos de caja no cambian. Repetir con un turno que ya tenga pagos y verificar que también puede cancelarse sin reembolso ni cambios en caja.

**Acceptance Scenarios**:

1. **Given** un turno activo con varios servicios, **When** el personal revisa sus servicios, escribe una observación y confirma **Cancelar turno**, **Then** todos sus servicios quedan inactivos, la tarjeta desaparece, el saldo pendiente se condona, caja y pagos existentes no cambian, y se registra una sola cancelación con la observación.
2. **Given** un turno activo con pagos parciales o completos, **When** el personal confirma **Cancelar turno**, **Then** se aplica la misma cancelación completa sin cambiar ni devolver los pagos y sin modificar movimientos de caja.
3. **Given** un turno con nómina pagada, factura emitida o `Estado=true` sin estar pagado, **When** el personal intenta cancelarlo, **Then** se bloquea y no se cambia el turno, sus servicios, pagos, caja ni historial. Un turno `Estado=true` por pago completo puede cancelarse si no tiene factura ni nómina pagada.
4. **Given** un turno cancelado, **When** el personal intenta repetir la acción o consultar vehículos en proceso, **Then** no se duplica el historial y el turno no reaparece en el dashboard.
5. **Given** una o más cancelaciones confirmadas, **When** el personal consulta el dashboard y abre el historial, **Then** el total coincide con los turnos cancelados y cada entrada identifica turno, servicios cancelados, saldo condonado y fecha/hora.
6. **Given** que la observación está vacía o contiene solo espacios, **When** el personal intenta confirmar, **Then** la acción no se envía, el turno permanece sin cambios y se solicita una justificación.

### Edge Cases

- No hay vehículos registrados o la consulta no puede completarse: mostrar el estado correspondiente sin presentar fichas ficticias.
- Un registro no tiene alguno de los datos opcionales: mostrar los demás datos disponibles sin sustituir el dato faltante por información inventada.
- El vehículo no tiene un número utilizable para WhatsApp: informar que no se puede preparar el mensaje y conservar el resto de acciones de la ficha.
- El formulario de una acción no puede abrirse o su operación falla: informar del error y mantener el dashboard disponible; no indicar éxito.
- Los datos del vehículo cambian mientras se consulta el dashboard: las acciones deben operar sobre el registro seleccionado y mostrar los datos confirmados después de guardar.
- La impresión falla o el usuario cancela: conservar el ingreso y no declarar el recibo como impreso si no se confirmó la impresión.
- Hay varios vehículos con la misma placa en ingresos diferentes: identificar y accionar el registro de ingreso seleccionado, no otro turno de la misma placa.
- El turno no tiene operario asignado: la acción **Salida vehículo** permanece deshabilitada hasta que se confirme una asignación.
- El turno tiene pagos parciales o completos: permitir la cancelación, conservar pagos y caja, y registrar el saldo condonado.
- El turno no tiene servicios activos: no ofrecer la cancelación como válida ni crear un segundo evento.
- El turno ya fue cancelado: devolver conflicto y no duplicar el historial.
- La observación falta o solo contiene espacios: rechazar la cancelación sin modificar el turno ni el historial.
- El turno tiene nómina pagada o factura: conservar los bloqueos existentes. `Estado=true` por pago completo no bloquea la cancelación; `Estado=true` sin pago completo sí la bloquea.
- Si **Actualizar entrada** retira servicios, se conserva su auditoría de edición; esos retiros no se cuentan como una cancelación de turno.

## Requirements

### Functional Requirements

- **FR-001**: El dashboard MUST mostrar una ficha por cada vehículo registrado en el conjunto de registros que actualmente consulta el dashboard de escritorio.
- **FR-002**: Cada ficha MUST mostrar los datos de ingreso que estén disponibles: placa, fecha y número de ticket de ingreso, nombre y teléfono del cliente, operario, empresa y valor a pagar. Los datos no disponibles MUST identificarse como ausentes, sin inventar valores.
- **FR-003**: Cada acción MUST operar sobre el registro de vehículo/ingreso seleccionado, incluso si hay varios ingresos para una misma placa.
- **FR-004**: La acción **Salida vehículo** MUST abrir el formulario existente de registro del pago asociado al vehículo seleccionado y MUST NOT introducir un flujo de cobro paralelo ni alterar reglas de pago.
- **FR-005**: La acción **Actualizar entrada** MUST permitir modificar los datos editables del registro de entrada del turno o del servicio seleccionado y reflejar los cambios confirmados en su ficha.
- **FR-006**: Si no existe un formulario utilizable para actualizar los datos de entrada requeridos, MUST ofrecerse un formulario para esa acción. La actualización MUST conservar el ingreso seleccionado y no crear un ingreso nuevo.
- **FR-007**: La acción **Cambiar operario** MUST abrir el flujo existente para asignar o cambiar el operario del vehículo y reflejar la asignación confirmada en la ficha.
- **FR-008**: La acción **Imprimir ticket** MUST utilizar el flujo existente de impresión del recibo de ingreso correspondiente, sin crear otro recibo ni registrar otro ingreso.
- **FR-009**: La acción **Mensaje de ingreso** MUST ofrecer el mensaje de recepción por WhatsApp con el comportamiento y los datos del flujo móvil existente, sin volver a registrar el ingreso.
- **FR-010**: La acción **Mensaje de salida** MUST preparar un mensaje de WhatsApp cuyo propósito sea informar al dueño que el vehículo está listo. Debe usar el contacto disponible del vehículo y permitir revisar o cancelar antes de confirmar el envío mediante el flujo de WhatsApp disponible.
- **FR-011**: Preparar o abrir un mensaje MUST NOT considerarse prueba de entrega del mensaje ni modificar por sí mismo el pago, el ingreso o el estado de salida del vehículo.
- **FR-012**: Ante cancelación, falta de datos o error en cualquier acción, el sistema MUST informar el resultado sin mostrar una operación como exitosa si no fue confirmada.
- **FR-013**: El alcance se limita al dashboard de escritorio y sus acciones por vehículo. MUST NOT incorporar reglas nuevas de pago, asignación, impresión, mensajería, reservas o autenticación.
- **FR-014**: Cada ficha MUST mantener separados y visibles los datos de ingreso, incluido el valor a pagar, y los controles de sus acciones; ningún texto puede superponerse con los botones ni quedar recortado por ellos.
- **FR-015**: El dashboard MUST retirar las tarjetas amarillas de resumen por operario y MUST conservar los indicadores blancos de servicios activos, vehículos en proceso y promedio. El indicador y el promedio de vehículos en proceso MUST excluir los turnos cancelados, igual que la lista de fichas.
- **FR-016**: El dashboard MUST mantener cerrado el formulario de nuevo registro en la vista inicial y ofrecer un botón superior **Nuevo registro** que abra el formulario de ingreso existente como ventana modal. Guardar correctamente MUST crear el ingreso y mostrar su ficha al volver al dashboard; cancelar MUST volver sin crear un registro.
- **FR-017**: Las fichas de vehículos MUST aprovechar el área principal disponible del dashboard después de retirar el formulario persistente y las tarjetas de operarios, adaptarse al tamaño actual de la ventana y organizarse en varias columnas cuando haya espacio, priorizando más columnas sobre fichas excesivamente anchas.
- **FR-018**: Cada ficha MUST usar una presentación vertical y angosta como la referencia inicial, con los datos arriba y todas las acciones, incluida la cancelación del turno completo, en botones de ancho completo apilados verticalmente. La cuadrícula MUST mostrar cuatro fichas por fila cuando el ancho disponible permita mantener un ancho legible para cada ficha; al reducirse el espacio, MUST disminuir el número de columnas sin recortar datos ni acciones.
- **FR-019**: La acción **Salida vehículo** MUST permanecer deshabilitada para un turno sin operario asignado y habilitarse solo después de que una asignación válida quede confirmada.
- **FR-020**: Desde la tarjeta, **Cancelar turno** MUST mostrar todos los servicios y requerir una observación no vacía antes de confirmar la cancelación completa. Al completarse, el turno MUST dejar de aparecer en vehículos en proceso y su saldo pendiente MUST quedar condonado. La operación MUST NOT crear, modificar ni revertir movimientos de caja ni pagos existentes, y MUST NOT emitir devoluciones.
- **FR-021**: El sistema MUST permitir cancelar turnos con pagos parciales o completos, conservando dichos pagos y sus movimientos sin cambios. MUST permitir un turno totalmente pagado con `Estado=true` si no tiene factura ni nómina pagada. MUST bloquear turnos con nómina pagada, factura emitida o `Estado=true` sin `Pagado=true`.
- **FR-022**: El sistema MUST persistir exactamente un evento por turno cancelado, incluyendo turno, observación, servicios retirados, importe del saldo condonado y fecha/hora. Una repetición MUST NOT crear otro evento.
- **FR-023**: El dashboard MUST mostrar el total de turnos cancelados y ofrecer acceso a un historial paginado de turnos, observación, servicios cancelados, saldo condonado y fecha/hora. El historial y el indicador cuentan turnos, no servicios individuales.
- **FR-024**: Si **Actualizar entrada** retira uno o más servicios, el servidor MUST conservar la auditoría de cada servicio retirado; esos eventos no incrementan el historial de turnos cancelados.
- **FR-025**: Un turno con un evento de cancelación MUST NOT incrementar el indicador ni el promedio de vehículos en proceso, aunque conserve `Estado=false` y datos de operario ocupado.

### Key Entities

- **Ficha de vehículo**: representación del vehículo y su ingreso seleccionado en el dashboard, con los datos disponibles para identificarlo y atenderlo.
- **Registro de entrada**: datos del turno o servicio asociado al ingreso del vehículo, susceptibles de actualización según los campos actualmente editables.
- **Operario asignado**: persona que trabaja en el vehículo, asociada al registro seleccionado.
- **Acción de vehículo**: operación iniciada desde una ficha para pago/salida, edición, asignación, impresión o mensajería; conserva la asociación con el registro seleccionado.
- **Mensaje de salida**: mensaje de WhatsApp dirigido al contacto disponible para comunicar que el vehículo está listo; prepararlo no implica que fue enviado o entregado.
- **Registro de cancelación**: evento persistente único por turno cancelado, con observación obligatoria, snapshots de sus servicios, saldo condonado y fecha/hora. El conteo se deriva de eventos; no se registra la identidad del usuario.

## Success Criteria

### Measurable Outcomes

- **SC-001**: En pruebas de aceptación, el 100% de las fichas corresponde a un vehículo registrado y cada acción opera sobre el registro seleccionado.
- **SC-002**: El personal puede iniciar cualquiera de las seis acciones originales y la acción de cancelar el turno completo desde la ficha correspondiente sin buscar el vehículo en una pantalla distinta.
- **SC-003**: En pruebas de edición y asignación, el 100% de los cambios confirmados se refleja en la ficha correcta, y las operaciones canceladas o fallidas no se muestran como guardadas.
- **SC-004**: En pruebas de impresión y mensajería, el 100% de los recibos y mensajes preparados corresponde al vehículo y al ingreso seleccionados; preparar un mensaje nunca se informa como entrega confirmada.
- **SC-005**: En una prueba de aceptación con un usuario de escritorio, el participante completa una acción solicitada desde una ficha sin ayuda y en menos de 30 segundos, excluyendo el tiempo de respuesta de los servicios externos.
- **SC-006**: En un área de contenido de escritorio suficiente, se muestran cuatro fichas verticales en la primera fila; cada ficha presenta todas sus acciones en botones apilados, completos y sin superposición. Al estrechar la ventana, las columnas disminuyen y las acciones siguen disponibles.
- **SC-007**: En todos los casos probados, **Salida vehículo** está deshabilitado mientras el turno no tiene operario y solo se habilita tras confirmarse la asignación.
- **SC-008**: En turnos con o sin pagos, cancelar retira todos los servicios y condona el saldo pendiente; pagos y movimientos de caja permanecen idénticos antes y después, y se crea exactamente un evento por turno. Se permite `Estado=true` cuando `Pagado=true` si no hay factura ni nómina pagada; los bloqueos por nómina, factura o finalización sin pago completo permanecen.
- **SC-009**: El total del dashboard coincide con el número de turnos cancelados en el historial; cada registro identifica el turno, la observación, sus servicios cancelados, el saldo condonado y la fecha/hora.
- **SC-010**: Con un turno cancelado que conserve asignación de operario, el dashboard no lo cuenta en “En proceso” ni lo incluye en el promedio, y tampoco muestra su ficha.

## Assumptions

- Los indicadores de proceso y la lista de fichas deben excluir turnos con evento de cancelación; los demás filtros y reglas existentes se conservan.
- Las fichas mostrarán los datos existentes del ingreso. No se añadirán datos personales ni comerciales que no formen parte del registro.
- Los formularios de salida/pago, cambio de operario e impresión ya existen y se reutilizarán. Solo se creará un formulario de actualización si no hay uno que cubra los datos de entrada solicitados.
- La cancelación de turno conserva pagos y movimientos de caja existentes, no emite devoluciones y condona el saldo pendiente. No cambia reglas de caja ni de pago; conserva los bloqueos por nómina pagada, factura emitida o turno finalizado sin pago completo.
- El mensaje de ingreso reutilizará el contenido y el comportamiento móvil existentes. El mensaje de salida se someterá a revisión/confirmación humana en WhatsApp; no se presupone habilitado envío automático.
- La expresión “salida del vehículo” identifica el flujo existente de registro del pago y no define una nueva política de entrega física.
- La implementación se realizará en la aplicación de escritorio existente. No se modificarán las pantallas móviles, porque sus flujos actuales no son necesarios para completar esta funcionalidad de escritorio; cualquier ampliación móvil posterior deberá conservar las restricciones existentes sobre pagos.
- Los errores de consulta, guardado, impresión o WhatsApp se comunicarán sin cambiar las reglas de negocio actuales.
