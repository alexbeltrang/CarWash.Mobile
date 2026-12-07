# Implementation Plan: Cierre de caja sencillo y confiable

**Branch**: `main` (Git real) | **Date**: 2026-11-22 | **Spec**: [spec.md](spec.md)

**Input**: `specs/010-cierre-caja-confiable/spec.md`

**Note**: setup-plan devuelve BRANCH=`010-cierre-caja-confiable` como contexto
de caracteristica; `git branch --show-current` confirma `main`. No se crea rama.
El plan original produjo diseno. Implementacion autorizada posterior:
fases1..6/US4 completadas en aislamiento el2026-11-23; gates automaticos de
fase7 ejecutados el2026-11-24. T066/SC-002 manual completada en27637.10ms en
reanudacion atendida;69/69 tareas completas. No release autorizado.

## Entrega Local Instalada - 2026-11-25

Solicitud expresa de reintento recibida. Aislamiento corregido en defaultConfig
de copia TEMP y IDs reales de ambos APK verificados antes de conectar:
RetiroScreenTest5/5 PASS sin tocar paquete operativo. API publicada saneada y
bootstrap escritorio aprobados en copias sin cambios de snapshot. Tras liberar
usuario la conexion Letos, respaldo fresco/restauracion verificados y reemplazo
atomico de base por candidata limpia adaptada.14 maestros/22 secuencias/15TEXT
verificados en activacion, originales integros retenidos.

API instalada persistente como tarea SYSTEM/Highest al inicio Windows,
firewall Private/LocalSubnet/TCP5197, HTTP PC200/401 y hashes de instalados
verificados. Escritorio actualizado y arranque real aprobado sin alterar esquema
ni maestros. Android install -r, hash exacto y firstInstallTime conservado;
UI operativa autenticada observada. TCP celular aprobado; HTTP del helper ADB
no confirmado, no nuevo E2E/aceptacion financiera/impresion manual.
Incidente anterior no borrado del historial ni datos privados recuperados por
esta correccion. Evidencia/reversion/limites en quickstart.md.
No cambios de reglas/endpoints/contratos ni nuevo instalador/publicacion general.

## Antecedente: Entrega Con Candidata Limpia: Parada - 2026-11-25

Alcance de entrega autorizado en quickstart.md reanudado con token elevado.
Respaldo/restauracion y candidata adaptada aislada aprobados; builds y129 casos
API/probe,122 JVM y lint aprobados. Prueba conectada5/5 uso ID operativo por
orden incorrecto de configuracion Gradle; desinstalo app existente, incumpliendo
conservacion local. APK anterior reinstalado/abierto y hash verificado, no datos
locales recuperados. No activar ni seguir desplegando ante este incidente.
API anterior, escritorio y base PC no reemplazados; original/candidata/respaldo
verificados intactos. Resolver incidente y verificar ID final antes de reanudar.
No nuevas reglas/contratos ni cambios en69 tareas historicas. Evidencia completa
y limitaciones en quickstart.md; publicacion API no apta para distribucion.

## C1+T1 API Read Implementation - 2026-11-25

Instruccion posterior recibida bajo autorizacion independiente de quickstart.md.
Sin nueva ruta/dependencia/esquema: lectores publicos fuentes/resumen/saldo
admiten deuda CREDITO verificable con receptora realmente NULL; receptora no-NULL
invalida y COBRO siguen fallando. Deuda de otra jornada no se duplica.
LeerSaldoAsync conserva modo estricto predeterminado para comandos; cierre usa
LeerFuentesCoreAsync estricto explicitamente. PuedeCerrar conserva bloqueo previo
incluso si desaparece diagnostico de deuda sin receptora, sin nuevos permisos.

DTOs mantienen constructores/campos existentes y agregan propiedad init opcional
ConciliacionTotalFinal. Solo consultas la rellenan; omitida si null, para conservar
JSON de snapshots estrictos y lectura de contratos historicos sin ese miembro.
Declarado conserva cache; proyectado usa fuentes clasificadas validas. Diferencia
documental usa coeficientes BigInteger a escala comun (decimal checked puede
redondear al perder escala), emite texto exacto sin limitar a dos decimales.
Conteo desconocido=null, procedencia explicita; invalidos no se sustituyen por0.

30/30 casos C1/T1 sinteticos aprobados en root nuevo C1T1, incluidos negativos,
auth real, estado tipado/esquema/secuencias/cache/controles/auditoria/snapshots
inmutables tras lecturas y guardas estrictas de cierre/cobro. Compilacion API/tests
offline con artifacts/TEMP/TRX aislados y siete opt-ins false. Regresion sintetica
caja/reporte345/345 aprobada (incluye30 nuevos, no sumar doble),0 omisiones.
Evidencia en quickstart.md. Sin bases conservadas, ensayos P5/P6/T066, UI/clientes/
despliegue/instalacion/API operativa. Fase completada; no avanzar automaticamente.

## Summary

Un servicio de caja en la API concentra resumen derivado, escrituras financieras,
validacion de jornada, cierre, borrado fisico y reapertura administrativa. El
escritorio deja de sumar acumulados: consulta resumen coherente, ingresa efectivo
contado y motivo y confirma con revision/UUID. Conservar CajaDiaria para identidad
y apertura, agregar caja propia a cobros, control de revision, snapshots de cierre,
auditoria independiente y resultados de comandos. La revision historica nunca
usa Estado=true ni sustituye la caja operativa.

## Technical Context

**Language/Version**: C#/.NET Framework4.8.1 escritorio; C#/.NET9 API.

**Primary Dependencies**: WinForms Designer, Newtonsoft.Json/HttpClient,
EF Core/SQLite9.0.14 y Microsoft.Data.Sqlite. Reutilizar sesiones/policy existentes.
No nuevo ORM, bus, biblioteca UI ni mecanismo de autenticacion.

**Storage**: SQLite existente, schema aditivo y transaccional, nombres heredados
conservados. Decimal para calculo; dinero invariante en contratos/snapshots.
Datos anteriores invalidos/ambiguos se diagnostican, no se reparan silenciosamente.

**Testing**: xUnit2/VSTest net9.0, CarWashApiFactory/reloj/SQLite temporal,
DesktopCompatibilityTests y DesktopSessionProbe compilado. Regresion del ingreso
Android existente; mensajes e impresora fake, USB deshabilitado.

**Target Platform**: Escritorio Windows x64 y API Windows; Android API26+ solo
por compatibilidad de caja activa/registro, sin nueva pantalla de cierre.

**Project Type**: WinForms y ASP.NET Core en repositorios hermanos, documentos
de caracteristica en CarWash.Mobile.

**Performance Goals**: SC-002: revision/confirmacion <2min tras contar efectivo.
Objetivo tecnico resumen p95 <=2s con 10.000 movimientos en fixture local,
sin bloquear hilo UI; exactitud y atomicidad prevalecen sobre optimizacion.

