# Validación: Acciones del dashboard de escritorio

## Prerrequisitos

- Windows con Visual Studio/MSBuild y el targeting pack de .NET Framework 4.8.1.
- .NET SDK 9 para compilar el API y ejecutar sus pruebas aisladas.
- Repositorio de escritorio `CarWash` y el harness local
  `TestSupport\DashboardAcceptance`. No configurar el dashboard contra servicios
  o datos de producción.
- Windows PowerShell 5.1, una compilación x64 Debug existente, un puerto loopback
  disponible y `%LOCALAPPDATA%` con permisos de escritura.
- Microsoft Print to PDF instalado. No usar impresoras físicas, clientes reales
  ni pagos reales.
- WhatsApp no necesita estar instalado para la prueba segura del enlace; no
  abrir el enlace ni enviar mensajes durante la validación.

## Construir y ejecutar

Desde la raíz del repositorio hermano `CarWash`:

```powershell
$msbuild = Get-ChildItem "$env:ProgramFiles\Microsoft Visual Studio" -Filter MSBuild.exe -Recurse |
  Where-Object { $_.FullName -match '\\MSBuild\\Current\\Bin\\MSBuild\.exe$' } |
  Select-Object -First 1 -ExpandProperty FullName
& $msbuild .\CarWash.csproj /t:Build /p:Configuration=Debug /p:Platform=x64 /verbosity:quiet /nologo
```

En Visual Studio, abrir `CarWash.slnx`, seleccionar `CarWash` como proyecto de
inicio y ejecutar con **F5**.

## Entorno local aislado

Desde la raíz del repositorio de escritorio `CarWash`, iniciar el harness:

```powershell
.\TestSupport\DashboardAcceptance\Start-LocalMockAcceptance.ps1
```

El lanzador copia la aplicación y configura su API en una dirección loopback
(`127.0.0.1`) y su SQLite dentro de `%LOCALAPPDATA%`; el mock no reenvía
solicitudes a servicios externos. La fixture contiene cuatro vehículos sintéticos
(dos comparten la placa `MOCK123` y `MOCK412` permite validar cuatro columnas),
dos operarios y dos servicios. Para iniciar
sesión en el mock se aceptan valores sintéticos no vacíos; nunca reutilizar
credenciales reales. Las ediciones y asignaciones del mock son transitorias y
los intentos de escritura de pago responden HTTP 403.

El lanzador detiene la aplicación y el mock cuando se cierra la ventana, pero
conserva la copia de prueba, el log y la base SQLite de cada ejecución bajo
`%LOCALAPPDATA%\CarWash\DashboardAcceptance\run-*`. El procedimiento detallado
está en el [README del harness](../../../CarWash/TestSupport/DashboardAcceptance/README.md).

Para validar fallos aislados, cerrar la aplicación/mock actual y ejecutar cada
modo por separado desde `D:\WorkGitHub\CarWash`:

```powershell
.\TestSupport\DashboardAcceptance\Start-LocalMockAcceptance.ps1 -Scenario EmptyVehicleList
.\TestSupport\DashboardAcceptance\Start-LocalMockAcceptance.ps1 -Scenario ActionLoadFailure
.\TestSupport\DashboardAcceptance\Start-LocalMockAcceptance.ps1 -Scenario PrintFailure
```

`EmptyVehicleList` responde una lista vacía al dashboard;
`ActionLoadFailure` falla la consulta al abrir **Actualizar entrada**;
`PrintFailure` devuelve HTTP 503 antes de invocar la impresora. Confirmar que
cada caso informa el error/estado sin guardar datos ni producir impresión.
Volver al modo normal omitiendo `-Scenario` después de cerrar cada ejecución.

**Verificación técnica de modos (2026-11-27)**: los scripts pasaron el parser
de Windows PowerShell 5.1. Las pruebas HTTP sobre loopback confirmaron que
`Normal` devuelve tres fichas, `EmptyVehicleList` devuelve `[]`,
`ActionLoadFailure` responde HTTP 503 en las dos rutas de consulta de turno y
`PrintFailure` responde HTTP 503 sin crear un PDF. La presentación de esos
estados en la interfaz se confirmó manualmente y quedó registrada arriba;
T014/T020 están completadas.

