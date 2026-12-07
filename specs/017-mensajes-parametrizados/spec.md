# Especificación: Mensajes parametrizados y recordatorio de recogida

**Rama de funcionalidad**: `017-mensajes-parametrizados`

**Creada**: 2026-12-06

**Estado**: Especificación aprobada para planificación

**Entrada**: "necesito que los mensajes de ingreso o de salida sean parametrizados en una tabla, y quiero que exista un mensaje tambien que indique que la joranda del autolavado esta por termina y necesitamos que recoja el vehiuclo de placas xxx etc, cree ese mensaje complentamente amigable"

## Escenarios de usuario y pruebas

### Historia 1 - Configurar mensajes de ingreso y vehículo listo (Prioridad: P1)

Como administrador, quiero mantener los mensajes para la recepción del vehículo
y para avisar que está listo, para poder ajustar su redacción sin modificar el
programa.

**Prueba independiente**: Cambiar un mensaje parametrizado y comprobar que el
siguiente borrador de ese tipo presenta la nueva redacción y los datos correctos
del turno.

**Escenarios de aceptación**:

1. **Dado** un ingreso confirmado, **cuando** se prepara su mensaje, **entonces**
   se usa el texto vigente de ingreso y se sustituyen los datos disponibles del
   cliente, vehículo, servicios y total.
2. **Dado** un vehículo listo para recogida, **cuando** se prepara su mensaje,
   **entonces** se usa el texto vigente de salida/listo y la placa corresponde
   al vehículo seleccionado.
3. **Dado** que el administrador modifica y guarda una plantilla, **cuando** se
   prepara el siguiente mensaje, **entonces** se refleja el nuevo texto sin
   afectar mensajes ya preparados.
4. **Dado** que un marcador no tiene dato disponible, **cuando** se prepara el
   mensaje, **entonces** el sistema informa el problema y no envía texto con
   marcadores sin resolver.
5. **Dado** que el ingreso manual se prepara desde Android o desde escritorio,
   **cuando** se construye el borrador, **entonces** ambos usan la misma
   plantilla de ingreso vigente.

### Historia 2 - Recordar la recogida al final de la jornada (Prioridad: P1)

Como recepcionista, quiero recordar amablemente al cliente que recoja su
vehículo antes de terminar la jornada, para evitar que quede pendiente al cierre.

**Prueba independiente**: Con un turno pendiente de recogida y una plantilla
configurada, comprobar que el mensaje menciona el cliente y la placa correctos
y que no se genera para un vehículo ya entregado.

**Escenarios de aceptación**:

1. **Dado** un vehículo pendiente de recogida, **cuando** se activa el recordatorio
   de fin de jornada, **entonces** se prepara el mensaje amable configurado con
   la placa correcta.
2. **Dado** un vehículo ya entregado, **cuando** se procesan los recordatorios,
   **entonces** no se prepara un aviso para ese vehículo.
3. **Dado** que el teléfono del cliente no es utilizable o el mensaje tiene
   marcadores sin resolver, **cuando** se intenta preparar el aviso, **entonces**
   se informa el motivo sin afirmar que se envió.

## Requisitos

### Requisitos funcionales

- **FR-001**: Los textos de ingreso, vehículo listo para recogida y recordatorio
  de fin de jornada MUST almacenarse como plantillas parametrizadas y poder
  cambiarse sin modificar el código del programa.
- **FR-002**: Cada mensaje MUST poder incluir los datos disponibles que
  correspondan al turno, incluido el nombre del cliente y la placa; el mensaje
  de ingreso MUST conservar los servicios autorizados y el total confirmado.
- **FR-003**: Un administrador MUST poder editar y activar o desactivar las
  tres plantillas predefinidas desde un formulario dentro del menú Sistema.
  La API crea inicialmente esas plantillas de forma idempotente; el formulario
  no permite crear tipos nuevos.