**Constraints**: No datos ficticios en produccion, reparacion automatica,
catalogos nuevos, devoluciones reales, reglas fiscales, mensajes o impresion.
Borrado/correccion/reapertura admin en servidor, no solo menu. No habilitar cierre
si permanece un writer antiguo que salte las restricciones de estado/revision.

**Scale/Scope**: Una caja operativa por instalacion, jornadas historicas y varios
puestos concurrentes. Revision historica no crea otra caja operativa.

## Constitution Check

Phase7 executed checkpoint2026-11-24: versioned SQLite DDL matches additive
bootstrap on an empty guarded TEMP database, including no-op repetition/metadata.
SQL Server remains documentary only; no runtime/provider change. No mobile/API/
desktop production source changed; existing test files/fixture/probe reused.
API327/327, desktop x64 build/probe1/1, Android JVM122/122 plus APK/lint pass.
Lint18 warnings/0 errors are recorded, not repaired outside scope. Summary
HTTP p95=277.99ms with10.000 decimal movements; scripted UI268.41ms with native
tab/accessibility and nonblank normal/minimum captures. These are technical
results, not human SC-002 acceptance. STOP at T066: human cashier observation
still required in a separate isolated session. T068 artifacts track this block;
T069 documents release/backup/new authorization without performing them.

T066 retry2026-11-24: test-only manual opt-in/guarded fixture905; preflight+
probe compilation1/1 and x64 build exit0 pass. Interactive attempt timed out
after600s with no observation. User clarified absence during the test; this is
unattended, not a UI defect or measured human performance. Normal probe1/1
passes with manual mode disabled. STOP, T066 remains open; confirm immediate
cashier presence before any new session. No automatic relaunch or delivery.

Attended T066 retry2026-11-24 resolves that historical block: cashier presence
confirmed twice, including immediately before opening a new guarded TEMP
session. Preflight/probe compilation1/1, fresh x64 build exit0 and manual1/1
pass; human27637.10ms, displayed/persisted version1/count270/difference0,
one operation/audit and no external effects. Cashier reports no incidents;
confirmed capture reviewed. No production source change/optimization needed.
Prior performance/layout/accessibility evidence retained, not rerun. T066
complete,69/69; STOP without operational delivery. Evidence in quickstart.md.

Subsequent deployment authorization2026-11-24 ran only its separately approved
read-only diagnostic and WAL-consistent backup/isolated restore gate. Existing
operational source has28 movements and2 expenses with incomplete classification,
zero active cajas. STOP before coordinated client updates/API Wi-Fi startup;
no source changes, defaults, normalization or external effects. Implementation
remains69/69 complete; operational delivery blocked. See quickstart.md T069.

*Evaluado antes de Phase 0 y revalidado despues del diseno Phase 1.*

| Gate | Before research | After design |
| --- | --- | --- |
| I. Spec before functionality | PASS: spec010, 18FR/checklist16 | PASS: modelo/contratos cubren alcance, sin implementacion |
| II. Native simplicity | PASS: escritorio/API solicitados | PASS: sin UI movil nueva, ORM o proyecto de pruebas nuevo |
| III. Verifiable quality | PASS: escenarios definidos | PASS: matriz/comandos aislados, no declarar pruebas funcionales ejecutadas |
| IV. Privacy/security | PASS: sin acceso operativo | PASS: sesiones, auditoria minima y guardias temporales |
| V. Accessible experience | PASS: no cambio visual movil | PASS: Designer/controles nativos, errores/conteo legibles |
| Specified financial scope | PASS: FR-001..018 autorizan alcance | PASS: no devoluciones ni flujos fiscales nuevos |
| No automatic branch/deploy | PASS: main conservada | PASS: solo diseno; autorizacion nueva para despliegue/reparacion |

No violaciones injustificadas. Las reglas Android se aplican a Android, no
implican sustituir el escritorio solicitado por una aplicacion movil.

## Project Structure

### Documentation (this feature)

```text
specs/010-cierre-caja-confiable/
  spec.md
  plan.md
  research.md
  data-model.md
  contracts/caja.md
  quickstart.md
  checklists/requirements.md
  tasks.md                      fase posterior, NO creado por plan
```

### Source Code (repository root)

```text
../CarWash/
  Controladores/                CajaDiaria, TurnosMovimientos y gastos/vales
  DTOs/                         CajaContracts, comandos/resultados tipados
  Presentacion/Administracion/  FrmAperturaCaja, FrmCierreCaja + Designer/resx
  Presentacion/Consultas/       FrmConsultaMovimientosCaja, historico de cierres
  Presentacion/Operacion/       cobro/gastos/vales existentes
  Presentacion/Principal/       FrmPrincipal y Designer/permisos
  CarWash.csproj                registrar archivos nuevos explicitamente
../CarWashApi/
  Context/AppDbContext.cs       mapeos aditivos
  Modelos/                     control, snapshots, auditoria, comandos
  Services/                    CajaDiariaService y schema inicializador propuestos
  DTOs/                        resumen y comandos propuestos
  Controllers/                 CajaDiaria, Turnos, movimientos, gastos, vales
  Program.cs                   DI/schema aditivo
../CarWashApi.Tests/
  CajaDiariaTests.cs            suite propuesta
  Fixtures/CarWashApiFactory.cs y DesktopSessionProbe.cs
  DesktopCompatibilityTests.cs
app/src/main/                  ingreso movil: regresion de contrato
docs/database/                 sincronizar SQL SQLite y DDL SQLServer al implementar
```

**Structure Decision**: Mantener proyectos y propietarios actuales. Un servicio
transaccional de caja evita contabilidad repartida entre formularios; no agregar
repositorios genericos o event sourcing. Los nombres nuevos son propuestas, no
endpoints ya disponibles. El DDL SQLServer no habilita ese motor en la API.

## US4 Executed - 2026-11-23

T056-T063 completadas bajo autorizacion limitada a fase6. Se reutilizan
CajaDiariaTests, CarWashApiFactory, CarWashApiBridge y DesktopSessionProbe,
sin nuevos proyectos, dependencias, endpoints ni reglas de negocio.
43 casos adicionales con conexiones SQLite independientes, barreras de auditoria
y clientes fake verifican serializacion, integridad, UUID global, tokens y
resultados inciertos. Los controles existentes pasan; no se modifica fuente API
ni escritorio de produccion por esta fase. No se agregan mutex/reintentos ciegos.

Probe compilado ampliado con solicitudes retenidas,404 antes de commit,
cancelacion/Dispose y recuperacion por UUID; cierre/recierre conservan versiones
y un solo efecto/auditoria. Aserciones finales distinguen la caja sintetica US4
de US1-US3. Gate61/61 matriz+legacy y309/309 API; MSBuild x64 aislado y probe1/1
pasan. Evidencia y fallos de setup corregidos en quickstart.md. Sin datos ni
configuracion operativa, envios, impresion, ramas, commits o despliegue.
Fase7/T064-T069 pendiente; esta validacion no autoriza entrega operativa.

## Phase 0 - Research Completed

