# Contracts: Caja diaria, borrado y reapertura

**Status**: Phases2..7 verified in isolation; attended T066 human SC-002 passed,69/69 tasks, no release.
**Spec**: [spec.md](../spec.md) | **Model**: [data-model.md](../data-model.md)

## Android ingreso: sesion existente - 2026-11-25

GET /api/CajaDiaria/getCajaActiva requiere Authorization: Bearer con el token
del login general tanto al cargar catalogos como antes de registrar.
Android usa el mismo servidor emisor para todo el formulario, sin alternos
ni redirecciones autenticadas. HTTP401 exige nuevo login; no equivale a
desconexion ni a404/caja cerrada. Token ausente tampoco permite consultas
anonimas desde un formulario autenticado. Sin rutas, payloads, permisos
ni reglas de negocio nuevos.

## C1+T1 Compatible Read Contract - 2026-11-25

Authorized API-only addition, no new route or command/request changes. Existing
source/summary responses gain optional ConciliacionTotalFinal with string/null
TotalFinalDeclarado, EfectivoProyectado, DiferenciaDocumental (declared minus
projected), EfectivoContado=null and explicit declared/projected/counted
provenance. Unknown/invalid declared values are not converted to zero; source
diagnostics and TotalFinal warning remain. Existing fields retain types/meaning;
no database/schema/cache/snapshot writes. Old payloads without this optional
member still deserialize; stored snapshots are not upgraded/reinterpreted.

CREDITO receiver NULL is permitted only for validated debt on read paths;
COBRO still requires receiving caja, and invalid non-NULL receiver is rejected.
Sources/summary/balance share this distinction without double credit collection.
Commands/closure keep strict previous rules, even when sharing read helpers;
read-only compatibility must not enable a previously blocked write/closure.
No authorization bypass, T2, conserved database access, client/UI/deploy/install.
Six pending references remain untouched; new tests use synthetic data only.

Wire member (existing camelCase convention), populated only on compatible reads:

```json
{
  "conciliacionTotalFinal": {
    "totalFinalDeclarado": "1136550",
    "efectivoProyectado": "641550",
    "diferenciaDocumental": "495000",
    "efectivoContado": null,
    "procedenciaDeclarado": "CajaDiaria.TotalFinal",
    "procedenciaProyectado": "FUENTES_CLASIFICADAS",
    "procedenciaContado": "DESCONOCIDO_NO_CONFIRMADO"
  }
}
```

Scalar synthetic example only, not a restored/verified operational response.
Declared is exact TEXT/INTEGER or null if invalid; projected/difference are null
when sources cannot support projection. Difference is exact signed decimal text
at full input scale (BigInteger), not restricted to CLR decimal range or command
two-decimal grammar. Zero is a known value, never a substitute for unknown count.
Could-close remains false where strict pre-C1 validation blocked receiver-less
credit, even after read diagnostics improve. Strict closure uses original guards;
snapshot JSON excludes the new null member and saved snapshots remain unchanged.
Positional constructors and old members/types are preserved. No new endpoint.

## P6 Classification Proposal Only - 2026-11-25

Later result2026-11-25: P6 EXECUTED/VERIFIED IN TEMP ONLY following explicit
execution instruction; same30-ID/58-cell allowlist, no endpoint/HTTP/JSON rules
changed. Root P6-a5ec2328e7ff4ea09f4492b55bc8cf1c, P5 trial FILE read/hash/copy
only and unchanged; new baseline/trial/33faults/fixtures,51synthetic1trial2guard
366regressions pass (366includes51),full precommit typed equivalence/rollback/
reopen/no-op.15TEXT146money22seq490dates6pending refs/allnonallowlisted data/schema
preserved. Credit388/391 receiving NULL preserved: ASIGNACION_NO_VERIFICABLE and
503balances for turns390/396 remain; TotalFinal discrepancy NOT rewritten,
CERRADA/PuedeCerrar=false. No forced closure/fake receipt/audit/cache update.
Direct RO service tests only with explicit test principal/authorization double
and in-memory zone, no host/login or changes to operative authorization policies.
Independent P6 opt-in, all external/P5 flagsfalse; no T066/operative API/install/
deployment/other protected DBs. Supersedes earlier NOT executed status below,
NOT constraints. Evidence ../quickstart.md; stop phase, next documentary proposal
for remaining blockers only. Trial success does NOT authorize mobile release.

Later decision2026-11-25: user explicitly selected "Aprobar manifiesto y autorizar
ensayo aislado P6".30-ID/58-cell manifesto APPROVED; future implementation and
isolated trial tests AUTHORIZED only in new TEMP copies with all documented
scope/preservation conditions (../data-model.md and ../quickstart.md). Supersedes
pending status in the proposal below, NOT its constraints. P6 NOT executed;
current action records decision and stops, no DB access/hash/copy/normalizer/
tests/API/install. Later user instruction required to execute, not reapproval
of unchanged scope. No operative deployment or endpoint change authorized.

