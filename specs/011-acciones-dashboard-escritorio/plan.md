# Implementation Plan: Acciones del dashboard de escritorio

**Branch**: `011-acciones-dashboard-escritorio` | **Date**: 2026-11-25 | **Spec**: [spec.md](./spec.md)

## Summary

Actualizar el dashboard de la aplicación WinForms existente para que las fichas
verticales y angostas de vehículos con sus acciones ocupen el área principal completa. Retirar
del inicio el formulario de ingreso persistente y abrir el formulario existente
como modal desde un botón superior **Nuevo registro**. Retirar las tarjetas
amarillas por operario, conservando los tres indicadores blancos. Distribuir
las fichas en una cuadrícula adaptable, con cuatro columnas cuando el ancho lo
permita y los botones apilados a todo el ancho de cada ficha. Pago, asignación,
impresión, edición y mensajería continúan reutilizando sus flujos actuales.
Deshabilitar **Salida vehículo** si no hay un operario asignado y añadir
cancelación completa de turnos desde sus tarjetas. La cancelación inactiva todos
los servicios del turno, lo retira del dashboard, conserva los pagos y
movimientos de caja, condona el saldo pendiente y registra un evento por turno.
Antes de confirmar, exige una observación que persiste en el evento y se muestra
en el historial.

## Technical Context

**Language/Version**: C#; aplicación WinForms en .NET Framework 4.8.1, x64; API ASP.NET Core en .NET 9
**Primary Dependencies**: WinForms, ASP.NET Core y EF Core 9.0.14/SQLite ya usados por `CarWash` y `Carwash.API`; sin paquetes nuevos previstos
**Storage**: Relaciones existentes `TurnoServicios`, turnos y pagos, más una tabla de eventos únicos por turno cancelado con observación obligatoria y su script SQL de migración.
**Testing**: `CarWash.ActionRouting.Tests` ejercita el despachador de producción; `Carwash.API.Tests` usa xUnit, ASP.NET Core TestServer y SQLite para persistencia y reglas de API. El harness local cubre aceptación de escritorio con datos sintéticos. Validar observación obligatoria y persistida, bloqueo de salida sin `idOperario`, cancelación de todos los servicios con y sin pagos, saldo condonado, pagos/caja intactos, retiro de tarjeta e historial paginado. WhatsApp real y papel físico quedan fuera de la validación.
**Target Platform**: Aplicación de escritorio Windows x64
**Project Type**: Aplicación WinForms existente, ubicada en el repositorio hermano `CarWash`
**Performance Goals**: Mantener la consulta y el tiempo de respuesta del dashboard actual; una acción se inicia desde su ficha sin buscar de nuevo el vehículo
**Constraints**: Conservar el conjunto de registros actual, usar el identificador de turno/ingreso y no solo la placa, requerir una observación, preservar pagos/caja, condonar saldo pendiente, permitir `Estado=true` por pago completo sin factura/nómina, conservar los demás bloqueos y no automatizar WhatsApp.
**Scale/Scope**: Dashboard actual, seis acciones existentes más cancelar turno, persistencia de auditoría e historial; sin cambios móviles ni paquetes nuevos

## Constitution Check

**Antes del diseño: PASS**

- **I. Especificación antes de funcionalidad**: PASS. La especificación y su checklist están completas.
- **II. Android nativo y simplicidad**: PASS con límite de repositorio. La funcionalidad solicitada pertenece a la aplicación WinForms de escritorio ya existente; no se incorpora un proyecto de escritorio a `CarWash.Mobile` ni se cambia la app Android.
- **III. Calidad verificable**: PASS. El runner sin dependencias pasó 296 comprobaciones del despachador de producción y las pruebas manuales existentes quedaron registradas en `quickstart.md`. La cancelación y el bloqueo por operario son nuevos y todavía requieren las validaciones definidas allí. WhatsApp real y papel físico no se probaron.
- **IV. Privacidad y seguridad**: PASS. No se añaden datos personales, almacenamiento de mensajes, cuerpos de WhatsApp en logs, credenciales ni envío automático.
- **V. Experiencia móvil accesible**: No aplica a esta UI de escritorio. Los controles de escritorio deben seguir siendo operables y legibles; no se alteran las pantallas móviles.

**Después del diseño: PASS.** La ficha usa identificadores existentes y `idOperario` para habilitar salida. La cancelación completa se registra atómicamente en la API, conserva los movimientos de caja y pagos, guarda el saldo condonado y excluye el turno del dashboard. Se mantienen los bloqueos existentes por finalización, nómina y factura. No se proponen cambios a Android ni dependencias nuevas.

## Project Structure

### Documentación de esta funcionalidad