[research.md](research.md) resuelve R1..R12: movimientos/jornada, credito/medios,
borrado fisico, snapshots/revision, concurrencia, permisos, schema/legado,
dependencias, Android y pruebas. Verificacion directa descarta supuestos de
soft-delete, IDs fijos, relaciones nullable y cascada por caja de los informes.

## Phase 1 - Design

- [data-model.md](data-model.md): estado, asignacion, snapshots, auditoria,
  idempotencia, validaciones y evolucion aditiva del schema.
- [contracts/caja.md](contracts/caja.md): API/UI, permisos, contratos nuevos,
  rutas antiguas, diagnosticos y fronteras transaccionales.
- [quickstart.md](quickstart.md): escenarios y comandos de validacion aislada
  para FR-001..018 y SC-001..006, sin cuerpos de implementacion.

## Implementation Order And Release Gates

### Foundation Executed - 2026-11-23

T004-T016 completadas: entidades/mapeos, inicializador aditivo transaccional,
contratos tipados, servicio compartido no diferido, lector coherente y guardias
legacy. CarWashApiFactory incluye legado sintetico, guardia en conexiones
directas y fallos inyectados. Gate168/168 (62 caja,106 regresiones), sin omisiones.
Sin cambios de fuente Android/escritorio; sin probe ni gates UI nuevos.
No comandos publicos de US1, cierres nuevos ni efectos operativos. DDL versionado
SQLite/SQLServer permanece pendiente de T064, fuera de esta fase autorizada.

### US1 Executed - 2026-11-23

T017-T032 completadas con autorizacion independiente limitada a fase3.
CajaDiariaService implementa apertura, resumen derivado y cierre verificado
version1, cobros y salidas atomicas; saldo por turno y asignacion/liberacion
de operario preservan reglas existentes y revision. API expone solo estas
rutas US1 adicionales; guardias legacy siguen activas. Snapshot independiente
con responsable servidor, zona/fecha, conteo y diferencia firmada.

CajaContracts/CajaComandosClient del escritorio registrados explicitamente en
csproj; cinco formularios existentes migrados sin tocar App.config. Recuperacion
por UUID antes de reintento explicito, entradas congeladas ante incertidumbre,
refresco y nueva confirmacion ante STALE_SUMMARY, callbacks protegidos al Dispose.
Cierre con resumen de solo lectura y un conteo numerico; menus conservan roles.

Gate192/192 API (86 caja y106 regresiones), probe compilado1/1 y MSBuild x64
aislado pasan; diagnosticos sin errores. Capturas normales/minimas no vacias
con controles dentro de sus contenedores. No deployment/datos operativos.
Checkpoint de US1: US2/US3, matriz completa US4, DDL versionado, rendimiento10.000 y gates finales
siguen pendientes. Evidencia y comandos exactos en quickstart.md.

### US2 Executed - 2026-11-23

T033-T044 completadas bajo autorizacion limitada a fase4. Impacto coherente con
IDs de hijos, importes/medios, todas las cajas/revisiones/version vigente y hash;
movimientos paginados admin con limites50/200 y orden estable. Correccion de
cobro conserva caja/fecha y recalcula saldo/banderas; borrado fisico de cobro o
grafo de turno conserva auditoria/UUID y no elimina por caja u operario compartido.
Correccion de gasto/vale cambia importe/medio sin alterar datos de nomina.

Factura existente, nomina y relaciones no soportadas, notificaciones/trabajos
activos/inciertos y cajas cerradas bloquean. Facturacion conserva su transaccion
existente; retiro/servicios coordinan padre/estado dentro de la escritura.
AppDbContext revalida padres de hijos EF al guardar; SQL de enqueue/claim exige
padre existente. Claims externos se persisten antes de enviar, sin mantener una
transaccion durante I/O externo. ReceiptPrintWorker delega en el servicio protegido;
no necesita otro lock ni una segunda implementacion.

Cliente tipado y FrmConsultaMovimientosCaja/Designer reutilizados: preview,
seleccion explicita, motivo, confirmacion default No, UUID e inputs congelados
ante respuesta incierta; reconsulta antes de reintento. Recursos resx existentes
conservados, sin nueva pantalla/dependencia, App.config ni menus nuevos.

Gate245/245 API (111 caja,134 regresiones incluidas23 notificaciones),30/30 casos
US2 focales, MSBuild x64 salida0 y probe compilado1/1. Probe verifica seleccion
real, cancelacion, perdida tras commit, recuperacion, grafo/auditoria/filas ajenas
y capturas normal/minima no vacias con limites y revision visual. Evidencia en
quickstart.md; reconsulta del editor sin errores, incluidas las referencias de
RetiroVehiculosTests tras actualizar su analisis. No despliegue/datos operativos.
Checkpoint historico de fase4: T001-T044 completas,25 pendientes, sin iniciar
US3 ni gates US4 automaticamente. US3 fue autorizada despues, como se indica abajo.

### US3 Executed - 2026-11-23

T045-T055 completadas bajo autorizacion limitada a fase5. Listado de versiones
paginado50/200, rango inclusivo yyyy-MM-dd por fecha local de cierre y orden
fecha/caja/version descendentes. Detalle inmutable de cada snapshot; metadatos de
vigencia/revision derivados del control, sin consultar fuentes para recalcular
cierres. GET de legado no crea control ni snapshot.

Reapertura admin exige UUID, motivo, confirmacion, revision y version esperadas.
Estado permanece false y conserva el puntero anterior. Sin snapshot, captura
cifras declaradas no verificadas version1 sin fabricar conteo/autor/fecha UTC.
Recierre requiere EN_REVISION, token/conteo nuevos, agrega version siguiente
enlazada, motivo de revision y puntero atomicos; auditoria fallida revierte todo.
US2 admite correccion/borrado en cajas abiertas o en revision autorizada, validando
todas las jornadas afectadas; ninguna alta admite caja historica como receptora.

Cliente tipado y formularios existentes reutilizados con listado/seleccion de
version, etiqueta legado, responsable/diferencia/motivo y reapertura default No.
FrmCierreCaja recibe ID historico explicito en modo recierre y no consulta caja
activa en ese modo. Cerrar ventana conserva revision; entradas/UUID se retienen
ante respuesta incierta y se recupera resultado antes de reintento explicito.
Sin nuevos formularios, recursos resx, dependencias, cambios de menu o App.config.

Gate:21/21 casos US3,266/266 API (132 caja y134 regresiones), MSBuild x64 salida0
y probe compilado1/1. Incluye snapshots antes/despues de borrado fisico,
multijornada, legado, rollback, altas rechazadas y recuperacion de reapertura/
recierre por UUID. Capturas normal/minima con limites/pixeles y revision visual;
diagnosticos sin errores. Evidencia y comandos en quickstart.md.
T001-T055 completas,14 pendientes. No iniciar fase6, DDL, rendimiento ni release
automaticamente. Ninguna base operativa, servicio, impresora o Android modificado.

1. Schema/diagnostico y lector coherente con revision, snapshots/auditoria/UUID.
2. Servicio y todos los writers financieros: estado, sesion, atomicidad y
   dependencia fiscal. No cerrar mientras exista un bypass antiguo.
