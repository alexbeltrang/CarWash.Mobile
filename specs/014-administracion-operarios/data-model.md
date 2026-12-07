# Modelo de datos: Administracion de operarios y nomina

## Operario (`Operarios`)

Se usan `idOperario`, `Nombres`, `Apellidos`, `Email`, `Celular` e `isDelete`.
`isDelete=true` representa inactivacion logica. `UltimaAsignacion` y
`CargaTrabajo` conservan su uso operativo.

## Regla de comision (`OperarioComisiones`)

| Campo | Regla |
|---|---|
| `IdOperarioComision` | Identifica una regla existente; las reglas omitidas en una edicion se conservan. |
| `idOperario` | Debe referenciar al operario administrado. |
| `DiaSemana` | `0` domingo hasta `6` sabado. Cada operario debe tener exactamente una regla por dia. |
| `Porcentaje` | Decimal mayor que 0 y menor o igual que 100. |

Debe existir exactamente una fila por combinacion de operario y dia de semana;
un indice unico en SQLite mantiene esta regla. `FechaInicio` y `FechaFin` se
eliminan de la tabla. La asignacion guarda la tasa resuelta en
`Turnos.PorcentajeComision`; la liquidacion usa la comision semanal actual
segun el dia de semana del servicio, sin vigencia por fecha.

Al migrar datos, las filas duplicadas por operario y dia se consolidan
conservando la de mayor `IdOperarioComision`.

## Configuracion de nomina (`ConfiguracionNomina`)

Una fila global con `Id=1` guarda:

| Campo | Regla |
|---|---|
| `AplicarAjusteInasistencia` | Booleano persistido como entero `0/1`; por defecto `1`. |
| `PorcentajeInasistenciaNoAutorizada` | Porcentaje decimal en `(0, 100]`; por defecto `35`. |

El formulario de liquidacion permite cambiar ambos valores. Con el ajuste
activo, una falta no autorizada afecta todos los turnos pendientes de la misma
semana lunes-domingo. Desactivado, se ignoran las faltas y se conserva la tasa
guardada por turno. La tasa de festivos del 40% permanece vigente.

## Turnos y liquidacion

`Turnos.PagadoNomina=0` identifica turnos incluidos como pendientes.
`ValorBaseComision` es la base monetaria y `PorcentajeComision` es el snapshot
de tasa al asignar el operario. Si una fila heredada tiene tasa cero, la API
intenta repararla desde la unica regla semanal del operario para el dia de
`FechaHoraIngreso`; sin una regla unica y valida, no devuelve el turno para
liquidar. Al confirmar, solo los IDs calculados se marcan pagados dentro de la
misma transaccion que registra la liquidacion.

## Historial de liquidaciones (`LiquidacionOperario`)

Cada confirmacion conserva el periodo, la fecha de liquidacion, totales y un
`DetalleJson` con el snapshot calculado: nombre visible, IDs/fechas de turnos,
base, porcentaje guardado, porcentaje aplicado, regla aplicada, comision y si
se aplico el ajuste por inasistencia (incluida su tasa). El escritorio agrega
la columna a bases SQLite existentes antes de consultar o insertar el historial.

Los registros anteriores sin `DetalleJson` siguen consultables por sus totales
persistidos y se identifican como historicos sin detalle por servicio ni nombre
archivado. No se completan usando datos actuales que pudieran haber cambiado.
La consulta se filtra por interseccion de periodo y permite seleccionar un
operario o todos; la impresion usa el snapshot almacenado y señala la
informacion ausente en registros antiguos.
