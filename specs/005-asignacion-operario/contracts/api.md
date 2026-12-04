# Contrato de API: Asignación de operario

Base: `http://<servidor>:5197/`. Datos de operario y turno en JSON.

## POST api/Auth/login (existente)
Cuerpo: `{ "UserName": "<cifrado>", "Password": "<cifrado>" }`.
Respuesta 200: `{ EsValido, Respuesta, Usuario: { IdUser, DisplayName, Email, PerfilId, EsAdministrador } }`. `EsAdministrador` (nuevo) es true si el perfil activo se llama Administrador. UserName y Password viajan cifrados con el mismo cifrado del WinForm. Credenciales inválidas devuelven 200 con `EsValido = false`.

## GET api/Turnos/VehiculosEnProceso (existente, se amplía)
200: lista de `{ IdTurno, Placa, Marca, NumeroTurno, FechaHoraIngreso, TipoVehiculo, OperadorAsignado, idOperario, OperadorOcupado }`.
Cambio: se agrega `idOperario` y `OperadorOcupado` pasa a tolerar valores nulos. `OperadorAsignado` vacío significa sin asignar.

## GET api/Operarios/OperadoresDisponibles (existente)
200: lista de `{ idOperario, Nombres, Apellidos }`. Lista vacía = no hay disponibles.

## Asignacion auditada mediante caja
Todas las solicitudes llevan `Authorization: Bearer <accessToken>` de la sesión vigente.

1. `GET api/CajaDiaria/getCajaActiva` devuelve 200 con `idCaja` y `estado=true`, o 404 con código `NOT_FOUND` si no existe una caja operativa abierta.
2. `GET api/CajaDiaria/{idCaja}/resumen` devuelve `idCaja`, `estado` y `revision`. Solo se puede continuar si el identificador coincide y `estado` es `ABIERTA`.
3. `POST api/Turnos/{id}/operario` recibe:

```json
{
  "idOperacion": "UUID",
  "confirmar": true,
  "idCaja": 50,
  "revisionEsperada": 7,
  "idOperario": 3,
  "liberar": false
}
```

El cliente no envia `idUsuario`; el API deriva el actor del token. Respuesta 201: sobre de operacion con `idOperacion`, `httpStatus`, `resultado`, `revisiones` y `confirmadaEnUtc`. El cliente valida que turno, caja, operario, ocupacion y revision confirmada correspondan al comando antes de mostrar exito.

El mismo UUID y contenido deben conservarse al reintentar una respuesta incierta. El API devuelve el resultado ya persistido al repetir un comando confirmado; una revision nueva o un UUID nuevo no se generan para resolver un tiempo de espera incierto.

### Liberar el operario de un turno

Se reutiliza `POST api/Turnos/{id}/operario` con `liberar: true` e
`idOperario: null` (el serializador Gson de Android puede omitir el campo nulo,
que el API interpreta igualmente como nulo). La caja debe seguir abierta y en
la revisión enviada. La operación solo es válida para un turno en proceso que
tenga un operario asignado y cuya nómina no esté pagada.

La respuesta confirmada conserva el `idOperario` y `porcentajeComision` del
turno, pero devuelve `operadorOcupado: false`. Esto libera al operario para
asignarlo a otro turno; no finaliza el turno original, no borra su atribución y
no registra un movimiento de dinero. La app muestra el estado liberado y solo
confirma el resultado tras validar el sobre 201, el turno, la caja, el operario
conservado y la revisión incrementada.

| Código / `code` | Significado |
|-----------------|-------------|
| 201 | Comando aplicado y auditado; no registra movimiento monetario |
| 400 / `INVALID_COMMAND` | Datos del comando inválidos |
| 401 | Token ausente, inválido o vencido; volver a iniciar sesión |
| 403 | El usuario autenticado no tiene permiso |
| 404 / `NOT_FOUND` | Turno, caja u operario inexistente |
| 409 / `INVALID_COMMAND` | Turno inválido/cerrado u operario ocupado |
| 409 / `INVALID_SOURCE_DATA` | Fuente inválida, incluida comisión del día ausente o no válida |
| 409 / `STALE_REVISION` | La caja cambió; actualizar su resumen antes de un nuevo comando |
| 409 / `IDEMPOTENCY_CONFLICT` | UUID reutilizado con distinto contenido; no reintentar con otro contenido |
| 409 / `CLIENT_UPDATE_REQUIRED` | Servidor todavía bloquea el escritor anterior; verificar que el API actualizado esté desplegado |

El `PUT api/Turnos/{id}/Operario` anterior está retirado y devuelve `409 CLIENT_UPDATE_REQUIRED`; el cliente móvil no debe llamarlo.

Efecto al asignar o reasignar: guarda `idOperario`, `FechaHoraAsignacionOperario`, `PorcentajeComision` de la unica regla vigente para el dia de semana y fecha local actual, y `OperadorOcupado = true`, libera al operario anterior, e incrementa revision/auditoria de la caja en una transaccion. FechaInicio/FechaFin son inclusivas y nulas no limitan; cero o mas de una regla aplicable causa `409 INVALID_SOURCE_DATA`. Efecto al liberar: solo establece `OperadorOcupado = false`; conserva `idOperario` y `PorcentajeComision`. Ninguna de las dos operaciones crea pagos ni movimientos de caja.

## Errores en la app
Fallo de red despues de enviar el comando: no afirmar exito; permitir reintento con el mismo UUID y contenido. 404 de caja activa: indicar que se requiere una caja abierta. 409 `INVALID_SOURCE_DATA`: informar comision invalida; otros 409: conflicto de asignacion o revision, sin atribuirlos automaticamente a la comision. 401: solicitar acceso nuevamente; 403: informar que se requiere perfil Administrador. `CLIENT_UPDATE_REQUIRED`: indicar que se debe actualizar el API.

## Restauracion De Sesion (2026-11-06)

La sesion emitida por Auth se conserva cifrada AES-GCM con clave Android
Keystore no exportable, sin usuario de acceso ni contrasena. Se recupera token,
origen, perfil y vencimiento al recrearse. Plazo local de nueve horas desde
el acceso original, limitado por expiresAt del servidor; restaurar no renueva.
401/revocacion exige acceso; logout borra sesion local antes de confirmar remoto.
Preferencias anteriores sin token o contenido corrupto no habilitan sesion.
No cambia el contrato HTTP de login/logout ni se eliminan limites del servidor.