No endpoint/HTTP/JSON/business rules changed. Documentary30-ID/58-cell allowlist
in data-model.md:26 receipts caja31/COBRO; movements388/391 CREDITO but receiving
IdCaja remains NULL, no invented receipt; expenses25/26 validated cash medium
and confirmed disbursement. Money/dates/origin/payment IDs unchanged. Preserve
six pending orphan links and P5 invariants; no fake audit/reopening/closure or
relaxed validation to hide credit diagnostics. Proposed future copies of P5
trial into new TEMP only; manifesto/implementation/trial NOT authorized/applied.
No database access/copy/normalizer/tests/install/operative API/P6 executed here.
Scope/authorization boundary in ../quickstart.md; no production/mobile release.

## P5 Storage-Only Trial Verified - 2026-11-25

No HTTP/JSON/client/permission/business-rule changes or operative startup.
Manual trial migrator only, no registration in API startup. New TEMP copies:
15 fields/146 exact values become TEXT, nullable/defaults22sequences490dates
and all non-target values/storage/DDL preserved.29 rollback cases/reopen/no-op
pass; final focused51/51,authorized trial1/1,cash-report315/315,0 omissions.
Backup accessed only as file bytes, never SQLite; protected databases untouched.
Six logical orphan references remain pending without recovery/deletion/resending;
NULL classifications unchanged, no credit receipt invented or integrity claim.
All effect flags false, no USB/manual T066/packaged/connected/install/operative
API/normalization/P6. Trial tests compile only with RunDecimalTextStorageTrialTests
opt-in and require explicit TEMP root; never run whole CajaDiariaTests with this
opt-in. Windows TEMP junction guard1/1 rejects before opening/writing.
Evidence and limits: ../quickstart.md.

## P4 Read-Only Legacy Gate - 2026-11-24

No HTTP/JSON/permissions/money-rule changes or operative API startup. Only a
new TEMP file copy of the verified full backup was connected ReadOnly/query_only;
no connections to original/backup/clean candidate. Hashes unchanged, integrity
ok,0 declared FK violations. All15 legacy fields remain nullable FLOAT with146
REAL values, exact integer rational equality verified without conversion writes.
Physical REAL is still rejected by cash source rules; exact representability is
not migration, normalization, orphan-policy approval or release authorization.
Subsequent human review confirms Bogota, Colombia: America/Bogota (UTC-05:00,
no DST), and preservation of all six logical orphan references as pending,
without recovery/deletion/resending. This is not resolved integrity or release
approval. No operative configuration read/write or date reinterpretation.
Original preflight JSON retained as the earlier snapshot; changes manifest and
P5 authorization still pending, no database opened in this documentary review.
Existing26 receipts/jornada31,2 pending credit and2 cash-paid expenses declarations
are retained, not applied; no WhatsApp supports/contacts collected. P5 not executed.
Evidence: ../quickstart.md P4. Historical69/69 tasks unchanged, T066 not repeated.

## P4 Proposed Manifest Review - 2026-11-24

Documentary only: data-model.md lists15 float->TEXT fields and146 exact candidates,
nullable/no SQL DEFAULT preserved. Preserve all22 sequence watermarks,490 raw
date values/classes,34 tables/384 rows, all non-target data/types and six orphan
references as pending without recovery/deletion/resending. No NULL classifications
filled, new FK/CHECK invented or command/source money rules relaxed. America/Bogota
does not authorize date/config changes. User subsequently approves only the
documentary manifest and preservation conditions on2026-11-24; NOT applied and
P5 requires separate authorization. No database opened,
migrator/normalization/API/install/P5 or storage-trial checks executed. HTTP unchanged.

## P3 Decimal TEXT Contract Gate - 2026-11-24

No HTTP/JSON/authorization/UUID/business rule changes. Empty SQLite DDL aligns
the15 financial fields to TEXT; all other types/nullability/SQL Server preserved.
EF exact reads/writes over versioned DDL pass inside a rolled-back synthetic
transaction; script/bootstrap repeat without schema changes or residual data.
API386/386, exact desktop probe1/1, Android JVM122/122 pass with0 omissions.
Fresh x64 build and isolated offline Android APK/lint executed, no installation,
connected tests, USB/packaged/manual T066 or operative API. Original/backup/clean
candidate unopened/unchanged. Existing FLOAT is NOT migrated by this script;
P4 and release require separate authorization. Evidence: ../quickstart.md P3.

## Shared Rules

### Phase7 Contract Verification - 2026-11-24

No endpoint, payload, permission, UUID or money rule changed in this phase.
GET caja object/404/safe503, unchanged RegistrarTurno payload/revision atomicity
and exclusion of historical EnRevision from operational GET are verified again
by CajaDiariaTests. Android fake-server tests verify503 is a failed read, not
closed caja or permission to POST; Estado=false never starts registration even
if extra historical metadata is present. API327/327 and JVM122/122 pass.
DDL synchronization creates only empty structure; SQL Server is documentary,
not a new provider/endpoint. Scripted UI268.41ms and summary p95=277.99ms do not
close human SC-002/T066. No real printing/messages/registration or delivery.
Executed evidence and separate release gate: ../quickstart.md.

T066 retry2026-11-24 changes no HTTP contract. Manual acceptance is a test-only
compile opt-in (RunManualCashAcceptanceTests=true) with explicit preflight or
interactive mode; default suites do not expose that test. Preflight1/1 passes;
unattended interactive timeout600s yields no confirmed-result evidence. User
clarified absence, so no human SC-002 observation or UI defect is established.
Normal probe1/1 passes with manual mode disabled. No new endpoint, real data,
message/print or delivery; T066 remains open.

