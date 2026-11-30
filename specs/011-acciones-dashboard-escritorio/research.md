# Research: Acciones del dashboard de escritorio

## Decisión 1: Implementar en el WinForms existente

**Decisión**: El código de UI objetivo es el repositorio hermano `CarWash`, no
`CarWash.Mobile`. La aplicación de escritorio usa WinForms sobre .NET Framework
4.8.1, x64.

**Rationale**: La funcionalidad solicitada es para el dashboard de escritorio.
El proyecto móvil contiene Android nativo, mientras que el proyecto hermano ya
contiene `FrmDashboard`, el detalle del vehículo y los formularios asociados.

**Alternativas consideradas**: Replicar el dashboard en Android o agregar un
tercer proyecto al repositorio móvil. Se descartan porque no son necesarios para
alcanzar el dashboard solicitado y ampliarían la superficie sin una dependencia
demostrada. El usuario permite cambios móviles si fueran necesarios; el diseño
no identifica esa necesidad.

**Evidence**: `CarWash.slnx`, `CarWash.csproj` y las rutas de formulario
enumeradas en [plan.md](./plan.md). Los antecedentes `specs/005-asignacion-operario`
y `specs/006-reporte-ventas` también separan el cliente Android del WinForm y
mantienen el cobro en escritorio.

## Decisión 2: Conservar los datos y la identidad del dashboard actual

**Decisión**: Mantener el endpoint y el conjunto de turnos del dashboard, y
presentar cada resultado como ficha. Cada botón debe recibir el identificador
del turno/ingreso correspondiente, no resolver el destino solamente por placa.
Al cerrar una acción que confirma cambios, actualizar la ficha desde la fuente
actual del dashboard.

**Rationale**: La placa puede repetirse en ingresos distintos. El dashboard
existente ya obtiene los vehículos y actualiza su lista tras cerrar el formulario
de detalle con resultado confirmado.

**Alternativas consideradas**: Crear una búsqueda adicional por placa desde cada
botón o introducir una nueva consulta/API. Se descartan porque aumentan los
riesgos de actuar sobre otro ingreso y no son requeridas por la especificación.

**Evidence**: `FrmDashboard.cs` consulta `TurnosController.VehiculosEnProceso`,
que usa `/api/Turnos/VehiculosEnProceso`. Los DTO incluyen `IdTurno`; la ficha
conserva ese DTO en cada callback. Los formularios de edición y asignación
devuelven `DialogResult.OK` únicamente después de confirmar el guardado.

## Decisión 3: Reutilizar pago, asignación e impresión

**Decisión**: Conectar pago y asignación a `FrmGestionDetalleVehiculo` y
`FrmAsignarOperador`. El ticket de ingreso usa
`RetiroVehiculosController.ImprimirIngresoAsync`; `FrmFactura` emite una factura
y no se usa como sustituto del recibo de ingreso. No duplicar pago, asignación,
ticket ni condiciones de negocio.

**Rationale**: El formulario de detalle ya contiene los flujos de pago y
asignación. La aplicación ya contiene una operación diferenciada para imprimir
el recibo de ingreso; no se sustituye por una factura de pago.

**Alternativas consideradas**: Implementar un formulario de cobro nuevo o una
segunda lógica de impresión desde cada ficha. Se descartan para evitar dobles
operaciones, divergencia y cambios fuera del alcance.

**Evidence**: `FrmGestionDetalleVehiculo.cs` invoca `FrmAsignarOperador` y
contiene el flujo de pago. `FrmIngresoVehiculo` ya invoca
`RetiroVehiculosController.ImprimirIngresoAsync(idTurno, idServicios, ...)`.

## Decisión 4: Editar la entrada dentro del flujo existente o ampliarlo

**Decisión**: Añadir `FrmActualizarEntrada`, ya que
`FrmGestionDetalleVehiculo` no edita la entrada. El modal mantiene placa e
identificador sin cambios y envía los campos editables y servicios seleccionados
por la operación existente `PUT api/Turnos/{idTurno}/EnProceso`. No registra una
entrada nueva.

**Rationale**: El análisis no encontró un flujo independiente de edición; la
especificación permite crear un formulario cuando haga falta. Las reglas de
edición deben seguir a los campos que el sistema ya considera editables.

**Alternativas consideradas**: Editar la ficha directamente o registrar un
turno nuevo. Se descartan para conservar validación y persistencia de ingreso
existentes y la identidad seleccionada.

**Evidence**: `IngresoRepository.kt` define el mismo método `PUT` y cuerpo
`InProcessUpdate`; la implementación de escritorio replica los campos editables
y la validación del formulario móvil. No se agrega una ruta al API.

## Decisión 5: WhatsApp manual en escritorio

**Decisión**: Agregar las acciones de mensaje a la ficha de escritorio. El texto
de ingreso reutiliza contenido móvil, servicios, total y código del recibo
existente. El mensaje de salida informa que el vehículo está listo. El modal
permite editar, revisar o cancelar y abre `https://wa.me/` solo después de una
acción explícita; no llama a endpoints de notificación ni informa entrega.