3. Close y flujo atomico de cobro/gastos/vales; retirar PUT acumulados del
   escritorio y conservar pregunta de factura despues de pago confirmado.
4. Correccion/borrado, historico/reapertura/recierre; carreras con facturas,
   hijos, jobs, puestos y cobros de un turno en diferentes jornadas.
5. Gate automatizado aislado: API/probe, MSBuild, schema/bootstrap y regresiones.
   Luego gate manual y despliegue coordinado con respaldo/autorizacion nueva.

**Stop conditions**: Fuente/jornada ambigua, dependencia externa en curso,
cliente financiero antiguo, violacion de estado/revision o fiscal/nomina no
protegida. Diagnosticar; no reparar silenciosamente ni forzar cierre.

## Plan De Normalizacion Y Despliegue (Propuesto)

Diagnostic2026-11-24 executed only against a verified backup COPY, Mode=ReadOnly,
unchanged backup/copy hashes; original not opened, no migration or API/client run.
All28 movements382..409 lack receiving caja/nature;27 parent turns exist with
origin31, dates within closed caja31.17 stored cash/9transfer/2credit mediums.
Expenses25/26 retain caja31 but lack outgoing medium/disbursement. These require
human-approved evidence, not default assignment. Turn398 split payments405/406
must both survive. All30 amounts are REAL in FLOAT columns; SourceMoney rejects
that storage. Five financial tables require a reviewed storage compatibility
design, not merely UPDATE of nullable fields or weakening the reader.
Two invoices have absent parents378/382; one terminal print/email each has absent
parent402. Keep documents/terminal records intact; no reconstruction/resend.

Proposed, unexecuted sequence:
1. Responsible operator fills/approves the30-row matrix with authentic evidence;
  unresolved caja/nature/expense/fiscal/timezone decisions stop progression.
2. Design lossless invariant decimal TEXT storage for all affected fields,
  preserving schema/IDs/relationships/history; table reconstruction is a separate
  explicitly approved migration, not additive bootstrap. FLOAT affinity would
  reconvert numeric strings to REAL; do not propose a superficial UPDATE.
3. Authorize a new-copy rehearsal with reviewed mapping/diff, transactional
  preconditions, second-run verification, integrity/references, exact decimals,
  unchanged other fields and current API/client fractional-write regressions.
  Existing isolated69/69 evidence is not this populated-schema verification.
4. Obtain new operational maintenance approval, coordinated versions, paused
  writes, fresh verified WAL backup/config/binaries and rollback plan.
5. Apply only reviewed migration/deploy API+all desktops+APK together; preserve
  Android data/signature, verify effective effects disabled and trusted Wi-Fi
  connectivity before resuming. No old writers, blind retries or real test writes.
6. On failure keep writes stopped and use coordinated rollback; no DB rollback
  after new writes without reconciliation. Retain evidence/backups.

Detailed findings, gates and exact next REVIEW-only command in quickstart.md.
No normalization, value approval, deployment or extra implementation phase ran.

### Diseno Detallado Decimal TEXT - 2026-11-24

Diseno solamente, sin bases abiertas, migrador o ensayo. Evidencia de fuente:
15 propiedades legacy decimal sin conversor explicito; dos campos de CajaCierre
ya convertidos a string. Propuesta: ValueConverter<decimal,string> invariante
por propiedad + HasColumnType(TEXT), conservando tipos CLR/JSON, nulabilidad,
reglas de comandos nuevos (hasta2 decimales) y precision historica verificable.
Migracion fisica separada, racional IEEE754 exacto para REAL convertible; no
round-trip a double como prueba, CAST/G17/tolerancia o correccion automatica.

Inventario y criterios completos en quickstart.md: CajaDiariaService propietario,
AppDbContext, reportes con agregacion decimal revisada, fiscal/retiro, rutas
legacy bloqueadas, escritorio CajaComandosClient y Android BigDecimal. SQL
generado de SumAsync/GroupBy se debe verificar, no presumir precision o soporte
del conversor. Alternativa propuesta: proyeccion minima/paginacion interna bajo
lectura coherente y acumulacion decimal checked, sin cambiar semantica de ventas.

Reconstruccion futura en otro TEMP aprobado: schema completo/seq/indices/FK,
PRAGMA fuera de transaccion y restaurado, BEGIN IMMEDIATE, copiar/drop/rename,
verificacion antes de commit, rollback inyectado y segunda aplicacion no-op.
No bootstrap/ORM como migrador, cascadas, padres ficticios o evidencia financiera
fabricada. Confirmaciones humanas de26 cobros31,2 creditos y2 gastos se conservan;
cuatro huerfanos quedan intactos. Schema/valores restantes/zona/politica huerfanos
son precondiciones pendientes, no permisos implicitos.69/69 tareas previas intactas.

## Plan De Implementacion Y Pruebas Aisladas - 2026-11-24

**Estado: propuesta para aprobacion, ninguna fase ejecutada.** Esta accion solo
edita documentos y comprueba consistencia; no abre bases, escribe migradores,
ejecuta pruebas/ensayos, instala clientes o inicia API. Las69 tareas existentes
permanecen completas; no se agregan IDs de implementacion ni se declaran pruebas
nuevas exitosas. No branches/commits, soportes WhatsApp o efectos externos.

### Datos Y Referencias Que Se Conservan

-26 COBRO recibidos confirmados en jornada31 del21/11/2026, medios declarados;
 388/391 CREDITO pendiente, no entrada de dinero ni nueva caja receptora inferida.
-Gastos25/26 pagados en efectivo, con caja31 registrada; no aplicar flags/medio
 mientras no se autorice por separado la normalizacion. Puesto fisico1 no es ID.
-Pago dividido405/406 permanece en dos filas; fechas/importes/referencias sin
 correccion automatica. TotalFinal1136550 conserva origen declarado, no conteo.
-Facturas con padres ausentes378/382, solicitud SUBMITTED y correo32 ACCEPTED
 del turno402 quedan intactos, sin reconstruccion, NULL de referencia o reenvios.
 Matriz diagnostica original y respaldo/copia verificados permanecen inmutables.

### Fases Y Entregables Propuestos

