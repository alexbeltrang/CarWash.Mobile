# Contrato API: Cancelación e historial de turnos

**Source**: [spec.md](../spec.md).

Este contrato amplía el API existente sin agregar una ruta de escritura. La
operación DELETE identifica el turno a través de uno de sus vínculos activos y
cancela todos sus servicios. El historial paginado cuenta un evento por turno.
Las rutas mantienen la autorización y el formato de errores existente.

## Indicadores de operarios en proceso

```http
GET /api/Turnos/DashboardOperadores
```

La respuesta incluye únicamente turnos no finalizados, no cancelados, con
operario ocupado y fecha de asignación. Un turno presente en
`TurnoCancelaciones` queda excluido incluso si conserva `Estado=false` o datos
de asignación. Así, no aporta al conteo ni al promedio de tiempo y coincide con
la exclusión aplicada por `GET /api/Turnos/VehiculosEnProceso`.

## Servicios activos por turno

La proyección existente de servicios por turno incluye el identificador del
vínculo activo. El cliente lo usa únicamente para identificar el turno en la
operación DELETE; no permite elegir ni cancelar servicios por separado.

```json
{
  "idTurnoServicio": 123,
  "idServicio": 7,
  "nombre": "Lavado"
}
```

La acción de tarjeta obtiene un `idTurnoServicio` activo y lo envía como
referencia al turno propietario. La ruta existente y sus filtros no cambian.

## Cancelar un turno completo

```http
DELETE /api/TurnoServicios/{idTurnoServicio}
```

```json
{ "observacion": "El cliente ya no requiere el servicio." }
```

`idTurnoServicio` es un `long` activo que identifica el turno objetivo. La
operación inactiva todos los vínculos del turno y crea un evento único en una
transacción:

1. Rechaza una observación vacía o compuesta solo por espacios con `400
   OBSERVATION_REQUIRED`; recorta espacios al inicio y al final.
2. Comprueba que exista el vínculo activo y que el turno no tenga nómina pagada
   ni factura emitida. Un turno con `Estado=true` solo se permite si
   `Pagado=true`.
3. No bloquea por pagos: conserva todos los pagos y movimientos existentes y
   no emite devoluciones.
4. Calcula el saldo pendiente con las reglas de caja existentes y lo registra
   como condonado, sin modificar esos movimientos ni el valor histórico del
   turno.
5. Marca como eliminados todos los vínculos de servicio activos del turno.
6. Inserta un único evento por turno con la observación, snapshot de los
   servicios, saldo condonado y fecha/hora UTC.
7. Excluye el turno de la consulta de vehículos en proceso y bloquea
   operaciones posteriores sobre ese turno.

Respuesta de éxito: `204 No Content`.

| Estado | Significado |
|--------|-------------|
| `400 Bad Request` | `OBSERVATION_REQUIRED` |
| `404 Not Found` | No existe el vínculo de servicio solicitado |
| `409 Conflict` | `TURN_ALREADY_CANCELLED`, `DEPENDENCY_LOCKED`, turno finalizado sin pago completo o sin servicios activos, según el formato `CajaHttp.Error` existente |
| `500` / error estándar del API | La operación no pudo confirmarse; no se reporta éxito |

La mutación de `PUT /api/Turnos/{id}/EnProceso` mantiene su guarda de pagos y
auditoría por servicio retirado. Esos eventos no se cuentan como cancelaciones
de turno en el historial público.

## Consultar historial y total

```http
GET /api/TurnoServicios/Cancelaciones?page=1&pageSize=50
```

`page` inicia en 1; `pageSize` tiene un valor predeterminado de 50 y un máximo
de 100. La respuesta incluye el total de turnos cancelados y la página solicitada:

```json
{
  "total": 12,
  "page": 1,
  "pageSize": 50,
  "items": [
    {
      "id": 456,
      "idTurno": 789,
      "numeroTurno": "T-789",
      "observacion": "El cliente ya no requiere el servicio.",
      "servicios": [
        { "idServicio": 7, "nombreServicio": "Lavado" },
        { "idServicio": 8, "nombreServicio": "Aspirado" }
      ],
      "saldoPendienteAnulado": "15.00",
      "fechaHoraCancelacionUtc": "2026-11-28T15:00:00Z"
    }
  ]
}
```

El total es el conteo de turnos cancelados y no depende de la página. Los
registros se ordenan del más reciente al más antiguo. La interfaz convierte la
fecha UTC a hora local para presentación.

## Atomicidad y caja

- La inactivación de todos los servicios, el snapshot y el saldo condonado se
  confirman o revierten juntos.
- El API no crea, modifica ni elimina pagos o movimientos de caja al cancelar.
- Un intento repetido para el mismo turno devuelve conflicto y no incrementa
  el total.
- `FechaHoraCancelacionUtc` se serializa como ISO 8601 UTC y se ordena de forma
  descendente en el historial.
- Las pruebas usan la base SQLite aislada del proyecto API de pruebas; nunca
  datos reales.
