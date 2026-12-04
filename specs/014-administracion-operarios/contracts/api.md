# Contrato API: Administracion de operarios

Todas las rutas requieren `Authorization: Bearer <sesion>` y la politica
`Administrador`.

## GET `/api/Operarios/Administracion`

Devuelve `{ "operarios": [...] }`. Cada operario incluye los campos personales,
`isDelete` y una lista `comisiones` con identificador, dia y porcentaje.
Incluye operarios activos e inactivos; la lista puede estar vacia.
Ordena primero los activos y luego los inactivos; dentro de cada grupo ordena
por apellido y despues por nombres.

## POST `/api/Operarios/Administracion`

Crea un operario y sus reglas dentro de una transaccion. Cuerpo:

```json
{
  "nombres": "Ana",
  "apellidos": "Lopez",
  "email": null,
  "celular": null,
  "isDelete": false,
  "comisiones": [
    { "diaSemana": 0, "porcentaje": 35 }
  ]
}
```

Se deben enviar exactamente siete reglas: una por cada dia (domingo `0` a
sabado `6`). No se aceptan dias duplicados.
Antes de persistir, la API recorta espacios, convierte nombres y apellidos a
mayusculas y el correo a minusculas. Respuesta `200` devuelve el operario y sus
reglas persistidas.

## PUT `/api/Operarios/Administracion/{id}`

Actualiza los datos y las reglas incluidas. Un `idOperarioComision` existente
solo puede modificar una regla del mismo operario; una regla nueva omite ese
identificador o lo envia como `0`. Las reglas guardadas que se omitan del cuerpo
no se borran. `isDelete=true` inactiva al operario sin borrado fisico.

Las reglas nuevas permiten completar dias faltantes de operarios heredados que
aun no tengan la semana configurada. El conjunto resultante debe cubrir los
siete dias, tener porcentajes validos y contener una sola regla por dia. No hay
fechas de vigencia: la comision se aplica por dia de semana a todos los
servicios. Respuestas: `200`, `400` ante validacion, `401` sin sesion, `403` sin
perfil administrador y `404` ante operario ausente.

Las operaciones de persistencia son atomicas: una validacion fallida no guarda
ni el operario ni cambios parciales de comision.

## GET `/api/Turnos/PendientesNomina`

Parametros de consulta: `idOperario`, `fechaInicial` y `fechaFinal`. Devuelve
solo turnos con `PagadoNomina=0`, incluyendo `IdTurno`, `FechaHoraIngreso`,
`ValorServicio` (tomado de `ValorBaseComision`) y `PorcentajeComision`
guardado en el turno. Si una tasa heredada es cero, la API la repara y persiste
usando la unica comision semanal valida para el dia de ingreso del servicio.
Devuelve `409` si no puede resolver exactamente una tasa valida; no utiliza un
porcentaje predeterminado.

## Configuracion de nomina

La tabla global `ConfiguracionNomina` mantiene la fila `Id=1`, incluyendo
`AplicarAjusteInasistencia` y `PorcentajeInasistenciaNoAutorizada`. La API crea
la tabla y la fila inicial si no existen; el formulario de liquidacion permite
editar ambos parametros en la base compartida. El porcentaje inicial es 35% y
el ajuste inicia habilitado.

## POST `/api/AsistenciaOperario/RegistrarAsistenciaOperario`

`idOperario` debe ser mayor que cero. Si el cliente envia el valor centinela
`0` (sin operario seleccionado) o un valor negativo, la API responde HTTP 400
y no inserta la asistencia.