| Fase | Archivos/superficie propuesta | Entregable y puerta de salida | Autorizacion necesaria |
| --- | --- | --- | --- |
| P1 - Conversor y reglas puras |../CarWashApi/Context/AppDbContext.cs (solo analisis de mapeos en esta fase), helper decimal compartido si evita duplicacion, ../CarWashApi.Tests/CajaDiariaTests.cs |Formateo/parseo invariante exacto, pruebas puras sin base y sin cambiar mapeos activos; contratos CLR/JSON conservados |Nueva aprobacion de implementar P1 y ejecutar solo pruebas puras sinteticas |
| P2 - EF/lectores/escritores sinteticos |AppDbContext, CajaDiariaService, ReporteVentasService, CajaDiariaTests.cs, ReporteVentasTests.cs |15 conversiones explicitas y pruebas schema TEXT sintetico; dinero exacto en SQL/EF/reportes, rutas legacy rechazadas |Aprobacion separada para cambios EF/lectores y crear/abrir solo fixtures TEMP; no respaldo |
| P3 - Compatibilidad y DDL vacio |DDL SQLite docs/database/carwash-sqlite.sql y equivalentes usados en API/fixtures; pruebas fiscal/retiro/sesion, DesktopCompatibilityTests.cs, Android ingreso/reportes/retiro |Contratos y esquema vacio compatibles, builds/gates aislados, sin instalaciones |Aprobacion de pruebas integradas sinteticas, probe compilado de escritorio y build/JVM Android aislados |
| P4 - Preflight del legado |Otro destino TEMP aprobado, informe de tipos/valores y DDL completo |Solo lectura: inventario completo por campo/schema, conversion candidata, decisiones de zona/huerfanos, manifest de cambios; no migrador |Permiso expreso de crear/abrir nueva copia para preflight, distinto de estas fases sin bases |
| P5 - Migrador y ensayo de almacenamiento |Implementacion de mantenimiento revisada, fixtures de fallos/replay y nuevo destino TEMP |Atomicidad, igualdad exacta, preservacion DDL/seq/IDs/huerfanos y no-op segundo pase |Nueva aprobacion de escribir el migrador y ejecutar ensayo; no original ni clasificaciones implicitas |
| P6 - Normalizacion y release |Manifest separado por ID/campo, clientes coordinados y plan de mantenimiento |Ensayo de clasificacion aprobado y luego puerta operativa con respaldo fresco/rollback |Dos aprobaciones separadas: normalizacion en copia y mantenimiento/despliegue operativo |

No ejecutar P2-P6 al aprobar P1. P2/P3 pueden avanzar solo con datos sinteticos
sin decidir importes ambiguos del legado; no constituyen autorizacion de P4/P5.
No distribuir una API con mapeos nuevos contra schema FLOAT existente. El conjunto
P2/P3 es candidato de desarrollo aislado, no una version lista para instalar.

#### P1 - Implementacion Minima Propuesta

Reutilizar CultureInfo.InvariantCulture y el formato Money existente; un helper
decimal puro comun solo si elimina la duplicacion de conversiones/validaciones.
No exponer metodos privados de CajaDiariaService ni mover reglas de negocio por
comodidad. Mantener tipo decimal, parseo/rango/round-trip sin double/redondeo.
Las propiedades permanecen sin cambio activo de mapping hasta P2. Conservar
CajaValidacion.Dinero hasta2 decimales y SourceMoney con precision historica exacta.
La conversion racional IEEE754 del futuro migrador pertenece a P5, no P1.

Pruebas puras propuestas en CajaDiariaTests.cs, agrupadas con un identificador
de filtro explicitamente agregado en esa fase, nunca un filtro asumido existente:
0, positivo/fraccion exacta, maximo/minimo decimal para representacion, culturas
es-CO/en-US, coma/exponente/overflow/precision perdida, NULL y rechazo de fallback.
La representacion puede tener signo; fuente de caja y comandos siguen sus reglas
de signo/cero. Ejecutar solo esas pruebas futuras y comprobar TRX con conteo>0;
no usar un Fact que abra fixtures/API para validar un conversor puro.

#### P2 Ejecutada - 2026-11-24

Autorizada solo P2 con fixtures sinteticos TEMP. AppDbContext incorpora15
conversiones explicitas DecimalText decimal/string y TEXT, sin conversion global,
cambio de nulabilidad, indices, relaciones ni conversiones de cierres existentes.
CajaDiariaService, Money/SourceMoney/Dinero conservados: las escrituras monetarias
son EF, ahora verificadas como parametros DbType.String; REAL sigue diagnosticado.

La prueba discriminante mostro SUM SQLite ordinario con el conversor, no ef_sum:
el caso fraccionario extremo fallo al materializar un agregado. ReporteVentasService
usa proyeccion minima Id/medio/nombre/importe en lotes512 por Id ascendente dentro
de la misma transaccion de lectura; total y grupos previos al cursor externo.
Suma decimal checked con comparacion exacta de coeficientes BigInteger a escala28
para rechazar tambien redondeo silencioso. No convierte REAL ni migra datos.
CREDITO sigue incluido en ventas; limites de cierre no se trasladan al reporte.

14 casos nuevos P2 correctos; regresiones caja/reporte264/264,0 fallos/omitidos.
TRX TEMP/CarWash.DecimalText.P2-c5eb4171350a4364b48c774dc1498a9a/results/
p2-cash-report-regressions.trx. P95(10000 filas,3 calentamientos,30 muestras):
reporte312.99ms, caja482.06ms, ambos <=2000ms. SQL capturado sin SUM ni CAST REAL.
Original, respaldo y candidata no abiertos ni modificados, tampoco para hashes.
Sin migradores, instalaciones o API operativa. Solo TestServer/servicios sinteticos.
P3 no ejecutada: DDL versionado, fiscal/retiro/sesion amplios, clientes y Android
siguen pendientes. No distribuir estos mapeos sobre FLOAT. T001-T069 siguen69/69.

#### P2/P3 - Cambios Coordinados Y Pruebas

- AppDbContext: conversor decimal/string y HasColumnType(TEXT) por las15
  propiedades, no conversion global ni JSON global; conservar campos de cierres,
  nulabilidad real, relaciones, indices y evidencia. Probar metadata y tipo
  almacenado por alta/cambio EF de cada campo, incluidos valores default/cero.
- CajaDiariaService: mantener SourceMoney, decimal checked, limites de comandos,
  transaccion/revision/UUID y reglas de dependencias. Revisar parametros SQL
  monetarios para DbType.String; no habilitar PUT financieros legacy ni aceptar
  REAL para evitar una migracion. Pruebas contra schema FLOAT sintetico deben
  conservar diagnostico/rechazo, no presentar la nueva version como compatible.
- ReporteVentasService: comprobar SQL generado con EF SQLite9.0.14 y conversor,
  con datos sinteticos. Si precision/traduccion no queda demostrada, implementar
  agregacion decimal en proyeccion minima por lotes bajo la misma lectura coherente.
  Conservar criterios, cursor externo, total/grupos de todo el filtro y semantica
  de ventas; no aplicar al reporte una nueva exclusion CREDITO del cierre.
- DDL vacio: ajustar solo SQLite a TEXT en superficies realmente usadas por
  fixtures/bootstrap, sin EnsureCreated operativo, backfill o migracion automatica.
  Verificar base nueva sintetica y bootstrap idempotente; no convertir SQL Server
  o tablas ajenas a las15 propiedades. Actualizar specs/contratos afectados,
  incluido reporte006 si cambia su implementacion, antes de cambios funcionales.
- Regresiones: caja/operaciones/sesion/factura/retiro/servicios y fake de impresion,
  sin emision o mensajes reales. Reutilizar CajaDiariaTests, ReporteVentasTests,
  FacturacionTests, RetiroVehiculosTests y fixtures actuales, evitando proyectos
  nuevos o pruebas duplicadas. No copiar datos personales del respaldo a fixtures.