- **FR-004**: Los mensajes MUST abrirse como borradores de WhatsApp para revisión
  y envío manual; preparar o abrir un borrador MUST NOT afirmar que fue enviado
  ni entregado.
- **FR-005**: El recordatorio MUST prepararse solo cuando un operador lo solicita
  para un vehículo seleccionado que aún no ha sido entregado. Antes de abrir el
  borrador, escritorio MUST volver a consultar el comprobante del turno y
  rechazarlo si ya fue entregado o si no corresponde al turno seleccionado. No
  se programarán envíos automáticos ni recordatorios masivos al cerrar caja.
- **FR-006**: La plantilla predeterminada de fin de jornada MUST usar la
  redacción cordial propuesta y mencionar que el vehículo de la placa
  correspondiente sigue pendiente de recogida, sin inventar una hora de cierre.
  Un administrador puede personalizar el texto según FR-001, sujeto a las
  validaciones de marcadores obligatorios.
- **FR-007**: El sistema MUST informar cuando falten datos necesarios para
  completar una plantilla y MUST NOT dejar marcadores sin resolver en el borrador.
- **FR-008**: Las pruebas MUST usar transportes simulados y MUST NOT enviar
  mensajes reales a clientes.
- **FR-009**: La edición de plantillas MUST requerir una sesión administrativa.
- **FR-010**: Las plantillas MUST NOT modificar el mensaje Meta aprobado, los
  correos existentes ni los datos del vehículo.
- **FR-011**: Los borradores manuales de ingreso en Android y escritorio MUST
  utilizar la misma plantilla vigente obtenida de la configuración central.

### Mensaje propuesto para el recordatorio

> ¡Hola, {NombreCliente}! 😊 Te escribimos de {NombreAutolavado}. Nuestra
> jornada de hoy está por terminar y tu vehículo de placas {Placa} aún está con
> nosotros. Cuando te sea posible, te agradecemos coordinar su recogida hoy.
> ¡Gracias por confiar en nosotros y que tengas una excelente noche! 🚗✨

### Entidades principales

- **Plantilla de mensaje**: texto vigente para un tipo de comunicación, sus
  marcadores admitidos y su estado de uso; los tipos son ingreso, vehículo listo
  para recogida y recordatorio de fin de jornada.
- **Borrador de WhatsApp**: texto y destinatario preparados para un vehículo;
  el usuario confirma el envío en WhatsApp.

## Criterios de éxito

### Resultados medibles

- **SC-001**: El administrador puede cambiar la redacción sin cambiar código y
  ve ese texto en el siguiente mensaje preparado.
- **SC-002**: El 100% de los mensajes preparados en pruebas usa la placa del
  vehículo seleccionado y no contiene marcadores sin resolver.
- **SC-003**: Ningún vehículo ya entregado recibe un recordatorio de recogida.
- **SC-004**: El sistema distingue un borrador preparado de un mensaje realmente
  enviado o entregado.
- **SC-005**: Solo se genera un recordatorio de fin de jornada por solicitud
  explícita para el vehículo pendiente seleccionado.

## Suposiciones

- Los mensajes de ingreso y de vehículo listo actuales se preparan en el
  dashboard de escritorio como borradores de WhatsApp.
- El alcance nuevo es WhatsApp manual; la notificación automática de ingreso por
  WhatsApp Business y los correos existentes permanecen sin cambios.
- Las plantillas se usan en WinForms y Android para sus borradores manuales
  existentes; el flujo de vehículo listo y el recordatorio permanecen en
  escritorio, donde están disponibles las acciones correspondientes.
- El modelo actual no expone una hora de cierre del autolavado; el mensaje
  propuesto no afirma una hora exacta.
- El recordatorio se solicita manualmente desde el dashboard y solo incluye el
  vehículo seleccionado que no figure como entregado.
- La redacción propuesta es un valor inicial amable y puede ajustarse junto con
  las demás plantillas.
