# Especificacion: Administracion de operarios y comisiones

**Estado**: En implementacion
**Alcance**: Aplicacion WinForms y API compartida; la especificacion se mantiene en este repositorio.

## Necesidad

Un administrador necesita crear y modificar operarios desde la opcion Sistema
del escritorio, inactivarlos sin borrar su historial y configurar una comision
por cada dia de la semana.

## Reglas acordadas

- Solo el perfil Administrador puede consultar o cambiar esta administracion.
- Se requiere exactamente una regla de comision para cada dia de la semana
  (domingo=0, lunes=1, ..., sabado=6).
- El porcentaje es independiente por dia y debe ser mayor que 0 y menor o
  igual que 100.
- Las comisiones no tienen vigencia por fecha. La asignacion y la nomina usan
  la comision configurada para el dia de la semana del servicio al asignar el
  operario. El porcentaje guardado en cada turno es la tasa de la liquidacion,
  incluso al recalcular una liquidacion historica.
- Si existen varias reglas heredadas para el mismo operario y dia, la migracion
  conserva la de mayor `IdOperarioComision` y elimina las anteriores.
- La tabla `OperarioComisiones` no conserva las columnas `FechaInicio` ni
  `FechaFin`.
- Inactivar no borra el operario, las reglas de comision ni los turnos. No hay
  borrado fisico de operarios ni de reglas desde este formulario.

## Historias y criterios de aceptacion

### Administrar operarios

1. Como administrador, puedo crear un operario con nombres, apellidos,
   contacto opcional y las siete comisiones, y verlo luego en la lista.
2. Como administrador, puedo modificar los datos y porcentajes semanales de un
   operario; cada operario conserva una sola regla por dia.
3. Como administrador, puedo inactivar o reactivar un operario. Inactivarlo
   impide nuevas asignaciones, pero conserva todos sus datos e historial.
4. Un usuario sin perfil Administrador no puede leer ni escribir las rutas de
   administracion.
5. Al seleccionar un operario existente, el formulario muestra sus siete
   comisiones guardadas, cada una con dia y porcentaje.
6. Un valor heredado vacio en un campo nullable de fecha del operario se
   interpreta como nulo y no impide cargar el catalogo.
7. El catalogo muestra primero los operarios activos y despues los inactivos;
   cada grupo se ordena alfabeticamente por apellido y luego por nombres.
8. Al guardar, los nombres y apellidos se almacenan en mayusculas y el correo
   en minusculas, independientemente de como se hayan escrito.
9. Los botones Guardar y Cerrar se muestran completos en el pie del formulario.
10. Si un operario existente no tiene una o mas reglas semanales, el formulario
    presenta una fila editable para cada dia faltante; al completar los
    porcentajes, permite guardar las siete reglas sin reemplazar las existentes.
11. El formulario de vales carga los operarios activos aunque no haya una caja
    abierta; informa la falta de caja al abrirse y al intentar guardar, y no
    permite confirmar el vale hasta que exista una jornada abierta.

### Comisiones por dia de la semana

1. La API rechaza porcentajes fuera de `(0, 100]`, dias fuera de `0..6`,
   dias faltantes y mas de una regla para el mismo dia.
2. Una asignacion usa la unica comision configurada para el dia de semana
   actual; si no existe exactamente una regla valida, la operacion no se
   confirma.
3. Nomina toma solo los turnos pendientes (`PagadoNomina=0`) y calcula la
   comision sobre `ValorBaseComision` usando el porcentaje guardado en cada
   turno. Si un turno heredado tiene porcentaje cero, la API lo completa con
   la unica comision semanal valida para el dia de su `FechaHoraIngreso`; si
   no existe exactamente una regla valida, la consulta falla y no se liquida.
4. Los festivos conservan la tasa fija del 40%. Una configuracion global
   `ConfiguracionNomina` permite activar o ignorar el ajuste por inasistencia
   injustificada y definir su porcentaje fijo, con valor inicial de 35%.
5. Si el ajuste esta activo, una inasistencia no autorizada aplica ese
   porcentaje a todos los turnos pendientes de la misma semana lunes-domingo
   en que ocurrio. Tambien aplica el porcentaje fijo si falta el registro de
   asistencia de cualquiera de los siete dias lunes-domingo. Si hay registros,
   cuenta como injustificada una fila de `AsistenciaOperario` con `Asistio=0`
   y `Autorizado=0`; una asistencia o ausencia autorizada no activa el ajuste,
   siempre que los siete dias tengan registro y no haya falta injustificada.
   El porcentaje fijo prevalece sobre las tasas normales y festivas; el valor
   base no cambia. Si se desactiva el ajuste, las inasistencias no alteran las
   tasas guardadas.
6. Al confirmar una liquidacion se registran y marcan como pagados, en una
   transaccion, solo los IDs de turno incluidos en el calculo.
7. Si el usuario cambia el ajuste o el porcentaje y pulsa Calcular, el
   formulario guarda la configuracion antes de consultar los turnos; si no
   logra guardarla, informa el error y no calcula con valores sin persistir.
8. La tabla de nomina muestra el porcentaje efectivo aplicado por operario,
   ponderado sobre la base: `comision total / base comision total * 100`.
   Esto permite resumir turnos que usaron tasas distintas sin ocultar el
   resultado real del calculo.

### Registrar asistencia

1. El formulario no envia el registro si el usuario no selecciono un operario
   activo; informa que el operario es obligatorio.
2. La API rechaza `idOperario <= 0` con HTTP 400 y no crea una fila de
   asistencia.

### Consultar e imprimir liquidaciones historicas

1. Como administrador de escritorio, puedo consultar liquidaciones guardadas
   por rango de fechas y por operario o para todos los operarios.
2. Al liquidar, se archivan junto con los totales los datos disponibles para
   reconstruir e imprimir el detalle por turno, incluidos base y porcentajes
   usados.
3. Las liquidaciones anteriores sin snapshot muestran los totales guardados y
   señalan claramente que el detalle por turno y el nombre historico no fueron
   archivados; no se sustituyen con datos actuales.
4. La impresion se inicia desde el dialogo estandar de Windows e imprime los
   resultados de la consulta activa sin volver a calcular la liquidacion.

## Fuera de alcance

- Borrado fisico de operarios o comisiones.
- Cambios a la tasa de festivos existente o a las reglas de autorizacion de
  asistencias.
- Restricciones de unicidad para correo o celular no existentes en el modelo.
