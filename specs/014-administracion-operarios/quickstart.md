# Validacion: Administracion de operarios y comisiones semanales

## Evidencia

- API:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashApiCommissionBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWashApi\Carwash.API.csproj --no-restore --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta, 70 advertencias y 0 errores.
- Pruebas API enfocadas:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashOperariosApiTests'
  dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --no-restore --configuration Release --filter FullyQualifiedName~OperariosAdministracionTests -p:OutputPath="$out\" -p:DefaultItemExcludesInProjectFolder=RetiroVehiculosTests.cs
  ```
  - Resultado: 11 pruebas aprobadas, 0 fallidas (incluye orden del catalogo, normalizacion de nombres/correo y actualizacion de un operario sin comisiones).
  - Se excluyo `RetiroVehiculosTests.cs` porque el archivo tenia errores sintacticos preexistentes (CS1001/CS1002); no se modifico.
- Escritorio:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashDesktopCommissionBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWash\CarWash.csproj --no-restore --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta y 0 errores.
- La prueba de migracion SQLite confirma que se eliminan `FechaInicio` y
  `FechaFin`, que se conserva por operario/dia la fila con el mayor
  `IdOperarioComision` y que las reglas restantes se leen correctamente.
- La prueba de regresion establece `Operarios.UltimaAsignacion` como texto
  vacio y confirma que el catalogo se carga tratandolo como nulo.
- La base activa se inspecciono en modo solo lectura: ya tiene el esquema nuevo
  de comisiones y se encontro un valor vacio heredado en `UltimaAsignacion`.
  El convertidor nullable ahora tolera ese valor.
- `git diff --check` en los repositorios afectados: correcto.

## Migracion de bases existentes

- Al iniciar, la API aplica dentro de una transaccion la consolidacion por
  operario/dia, elimina las columnas de fecha y crea un indice unico para ese
  par de campos.
- Al inicializar la base local del escritorio se aplica la misma consolidacion
  y eliminacion de columnas.
- La migracion se valido en una base SQLite en memoria; no se ejecuto contra la
  base de datos real. Realice una copia de seguridad antes de reiniciar la API
  y abrir el escritorio con esta version. La nomina conserva el porcentaje
  guardado por turno; solo repara los valores heredados en cero con la regla
  valida del dia en que ingreso el servicio.

## Liquidacion de nomina

- La tabla global `ConfiguracionNomina` inicia con el ajuste por inasistencia
  habilitado y una tasa fija de 35%. El formulario permite guardar el estado y
  el porcentaje; al deshabilitarlo se ignoran las faltas injustificadas.
  Si se cambia la configuración y se pulsa Calcular, se guarda antes de
  consultar los turnos.
- Se liquidan servicios no pagados usando `ValorBaseComision` y el snapshot de
  `Turnos.PorcentajeComision`. Con el ajuste activo, una falta no autorizada
  (`Asistio=0` y `Autorizado=0`) aplica la tasa fija a los turnos pendientes de
  esa semana lunes-domingo. Tambien aplica si falta el registro de asistencia
  de cualquiera de los siete dias de la semana. Una asistencia o ausencia
  autorizada conserva la tasa del turno solo si los siete dias tienen registro
  y no hay faltas injustificadas. El porcentaje fijo prevalece sobre la tasa
  normal y festiva; los festivos usan el 40% si no se activa el ajuste fijo.
- La tabla muestra el porcentaje efectivo ponderado por operario, calculado
  como `comision total / base comision total * 100`, para resumir tasas que
  pueden variar entre turnos.
- La tabla ajusta cada columna al ancho de su contenido. Validacion de esta
  actualizacion: compilacion de escritorio correcta (0 errores, 125
  advertencias preexistentes) y `git diff --check` correcto. No se hizo una
  validacion visual contra la base real.
- Al confirmar, la misma transaccion inserta la liquidacion y cambia
  `PagadoNomina` solo para los IDs que componen ese calculo.
- La API puede guardar fechas SQLite como texto ISO y el escritorio puede
  conservar filas heredadas como ticks. Los filtros locales de turnos,
  asistencias, festivos y vales normalizan ambos formatos antes de comparar
  fechas.
- El aviso de que no había pendientes se reprodujo porque el filtro "todos los
  operarios" convertía cada fecha como ticks, aunque las fechas actuales de
  `Turnos` están guardadas como texto ISO. El filtro ahora admite ambos
  formatos; la compilación de escritorio terminó correctamente y la consulta
  se verificó en modo de solo lectura contra el rango seleccionado.

## Casos cubiertos

- Creacion con una regla por cada dia, edicion de una comision e inactivacion
  logica del operario.
- Rechazo de dia faltante, dias duplicados y porcentajes fuera de rango sin
  escrituras parciales.
- Resolucion de comision solamente por dia de semana.
- Migracion fisica de columnas y consolidacion de reglas duplicadas.
- Lectura del catalogo cuando hay fechas nullable heredadas vacias.
- Orden del catalogo: activos primero y cada grupo alfabetico por apellido y
  nombres.
- Normalizacion de nombres, apellidos y correo al crear y actualizar operarios.
- El panel de acciones del formulario se ajusta a los botones Guardar y Cerrar;
  la compilacion del escritorio confirma el cambio. No se hizo una prueba
  visual manual de la ventana.
- Completar en el formulario las comisiones semanales faltantes de un operario
  existente y guardar las reglas nuevas mediante la API.
- Verificacion de la politica Administrador en las rutas de administracion.

## Validacion de liquidacion de nomina

- El escritorio conserva `DetalleJson` al confirmar cada liquidacion y migra
  la columna en bases locales existentes. El historial filtra por interseccion
  del rango seleccionado y por operario opcional; registros previos sin
  snapshot muestran solo datos persistidos e identifican el detalle y nombre
  historico no disponibles.
- La impresion de nomina incluye los snapshots guardados; la impresion de
  cierres requiere cargar primero la version y reproduce su snapshot persistido.
  Ambas usan el dialogo estandar de impresion de Windows.
- Validacion de compilacion:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashHistoryPrintBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWash\CarWash.csproj --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta, 0 errores y 124 advertencias del proyecto.
    No hay pruebas de escritorio especificas para consulta/impresion de nomina;
    no se abrio la base operativa ni se envio un trabajo a una impresora.

- API:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashPayrollApiBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWashApi\Carwash.API.csproj --no-restore --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta, 0 errores. Se mantienen advertencias preexistentes.
- Pruebas API enfocadas:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashPayrollFocusedTests'
  dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --no-restore --configuration Release --filter "FullyQualifiedName~PendientesNomina|FullyQualifiedName~Us1ReloadedBalanceAndOperatorChangeUseServerRulesAndCajaRevision" -p:OutputPath="$out\" -p:DefaultItemExcludesInProjectFolder=RetiroVehiculosTests.cs
  ```
  - Resultado: 4 pruebas aprobadas, 0 fallidas. Incluye snapshot de porcentaje,
    reparacion de tasa heredada por dia del servicio, rechazo cuando falta una
    regla valida y asignacion que difiere del dia actual.
