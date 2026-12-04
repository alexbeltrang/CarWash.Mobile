# Data Model: Asignación de operario

Sin tablas ni columnas nuevas: se usan las existentes del API.

## Turno (`Turnos`)
| Campo | Uso |
|-------|-----|
| `IdTurno`, `Placa`, `NumeroTurno`, `FechaHoraIngreso` | Identificación y lista |
| `Estado` | `false` = en proceso; `true` = cerrado. Solo en proceso admite asignar |
| `idOperario` (nullable) | Operario asignado |
| `FechaHoraAsignacionOperario` (nullable) | Fecha y hora de la asignación |
| `OperadorOcupado` (nullable) | `true` mientras el operario atiende este turno |

Transiciones: sin operario → asignado (asignar) → asignado a otro (reasignar)
→ liberado (`OperadorOcupado = false`, conservando `idOperario` y comisión).
Un turno liberado sigue en proceso y el operario vuelve a estar disponible; un
turno cerrado no cambia.

## Operario (`Operarios`)
`idOperario`, `Nombres`, `Apellidos`, `isDelete`. Disponible = activo y sin turno con `OperadorOcupado = true`.

## Usuario (`Usuarios`) y Perfil (`Perfiles`)
Existentes. `PerfilId` determina si es Administrador.

## Estado de sesión (recordado en la app hasta cerrar sesión; nunca incluye contraseña)
`IdUser`, `DisplayName`, `PerfilId`, `esAdministrador`. Se descarta al cerrar la app. No se guarda contraseña.

## Reglas de validación
- Asignar: turno en proceso; operario activo y libre (o ya asignado a ese mismo turno); usuario administrador activo.
- La comision de asignacion debe corresponder al dia de semana y estar vigente en la fecha local actual; los extremos de vigencia son inclusivos y nulos no limitan.
- Reasignar: igual; el operario anterior queda libre.
- Liberar: turno en proceso con operario y nómina aún no pagada; la caja debe
  estar abierta. La operación conserva la atribución y la comisión del turno,
  solo cambia `OperadorOcupado` a `false` y no registra dinero.
