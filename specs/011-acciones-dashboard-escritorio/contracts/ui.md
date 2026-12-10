# Contrato de UI: Acciones del dashboard de escritorio

**Source**: [spec.md](../spec.md).

## Dashboard

- Usar el área de contenido completa para el dashboard; no dejar un formulario
  de ingreso fijo en una columna lateral.
- Mantener los indicadores blancos de servicios activos, vehículos en proceso
  y promedio. No mostrar las tarjetas amarillas de resumen por operario.
- El indicador y el promedio de proceso solo consideran turnos no finalizados
  y no cancelados; un turno cancelado no aparece en las fichas ni en esas
  métricas, aunque conserve datos antiguos de asignación.
- Mostrar el total acumulado de turnos cancelados y permitir abrir desde
  ese indicador el historial paginado.
- Mostrar un botón superior **Nuevo registro**. Al seleccionarlo, abrir
  `FrmIngresoVehiculo` como modal; guardar cierra el modal y actualiza las
  fichas, cancelar lo cierra sin crear un registro.
- El área de vehículos ocupa el espacio restante y usa una cuadrícula adaptable
  de fichas verticales y angostas, priorizando más columnas sobre estirar una
  ficha. Mostrar cuatro fichas por fila cuando el ancho disponible lo permita;
  al reducir la ventana, pasar a menos columnas sin recortar datos ni acciones.
- Presentar una ficha distinguible por vehículo/ingreso del conjunto que el
  dashboard ya consulta.
- La ficha muestra placa, fecha y ticket de ingreso, cliente, teléfono,
  operario, empresa y valor a pagar cuando cada dato exista.
- El ticket usa `NumeroTurno`; `NumeroOrden` aparece por separado. La consulta
  actual no entrega empresa, por lo que la ficha indica ese dato como no
  disponible, sin derivarlo de otra entidad.
- Mantener disponibles todas las fichas que actualmente se pueden recorrer en
  el dashboard. Una acción conserva la identidad del turno elegido, aun si otra
  ficha comparte su placa.
- Mostrar las siete acciones completas y accesibles en cada ficha, sin que los
  controles de acciones se recorten ni se superpongan con los datos del vehículo.
  Reservar espacio suficiente para la última línea de datos, incluido el valor,
  antes de comenzar la fila de botones.
- Apilar los botones en una sola columna, cada uno a todo el ancho interior
  de la ficha y en el orden de las acciones definido abajo.
- La maqueta de referencia incluye un control adicional **Editar información**.
  Su comportamiento no está descrito por esta funcionalidad: conservar su
  comportamiento actual si ya existe; no crear una acción adicional ni
  reemplazar **Actualizar entrada** sin definición aprobada.

## Acciones por ficha

| Acción | Resultado esperado |
|--------|--------------------|
| **Salida vehículo** | Abre el formulario existente de registro del pago para el turno de la ficha. Cancelar no registra pago. |
| **Actualizar entrada** | Abre el modal asociado al `IdTurno`; mantiene placa e identidad, valida y guarda los datos editables del turno/servicios con la operación existente de actualización de ingreso. |
| **Cambiar operario** | Abre el flujo actual de asignación/reasignación para el turno de la ficha. |
| **Imprimir ticket** | Usa `RetiroVehiculosController.ImprimirIngresoAsync` con el turno y servicios seleccionados; no usa la factura de pago. |
| **Mensaje de ingreso** | Prepara contenido móvil con el recibo, servicios y código del ingreso seleccionado; si el recibo no está disponible, informa y no abre el borrador. |
| **Mensaje de salida** | Prepara un borrador editable para el contacto disponible que informa que el vehículo está listo; el usuario revisa antes de abrir WhatsApp. |
| **Cancelar turno** | Muestra todos los servicios y solicita una observación obligatoria. No permite confirmar si está vacía. Tras éxito, todos sus servicios quedan inactivos, la tarjeta desaparece, el saldo pendiente se condona y el total del historial aumenta en uno; conserva pagos y caja. |

Después de una edición o asignación confirmada, el dashboard muestra los datos
actualizados. Un pago, impresión o mensaje solo se presenta como completado
cuando el flujo existente confirma ese resultado. Abrir el enlace `wa.me` no
envía el mensaje ni prueba entrega; el personal conserva la decisión de enviarlo
en WhatsApp.

**Salida vehículo** permanece deshabilitada mientras `idOperario` sea nulo o no
válido; se habilita al refrescar la ficha tras confirmar una asignación válida.
El texto visible del operario no determina la habilitación.

El modal de cancelación confirma el turno completo y muestra el efecto: todos
sus servicios se inactivarán, cualquier saldo pendiente se condonará y pagos
existentes no se devolverán ni modificarán. Al confirmarse, el turno se retira
de vehículos en proceso y del conteo activo. Exige una observación no vacía,
que queda almacenada y visible en el historial. Si la actualización de entrada
retira servicios, la API conserva su auditoría separada.

## Estados y errores

- **Cargando**: indicar que se está obteniendo la lista actual, sin crear fichas
  de ejemplo.
- **Vacío**: informar que no hay vehículos en el conjunto consultado.
- **Error de carga**: informar el error, conservar las fichas anteriores y
  permitir el siguiente intento automático del temporizador existente.
- **Error de acción**: explicar que no se pudo abrir o completar la acción; no
  mostrar éxito ni descartar el resto de la lista.
- **Turno con pagos**: permitir cancelar, conservar pagos y caja, no emitir
  devoluciones y mostrar el saldo pendiente condonado.
- **Observación vacía**: mantener la acción deshabilitada o explicar que se
  requiere una justificación; no enviar la cancelación.
- **Turno finalizado sin pago completo, con nómina pagada o factura emitida**:
  explicar el bloqueo existente y dejar datos, caja e historial sin cambios.
  Un turno completamente pagado puede cancelarse si no tiene factura ni
  nómina pagada.
- **Turno ya cancelado / actualizado**: refrescar datos o informar el conflicto;
  nunca duplicar la cancelación ni su tarjeta en el dashboard.
- **Historial**: mostrar el número de turnos cancelados, permitir navegar
  páginas y mostrar turno, observación, servicios, saldo condonado y fecha/hora local.
- **Datos/contacto faltantes**: indicar qué acción no puede completarse; las
  demás acciones siguen disponibles.
- **WhatsApp**: permite revisar teléfono, prefijo y texto. El prefijo local
  inicial sigue el `+57` predeterminado del flujo móvil y es editable; no se
  persiste. Un número inválido deshabilita la apertura.
- **Cancelar**: vuelve al dashboard sin presentar los datos como guardados.

## Límites

- No cambia las reglas de pago, asignación o impresión. La cancelación conserva
  los movimientos existentes y condona el saldo pendiente, sin efectuar
  devoluciones.
- No incorpora envío automático de WhatsApp, Meta, historial de mensajería ni
  cambios a la aplicación Android.
-   Los botones y avisos usan textos en español según los recursos/patrones de
  localización existentes en el proyecto de escritorio.