Attended retry2026-11-24 resolves T066 without HTTP contract changes: preflight
and manual1/1 pass, human27637.10ms, cashier reports no incidents. Closing
confirmation displayed version1/difference0 and persisted caja905/count270/
actor3, one operation/audit, revision1, inactive caja; no external effects.
Presence confirmed immediately before launch, no automated human input.
SC-002/T066 complete,69/69; no operational delivery. See ../quickstart.md.

Deployment preflight2026-11-24: user approved diagnostics/backup separately;
verified backup/restore and ReadOnly aggregate checks found28 movements and2
expenses with incomplete classification. Release STOP before client updates
or Wi-Fi API startup, without normalization or HTTP contract changes. No active
cajas found.69/69 implementation tasks remain complete; delivery blocked.

COPY-only detailed diagnostic2026-11-24 changes no HTTP contract/validation.
SourceMoney rejects stored REAL; no relaxed money rules, guessed receiving caja,
COBRO/CREDITO classification or default expense medium/payment is authorized.
History remains declared/unverified, not a new confirmed count. Fiscal/terminal
orphan rows are retained without effects.30-row review matrix has no assignments
or approvals; a populated-schema storage/migration/client rehearsal is proposed,
not executed. Original/backup/copy unchanged; release blocked. See ../quickstart.md.

Human review2026-11-24 changes no HTTP contract or source validation. User declares
receiving caja1 for382..409 and confirms recorded media plus cash-paid expenses25/26.
The diagnostic has only idCaja31: do not infer a1->31 mapping, create a caja or
infer COBRO/CREDITO from payment medium. WhatsApp supports remain external: no
attachments, links, chat contents or phone numbers collected/stored here, and no
real messages sent. Record declarations only, separately from immutable diagnostic
matrix; unresolved references/storage and release STOP remain. See ../quickstart.md.

Subsequent human clarification2026-11-24: caja1 means physical station, not
jornada ID;388/391 declared pending CREDITO, other26 received COBRO. Cash-paid
expenses25/26 unchanged. This supersedes the earlier medium/nature uncertainty,
but does not authorize receiving jornada31 assignment or a schema migration.
No HTTP change, inferred1->31 mapping, cash receipt for credit or external effect.

Subsequent jornada confirmation2026-11-24: user explicitly confirms26 received
COBRO belong to jornada31 on21/11/2026 between10:07 and19:11. This resolves the
earlier assignment uncertainty for those receipts only, not an inferred station
mapping or applied migration.388/391 remain pending CREDITO,25/26 cash-paid.
No source writes, historical verified count, HTTP change or authorization to
normalize/deploy. Missing references and exact-money storage remain unresolved.

Reference/storage review2026-11-24: no HTTP/validation changes. Preserve invoice
UUIDs pointing to missing378/382, SUBMITTED request for402 and ACCEPTED email32;
terminal states prove neither printing nor delivery. No guessed parent, NULL
reference rewrite or resend to pass integrity checks. Proposed decimal TEXT
must satisfy existing SourceMoney exactness and field-specific rules; accepting
REAL or relying on SQLite floating aggregates is not authorized. Future model/
writer inventory and rehearsal are separate phases, not executed here. Human
confirmations retained; no database reads/writes, supports or deployment.

Design-only storage checkpoint2026-11-24 changes no route, JSON shape, permission
or new-input precision. Explicit15-property decimal/string EF mapping is proposed,
not implemented; new Dinero inputs stay up to2 decimals, historical SourceMoney
exactness unchanged. Current report SumAsync/GroupBy needs future SQL/precision
verification or equivalent exact aggregation without changing sales semantics.
Preserve session/UUID/revision/error behavior, immutable closures and all four
orphan fiscal/terminal rows. No DB opened, migrator, rehearsal, supports or effects.
Detailed writers/readers/preconditions in ../quickstart.md.

Implementation/test planning2026-11-24 changes no HTTP/storage implementation.
P1 pure converter tests need approval and open no database; P2/P3 fixtures and
clients, P4 legacy preflight, P5 migrator/rehearsal and P6 classification/release
require separate scope approvals. New-input limits, UUID/revisions, declared
history,26 confirmed receipts and pending credit/paid expenses remain unchanged.
All orphan invoice/terminal references retained without effects. Future test
commands are not executed; no bases, supports, migration or API startup.

Subsequent clean-copy request2026-11-24 changes no HTTP/storage implementation.
Current database backed up from ReadOnly source;14 master tables retained and
20 history tables cleared only in another TEMP candidate,191 rows, with secure
delete/compaction and integrity checks. Original/full backup retain historical
orphan records and human confirmations, no external effects. Candidate monetary
FLOAT affinity unchanged: empty history is not TEXT compatibility or production
release. No operative replacement/client install/API startup. See ../quickstart.md.

P1 pure decimal implementation2026-11-24: DecimalText.Format/Parse added,45 pure
tests passed with0 omitted/failed. No HTTP payload, new-input precision, source
validation or active EF mapping changes. Strict invariant representation rejects
NULL/overflow/precision loss with FormatException; no database/factory/migrator
or external effect. Existing Money/SourceMoney/Dinero unchanged. Integration is
P2, not automatically authorized by P1; preservation evidence in ../quickstart.md.

