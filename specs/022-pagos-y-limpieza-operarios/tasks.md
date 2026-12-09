# Tareas: Administración de pagos y limpieza de operarios

## Pruebas y contratos

- [X] T001 Agregar pruebas API para autorización administrativa, creación de categorías permitidas, rechazo de duplicados y rechazo de nombres desconocidos.
- [X] T002 Agregar pruebas de regresión de escritorio para alta/refresco de formas de pago y limpieza de todos los campos de operario después de guardar.

## Implementación

- [X] T003 Agregar el contrato y servicio API para listar y crear exclusivamente categorías de pago estándar faltantes, preservando `GetAll`.
- [X] T004 Crear cliente y formulario WinForms de formas de pago, con acceso protegido bajo Sistema y sin acciones de edición o eliminación.
- [X] T005 Ajustar el guardado de operarios para refrescar el catálogo y limpiar la selección, campos y comisiones solo después de confirmar el guardado.

## Validación

- [X] T006 Ejecutar pruebas dirigidas, compilación del API y compilación del escritorio; registrar explícitamente cualquier bloqueo.

## Evidencia de validación

- `dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --filter "FullyQualifiedName~FormaPagoAdministracionTests|FullyQualifiedName~SourceReadIsCoherentDoesNotWriteAndResolvesCreditByCatalogue"`: 8 pruebas aprobadas.
- `dotnet build D:\WorkGitHub\CarWash\CarWash.csproj -p:Configuration=Debug -p:Platform=x64`: compilación correcta, 0 errores y 126 advertencias existentes.
- `dotnet run --project D:\WorkGitHub\CarWash\TestSupport\Ingreso.Tests\Ingreso.Tests.csproj -- --admin-forms-only`: pruebas de regresión de formularios aprobadas.