**Rationale**: El proyecto de escritorio no contiene actualmente un flujo
WhatsApp. No hay requisito ni autorización para habilitar Meta o un envío
automático. El mensaje se mantiene independiente de pagos e ingreso.

**Alternativas consideradas**: Envío automático, integración nueva de proveedor
o registro de estado de entrega. Se descartan porque cambian mensajería y
persistencia más allá de lo especificado.

**Límite pendiente para validación**: La apertura del enlace depende del
navegador/WhatsApp instalado y no se probó en un entorno aislado. Si el proceso
de apertura falla, se informa en el modal; incluso si se abre, el envío queda a
cargo del usuario y no se confirma entrega.

## Decisión 6: Sin cambios móviles; API solo para cancelación auditada

**Decisión**: No modificar Android. La nueva cancelación sí requiere ampliar el
API existente para persistir su historial y aplicar la guarda de pagos; los
flujos móviles de pago y las demás operaciones del API quedan intactos.

**Rationale**: El repositorio de escritorio y los formularios requeridos son
accesibles, por lo que el dashboard se implementa en el proyecto correcto. La
cancelación no puede auditarse de forma fiable solo desde el cliente y por eso
se amplía el API de forma acotada; los pagos siguen en escritorio.

**Alternativas consideradas**: Replicar las acciones en Android o implementar
la cancelación solo en el cliente de escritorio. Se descartan porque la
funcionalidad pedida es de escritorio y la persistencia, guarda de pago y
auditoría deben ser atómicas en el servidor.

## Decisión 7: Dashboard a ancho completo y nuevo ingreso modal

**Decisión**: `FrmPrincipal` mostrará `FrmDashboard` usando todo el área de
contenido en lugar de dividirla con `FrmIngresoVehiculo`. El dashboard conserva
los tres indicadores blancos, deja de mostrar las tarjetas amarillas de
operarios y agrega un botón superior que abre `FrmIngresoVehiculo` como modal.
Las fichas se organizan en una cuadrícula adaptable. Después de guardar, el
modal se cierra y el dashboard actualiza sus fichas; al cancelar no se crea un
registro.

**Rationale**: El usuario confirmó retirar solo los cuadros amarillos de
operarios, mantener los indicadores blancos, usar varias fichas por fila según
el espacio y abrir el formulario existente como modal. Esto conserva la lógica
actual de ingreso y concentra la gestión en las fichas sin quitar los resúmenes.

**Alternativas consideradas**: Mantener el panel de ingreso fijo, abrir una
pantalla separada o mostrar una ficha por fila. Se descartan por mantener el
formulario ocupando el dashboard, interrumpir la vista de fichas o desperdiciar
el espacio horizontal.

**Evidence**: `FrmPrincipal.cargaDashBoard` actualmente carga `FrmDashboard` en
`splitContainer1.Panel2` y `FrmIngresoVehiculo` en `Panel1`; el dashboard dibuja
tarjetas de operarios dentro de `flpOperadores`, y las fichas están en
`flpVehiculos`.

## Decisión 8: Fichas verticales y angostas

**Decisión**: Presentar cada ficha en orientación vertical, con los seis botones
apilados a todo el ancho interior. La cuadrícula calculará las columnas a partir
de un ancho mínimo de 280 px y mostrará cuatro fichas por fila cuando el área lo
permita; al estrecharse la ventana reducirá columnas.

**Rationale**: El usuario volvió a compartir la referencia inicial y confirmó
que prefiere las fichas delgadas en vertical sobre las fichas anchas de dos
filas de botones que mostraba la primera implementación.

**Alternativas consideradas**: Mantener las fichas horizontales con tres
botones por fila o estirar una tarjeta a todo el ancho disponible. Se descartan
porque no coinciden con la referencia visual y reducen la cantidad de vehículos
visibles simultáneamente.

**Evidence**: Aclaración del usuario del 2026-11-27 y referencia visual adjunta.

## Decisión 9: Auditar cancelaciones completas de turno

**Decisión**: Reutilizar la operación DELETE de cancelación ya existente. La
relación activa indicada por el cliente identifica el turno; la API marca como
inactivos todos sus servicios, guarda un único evento por turno con snapshots
de servicios y saldo condonado, y conserva pagos y movimientos de caja. El
historial paginado y el indicador cuentan turnos cancelados.

**Rationale**: El usuario aclaró que cada tarjeta representa un turno y que la
acción cancela el turno completo, no un servicio individual. Un evento único de
turno hace que el historial coincida con esa operación y evita que varios
servicios del mismo turno inflen el contador.

**Alternativas consideradas**: Crear un nuevo endpoint de escritura o registrar
un evento por cada servicio. Se descartan para no ampliar el API de escritura
ni desalinear el conteo de turnos con el historial solicitado.