P2 decimal2026-11-24 supersedes P1 integration status:15 explicit EF TEXT mappings
active in development only; no JSON/HTTP/business rule changes. EF writes use
DbType.String; SourceMoney still rejects REAL and legacy financial routes remain
blocked. Sales totals now use exact decimal batches in the same read transaction,
not SQLite SUM, without applying cash-credit exclusions.264/264 synthetic cash/
report cases passed,0 skipped/failed. Existing databases unopened/unchanged; no
migrator/client installation/operative API. P3 DDL/client gates remain pending.

### Phase2 Availability - 2026-11-23

Historical checkpoint before US1; superseded only by the explicit US1 additions
below. Financial legacy guards remain active.

Only foundational behavior is enabled in development source: authenticated
getCajaActiva retains its entity shape,404 absence and safe503 failure; duplicate
open cajas give409. Legacy caja history reads require Administrador. No new
apertura/cierre/summary/payment/history/operation-result HTTP endpoint is enabled.
CajaContracts defines future DTOs; CajaDiariaService's source reader, operation
lookup and execution boundary are internal service capabilities tested directly.

Financial legacy writers listed below plus specialized Turnos Operario/EnProceso
and tip create/update/delete return409 CLIENT_UPDATE_REQUIRED with no mutation
for authenticated clients (401 without session). Old whole-caja opening is
blocked too until controlled opening exists in US1. Existing financial clients
cannot be deployed against this intermediate API.

RegistrarTurno retains the existing mobile payload/201 shape with session,
verified operational caja and atomic revision/audit. This legacy registration
does not gain a client-recoverable financial UUID contract. The general turno
PUT permits contact/plate/brand/notes fields; supplied financial/state/reference
fields must equal current values or409. Both use the shared write boundary.
No personal contact fields are copied into persisted cash audit/result JSON.
Price/service/commission changes remain blocked pending their guarded commands.
These are development-stage guards, not completed US1 financial workflows.

Base routes are relative to configured API. JSON camelCase; monetary values are
invariant decimal strings, timestamps UTC with offset; include business zone for
display. IDs remain existing ints except UUID commands/versions. Cache-Control:
no-store for financial/session responses. Never return credentials or exception bodies.

Bearer session required; author always comes from server session. Opening,
current summary/closing and new money operations keep ordinary authenticated
desktop access. History/details of financial movements, correction, definitive
deletion, reopening and reclosure require existing Administrador policy.

Every mutating command supplies idOperacion UUID, expected revisions and explicit
confirmation. Same UUID/author/type/target/payload returns prior committed result;
different payload conflicts. Validate auth before revealing operation result.
New UUID only for a genuinely new user-confirmed action, never uncertain retry.

### US1 Availability - 2026-11-23

Implemented: GET getCajaActiva, {id}/resumen, operaciones/{uuid}; POST apertura,
{id}/cierre, {id}/gastos and {id}/vales under /api/CajaDiaria; GET Turnos/{id}/saldo
and POST Turnos/{id}/cobros, Turnos/{id}/operario under /api. No other proposed
route below was enabled at this US1 checkpoint. GET summary is a coherent source review, not the future
immutable history view. Administrative historical snapshot list/detail remains
US3; reopening/recierre and correction/deletion remain unavailable.

Successful commands return a CajaResultadoOperacion envelope: idOperacion,
httpStatus, resultado, revisiones (caja-ID keys) and confirmadaEnUtc. Initial
POSTs return201 and operation Location; GET operation returns200 with that same
persisted envelope. Opening resultado contains idCaja/montoInicial; payment
contains idTurno/saldoPendiente/finalizado/pagado; expense uses idGasto and voucher
uses idValeOperario. Closing returns the typed snapshot/version/count/difference.
Dates/actor come from server, monetary values are invariant strings.

Corrupt/unavailable operation storage returns safe503 CAJA_UNAVAILABLE, never
404 absence or raw SQL. A rejected operation-result GET (including403) is not
proof the POST failed: desktop keeps the original UUID/inputs. Only a definitive
400/409 rejection of the POST itself, excluding IDEMPOTENCY_CONFLICT, releases
the pending command. STALE_SUMMARY additionally invalidates the displayed
revision; explicit refresh and a new user confirmation are required.

### US2 Availability - 2026-11-23

Added: GET CajaDiaria/{id}/movimientos, Turnos/{id}/impacto-borrado and
TurnosMovimientos/{id}/impacto; POST TurnosMovimientos/{id}/correccion or borrado,
Turnos/{id}/borrado, CajaDiaria/{id}/gastos/{gasto}/correccion and
CajaDiaria/{id}/vales/{vale}/correccion. All require Administrador server-side
and return no-store. Administrative command success is HTTP200 with the same
persisted operation envelope; legacy financial DELETE/PUT remain rejected.
At this US2 checkpoint closed jornadas remained rejected. US3 adds the explicit
administrative revision transition described below; unreopened boxes still block.

Movement query parameters pagina=1, tamanoPagina=50, maximum200; invalid bounds
give400. Response items/pagina/tamanoPagina/totalCount/fuentesInvalidas, ordered
fecha descending then original movement ID descending. IDs refer to source
payments, not ingreso-date history rows. No read writes metadata.