Para validar WhatsApp de forma segura, revisar o construir el enlace con un
teléfono sintético y comprobar localmente el esquema, host, ruta y texto
decodificado; no pulsar **Abrir WhatsApp**. La prueba offline se realizó con
`12025550104` y no abrió ningún enlace. Para el ticket, seleccionar
**Microsoft Print to PDF**; el mock de impresión generó un PDF válido sin papel.

## Evidencia de implementación

- **Build x64**: ejecutado desde la raíz de `CarWash` con el comando anterior.
  MSBuild 18.8.2, destino `Debug|x64`; finalizó con código 0.
  El build produjo advertencias de nulabilidad en código preexistente
  (incluidos métodos de consulta no modificados de `TurnosController`) y en
  archivos ajenos a esta funcionalidad; no reportó errores ni advertencias en
  las nuevas tarjetas y modales.
- **Resolución de MSBuild**: `msbuild` no estaba en el `PATH` de PowerShell;
  se encontró `MSBuild.exe` mediante `$env:ProgramFiles\Microsoft Visual
  Studio` y se ejecutó con esa ruta descubierta.
- **Pruebas automatizadas de enrutamiento**: ejecutado
  `dotnet run --project 'D:\WorkGitHub\CarWash\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj' --configuration Release`;
  pasó con 296 comprobaciones. El runner sin dependencias usa el mismo despachador
  que `FrmDashboard` y verifica las seis acciones, el `IdTurno` seleccionado,
  el mapeo de resultados aceptados/cancelados/fallidos y que solo los resultados
  aceptados refresquen las acciones mutables.
- **Compilación x64 tras las pruebas**: ejecutado
  `& $msbuild .\CarWash.csproj /t:Build /p:Configuration=Debug /p:Platform=x64 /verbosity:quiet /nologo`;
  finalizó con código 0.
- **Alcance de las pruebas automatizadas**: el runner prueba el despacho real
  compartido con el dashboard usando manejadores falsos, sin instanciar WinForms
  ni contactar servicios. No automatiza la interacción completa de UI,
  impresión ni WhatsApp. `Installer\test.ps1` valida el instalador, no el dashboard.
- **Harness local aislado**: agregados
  `TestSupport\DashboardAcceptance\fixtures.json`, `MockApi.ps1`,
  `Start-LocalMockAcceptance.ps1` y `README.md` en el repositorio `CarWash`.
  Los scripts pasaron el parser de PowerShell 5.1/7 y el JSON cargó cuatro
  vehículos, dos operarios y dos servicios. El mock respondió lecturas y
  operaciones sintéticas; rechazó escrituras de pago con HTTP 403. La impresión
  de prueba produjo un PDF de 162,993 bytes que comienza con `%PDF`.
- **Primera ejecución de la UI**: se abrió una copia Debug anterior a la última
  compilación y mostró el grid legado, no las fichas. El lanzador reutiliza la
  salida existente y no compila; esa ejecución no cuenta como aceptación.
- **UI después del build actual**: ejecutado de nuevo el build x64 Debug con
  `/t:Build /p:Configuration=Debug /p:Platform=x64`; terminó con código 0.
  Después de iniciar otra vez el harness, el dashboard mostró tres fichas con
  seis acciones cada una, dos registros `MOCK123` con tickets distintos
  (`MOCK-104` y `MOCK-205`), y `MOCK309` con teléfono no disponible. El
  desplazamiento mostró la tercera ficha completa. Esto verifica contenido,
  placa duplicada y desplazamiento, pero no la asociación de cada acción.
- **Acciones de UI interrumpidas**: los dos intentos iniciales de abrir
  **Actualizar entrada** fueron interrumpidos por actividad en la ventana. Tras
  autorizar un clic de primer plano, apareció una ventana con ese título, pero
  la captura de accesibilidad se bloqueó; no se pudo atribuir su apertura ni
  confirmar el turno asociado. Esta prueba no ejecutó Guardar ni confirmó una
  acción.
- **Reintento tras cerrar el formulario**: el usuario cerró el modal sin cambios
  y dejó visible el dashboard. Un nuevo clic en **Actualizar entrada** devolvió
  `no_viable_candidate`, aunque apareció otra vez la ventana del formulario;
  la captura de accesibilidad volvió a bloquearse. El usuario la cerró sin
  guardar. No se editaron campos ni se confirmó el turno; se detuvieron los
  intentos de interacción para evitar acciones UI no verificables. El dashboard
  quedó visible.
