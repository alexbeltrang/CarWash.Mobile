# Research: Mensajes parametrizados y recordatorio de recogida

## Decisiones

### Persistencia central en SQLite mediante el patrón existente de la API

- **Decisión**: Agregar una entidad y `DbSet` para las plantillas en
  `AppDbContext`, y crear tabla/índice con SQL idempotente en el inicializador
  SQLite existente. Insertar las tres plantillas iniciales solo cuando falten.
- **Rationale**: Tanto WinForms como Android necesitan leer la misma
  configuración. La API ya registra `AppDbContext` y crea varias tablas de
  notificaciones con SQL `CREATE TABLE IF NOT EXISTS` durante el inicio.
- **Alternativas consideradas**: guardar cadenas en los recursos Android o en
  configuración local de cada cliente; descartadas porque separarían las
  versiones y no permitirían que el administrador cambie el siguiente borrador
  sin actualizar clientes.
- **Evidencia**: `CarWashApi/Program.cs:60-74`,
  `CarWashApi/Program.cs:75-112`,
  `CarWashApi/Context/AppDbContext.cs:11-50`.

### Lectura autenticada y escritura administrativa

- **Decisión**: La API permite a sesiones autenticadas leer plantillas activas;
  la lectura administrativa incluye también inactivas, y toda actualización
  requiere autorización de administrador. WinForms mantiene su control de menú
  administrativo y la API es la autoridad para escrituras.
- **Rationale**: Android debe consumir la misma plantilla aunque la sesión
  corresponda a un usuario operativo. La especificación requiere proteger la
  edición, no restringir el uso del borrador a administradores.
- **Alternativas consideradas**: hacer admin-only toda lectura, lo que impediría
  el caso de uso móvil para perfiles no administrativos; o confiar únicamente
  en ocultar el menú de escritorio, lo que no protegería el endpoint.
- **Evidencia**: autenticación y política administrativa en
  `CarWashApi/Controllers/EmpresaController.cs:11-27`; políticas en
  `CarWashApi/Controllers/ServiciosController.cs:44-76`;
  permiso local en `CarWash/Presentacion/Principal/FrmPrincipal.cs:15-62`.

### Tres tipos estables; semilla no destructiva

- **Decisión**: Usar códigos fijos `INGRESO`, `VEHICULO_LISTO` y
  `RECORDATORIO_FIN_JORNADA`, con unicidad por código. No permitir crear o
  borrar tipos arbitrarios en el formulario. La inicialización añade valores
  por defecto solo para códigos inexistentes.
- **Rationale**: Los tres usos son definidos por la funcionalidad y cada uno
  tiene datos disponibles y reglas de validación distintas. La inserción
  condicional permite desplegar en una base existente sin revertir cambios
  administrativos.
- **Alternativas consideradas**: un sistema genérico de notificaciones con
  tipos dinámicos, descartado por no ser necesario y por ampliar el contrato.

### Contrato explícito de marcadores y validación en ambos clientes

- **Decisión**: Definir una lista común de marcadores en el contrato de API.
  Validar al guardar que el mensaje no incluya marcadores desconocidos y que
  cada tipo conserve sus datos funcionales obligatorios; antes de abrir
  WhatsApp, cada cliente verifica que todos los marcadores incluidos tengan
  dato y que ninguno permanezca en el resultado.
- **Rationale**: El cuerpo debe incluir datos del turno disponibles localmente
  y ningún borrador puede mostrar marcadores sin resolver. Android ya conserva
  un snapshot confirmado con cliente, vehículo, servicios y total;
  WinForms ya construye borradores manuales desde el dashboard y recibo.
- **Alternativas consideradas**: sustitución ciega de cadenas, descartada por
  permitir marcadores visibles; renderizado central completo por turno,
  descartado para esta fase porque agrega al API un flujo de generación de
  borradores que no existe y duplicaría la carga de datos ya disponible en los
  clientes.
- **Evidencia**: `CarWash/Presentacion/Principal/FrmDashboard.cs:316-393`;
  `CarWash.Mobile/app/src/main/java/com/carwash/mobile/ingreso/IngresoViewModel.kt:447-465`;
  `CarWash.Mobile/app/src/main/java/com/carwash/mobile/ingreso/IngresoScreen.kt:666-681`.

### Borrador manual separado de las notificaciones automáticas

- **Decisión**: Reutilizar la vista existente de confirmación de WhatsApp; no
  invocar el endpoint automático de WhatsApp desde estos flujos. El recordatorio
  se agrega como acción explícita sobre el vehículo seleccionado y solo si
  continúa pendiente.
- **Rationale**: La especificación deja fuera los envíos automáticos y el
  recordatorio masivo. La acción existente abre `wa.me` para revisión manual.
- **Alternativas consideradas**: programar una tarea de cierre o usar
  WhatsApp Business automático, descartadas explícitamente por alcance.
- **Evidencia**: `CarWash/Presentacion/Operacion/FrmMensajeWhatsApp.cs:65`;
  `CarWash/Presentacion/Principal/DashboardActionRouting.cs:7-15, 98-125`.

### Pruebas aisladas con herramientas existentes

- **Decisión**: Probar API/schema contra SQLite temporal y sin clientes reales;
  agregar casos Kotlin con MockWebServer y ViewModel; extender el arnés de
  despacho WinForms para la nueva acción y validar el renderizador sin lanzar
  aplicaciones externas.
- **Rationale**: Android ya tiene pruebas JUnit/MockWebServer y el escritorio
  usa un ejecutable de aserciones de enrutamiento. La API no tiene un proyecto
  C# de pruebas ni un framework de integración establecido; existe un script
  PowerShell que usa SQLite aislada como patrón de prueba.
- **Alternativas consideradas**: añadir una infraestructura de pruebas de API
  completa antes de esta funcionalidad; no se justifica hasta que los casos
  necesarios puedan probarse con los patrones ligeros existentes.
- **Evidencia**: `CarWash.Mobile/app/src/test/java/com/carwash/mobile/ingreso/IngresoRepositoryTest.kt:1-85`;
  `CarWash.Mobile/app/src/test/java/com/carwash/mobile/ingreso/IngresoViewModelTest.kt:591-617`;
  `CarWash/CarWash.ActionRouting.Tests/Program.cs:1-120`;
  `CarWashApi/Database/Repairs/Test-TurnoServiciosIdentity.ps1:1-40`.

## Resolución de incertidumbres

No quedan decisiones de producto pendientes. El mensaje de fin de jornada no
incorpora una hora fija, el disparador es manual y las plantillas solo afectan
los borradores manuales.