Impact response: impactoToken; cajas[{idCaja,revision,versionVigente}];
identificadores keyed by turnos/movimientos/servicios/emails/whatsapp/comprobantes;
bloqueos[{fuente,id,codigo}]; movimientos minimal financial details; trabajos UUIDs.
Zero version means no current closure. Payment preview scopes deletable IDs to
that payment but checks the whole turn's dependencies and all origin/payment boxes.
No customer contact/document payload is returned or persisted in cash audit.

Payment correction requires revisionesEsperadas for ALL preview boxes as well
as revisionEsperada for its original receiving caja. The full map is mandatory
even though the DTO binder permits a missing value for safe command validation.
Token/map mismatch gives409 STALE_IMPACT. Motivo trimmed1..500, confirmar=true
and positive invariant two-decimal amount required. Overpayment gives400 without
mutation; original caja/date are immutable. Result replay precedes absent-target
checks, so the same deleted-target UUID returns the original committed result.

FACTURA_EMITIDA blocks fiscal changes. DEPENDENCY_LOCKED covers paid/unsupported
payroll links and external active/uncertain states. Explicit logical relations
are checked even without FKs; unknown related paths block instead of cascading.
Outflow correction accepts only confirmed disbursement and noncredit medium;
discounted/uncertain payroll vouchers block, preserving discount/date/operator.
No correction/deletion sends messages, prints, issues invoices or refunds money.

Desktop existing movement form exposes journey/page, explicit payment selection,
payment/whole-turn impact, before/new amount/medium and motive. Default-No prompt
contains affected IDs/boxes. Pending result freezes inputs/UUID and uses the
shared operation lookup before explicit retry; cancellation has no command.
Expense/voucher correction is available through the typed client/API; no separate
outflow-correction screen was introduced by T042.

### US3 Availability - 2026-11-23

Added: GET CajaDiaria/cierres and CajaDiaria/{id}/cierres/{version}; POST
CajaDiaria/{id}/reapertura and CajaDiaria/{id}/recierre. All require Administrador
and no-store. Reopening returns HTTP200 operation envelope, reclosure HTTP201.
Legacy GetAll/GetById stay admin-only; getCajaActiva still selects Estado=true
exclusively and its existing entity/404/error shape is unchanged.

List query: optional desde/hasta in exact yyyy-MM-dd, inclusive original local
closing date (opening date only when legacy closing date is unknown), pagina=1,
tamanoPagina=50, maximum200. Invalid range/date/bounds/offset overflow gives400.
Items are versions, including replaced ones, ordered date/caja/version descending;
totalCount counts filtered versions, not just jornadas. No GET creates metadata.
The paginated response may omit `fuentesInvalidas` or return it as `null`;
clients display those diagnostics only when the list is present and non-empty.

Version item/detail fields: id, idCaja, version, origen, vigente, responsable,
confirmadoEnUtc, snapshot, efectivoContado, diferencia, justificacionDiferencia,
revision, enRevision, motivoRevision. Stored snapshot/financial fields are
immutable; vigente/revision/enRevision are current control metadata, not rewrites.
Detail does not recalculate closed totals from current payments/catalogues.
Uncaptured legacy has virtual version0/id=00000000-0000-0000-0000-000000000000,
origen=LEGADO_NO_VERIFICADO and declared original totals in snapshot. Unknown
count/difference/author/confirmation remain null. Authorized versionEsperada=0
reopening captures the same declared JSON as persisted version1; reclosure is v2.

Reopening validates revisionEsperada/versionEsperada, mandatory motive,
confirmation and UUID atomically. It keeps Estado=false and the previous pointer,
sets EnRevision and server actor/time/motive, then increments revision. Existing
US2 corrections/deletions can use open or properly reopened cajas only; every
origin/payment jornada must pass. No new cobro/gasto/vale/turn registration can
target EN_REVISION and reopening never makes it operational.

Reclosure requires EN_REVISION plus fresh source token/revision/count. It appends
the next immutable snapshot linked to its predecessor, carrying the reopening
motive and new count/signed difference/justification, then atomically changes
the pointer and clears EnRevision. Original closing date/period and snapshots
remain unchanged. Failed audit/command rolls back; identical UUID replays before
state checks. Closing a form does not cancel server revision or restore rows.