- **Apertura manual de Actualizar entrada**: el 2026-11-26, el usuario abrió
  el formulario de la tarjeta sintética `MOCK123`, turno `104`. La captura
  compartida muestra el mismo vehículo, cliente ficticio A y sus dos servicios
  asociados; el usuario informó que abrió sin error. Esto confirma la asociación
  de esta acción con el turno 104, pero todavía no confirma cancelación,
  guardado ni persistencia del cambio. No se deben contar como pruebas ejecutadas
  las acciones restantes.
- **Apertura manual de Cambiar operario**: el usuario compartió una captura del
  flujo **Gestión Detalle del Vehículo** para `MOCK-104` / `MOCK123`, con el
  cliente ficticio A y el operario actual `Operario Ficticio Uno`. Aparece la
  confirmación «El turno ya tiene un operador asignado. ¿Desea cambiarlo?».
  Esto verifica que la acción abre el flujo existente para el turno esperado;
  el usuario pulsó **No**, la ventana se cerró y volvió al dashboard. No se
  confirmó una asignación ni un pago.
- **Apertura manual de Salida vehículo**: la captura compartida muestra el flujo
  **Gestión Detalle del Vehículo** para `MOCK-104` / `MOCK123`, con el importe
  sintético de $18.000 y los métodos de pago existentes. Esto verifica el
  enrutamiento al formulario existente para el turno correcto; todavía no se ha
  cancelado este formulario ni registrado pago.
- **Visibilidad de acciones en la ficha**: la captura del dashboard muestra
  solapamiento entre los datos y la columna de acciones; solo se alcanzan a ver
  las primeras tres acciones, por lo que impresión y mensajes no son accesibles.
  Se agregó la ejecución explícita del layout de `VehiculoCard` y se reconstruyó
  Debug x64 (código 0); el runner de enrutamiento volvió a pasar 292
  comprobaciones. En la observación visual del harness local del 2026-11-27,
  las fichas visibles muestran las seis acciones en dos filas sin superposición.
  La tercera ficha queda parcialmente fuera del área visible hasta desplazar
  la lista; no se inspeccionó su fila de acciones en esta observación.
- **Mensaje de ingreso**: el usuario confirmó que abrió el borrador de
  `MOCK123` / turno `104`, verificó el teléfono sintético `+1 202 555 0104` y
  el contenido de recepción, y lo canceló. El formulario se cerró; no se abrió
  WhatsApp ni se envió un mensaje.
- **Mensaje de salida**: el usuario confirmó que el borrador de
  `MOCK123` / turno `104` indica correctamente que el vehículo está listo y
  coincide con el contacto; lo canceló y volvió al dashboard sin abrir WhatsApp.
- **Contacto faltante**: en `MOCK309`, el borrador de salida mostró el aviso
  «El ingreso no tiene un teléfono utilizable» y el campo de teléfono vacío.
  El usuario canceló y volvió al dashboard; no se abrió WhatsApp.
- **Imprimir ticket desde la UI**: el usuario compartió el aviso de solicitud a
  Microsoft Print to PDF para el turno `MOCK-104`. En el directorio de esta
  ejecución del harness se encontraron dos archivos
  `mock-entry-104-*.pdf`, ambos con firma `%PDF` y 163,469 bytes; el log local
  registra dos eventos `synthetic-pdf-printed turn=104`. La salida fue solo PDF
  sintético, sin papel. No repetir la acción; el aviso de la aplicación no
  confirma por sí solo la salida física.
- **Segundo intento de Salida vehículo**: un clic automatizado sobre el turno
  `MOCK-205` no se pudo despachar de forma segura y la captura de UIA se bloqueó.
  El usuario confirmó que permanecía en el dashboard. No se abrió un formulario
  nuevo ni se intentó registrar un pago; el enrutamiento de pago ya se había
  verificado manualmente para `MOCK-104`.
- **Cancelar Actualizar entrada**: el usuario cambió la marca de `MOCK123` /
  turno `104` en el formulario y canceló. Al volver a abrirlo, la marca seguía
  como `SEDAN SINTETICO`, por lo que el valor no guardado no persistió.