- Escritorio:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashPayrollDesktopBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWash\CarWash.csproj --no-restore --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta, 0 errores. Se mantienen advertencias
    preexistentes.
- `git diff --check` en los archivos modificados por esta funcionalidad:
  correcto. No se hizo una prueba visual manual del formulario.
- Correccion de `NullReferenceException` en `FormateaDatagrid`: `IdTurnos` es
  una lista interna y puede no tener una columna autogenerada; el formulario
  solo la oculta cuando existe. La compilacion final del escritorio termino
  correctamente.
- El formulario de vales carga los operarios antes de consultar la caja. Si no
  hay jornada abierta, muestra un aviso al abrirse y al pulsar Guardar; no
  permite confirmar el vale hasta que exista una caja abierta.
- El formulario de asistencia requiere un operario seleccionado. La API
  rechaza `idOperario <= 0` sin insertar una fila; los errores de transporte o
  respuestas invalidas no se presentan como un guardado exitoso.

## Validacion de registro de asistencia

- Pruebas API enfocadas:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashAttendanceFocusedTests'
  dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --no-restore --configuration Release --filter "FullyQualifiedName~AsistenciaOperarioTests" -p:OutputPath="$out\" -p:DefaultItemExcludesInProjectFolder=RetiroVehiculosTests.cs
  ```
  - Resultado: 2 pruebas aprobadas, 0 fallidas. Verifica el rechazo de un
    operario inválido y la persistencia cuando el operario es válido.
- Escritorio:
  ```powershell
  $out = Join-Path $env:TEMP 'CarWashAttendanceDesktopBuild'
  $obj = Join-Path $out 'obj'
  dotnet build D:\WorkGitHub\CarWash\CarWash.csproj --no-restore --configuration Release -p:OutputPath="$out\" -p:IntermediateOutputPath="$obj\"
  ```
  - Resultado: compilacion correcta, 0 errores y 124 advertencias.
- `git diff --check` en los archivos afectados: correcto. No se hizo una
  prueba visual manual del formulario.