Desktop existing movement form uses its date range/page for historical versions,
explicit version detail and default-No reopening. Reclosure opens the existing
closing form with an explicit historical ID, without looking up operational caja.
Both flows retain frozen input/original UUID on response loss or denied lookup.
An administrator can print only after loading a version's detail; the standard
Windows print dialog receives that version's stored metadata and snapshot.
Printing never recalculates the closed totals from current movement rows.
The dedicated desktop history view lists the paginated closure versions in a
grid. Double-click or an explicit detail action opens a formatted modal view;
its print action uses a 60 mm paper width and prints the selected version's
persisted snapshot without live joins or re-computation.
Printing opens a preview of that same 60 mm document first; the user must select
Imprimir in the preview and confirm the printer dialog before the job is sent.
The preview supports explicit zoom levels and sizes the roll length to the
report content, bounded so longer reports continue across pages.
New `CajaSnapshotResponse` values may contain an additive `reporteAutolavado`
object: `pagosPorMedio`, `producidoTotal`, `comisionesTotal`, `gastosTotal`,
`valesTotal`, `serviciosFinalizados`, and `produccionOperarios[]` with archived
operator ID/name, produced amount, commission amount, and service count. Older
snapshots omit this object; clients label unavailable operator detail and do not
reconstruct it from current `Turnos` or operator records. Production and service
counts aggregate turns assigned to the caja that have `Estado=true` and a
`FechaHoraFin`; production sums stored `Turnos.Valor`, and commissions sum stored
`Turnos.ValorComision`, grouped by the archived operator identity/name. Payment,
expense, and voucher totals use the already validated closing summary values.
For older snapshots without `reporteAutolavado`, the desktop history view and
print may present only the payments, expenses, vouchers, and totals already
stored in that snapshot's `resumen`; operator production/commission remains
explicitly unavailable and no live operational tables are queried.
The 60 mm historical print follows the requested receipt layout: payment totals
remain itemized by payment medium, while expenses and vouchers are each shown
as one aggregate without a payment-medium breakdown. The configured
`EmpresaController.Actual.LogoBase64` image is centered above the report on its
first page only; the text starts below it. With no configured logo, the textual
header and report remain printable. Preview and print use the same snapshot
content; the logo is presentation data from the current company configuration,
not part of the archived closure snapshot.

## Reads (US1/US2/US3 Available Above)

### US4 Verification - 2026-11-23

No new route/payload/status was introduced. Independent SQLite connections and
barriers verify that closing first rejects money writers with CAJA_CERRADA;
money first rejects the reviewed close with STALE_SUMMARY. Concurrent reopening
with another UUID may return REVISION_SOLO_CORRECCION because revision is already
open; identical UUID still replays the original envelope before state checks.
Catalogue/turn changes invalidate reviewed tokens even without metadata writes.
Global UUID conflict covers changed payload, author, type and target.

Child saves and real email/WhatsApp/print claims coordinate with deletion:
new dependencies invalidate impact, active claims block; confirmed deletion
prevents subsequent child creation or external submission. Tests use fakes only.
SQLite writer timeout returns safe503 CAJA_UNAVAILABLE with no confirmed effect.
Operation404 while POST is in flight remains UNKNOWN and may later commit.
Desktop double-click/local cancellation/Dispose preserve the original UUID;
explicit lookup/retry recovers close/recierre without new version/effect/audit.
43 new cases,61 matrix+legacy cases,309 API regressions and compiled probe1/1
pass in isolation. Production controls required no change. Final gates remain
phase7; no operational delivery is authorized by these results.

US1 integration detail (2026-11-23, implemented and tested): reentering a
partially collected turn requires GET /api/Turnos/{id}/saldo (session, no-store),
returning idTurno, saldoPendiente as invariant decimal string, finalizado,
pagado and idCajaOrigen from a coherent validated read. It never writes metadata
or moves cash.
POST /api/Turnos/{id}/operario uses idOperacion/confirmar/idCaja/revisionEsperada,
nullable idOperario and liberar. It preserves current desktop operator access;
the server selects the existing daily commission and business timestamp, checks
occupancy/active operator/open origin jornada and atomically audits/revises the
change. Neither actor nor commission is accepted from the client. Legacy PUT
Operario remains rejected. These additions support T023/T027, not new business
rules or Android payload changes; isolated acceptance covers both routes.

| Method / route | Access | Response |
| --- | --- | --- |
| GET /api/CajaDiaria/getCajaActiva | Session, existing shape preserved | 200 CajaDiaria operational only; 404 if none; conflict if duplicates |
| GET /api/CajaDiaria/{id}/resumen | Session for operational, admin for historical/revision | 200 summary or blocking diagnostics, no mutation |
| GET /api/CajaDiaria/{id}/movimientos | Admin | Paginated financial sources with IDs, nature, dates, categories and issues |
| GET /api/CajaDiaria/cierres?desde=...&hasta=...&pagina=... | Admin | Bounded page of closed jornadas and version metadata |
| GET /api/CajaDiaria/{id}/cierres/{version} | Admin | Immutable snapshot and original count/difference; legacy clearly labelled |
| GET /api/CajaDiaria/operaciones/{uuid} | Original author or admin | 200 committed result; 404 unknown, not proof request cannot still commit |
| GET /api/Turnos/{id}/impacto-borrado | Admin | Affected children/cajas, amounts, revisions, blocking dependencies, impactoToken |
| GET /api/TurnosMovimientos/{id}/impacto | Admin | Same structure scoped to one payment |

Summary fields: idCaja, estado (ABIERTA/CERRADA/EN_REVISION), revision,
resumenToken, periodo/zone, apertura, cobrosPorMedio, creditoPendiente,
gastosPorMedio, valesPorMedio, efectivoEsperado, discrepanciasAcumulados,
propinasTransferencia, propinasEntregadasEfectivo, fuentesInvalidas, puedeCerrar.
Category names come from validated catalogue; no assumed numerical IDs. QR tips
are reported separately as transfer income and as cash delivered to the operator;
the same verified amount is subtracted from `efectivoEsperado`. A discrepant cache
alone is warning, not a fabricated source: invalid/ambiguous financial data gives
puedeCerrar=false.