- **Guardar Actualizar entrada**: el usuario guardó la marca `SEDAN PRUEBA` en
  `MOCK123` / turno `104` y confirmó que la ficha muestra el cambio. También
  confirmó que la segunda tarjeta `MOCK123` / turno `205` conserva
  `HATCHBACK SINTETICO`, sin cambios.
- **Abrir Cambiar operario en turno sin asignar**: el usuario abrió directamente
  el selector para `MOCK-205` / `MOCK123`, cliente ficticio B. El formulario
  lista los dos operarios sintéticos antes de confirmar la asignación.
- **Asignar operario**: el usuario asignó `Operario Ficticio Dos` al turno
  `MOCK-205` y confirmó que la ficha cambió; el turno `MOCK-104` conservó
  `Operario Ficticio Uno`. La asignación fue aceptada por el mock local.
- **Aceptación manual**: T005, T009 y T013 completadas con datos sintéticos:
  fichas, edición guardada/cancelada, asignación, enrutamiento y cancelación de
  pago, recibo asociado al turno, borradores de ingreso/salida, contacto
  faltante y cancelación. La falla del launcher se probó offline con un
  launcher simulado; no se abrió WhatsApp real. T014 y T020 completadas con los
  escenarios documentados en el harness local. No se registró pago ni se
  imprimió en papel.
- **Alcance WhatsApp**: el borrador editable se revisa antes de que el usuario
  pulse **Abrir WhatsApp**. La aplicación abre un enlace `wa.me` con el texto
  prellenado; no invoca notificación automática, no pulsa Enviar y no afirma
  entrega. La construcción/codificación del enlace se validó offline con un
  número sintético; el enlace no se abrió y el envío no se probó.
- **Verificación offline posterior**: `dotnet run --project
  .\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj
  --configuration Release` desde `D:\WorkGitHub\CarWash` terminó correctamente
  con `Passed 296 production dispatch seam checks.` Incluye el resultado del
  launcher reemplazable sin abrir aplicaciones externas. Windows PowerShell
  5.1 leyó `fixtures.json` con `-Encoding UTF8` y confirmó `Automóvil` tanto
  para el tipo de vehículo como para los turnos. La observación visual del
  dashboard local confirmó que `Automóvil` aparece correctamente en las dos
  fichas visibles.
- **Aceptación manual del rediseño (2026-11-27)**: tras iniciar el harness con
  `.\TestSupport\DashboardAcceptance\Start-LocalMockAcceptance.ps1 -Scenario
  PrintFailure`, el usuario confirmó que las pruebas del rediseño y del flujo
  de nuevo ingreso funcionan. La primera captura compartida muestra los tres
  indicadores blancos, ausencia de tarjetas amarillas, **Nuevo registro** en
  la parte superior, dos columnas de fichas y las seis acciones visibles en
  cada ficha. La segunda captura muestra el formulario existente abierto como
  modal encima del dashboard. El usuario confirmó además el resultado esperado
  al probar cancelación/guardado con datos del harness; el escenario
  `PrintFailure` evita invocar la impresora. Las capturas demuestran el layout
  de escritorio y la apertura modal; resize y resultado de guardado/cancelación
  se registran como aceptación manual reportada por el usuario. T028, T031 y
  T032 completadas.
- **Tarjetas verticales solicitadas (2026-11-27)**: tras recibir la referencia
  inicial nuevamente, se cambiaron las fichas a orientación vertical, con seis
  botones apilados a todo el ancho y ancho mínimo de 280 px para favorecer
  cuatro columnas cuando el viewport lo permita. El build x64 Debug terminó
  con código 0 y `CarWash.ActionRouting.Tests` pasó con `Passed 296 production
  dispatch seam checks.` La evidencia visual anterior corresponde al diseño
  horizontal y no valida esta nueva presentación. T036 queda pendiente de
  aceptación visual manual en el harness local.
- **Ajuste de texto en ficha angosta (2026-11-27)**: la captura del usuario
  confirmó la orientación vertical y los seis botones, pero mostró truncado el
  tipo de vehículo después de una marca larga. Se separó marca y tipo en dos
  líneas dentro de la misma ficha. La recompilación x64 Debug terminó con
  código 0 y `CarWash.ActionRouting.Tests` volvió a pasar las 296 comprobaciones.
  Falta reiniciar el harness para confirmar que ambos renglones quedan visibles;
  T036 sigue pendiente.