```text
specs/011-acciones-dashboard-escritorio/
├── spec.md
├── checklists/requirements.md
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   ├── api.md
│   └── ui.md
└── quickstart.md
```

`tasks.md` se mantiene en la etapa `/speckit-tasks`; las tareas de esta
ampliación se añadieron al archivo existente.

### Código existente afectado

```text
CarWash/                         # Repositorio hermano, aplicación de escritorio
├── CarWash.slnx
├── CarWash.csproj               # WinForms, .NET Framework 4.8.1, x64
├── CarWash.ActionRouting.Tests/ # Runner sin dependencias para pruebas de enrutamiento
└── Presentacion/
    ├── Principal/
    │   ├── FrmPrincipal.cs      # Contenedor de escritorio y carga del dashboard
    │   ├── FrmPrincipal.Designer.cs
    │   ├── FrmDashboard.cs      # Dashboard y tarjetas de vehículos
    │   └── FrmDashboard.Designer.cs
    └── Operacion/
        ├── FrmIngresoVehiculo.cs # Formulario de ingreso reutilizado como modal
        ├── FrmActualizarEntrada.cs
        ├── FrmMensajeWhatsApp.cs
        ├── FrmGestionDetalleVehiculo.cs
        ├── FrmAsignarOperador.cs
        └── FrmFactura.cs        # Factura; no es el ticket de ingreso

CarWashApi/                      # API de turnos/servicios y movimientos
├── Controllers/
│   ├── TurnoServiciosController.cs
│   ├── TurnosController.cs
│   └── ServiciosController.cs
├── Context/
│   └── AppDbContext.cs
├── Modelos/
│   └── TurnoCancelacion.cs      # Nuevo evento persistente, un registro por turno
└── Migrations/
    └── *ServicioCancelacion.sql # Migración SQL aditiva

CarWashApi.Tests/                # Pruebas API con SQLite aislado
└── TurnoServicioCancellationTests.cs

CarWash.Mobile/                  # Solo referencia; sin cambios previstos
├── app/src/main/java/com/carwash/mobile/asignacion/
└── app/src/main/java/com/carwash/mobile/retiro/
```

**Structure Decision**: Mantener la UI en `CarWash`, el proyecto WinForms que
contiene el dashboard y formularios existentes. `FrmPrincipal` deja de cargar
el registro en el panel izquierdo y expande `FrmDashboard` al área completa.
`FrmIngresoVehiculo` se abre modal desde el botón superior; tras guardar se
cierra y se refrescan las fichas, y al cancelar no se crea un ingreso. El
dashboard conserva los indicadores blancos, deja de mostrar tarjetas amarillas
por operario y usa `FlowLayoutPanel` con ficha vertical de ancho mínimo 280 px y
botones apilados; calcular columnas según el ancho disponible. la salida requiere
`idOperario` válido. **Cancelar turno** confirma la operación para el turno de
la ficha, inactiva todos sus vínculos de servicio en una transacción, conserva
pagos/caja, registra el saldo condonado y desaparece de vehículos en proceso.
Un turno totalmente pagado (`Pagado=true`, `Estado=true`) también se cancela si
no tiene factura ni nómina pagada; la finalización sin pago completo, nómina
pagada y factura conservan sus bloqueos.
Se reutilizan las rutas de cancelación e historial del API; la identidad de la
relación activa se usa como referencia al turno, sin selector de servicios.
Enrutar los botones con el turno seleccionado a los
formularios existentes; la impresión usa
`RetiroVehiculosController.ImprimirIngresoAsync`, no `FrmFactura`. No mover
código a Android. Reutilizar `DELETE /api/TurnoServicios/{id}` para cancelar,
ampliarlo con el evento transaccional y agregar solo la consulta paginada
`GET /api/TurnoServicios/Cancelaciones` para el historial.

## Phase 0 - Research

Las decisiones, evidencia disponible y límites de investigación están en
[research.md](./research.md). No se encontraron decisiones de negocio pendientes.

## Phase 1 - Design

- [data-model.md](./data-model.md): proyección de ficha, auditoría por turno y
  snapshot de servicios/saldo condonado.
- [contracts/ui.md](./contracts/ui.md): datos y estados de ficha, navegación de
  acciones, bloqueo de salida, selector de cancelación, resumen e historial.
- [contracts/api.md](./contracts/api.md): semántica de la cancelación completa
  del turno, protecciones, pagos/caja y consulta paginada del historial.
- [quickstart.md](./quickstart.md): construcción y validación de aceptación en
  Windows con datos aislados. No se afirma que la compilación o las pruebas se
  hayan ejecutado en esta fase.

## Complexity Tracking

No hay violaciones constitucionales que justificar ni dependencias nuevas.