**Evidence**: `TurnoServicios` ya tiene `IsDeleted` y la operación DELETE
existente; la aclaración del usuario confirma la semántica de turno completo.

## Decisión 10: Conservar caja y condonar saldo al cancelar

**Decisión**: Permitir cancelar turnos con pagos parciales o completos. La API
no crea, modifica ni elimina movimientos de caja ni pagos, no emite devoluciones
y registra el saldo pendiente condonado. También se permite `Estado=true` cuando
`Pagado=true`, siempre que no exista factura ni nómina pagada. Se bloquea un
turno finalizado sin pago completo, con nómina pagada o con factura emitida.

**Rationale**: El usuario confirmó explícitamente que la cancelación debe poder
hacerse aunque haya pagos, conservar el dinero y movimientos existentes y
condonar el saldo restante. El saldo se audita por separado para no reescribir
la caja ni los pagos históricos.

**Alternativas consideradas**: Rechazar cualquier pago o crear una devolución.
Se descartan porque contradicen la aclaración funcional y alterarían la caja.

**Evidence**: Aclaraciones del usuario del 2026-11-27; el modelo relaciona
`TurnosMovimientos` con `IdTurno`, no con un servicio individual.

## Decisión 11: Mantener la edición de entrada dentro de la misma auditoría

**Decisión**: Si `PUT /api/Turnos/{id}/EnProceso` elimina relaciones activas,
el servidor aplicará la misma guarda de pagos y escribirá un evento por cada
servicio retirado. El valor pendiente y la base de comisión usarán las mismas
reglas ya aplicadas por la actualización de entrada.

**Rationale**: La pantalla de actualización ya puede quitar servicios y el API
actual cambia `IsDeleted` en `ActualizarEnProceso`. Sin una guarda y eventos en
ese camino, se podría eludir el botón de cancelación y el historial dejaría de
representar las bajas reales.

**Alternativas consideradas**: Impedir toda retirada desde el formulario de
actualización, duplicar la cancelación desde el cliente o auditar solo el nuevo
botón. Se descartan porque romperían el flujo de edición existente o dejarían
una ruta de escritura sin protección.

**Evidence**: `CarWash/Presentacion/Operacion/FrmActualizarEntrada.cs` permite
editar la selección de servicios; `CarWashApi/Controllers/TurnosController.cs`
actualiza `TurnoServicios.IsDeleted` en `ActualizarEnProceso`.

## Decisión 12: Habilitar salida con el identificador de operario

**Decisión**: La ficha habilita **Salida vehículo** solo cuando el DTO contiene
un `idOperario` válido; el texto de presentación del operario no se usa como
fuente de verdad.

**Rationale**: El API entrega el campo numérico nullable del operario y el texto
calculado puede estar vacío o usar una etiqueta visual. El ID permite distinguir
una asignación real de texto como “Sin asignar”.

**Alternativas consideradas**: Comparar el texto mostrado con una lista de
etiquetas o habilitar salida por defecto. Se descartan por depender de
localización y fallar si cambia el texto.

**Evidence**: `GestionVehiculosDTO.OperadorAsignado` es una proyección visual;
el DTO también expone `idOperario`. La ficha del dashboard recibe ese DTO.

## Decisión 13: Persistencia y verificación con las convenciones del API

**Decisión**: Añadir el modelo/DbSet de auditoría y un script SQL aditivo bajo
`CarWashApi/Migrations`, siguiendo los scripts existentes. Probar persistencia y
reglas de cancelación en `CarWashApi.Tests` con xUnit y SQLite aislado; probar
la política de salida y el despacho de acciones con el runner de escritorio.

**Rationale**: El API es ASP.NET Core .NET 9 y utiliza EF Core 9 con SQLite. El
directorio `Migrations` contiene scripts SQL versionados; el proyecto de
pruebas ya referencia `Microsoft.AspNetCore.Mvc.Testing` y `EFCore.Sqlite`.
Esto valida las reglas sin tocar bases reales ni introducir paquetes.

**Alternativas consideradas**: Usar base de producción para aceptación o
añadir otro proveedor de pruebas. Se descartan por riesgo y porque el proyecto
ya dispone de un entorno aislado adecuado.

## Decisión 14: Retirar turnos cancelados de la operación activa

**Decisión**: Tras confirmar la cancelación, el turno queda identificado por el
evento de cancelación, todos sus servicios quedan inactivos y no vuelve a
aparecer en vehículos en proceso. Los intentos repetidos no duplican el evento.
La edición de entrada conserva su auditoría de servicios retirados, separada del
historial de turnos cancelados.

**Rationale**: Mantener un turno sin servicios en el dashboard lo presenta como
activo después de que el usuario canceló explícitamente el turno completo. El
evento persistente proporciona una marca durable sin sobrecargar el indicador
de finalización normal del turno.

**Alternativas consideradas**: Mantener la tarjeta mientras queden servicios o
marcar el turno como finalizado/pagado. Se descartan porque la tarjeta
representa el turno completo y cancelar no equivale a completar ni cobrarlo.