- **Cancelación de servicio anterior (2026-11-27)**: se probó la versión que
  permitía cancelar un servicio individual. Esta aceptación y sus resultados
  quedaron supersedidos por la aclaración posterior del usuario: cancelar
  desde la tarjeta debe cancelar el turno completo.
- **Pruebas API enfocadas**: `dotnet test
  D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --filter
  "FullyQualifiedName~TurnoServicioCancellationTests"` terminó con 5 pruebas
  superadas y 0 fallidas. Cubre pago marcado y movimientos existentes, último
  servicio, duplicado, auditoría de edición, valores recalculados, página del
  historial y ausencia de cambios en movimientos de caja.
- **Enrutamiento de escritorio**: `dotnet run --project
  D:\WorkGitHub\CarWash\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj
  --configuration Release` terminó con 345 comprobaciones superadas, incluidas
  las siete acciones y la regla de operario válido para la salida.
- **Build x64 final**: MSBuild Debug|x64 terminó con código 0. No hubo errores;
  permanecen advertencias de nulabilidad/análisis preexistentes en otros
  archivos del proyecto.
- **Mock local**: el parser de PowerShell y la prueba HTTP loopback verificaron
  proyección de servicios activos, cancelación, actualización del historial y
  rechazo del último servicio. No se conectó a la API de producción ni a datos
  reales.
- **Prueba manual del usuario (2026-11-27)**: confirmó que asignar operario
  habilita **Salida vehículo** y compartió evidencia del dashboard con las
  siete acciones visibles. La cancelación no pasó: el popup reportó que la
  respuesta no contenía IDs de vínculo y el indicador no pudo leer el historial.
  Esa ejecución usaba una instancia anterior del mock; se cerró y reinició el
  harness para probar la copia actualizada.
- **Aceptación manual de cancelación de servicio (2026-11-27)**: el usuario
  confirmó la cancelación del vínculo `10400011`, el historial actualizado y
  el evento `synthetic-service-cancelled-no-cash-write`. Esta evidencia verifica
  que el mock no escribió en caja, pero no verifica la nueva cancelación del
  turno completo. La prueba de turno completo queda pendiente en T052.
- **Edición de entrada protegida**: `ActualizarEnProceso` mantiene el filtro
  `CajaLegacyWrite` y su respuesta HTTP 409 para clientes legacy. Se probó
  directamente la lógica interna de auditoría/pago; no se quitó esa protección
  ni se habilitó un nuevo escritor financiero.

El proyecto `CarWash.ActionRouting.Tests` cubre regresiones de enrutamiento,
pero no sustituye la aceptación manual de la UI ni los escenarios aislados
descritos a continuación.

## Escenarios de aceptación

1. Preparar dos turnos aislados con la misma placa y datos diferentes. Abrir el
   dashboard y comprobar que las fichas se distinguen y que cada acción conserva
   el turno seleccionado.
2. Desde cada ficha, abrir **Salida vehículo**. Verificar que se abre el flujo
   de pago existente para ese turno. Cancelar la operación y confirmar que no se
   registra un pago.
3. Abrir **Actualizar entrada**, editar un campo permitido del turno/servicio,
   guardar y comprobar el cambio en la ficha correcta. Repetir y cancelar; no
   debe aparecer un cambio no confirmado ni un turno adicional.
4. Abrir **Cambiar operario**, asignar/reasignar en el flujo existente y
   comprobar que la ficha muestra el operario confirmado.
5. Abrir **Imprimir ticket** solo con servidor e impresora de prueba
   configurados; comprobar que el trabajo corresponde al turno seleccionado.
   La acción existente solicita impresión directamente, no ofrece vista previa;
   no probar con impresora real ni producir papel.
6. Abrir **Mensaje de ingreso** y revisar que el texto y destinatario
   corresponden al turno elegido. Revisar/cancelar; no abrir WhatsApp durante la
   aceptación ni enviar mensajes reales.
7. Abrir **Mensaje de salida**, revisar que informa que el vehículo está listo y
   corresponde al contacto/placa seleccionados. Cancelar; no abrir WhatsApp ni
   cambiar pago o estado del turno ni afirmar que hubo entrega.