- Escritorio: compilar x64 en TEMP y ejecutar solo el probe exacto
  CompiledDesktopUsesRealLoginCipherHistoryAndSessionLifecycleAgainstIsolatedApi,
  no toda DesktopCompatibilityTests (contiene otro caso de respaldo/seeder).
  Reusar CajaComandosClient y parseo decimal de DTOs; no instalar ni abrir cliente
  operativo, imprimir o retomar la prueba manual T066 ya completada.
- Android: conservar BigDecimal/forma JSON, reusar suites ingreso/reportes/retiro
  con fake-server. Build/lint/JVM con proyecto/cache/JAVA_HOME aislados en TEMP,
  sin datos/config SDK en Git. Pruebas conectadas o instalacion requieren permiso
  adicional; no instalar APK automaticamente como parte de un gate sintetico.

Gates propuestos: pruebas enfocadas con conteos esperados no cero, regresiones
no omitidas, build escritorio0 errores/probe1 observado, JVM no cero y Android
assembleDebug/lintDebug exitosos ejecutados. Nuevas fracciones como0.1/0.2 y su
suma exacta pertenecen a nuevos valores decimal TEXT sinteticos, no a conversion
automatica de REAL heredado. P95/capturas previas no validan cambios nuevos:
medir el slice de resumen/reportes cuando se implementen, conservando limites
existentes y reportando warnings/bloqueos; no declarar gates exitosos aqui.

#### P3 Ejecutada - 2026-11-24

P3 autorizada y completa: DDL SQLite vacio cambia exactamente15 columnas
FLOAT->TEXT; fechas/nulabilidad/otros FLOAT/SQL Server sin cambios. La prueba
existente comprueba34 tablas vacias/34 indices, tipos, repeticion del DDL y dos
bootstrap sin cambios. Ademas escribe/relee por EF las15 columnas con decimal
exacto dentro de transaccion sintetica revertida: al terminar todas quedan vacias.
No migrador, backfill o EnsureCreated operativo; no convierte bases preexistentes.

Evidencia TEMP/CarWash.DecimalText.P3-14ec8fa524e344f594963710f6a3a973:
API386/386, probe escritorio exacto1/1, JVM122/122,0 fallos/omitidos; desktop
net481/x64 exit0 (127 warnings), Android offline assembleDebug/lintDebug correcto
(18 warnings/0 errores lint). P95 nuevo10000 movimientos: caja601.80ms y
reporte374.35ms <=2000ms. Reuso clientes/contratos existentes, sin cambios de UI.
No T066, tests conectados, USB, packaged, instalaciones, API operativa ni lecturas
de original/respaldo/candidata. P3 no autoriza despliegue ni ensayo de respaldo.
P4 no ejecutada; requerira nueva copia TEMP y permiso de lectura segun el plan.
Comandos/TRX/XML y limites en quickstart.md. T001-T069 siguen69/69.

#### P4 Ejecutada - 2026-11-24

Solo copia binaria del respaldo completo verificado a TEMP unico, guardias de
ruta sin reparse/sidecars y hashes antes/despues. SQLite solo en preflight.db con
Mode=ReadOnly/query_only, transaccion diferida de lectura y cierre sin escrituras.
Inventario completo schema/15 columnas/146 celdas/490 fechas/22 secuencias;34
tablas/34 indices explicitos,0 vistas/triggers, integrity ok y0 FK declaradas.
146 REAL enteros tienen candidatos decimales exactos; comprobacion independiente
por multiplicacion cruzada de racional IEEE754 y coeficiente decimal96/escala28,
sin tolerancia ni round-trip double. Schema legacy nullable FLOAT permanece.
Revision posterior: Bogota, Colombia confirmada (America/Bogota, UTC-05:00,
sin DST); conservar los seis huerfanos como pendientes, sin recuperar/borrar/
reenviar, politica confirmada sin resolver integridad ni aprobar release.
Clasificaciones no aplicadas, configuracion/fechas no leidas o modificadas en
esta revision. JSON preflight original conserva el estado anterior a decisiones.
Evidencia TEMP/CarWash.DecimalText.P4-a5d173bf5d274587aba3e9b2bd439957,
preflight-complete.json; comandos y referencias en quickstart.md. P4 completa
como preflight; no migrador, normalizacion, instalaciones, API operativa o P5.

#### Manifiesto P4 Revisado Y Propuesto - 2026-11-24

data-model.md contiene allowlist completa15 columnas float->TEXT y146 candidatos
del JSON, notnull=0/sin DEFAULT conservados,22 watermarks completos,490 fechas y
seis referencias pendientes invariantes. Revision solo de informe/documentos,
ninguna base abierta/copia creada ni migrador. America/Bogota confirmada no
autoriza reinterpretar fechas/config; conservacion no resuelve vinculos ausentes.
Usuario aprueba solo el manifiesto documental y preservacion el2026-11-24;
no aplicado. P5 y su destino TEMP/pruebas requieren autorizacion separada.
No afirmar rollback/no-op o conversion ejecutados; sin lecturas SQLite en revision.

#### P5 Ejecutada - 2026-11-25

Solo almacenamiento en TEMP/CarWash.DecimalText.P5-26c93fc7a4894cd199daefa3e29cff15,
baseline RO/trial RW/faults por29 checkpoints/fixtures.15 tipos/146 candidatos
exactos,22 secuencias/490 fechas y datos no objetivo conservados por snapshot
completo antes del commit/reapertura. Respaldo solo archivo/hash/copia, sin
SQLite; original/candidata/restore/P4 no accedidos. Gate51/51,ensayo1/1 y regresion
315/315; P95 caja515.61ms/reporte452.99ms. Rollback29/no-op/locks/estados mixtos
verificados. Guardias antes de copiar/crear, junction Windows real rechazada1/1
antes de apertura/escritura. No normalizacion/instalacion/API/T066/P6, todos flagsfalse.
Evidencia/comandos/limites en quickstart.md,69 tareas historicas intactas.
Esta ejecucion supersede autorizacion pendiente de checkpoints previos, no
autoriza clasificacion, despliegue o sustitucion; ensayo P6 por ID requiere permiso.

#### P5 - Precondiciones Historicas Antes Del Ensayo

Solicitud independiente documentada el2026-11-25 en quickstart.md: origen unico
respaldo completo verificado, lectura solo de archivo/manifiesto/hash; SQLite
exclusivamente en baseline/trial/faults/fixtures de una raiz TEMP P5-GUID nueva.
Usuario autoriza posteriormente el2026-11-25 exactamente el alcance documentado;
P5 NO ejecutada. Solo decision registrada, inicio con instruccion posterior.
Esta autorizacion supersede pendientes anteriores, sin ampliar alcance. Preservacion
del manifiesto aprobado, precision/atomicidad/rollback/fallos/no-op y regresiones
focalizadas propuestas con flags de efectos externos false. Original/candidata/
restore/P4 protegidos; sin normalizacion/P6/instalacion/API/despliegue. Alcance y
decision registrada en la seccion Solicitud Independiente De Autorizacion P5 de quickstart.md.