Pagination defaults50, maximum200, stable ordering and totalCount; invalid
range/page ->400. Closed display uses snapshots, not live recalculated totals.

## Commands (US1/US2/US3 Available Above)

| Method / route | Payload beyond shared command | Access and committed result |
| --- | --- | --- |
| POST /api/CajaDiaria/apertura | montoInicial | Session; 201 idCaja/revision, one operational box only |
| POST /api/CajaDiaria/{id}/cierre | revisionEsperada, resumenToken, efectivoContado, justificacionDiferencia | Session for ABIERTA; 201 snapshot/version/revision, Estado=false |
| POST /api/CajaDiaria/{id}/reapertura | revisionEsperada, versionEsperada, motivo | Admin; 200 EN_REVISION, original snapshot retained |
| POST /api/CajaDiaria/{id}/recierre | revisionEsperada, resumenToken, efectivoContado, justificacionDiferencia | Admin; 201 next immutable snapshot/version |
| POST /api/Turnos/{id}/cobros | idCaja, revisionEsperada, importe, idFormaPago, finalizar, idClienteCredito?, observaciones? | Session; 201 movement, financial balance, verified turno state and new revision |
| POST /api/TurnosMovimientos/{id}/correccion | revisionEsperada, revisionesEsperadas for all boxes, impactoToken, importe, idFormaPago, motivo | Admin; 200 corrected movement/audit/revision |
| POST /api/TurnosMovimientos/{id}/borrado | revisionesEsperadas, impactoToken, motivo | Admin; 200 physical deletion, audit and revisions |
| POST /api/Turnos/{id}/borrado | revisionesEsperadas for all cajas, impactoToken, motivo | Admin; 200 physical deletion graph and audit |
| POST /api/CajaDiaria/{id}/gastos | revisionEsperada, importe, idFormaPagoSalida, concepto, observaciones? | Session; 201 confirmed disbursement/revision |
| POST /api/CajaDiaria/{id}/vales | revisionEsperada, importe, idFormaPagoSalida, idOperario, motivo | Session; 201 confirmed disbursement/revision |
| POST /api/CajaDiaria/{id}/propinas | revisionEsperada, importe, idOperario, observaciones | Session; 201 QR tip/revision; transfer income and immediate cash payout |

The desktop expense form offers only the unique catalog entry categorized as
`EFECTIVO`; registration and expense correction reject other categories with
`400 INVALID_COMMAND`. The form binds the visible name to its catalog ID,
confirms the selected name before submission, and sends that matching ID as
`idFormaPagoSalida`. The 201 result includes `idFormaPagoSalida`; the client must
verify it matches the submitted ID before reporting success. Vouchers retain
their existing non-credit payment-medium choices.

## QR Tip Addendum - 2026-12-05

The explicit QR-tip workflow supersedes the earlier inventory note that tip
sources were unsupported. The desktop form writes through the versioned caja
command; the legacy direct POST/PUT/DELETE routes remain rejected. The command
requires an open caja, current revision, positive invariant amount, active
operator, and non-empty observation, then atomically persists the tip, updates
the legacy transfer cache, revision, idempotency result, and audit record.

Active, verifiable tips are exposed as `propinasTransferencia` in the summary and
as separate `Propinas` source rows in the closing snapshot. They add to transfer
income and are immediately paid out to the operator in cash. The summary exposes
that payout as `propinasEntregadasEfectivo`, and the cash formula is opening plus
validated cash receipts minus confirmed cash expenses, vouchers, and verified
QR tip payouts. Invalid amount/date/
operator/state or caja assignment blocks closure. Deleted tips are excluded.
No new generic payment category or QR provider integration is introduced.

SQLite may persist the decimal column of `RegistroPropinasOperarios` with REAL
storage affinity. Such a tip is verifiable only when its stored amount exactly
matches the positive invariant amount in the confirmed `PROPINA_QR` operation
result for that same tip ID, caja, and operator. Unversioned REAL values and
REAL values differing from the committed result remain `IMPORTE_NO_VERIFICABLE`;
this does not relax validation of other financial sources.
| POST /api/CajaDiaria/{id}/gastos/{gasto}/correccion | revisionEsperada, importe, idFormaPagoSalida, motivo | Admin; 200 correction/audit/revision |
| POST /api/CajaDiaria/{id}/vales/{vale}/correccion | revisionEsperada, importe, idFormaPagoSalida, motivo | Admin; 200 correction/audit/revision |

POST /borrado expresses a confirmed administrative command with payload/motive;
its storage effect is definitive DELETE, not anulado/isDelete. Do not implement
both a new POST and an independent unguarded DELETE path.

Cobro server validates partial/full amounts and existing credit-finalization
rules, computes commission from existing assignment/rules and saves movement,
turno changes, revision and command together. It does not issue invoice, print,
send messages or perform bank refunds. Credit category creates CREDITO record,
not cash; later real collection creates COBRO in receiving caja. Keep the current
desktop question about optional invoice only after confirmed full finalization.

Correction cannot move a payment to another caja/date, bypass fiscal protections
or force expected/count difference to zero. Borrar turno checks ALL its payment
jornadas; a closed one requires reopening even if another payment belongs to
the currently open caja. Unknown mapping/dependency prevents deletion.
Historical legacy without snapshot uses versionEsperada=0; authorized reopening
atomically captures declared original values as unverified version1. Reclosure
creates verified version2; do not invent an original counted amount or author.