8. Repetir con teléfono vacío, datos opcionales ausentes, lista vacía, fallo al
   abrir un formulario y fallo de impresión/mensajería. Confirmar mensajes
   explícitos y que ninguna operación fallida se presenta como exitosa.
9. Confirmar visualmente que la línea **Valor** queda por encima y separada de
   los botones; revisar que las seis acciones no tapen ni recorten ningún dato.
   Validación confirmada por el usuario el 2026-11-27: **Valor: $18.000** queda
   completo sobre las dos filas de acciones y no se superpone con los botones.
10. Abrir el dashboard a resolución de escritorio: confirmar que las fichas
    usan el ancho y alto disponibles, no aparece el formulario de ingreso fijo,
    no aparecen las tarjetas amarillas por operario y se conservan los tres
    indicadores blancos. Las fichas deben ser verticales y angostas, con cuatro
    columnas cuando el ancho lo permita.
11. Confirmar que **Nuevo registro** abre el formulario existente como modal.
    Cancelarlo y verificar que no aparece un ingreso; volver a abrirlo, guardar
    un vehículo de prueba y verificar que el modal se cierra y la nueva ficha
    aparece en el dashboard.
12. Redimensionar la ventana: confirmar que las fichas aumentan/disminuyen de
    ancho dentro del formato angosto, que las siete acciones están apiladas en
    una columna y que se reduce el número de columnas en ventanas estrechas sin
    recortar campos ni botones.

## Prueba de usabilidad SC-005

Realizar con un participante desde el dashboard del harness local y datos
sintéticos. Antes de iniciar el cronómetro, dar una consigna concreta para una
acción de ficha que no tenga efectos externos, como revisar y cancelar el
borrador del mensaje de salida. No dar indicaciones una vez iniciado el tiempo.
Registrar aquí la consigna, la acción, el tiempo transcurrido, si necesitó ayuda
y el resultado; el criterio pasa si completa la acción sin ayuda en menos de 30
segundos. No abrir WhatsApp, registrar pagos ni imprimir en papel.

**Resultado 2026-11-27**: un participante (el usuario solicitante, ya
familiarizado previamente con el dashboard) preparó el mensaje de salida de
`MOCK123` / turno `MOCK-104`, confirmó que el borrador era correcto y lo canceló.
Reportó 15,22 segundos en cronómetro propio y ninguna ayuda durante la prueba.
No abrió WhatsApp. Resultado para SC-005: PASS según el criterio de una persona.

**Búsqueda sin coincidencias 2026-11-27**: al buscar `MOCK999`, el contador
mostró 0 y no aparecieron fichas; al limpiar el filtro volvieron las tres.
Esto verifica el filtro vacío del dashboard, pero no simula que la API devuelva
una lista vacía ni un error de consulta.

**Modo EmptyVehicleList 2026-11-27**: la interfaz mostró “No hay vehículos en
proceso” y no presentó fichas. Los indicadores de operarios permanecieron en su
área separada; no se mostraron como fichas de vehículos.

**Modos de fallo en UI 2026-11-27**:

- `ActionLoadFailure`: el usuario confirmó que **Actualizar entrada** en el
  turno 104 mostró el error, dejó **Guardar** deshabilitado y se canceló sin
  cambios.
- `PrintFailure`: el usuario confirmó el error en **Imprimir ticket** para el
  turno 104; el mock respondió antes de invocar la impresora y no se generó PDF.
- **Salida vehículo en placa duplicada**: el usuario abrió la tarjeta del
  turno 205 / cliente ficticio B, verificó que el formulario correspondía a ese
  turno y canceló sin registrar un pago.
- **Desplazamiento**: el usuario confirmó que la tarjeta `MOCK309` queda
  completa y expone las seis acciones al desplazarse por la lista.

## Verificación móvil

No hay cambios móviles planificados para este alcance. La regresión de
`CarWash.Mobile` no es una validación de la UI de escritorio ni sustituye los
escenarios anteriores.

## Cancelación e historial de turnos

Validar la API y el cliente solo con una base SQLite aislada y turnos/servicios
sintéticos. No apuntar el cliente ni las pruebas a una base de producción.

Desde PowerShell, compilar y ejecutar las pruebas enfocadas del API:

```powershell
dotnet build D:\WorkGitHub\CarWashApi\Carwash.API.csproj
dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --filter "FullyQualifiedName~TurnoServicioCancellation"
dotnet run --project D:\WorkGitHub\CarWash\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj --configuration Release
```

Los casos automatizados deben cubrir, como mínimo:

1. En un turno con varios servicios, cancelar el turno inactiva todos los
   vínculos activos, guarda un único evento de turno, condona el saldo pendiente
   y no modifica turnos pagados ni movimientos de caja.
2. Lo anterior también funciona si el turno tiene pagos parciales o completos;
   los pagos existentes se conservan y no se crean devoluciones.
3. Turnos finalizados sin pago completo, con nómina pagada o con factura emitida
   conservan los bloqueos; un turno totalmente pagado puede cancelarse si no
   tiene factura ni nómina pagada.
4. Una repetición no duplica el evento; el turno cancelado no aparece en las
   listas activas ni puede recibir pagos posteriores.
5. La retirada de servicios por `PUT /api/Turnos/{id}/EnProceso` conserva su
   auditoría por servicio, sin incrementar el historial de turnos cancelados.
6. El historial y su paginación cuentan un evento por turno e incluyen sus
   servicios, el saldo condonado y la fecha/hora local.
7. La ficha deshabilita **Salida vehículo** si `idOperario` es nulo o inválido
   y solo la habilita después de una asignación confirmada.

En aceptación manual aislada, verificar que **Cancelar turno** muestra los
servicios y exige una observación no vacía, la guarda en el historial, permite
cancelar un turno con pagos sin reembolso, elimina su tarjeta, incrementa el
historial en uno y muestra el saldo condonado. Comparar antes y después los
movimientos de caja y pagos para comprobar que permanecen idénticos. El
harness usa datos sintéticos y un mock loopback, por lo que la persistencia se
verifica en las pruebas SQLite aisladas del API. Nunca conectar el harness con
servicios externos.

**Verificación de cancelación por turno (2026-11-27)**:

- `dotnet test ..\CarWashApi.Tests\Carwash.API.Tests.csproj --filter
  FullyQualifiedName~TurnoServicioCancellationTests --no-restore`: 5 pruebas
  aprobadas, incluida la observación obligatoria.
- `dotnet run --project ..\CarWash\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj
  --no-restore`: 345 verificaciones aprobadas.
- `MSBuild.exe ..\CarWash\CarWash.csproj /t:Build /p:Configuration=Debug
  /p:Platform=x64`: compilación correcta. `dotnet build` con SDK 10 no funcionó
  por MSB3822/MSB3823 al generar recursos WinForms; se usó MSBuild disponible.
- El parser de PowerShell aceptó `MockApi.ps1`. La prueba aislada del mock
  confirmó IDs de vínculo, rechazo de observación vacía, cancelación válida,
  observación y snapshot completo en el historial, y ausencia del texto de
  observación en el log.
- Tras detener el proceso anterior, el usuario inició la API con el perfil
  `wifi`. Se verificó el listener `0.0.0.0:5197` (PID 25272) y Swagger respondió
  HTTP 200.
- Aceptación manual del mock completada para el turno 104: la tarjeta
  desapareció, el historial mostró la observación y ambos servicios, y el log
  registró `synthetic-turn-cancelled-no-cash-write` con
  `services=2;waivedBalance=18000;observationLength=29`.
- Revisión visual de T036 completada por el usuario el 2026-11-28: las capturas
  confirman cuatro fichas verticales por fila a resolución de escritorio y tres
  por fila a resolución reducida; las siete acciones permanecen visibles y el
  desplazamiento vertical permite llegar a la ficha restante sin recorte.

**Corrección de métricas después de cancelar un turno (2026-12-09)**:

- `DashboardOperadores` excluye los turnos presentes en `TurnoCancelaciones`,
  igual que la consulta de fichas de vehículos en proceso. Así, una asignación
  antigua de un turno cancelado no aumenta el indicador ni el promedio.
- `dotnet build C:\Work\CarWashApi\Carwash.API.csproj --no-restore --verbosity minimal`:
  compilación correcta, 0 errores y 71 advertencias.
- No se ejecutó una prueba API enfocada: el proyecto `C:\Work\CarWashApi.Tests`
  no existe en el entorno actual. No se consultó ni modificó la base de datos
  de producción.