El permiso P4 solo cubrio lectura de la copia nueva; no generar archivo SQL/PowerShell/
C# ejecutable de migracion. Solicitar por separado la ruta/identidad de destino,
lecturas permitidas, permiso de implementar P5 y cambios permitidos por columna.
P4 inventario manifiesto/hash/DDL real y todos los146 valores de15 campos; las30 filas
antes diagnosticadas no eran certificado del resto. Revisar/aprobar manifest de
cambios; preservar nulabilidad, secuencias y columnas no objetivo. Solo igualdad racional binaria/
decimal exacta, no decimal->double round-trip/tolerancia ni recuperacion adivinada
del importe pretendido. Fraccion REAL no representable bloquea o exige correccion
humana separada por valor, sin almacenar soportes WhatsApp.

Adoptar precondiciones/algoritmo de quickstart.md: camino TEMP seguro sin reparse
escape, schema completo/triggers/vistas/FK/indices/secuencias, BEGIN IMMEDIATE,
FK solo de conexion dedicada fuera de transaccion si necesario, copiar/drop/rename,
comprobaciones previas al COMMIT y restaurar PRAGMA en finally. Verificar secuencia
original aunque mayor que MAX(id), rollback en cada punto y no-op segundo pase.
Historial/snapshots, fechas, columnas no objetivo y huerfanos permanecen iguales.

El ensayo exclusivo de almacenamiento mantiene IdCaja/Naturaleza/medio/desembolso
NULL actuales; valida diagnosticos esperados. No rellenarlos para hacer pasar
un cierre. Un ensayo de clasificacion necesita otra autorizacion/manifest por ID,
con26 recepciones31,2 creditos sin entrada ficticia y2 gastos pagados cash, sin
inventar receptora para credito o conteo historico. No mezclar P5 y P6.

#### Propuesta P6 Por ID - 2026-11-25

Resultado posterior2026-11-25: P6 implementada/ejecutada SOLO TEMP por instruccion
posterior a decision. ClassificationTrial manual, sin startup/endpoint/API;
P5 Capture internal reutilizado sin ampliar sus guards. Nuevas copias root
P6-a5ec2328e7ff4ea09f4492b55bc8cf1c, P5 trial solo FILE/hash/copia sin cambios.
30filas58celdas allowlist verificadas precommit,33fallos/rollback/reopen/no-op,
51sinteticos1ensayo2guards366regresiones pasan (366incluye51); hash y evidencia
completos quickstart.md.15TEXT146valores22seq490fechas6referencias/no-target typed
preservados. Creditos388/391 IdCaja=NULL diagnostico y saldo503 conservados;
TotalFinal discrepante sin recalc. CERRADA/PuedeCerrar=false, sin prod readiness.
Read-only servicio directo con config/authorization double solo test, no host
ni politicas operativas cambiadas. Opt-in exclusivoP6, otrosfalse, noP5/T066/
instalacion/API/otros protegidos.69tareas intactas. Sustituye estados anteriores
no ejecutada, no condiciones. Detener fase; siguiente solo propuesta documental
de bloqueos conservando seis referencias pendientes, no otra ejecucion.

Decision posterior2026-11-25: usuario selecciono "Aprobar manifiesto y autorizar
ensayo aislado P6". Manifiesto30 IDs/58 celdas APROBADO; futura implementacion y
pruebas en nuevas copias TEMP AUTORIZADAS solo con alcance/preservacion de
data-model.md y quickstart.md. Sustituye el estado pendiente del antecedente
siguiente. P6 NO ejecutada; esta accion solo registra, sin bases/hash/copias/
normalizador/pruebas/API/instalacion. Detenerse; ejecucion requiere instruccion
posterior, no otra aprobacion del mismo alcance. Sin autorizacion operativa.

Solo documental, no autorizada/aplicada. Manifiesto en data-model.md:28 movimientos
y2 gastos,58 cambios:26 recepciones31/COBRO,388/391 CREDITO sin IdCaja receptora,
25/26 efectivo validado/true. Origen futuro archivo trial P5 verificado, nuevo
TEMP P6-GUID baseline/trial/faults/fixtures, sin modificar P5/protegidos.
Preservar dinero TEXT/nulabilidad/defaults22seq490fechas6referencias pendientes,
sin recalc de acumulados/estado, reapertura/cierre o auditoria ficticia. Pruebas
aisladas/rollback/no-op/precondiciones/catalogo/diagnosticos propuestas, no hechas.
Solo informes/documentos leidos, no bases/hash/copia/normalizador/ensayo/API/
instalacion;69 tareas intactas. Pendiente aprobacion de manifiesto y permiso de
implementar/ensayar P6, responsables/motivo tecnico; detener tras presentar alcance.
No confundir esta propuesta con autorizacion de despliegue o actualizar celular.

### Bloqueos Y Autorizaciones Pendientes

| Pendiente | Que bloquea | Resolucion requerida, no ejecutada |
| --- | --- | --- |
| No permiso de implementar/ejecutar pruebas |Inicio P1 |Aprobar exactamente conversor puro y pruebas sin base, sin mapping activo/migrador |
| Bases/fixtures prohibidos en esta accion |P2-P5 |Permiso explicito de fixtures sinteticos o copia nueva segun fase, nunca originales |
| Manifiesto P4 aprobado documentalmente, P5 sin autorizacion |P5 |Allowlist15/146 y preservacion aprobadas; permiso de implementar/ensayar, destino y pruebas por separado |
| Zona confirmada; configuracion efectiva/compatibilidad de fechas no verificadas |Ensayo/release |America/Bogota, UTC-05:00 sin DST; BusinessTimeZoneId/fallback no leidos ni cambiados, futura comprobacion requiere permiso |
| Conservacion de6 referencias huerfanas confirmada, vinculos no resueltos |Integridad/release |Conservar pendientes378/382/402, incluye retiro402/servicio458; sin recuperacion/borrado/reenvio ni claim de integridad/release |
| Normalizacion por ID no autorizada |Aplicar26 asignaciones/2 gastos y clasificaciones |Permiso nuevo de ensayo de datos revisados, independiente del almacenamiento |
| Migrador/ensayo prohibidos |P5 |Autorizacion de escribir y ejecutar despues de revisar precondiciones/resultados P4 |
| Despliegue/API/instalacion prohibidos |P6 operativo |Ventana, responsables, versiones, writers pausados, backup fresco/restore y rollback aprobados |

No volver a preguntar puesto1, naturaleza de26 cobros o su jornada31 ya
confirmados. No presentar una politica de conservacion propuesta como excepcion
aprobada de integridad ni como permiso de desplegar. Mantener API/escritorios/APK
coordinados, datos Android sin uninstall/reset y efectos externos desactivados
en una futura entrega autorizada. No ejecutar siguiente fase automaticamente.

### Comandos Futuros Y Verificacion De Aislamiento