## Summary And Confirmation Protocol

1. GET coherent summary/impact; keep user count/motive separately from read-only totals.
2. Token fingerprints revision and relevant amounts/states/catalogue/dependencies.
3. Server begins nondeferred serializable transaction, checks existing UUID first,
   then target states, references, revisions and token under the same transaction.
4. Apply complete effect, append audit/snapshot, bump all relevant revisions and
   persist UUID result; commit before returning success. Any failure rolls back.
5. Network failure ->UI UNKNOWN, retain input/UUID and query operation; never
   show success based on GetCajaActiva absence or a bool alone. Repeat same UUID
   only on explicit retry after state inquiry, not generic automatic POST retries.

Revisions change for all financial writers and relevant turno updates. Factura
issuance, retirement, child creation and job claiming must check existence under
the coordinated write boundary. Do not let a check outside the transaction race
with deletion. Lock errors/timeouts return a sanitized retryable status, not partial success.

## Errors

Use existing application JSON error conventions extended with code/message,
traceId and safe field errors; no raw SQL, passwords, token or arbitrary exception.

| HTTP | Code | Client handling |
| --- | --- | --- |
| 400 | INVALID_COMMAND | Show field errors, keep other inputs |
| 401 | SESSION_REQUIRED | Re-login; no mutation |
| 403 | ADMIN_REQUIRED | No correction/reopening/deletion |
| 404 | NOT_FOUND / OPERATION_UNKNOWN | Not an automatic new write |
| 409 | STALE_SUMMARY / STALE_IMPACT | Reload, require user confirmation again |
| 409 | CAJA_CERRADA / REVISION_SOLO_CORRECCION / MULTIPLE_CAJAS_ACTIVAS | Explain state; do not silently switch caja |
| 409 | FACTURA_EMITIDA / DEPENDENCY_LOCKED | No deletion; list safe blocker IDs |
| 409 | IDEMPOTENCY_CONFLICT | UUID used for different command, no execution |
| 409 | CLIENT_UPDATE_REQUIRED | Update financial client, no legacy mutation |
| 503 | INVALID_SOURCE_DATA / CAJA_UNAVAILABLE | Block confirmation; no false zero/no-box result |

## Legacy Routes And Atomic-Writers Gate

- Keep CajaDiaria GET shape for Android. RegistrarTurno with idCajaDiaria must
  validate operational-open state and join revision guard; preserve other fields
  and existing creation response. No new mobile closure/payment screen.
- Legacy CrearCaja rejects whole-caja payloads with CLIENT_UPDATE_REQUIRED;
  controlled opening uses POST /api/CajaDiaria/apertura only.
  PUT ActualizarCajaDiaria and POST
  cerrar/{id} cannot set state/money from old whole-entity payload; reject safely
  or accept only a new versioned command and delegate. No silent legacy closure.
- Legacy DELETE CajaDiaria cannot erase a jornada/control/snapshot; return
  CLIENT_UPDATE_REQUIRED without mutation. Whole-caja deletion is not in scope.
  GetAll and historical GetById require admin; no legacy read bypass of history.
- RegistrarTurnoMovimiento/ActualizarTurnoMovimiento and legacy DELETE turno/
  movement/gasto must not bypass UUID/motive/revisions/session/fiscal checks.
  New-contract delegation or CLIENT_UPDATE_REQUIRED before any mutation.
- Turnos ActualizarTurno preserves nonfinancial merge fields used by Android;
  financial flags/amount/caja changes use guarded service, not arbitrary payload.
- GastosCaja/ValesOperarios registrations use the atomic owner, explicit medium
  and operational caja. Payroll Descontado changes retain existing domain meaning
  and cannot alter cash amount/assignment outside the guard.
- Direct database modifications are not supported UI workflow; detect source
  discrepancies. Deploy coordinated API/desktop, test old-client rejection and
  Android compatibility before enabling close.

## Desktop UI Contract

Reuse FrmAperturaCaja, FrmCierreCaja and FrmConsultaMovimientosCaja with genuine
Designer/resx layout and existing style; a compact historical view in these
surfaces, not four new redundant forms. Register any necessary new files in
legacy csproj. Keep current menus; historical/mutation actions admin-only.

Cierre: read-only opening/categories/credit/expenses/vouchers/expected cash,
numeric counted cash, calculated difference, motive when nonzero, refresh and
confirm/cancel. No redundant manual entry of all summary totals. Detail grid
shows money sources/diagnostics; clearly distinguish no caja, load failure,
closed and administrative revision. Native controls, labels visible at normal
and minimum size, proper tab order, Escape close and current typography/colors.

Correction/deletion: selected IDs, original/new values, affected cajas and blocker
preview, mandatory reason, explicit destructive confirmation default No. On
success reload summary; unknown response retains UUID and inputs. Reopening uses
explicit historical ID and mode; closing the window leaves revision, not undo.

Async HttpClient with origin-bound session credentials, scoped cancellation,
in-flight controls disabled and disposal guards; no synchronous UI waits and no
success toast until committed result is known. Old .config/credentials remain intact.