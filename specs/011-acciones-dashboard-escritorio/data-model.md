# Modelo de datos: Acciones del dashboard de escritorio

Este diseño conserva la proyección existente del dashboard y agrega un evento
persistente por turno cancelado. La cancelación no modifica pagos ni
movimientos de caja y registra el saldo condonado.

## Ficha de vehículo

Representa el turno/ingreso que el dashboard ya consulta.

| Dato | Fuente o regla |
|------|----------------|
| Identificador del turno/ingreso | Clave existente; conserva el vínculo de todas las acciones |
| Placa | Registro de vehículo seleccionado |
| Fecha de ingreso | Valor actual del registro, si está disponible |
| Turno / ticket | `NumeroTurno`; `NumeroOrden` se presenta por separado cuando existe |
| Nombre y teléfono del cliente | Valores actuales del registro, si están disponibles |
| Operario asignado | `idOperario`; solo un ID válido permite habilitar **Salida vehículo** |
| Empresa | No está incluido en `GestionVehiculosDTO`; la ficha lo identifica como no disponible |
| Valor a pagar | Valor actual del turno; al cancelarse, su saldo pendiente se condona |
| Servicios del turno | Vínculos activos del turno; la cancelación los inactiva todos en una sola operación |

Si dos ingresos comparten placa, sus identificadores distinguen las fichas y
las acciones. Los valores ausentes no se sustituyen por datos inventados.

## Evento de cancelación de turno

Nueva entidad persistente `TurnoCancelacion`, una fila inmutable por turno:

| Campo | Tipo/regla |
|-------|------------|
| `Id` | Clave primaria |
| `IdTurno` | Turno cancelado; único para impedir eventos duplicados |
| `NumeroTurno` | Identificador legible del turno al momento de cancelarlo; puede faltar |
| `Observacion` | Justificación obligatoria, recortada en los extremos y conservada para auditoría |
| `ServiciosJson` | Snapshot de los vínculos, IDs y nombres de todos los servicios activos cancelados |
| `SaldoPendienteAnulado` | Saldo condonado al confirmar; no representa un movimiento de caja |
| `FechaHoraCancelacionUtc` | `DateTime` UTC persistido; la UI lo presenta en hora local |

Los snapshots conservan una etiqueta legible aunque cambien los servicios
originales. Los pagos/movimientos existentes permanecen intactos; no se emiten
devoluciones. La tabla existente `ServicioCancelaciones` continúa auditando
servicios retirados por **Actualizar entrada**, pero no alimenta el contador de
turnos cancelados.

## Relaciones y transiciones

- `Turnos` 1:N `TurnoServicios`; cada vínculo identifica un servicio del turno
  y conserva su estado activo mediante `IsDeleted`.
- `TurnoCancelacion` se crea en la misma transacción que marca todos los
  vínculos activos del turno como eliminados.
- Se permite cancelar con pagos parciales o completos. La API calcula y guarda
  el saldo pendiente condonado, sin cambiar `TurnosMovimientos`, pagos ni caja.
- La observación es obligatoria y se persiste en el evento; el historial la
  devuelve para auditoría.
- Se mantienen los bloqueos por nómina pagada, factura emitida y turno
  finalizado sin pago completo. Un turno con `Estado=true` y `Pagado=true` sí
  se puede cancelar si no tiene factura ni nómina pagada.
- El marcador de cancelación excluye el turno de vehículos en proceso y evita
  pagos/acciones posteriores; el saldo consultado para el turno cancelado es
  cero.
- Una repetición para el mismo turno se rechaza; no crea un evento duplicado.
- La consulta paginada devuelve un evento y cuenta un turno por cancelación.
- Si **Actualizar entrada** elimina vínculos, `ServicioCancelaciones` mantiene
  su auditoría por servicio, separada del historial de cancelaciones de turno.

## Invariantes de datos

- La identidad del turno, no la placa, determina qué tarjeta/turno se cancela.
- Un pago no bloquea la cancelación; pagos y caja se preservan y el saldo
  pendiente se registra como condonado.
- Una observación vacía o compuesta por espacios no crea evento ni cambia
  servicios.
- Todos los vínculos activos se inactivan juntos; no queda una tarjeta activa
  para ese turno.
- Un evento se confirma solo si el snapshot, la condonación y todas las
  inactivaciones se guardan en la misma transacción.
- El historial se crea con datos sintéticos en pruebas aisladas; no se usa una
  base de producción para validar.