**Plantillas no ejecutadas.** Solo usar tras aprobar la fase correspondiente,
con salida/codebase/config aislados y revision del filtro. El proyecto es VSTest/
xUnit2; no usar sintaxis MTP. Mantener RunUsbPrintTests=false,
RunPackagedIntegrationTests=false y modo manual/report-packaged desactivado.

P1 agrega metodos puros con prefijo propuesto DecimalTextPure en CajaDiariaTests;
ese prefijo aun no existe ni hay pruebas nuevas ejecutadas. El constructor actual
recibe ITestOutputHelper, pero los metodos de integracion abren factories:
no llamar esos helpers desde los casos puros, no alterar constructor para abrir
una base y no seleccionar toda la clase en P1. Si aparecen hooks/fixtures que
abren bases, detener y aislar los casos puros antes de ejecutar. Esta inspeccion
de fuente no es ejecucion de pruebas.

Desde CarWashApi.Tests, solo despues de implementar/aprobar P1:

```powershell
$run = Join-Path $env:TEMP ("CarWash.DecimalText.P1-" + [guid]::NewGuid().ToString("N"))
dotnet test .\Carwash.API.Tests.csproj --artifacts-path "$run/artifacts" --results-directory "$run/results" --logger "trx;LogFileName=p1-pure.trx" --filter "FullyQualifiedName~CajaDiariaTests.DecimalTextPure" -p:RunUsbPrintTests=false -p:RunPackagedIntegrationTests=false -p:RunManualCashAcceptanceTests=false -p:RunDesktopCompatibilityTests=false -p:RunReportIntegrationTests=false
```

Exigir exit0 y TRX existente con total/executed/passed>0, failed=0 y ningun caso
planeado omitido; revisar lista de nombres para excluir factories/API/SQL.
Filtro sin pruebas o build exitoso no son P1 verificada. Fijar conteo esperado
al implementar la matriz, no usar un numero inventado desde este plan.

P2, exclusivamente fixtures sinteticos TEMP autorizados:

```powershell
$run = Join-Path $env:TEMP ("CarWash.DecimalText.P2-" + [guid]::NewGuid().ToString("N"))
dotnet test .\Carwash.API.Tests.csproj --artifacts-path "$run/artifacts" --results-directory "$run/results" --logger "trx;LogFileName=p2-cash-report.trx" --filter "FullyQualifiedName~CajaDiariaTests|FullyQualifiedName~ReporteVentasTests" -p:RunUsbPrintTests=false -p:RunPackagedIntegrationTests=false -p:RunManualCashAcceptanceTests=false -p:RunDesktopCompatibilityTests=false -p:RunReportIntegrationTests=false
```

P3 solo tras aprobar gates integrados: ampliar al conjunto de regresiones
permitidas, sin habilitar pruebas USB/packaged/manual. La ejecucion de escritorio
usa RunDesktopCompatibilityTests=true y filtro exacto del probe ya indicado,
sin filtrar toda su clase. MSBuild x64 debe apuntar al proyecto/copias aisladas y
outputs TEMP; nunca carpeta operativa bin. Para Android, despues de preparar
copia/proyecto/cache/JDK aislados, ejecutar desde esa copia:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

No connectedDebugAndroidTest sin autorizacion adicional de dispositivo:
puede instalar APK de pruebas. No ADB install/uninstall/reset o cliente operativo
en un gate sintetico. Todos estos comandos futuros se detienen en su fase; no
incluyen ni disparan un migrador, ensayo con respaldo o despliegue.

### Resultado De Esta Planificacion

Plan preparado, no implementado. No pruebas/migracion/ensayo o base abierta.
Quickstart conserva condiciones y comandos futuros; tasks.md registra solamente
este checkpoint documental, sin nuevas tareas ejecutables o alterar69/69.

**Siguiente comando (solicitud de P1 solamente, no ejecutado):**

```text
Implementa solo P1 del plan decimal TEXT: conversor/formateo/parseo puro y pruebas unitarias sinteticas sin base, reutilizando CajaDiariaTests. No cambiar mapeos EF activos o endpoints, abrir/crear/modificar bases, almacenar soportes, escribir migradores, ejecutar ensayos o pruebas integradas, instalar clientes o iniciar API. Conserva RunUsbPrintTests=false y RunPackagedIntegrationTests=false; detente tras verificar P1 o registrar su bloqueo.
```

### Alcance Posterior De Copia Limpia - 2026-11-24

Usuario solicita conservar solo informacion necesaria tras respaldo actual.
Ejecutado respaldo ReadOnly/WAL-consistente y otra copia limpia:14 tablas de
maestros/catalogos sin cambios,20 tablas historicas vacias/191 filas retiradas
solo en candidata, secure_delete/VACUUM e integridad/FK/esquema/secuencias verificados.
Original, respaldo completo y confirmaciones/referencias historicas conservados.
Ubicaciones/evidencia en quickstart.md. No sustitucion, codigo, instalaciones/API.

La candidata vacia no requiere inferir clasificaciones ni convertir sus valores
financieros historicos, pero conserva afinidad FLOAT. Implementacion TEXT y gates
siguen pendientes antes de una entrega; no afirmar que vaciar datos corrige los
escritores. Normalizacion del original seria otra alternativa autorizada por
separado. No ejecutar P2-P6 por haber creado esta candidata;69/69 previas intactas.

### P1 Ejecutada - 2026-11-24

P1 autorizada/implementada/verificada: helper puro Context/DecimalText.cs en API
con Format/Parse invariante exactos,45 casos DecimalTextPure en CajaDiariaTests.
VSTest filtrado45/45,0 omitidos/fallos, compilacion/output TEMP;70 advertencias
API+49 pruebas en otros archivos. Sin acceso a bases/factories, conversor EF
activo, HTTP, migrador, cliente/API o siguiente fase. Preservacion de respaldo/
candidata comprobada por hashes;69/69 tareas previas conservadas.

P1 no sustituye P2:15 mappings/lectores/escritores y reporte requieren fixtures
sinteticos autorizados. P3/gates integrados, cambios de candidata, ensayos o
reemplazo operativo no ejecutados. Evidencia/filtro y siguiente comando en
quickstart.md. No repetir planificacion o preguntar confirmaciones ya registradas.

## Complexity Tracking

Sin violaciones. Control de jornada, snapshot, auditoria y comando persistido
son necesarios para FR-006/007/010/013/015. No contabilidad general, PDF nuevo
ni pantallas redundantes. Descomposicion ejecutable posterior: `/speckit-tasks`.

## Addendum: propinas QR - 2026-12-05

The explicit QR-tip requirement adds a versioned `POST /api/CajaDiaria/{id}/propinas`
command through `CajaDiariaService`; the legacy direct writer remains rejected.
Persist the tip, update its legacy transfer aggregate, revision, idempotency
result and audit in the existing caja transaction. The read model includes a
separate transfer-tip total and snapshot rows. Since the QR tip is immediately
paid to the operator in cash, expose a separate payout total and subtract it
from expected cash; keep it distinct from ordinary expenses and vouchers. The
desktop tip form uses the command client and reuses the same UUID after an
uncertain result. No schema
migration, provider integration, historical repair, deployment or installation.
