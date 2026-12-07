# Data Model: Cierre de caja confiable

**Status**: Phases2..7 verified; attended T066 human SC-002 passed,69/69 tasks, no release.
**Spec**: [spec.md](spec.md) | **Decisions**: [research.md](research.md)

## Versioned QR Tip REAL Verification - 2026-12-05

The existing `RegistroPropinasOperarios.valorPropina` column can store a
versioned QR amount as SQLite REAL. Its decimal is accepted for the caja
projection only when it exactly matches the positive invariant amount in the
confirmed `CajaOperacion` result for the same tip ID, caja, and operator.
Unversioned REAL values and mismatches remain invalid. This is operation-backed
verification, not a general REAL conversion, a schema migration, or a repair of
legacy data; no operational database was changed.

The verified QR amount also represents an immediate cash payout to its operator:
it remains transfer income, appears separately as `propinasEntregadasEfectivo`,
and is subtracted from the expected cash projection and documentary `TotalFinal`
comparison. This is a read-model calculation over the existing tip row; no
additional payout row or persisted cache mutation is introduced.

## C1+T1 Read Projection Only - 2026-11-25

No persisted model/DDL/migration change. Validated CREDITO with SQL NULL receiver
remains unreceived debt: neither inferred receiver nor COBRO is written. Invalid
non-NULL receiver, cash receipt without receiver, invalid nature/catalogue/amount/
date/turn/origin retain validation. Debt is turn value minus only COBRO, associated
with origin for unreceived credit; other jornadas do not duplicate that debt.

Optional ConciliacionTotalFinal on sources/summary is an ephemeral read projection:
TotalFinalDeclarado comes from exact TEXT/INTEGER CajaDiaria.TotalFinal; invalid
declared storage/text yields null, not zero. EfectivoProyectado comes from opening
plus received cash minus confirmed cash expenses/vouchers, only if sources valid.
DiferenciaDocumental is declared minus projected as exact signed decimal text,
using BigInteger coefficients at common scale; not a new monetary write, count,
shortage or explanation of past cache algorithm. It may exceed decimal precision
because its contract is documentary text, never a command amount. Unknown inputs
give null difference. EfectivoContado=null; provenance is explicit. TotalFinal
and its existing warning stay intact; no T2/cache rewrite or date reinterpretation.

Strict write/closure helpers retain old guards; read eligibility preserves prior
credit-null closure block even across jornadas. Extra property omitted in strict
snapshot serialization, no stored JSON/version/control/audit changes. Historical
snapshots still deserialize without new member. Tests compare all fixture schema,
typed cells, dates, sequences and existing snapshots before/after reads. All six
real missing-turn references remain pending without recovery/deletion/resending;
no real database access/hash/copy performed in this phase.

## Existing Entities And Additive Changes

T066 retry2026-11-24 adds no model/schema: independent guarded TEMP caja905
seeds exact100 opening/330 received/40 debt/20 expense/10 voucher, expected270
and matching declared caches; preflight1/1 verifies no diagnostics/discrepancies.
Human observation was absent, as clarified by the user after timeout600s.
No closing snapshot evidence was recorded; do not infer confirmation/rollback
from timeout. SC-002/T066 remain pending; details in quickstart.md.

Attended retry2026-11-24 supersedes that pending state, without model/schema
changes: manual1/1 verifies one caja905 closing/version1/count270/difference0/
actor3, one operation/audit, control revision1 and Estado=false;4 original
movements retained, no invoice/print/email/WhatsApp rows. Human27637.10ms and
cashier feedback without incidents complete SC-002/T066. JSON evidence in
new TEMP root documented by quickstart.md; guarded database disposed normally.

Authorized deployment preflight2026-11-24 found28 existing movements matching
IdCaja/Naturaleza null or unsupported nature, and2 expenses with null outgoing
medium/disbursement flag, zero active cajas. ReadOnly source connection plus
verified WAL-consistent backup/isolated restore; no original schema/data changes.
These aggregate blockers do not authorize inferred assignments/classification.
Delivery stopped before API bootstrap/client installation; model unchanged.

Detailed COPY-only diagnostic2026-11-24:28 movement receiving caja/nature fields
NULL; expense25/26 outgoing medium/disbursement NULL. All30 amounts are typeof
REAL under FLOAT affinity; five tables have affected monetary columns. SourceMoney
accepts only canonical exact TEXT/integer, so classification alone is insufficient.
No schema/type conversion executed. Numeric strings UPDATE into FLOAT would remain
REAL; future invariant TEXT storage needs an explicitly approved lossless migration,
preserving all IDs/columns/indexes/references/history, not additive bootstrap.
Origin caja31/date containment are evidence, not assignments; no verified historical
count invented. Logical orphans: invoices378/382, one print/email each for402,
despite0 declared-FK violations. Review matrix30 rows remains unapproved/null;
see quickstart.md for evidence and unexecuted normalization/deployment plan.

Implementation evidence2026-11-23: four new entities and nullable legacy columns
mapped; money snapshots use TEXT decimal conversion, restrictive evidence FKs,
global command PK and unique closure version/audit operation indexes. EF rejects
UPDATE/DELETE of evidence and non-increasing control revisions. No FK from
evidence to deletable turns/payments; direct SQL modification remains unsupported.
The initializer verifies real columns/PK/FKs/indexes, rolls back ambiguous DDL,
and diagnoses duplicate open cajas without rebuilding/deleting/backfilling.
Older movement tables are not recreated to manufacture missing FKs: the reader
checks references/assignment explicitly. Runtime DDL was implemented in Phase2;
versioned SQLite/SQLServer script synchronization was verified by T064 in Phase7.

T064 evidence2026-11-24: SQLite versioned script creates34 empty tables/34
explicit indexes; script repetition and two additive initializer executions
preserve sqlite_master exactly. Initializer verifies cash columns/nullable/PK,
five restrictive FKs and indexes; integrity/foreign-key checks pass. No rows
seeded, classified or normalized. Existing legacy money/column names remain.
SQL Server is documentary equivalence, not executed: UUID keys, BIGINT revisions,
NVARCHAR(MAX) invariant count/difference and JSON, restrictive NO ACTION FKs.
Its audit index uses FechaUtc key with IdsCajaAfectadasJson INCLUDE rather than
indexing/truncating MAX JSON. No SQL Server runtime or EF mapping is introduced.
The10.000-movement fixture summary preserves exact1500/1600 with no cash metadata
writes; p95=277.99ms. Acceptance remains incomplete solely at manual SC-002/T066;
see quickstart.md for source/result evidence and release separation.

US1 evidence2026-11-23: new opening creates control/revision1 atomically. New
payments carry receiving IdCaja and COBRO/CREDITO; credit is debt, never cash.
Later collections use the current receiving jornada without changing the turn's
origin or prior snapshot. Outflows require explicit validated catalogue medium
and DesembolsoConfirmado=true; new vouchers retain Descontado=false for payroll.
Balance reads share validated source calculations with payment commands.
Operator assignment/release uses the origin caja's revision and existing daily
commission rule, with no client-supplied actor/time/percentage.

Closing stores SnapshotVersion1 with typed summary, source detail, actor ID/name,
UTC, business-zone period, counted cash, signed difference and reason. Source
revision/token precede the command revision bump. Snapshot/result/audit/pointer
and Estado=false commit together; no balancing movement or cache rewrite.
Immutable version1 is unchanged by later-jornada collections in isolated tests.
Historical list/detail, unverified legacy capture and version2 recierre were not
exposed at the US1 checkpoint; they are implemented by US3 below.

US3 evidence2026-11-23: reopening keeps Estado=false/IdCierreVigente unchanged,
stores server actor/time/motive and increments Revision. Existing corrections
may use ABIERTA or EN_REVISION; new money/turn registrations cannot use revision.
Reclosure preserves the original FechaCierre/period and every prior SnapshotJson,
appends Version+1/IdCierreAnterior/MotivoRevision, updates the pointer and clears
EnRevision in the same audited command. No source row is restored or reassigned.
Audit failure rolls back the pointer, version, revision and complete effect.

Legacy GET returns virtual version0/Guid.Empty with declared totals and explicit
unknown count/difference/author/confirmation null, without inserting metadata.
Authorized reopening captures that same declared JSON in immutable version1,
Origen=LEGADO_NO_VERIFICADO; reclosure produces verified version2. A read of any
stored version returns only its confirmed snapshot/fields, plus current control
metadata for version status. No FK joins back to physically deletable sources.

| Entity | Existing facts | Proposed change |
| --- | --- | --- |
| CajaDiaria | IdCaja, apertura/cierre, monto inicial, acumulados, Estado bool | Conservar identidad y columnas; Estado=true solo caja operativa abierta |
| Turnos | IdTurno, Valor, Pagado/Estado, idCajaDiaria?, cliente/operario | Caja del turno es origen operativo, no caja de todos sus cobros |
| TurnosMovimientos | PK, IdTurno, MontoPagado, FechaMovimiento, IdFormaPago | IdCaja nullable para legado; Naturaleza nullable: COBRO o CREDITO |
| GastosCaja | IdGasto, idCaja, FechaRegistro, Valor, Concepto | IdFormaPagoSalida nullable y DesembolsoConfirmado nullable |
| ValesOperarios | PK, idCaja, Valor, FechaRegsitro, Descontado | IdFormaPagoSalida nullable y DesembolsoConfirmado nullable; no usar Descontado como pago de caja |
| FormaPago | Catalogo IdFormaPago/Nombre, IDs no fijos | Resolucion de categoria validada; sin seeds nuevos ni IDs constantes |

Valores nullable no autorizan un cierre incompleto: fuentes relevantes sin caja,
fecha o clasificacion verificable generan diagnostico y bloquean confirmacion.
No reasignar caja o fecha de cobro desde un PUT general. Las correcciones de
importe/medio mantienen jornada original; reasignacion heredada exige mantenimiento
autorizado separado. No fabricar desembolsos ni volver a sumar una venta a credito.

### Revision De Almacenamiento - 2026-11-24

Propuesta solamente, no schema aplicado: reemplazar afinidad FLOAT de las
columnas decimales inventariadas en quickstart.md por TEXT invariante compatible
con SourceMoney, sin escala monetaria nueva o redondeo. Sus30 importes enteros
observados permiten conversion candidata exacta del valor almacenado, no de
todos los acumulados/comisiones ni del importe original anterior al REAL.
PorcentajeComision conserva sus reglas como magnitud decimal, no moneda.
TEXT no basta sin parametros/lectores decimales y agregacion exacta; SUM/AVG
SQLite puede producir REAL. Inventario completo de schema y writers, prueba
por valor, reconstruccion transaccional y ensayo en otra copia requieren una
fase autorizada separada. No alterar fechas, IDs, historia declarada o huerfanos
fiscales/terminales para simular integridad. Confirmaciones humanas registradas
no equivalen a cambio del modelo o aprobacion de migracion. Detalle: quickstart.md.

### Contrato De Persistencia Decimal TEXT (Diseno Solamente)

Evidencia de codigo2026-11-24: las15 propiedades de las cinco tablas anteriores
son decimal no nullable. AppDbContext.OnModelCreating solo convierte a string
EfectivoContado/Diferencia de CajaCierre; no configura esas15 propiedades.
No hay implementacion nueva ni schema cambiado en esta revision.

- Conservar tipos CLR decimal y DTOs existentes. Proponer ValueConverter<decimal,
  string> invariante por cada propiedad inventariada, junto con HasColumnType("TEXT")
  y migracion fisica revisada de afinidad. No aplicar un conversor global a todos
  los decimales: precios, facturacion, propinas y nomina tienen contratos propios.
- Serializar con el formato existente de CajaDiariaService.Money,
  "0.############################", CultureInfo.InvariantCulture; cero como "0",
  sin exponente, separadores de miles o redondeo a dos decimales. Validar rango y
  exactitud antes de serializar; no aceptar NaN, infinito, double o fallback a0.
- Lectura convertida: parseo invariante con signo/punto segun reglas existentes
  del campo y validacion de ida/vuelta exacta, sin culturas locales ni redondeo
  silencioso. SourceMoney sigue siendo mas restrictivo para fuentes de caja:
  solo TEXT/INTEGER, positivo o cero cuando lo admite, sin signo. No confundir
  las reglas del conversor de representacion con validacion de negocio.
- Para legado, NULL no se transforma en0: las propiedades CLR no nullable no
  prueban que los datos historicos lo cumplan. Tipo/valor NULL incompatible,
  fraccion REAL ambigua, overflow o perdida de precision bloquean el ensayo.
  Una futura migracion conserva la nulabilidad real del schema salvo un cambio
  separado aprobado; no inventar constraints que excluyan historia legitima.
- Raw SQL debe usar parametros DbType.String con texto canonico, no decimal,
  double o AddWithValue sin tipo verificado. EF debe demostrar ProviderClrType
  string, columna TEXT y tipo real almacenado text en el futuro ensayo.
- Las cadenas no tienen orden numerico lexicografico: no ordenar/comparar dinero
  en SQLite como TEXT, ni convertir a REAL para agregar. Mantener filtros por
  IDs/fechas en servidor y calculos decimal checked sobre valores validados.
  ReporteVentasService.GetAsync tiene SumAsync y GroupBy/Sum: disenar agregacion
  decimal sobre proyeccion minima/paginas internas bajo una lectura coherente,
  conservando criterios, cantidad, grupos, cursor y semantica actual de ventas.
  Ninguna consulta completa de datos personales debe incorporarse a logs/evidencia.
- CajaCierre ya tiene conversiones y evidencia inmutable: no reescribir sus
  snapshots, conteo/diferencia, operaciones o auditoria con esta propuesta.
  Historial declarado de caja31 conserva sus valores, no un cierre verificado.

Inventario detallado de lectores/escritores y precondiciones del ensayo en
quickstart.md; este contrato no autoriza programar o ejecutar la migracion.

### Implementacion Pura P1 - 2026-11-24

DecimalText.Format/Parse implementados en API Context/DecimalText.cs, sin conexion
a AppDbContext ni cambio de schema. Texto decimal ASCII invariante exacto, admite
signo negativo para representacion; NULL/overflow/precision perdida/formato
ambiguo lanza FormatException. Cero numerico se serializa "0" y texto -0 se
rechaza; ceros finales fraccionarios se canonizan sin cambiar valor.45/45 pruebas
puras verificadas. Reglas de fuente/cobro nuevas conservadas, no un conversor
global o migrador REAL. El mapping TEXT de15 propiedades sigue propuesto para P2.

### Estado Posterior P2 - 2026-11-24

Supersede el estado de integracion pendiente de P1: las15 propiedades financieras
ya usan DecimalText con proveedor string/columna TEXT, explicitamente, en
AppDbContext. Metadata no nullable y conversiones de CajaCierres conservadas.
Fixtures TEMP prueban altas default0, cambios de precision28 y lectura EF exacta
para cada campo; parametros monetarios DbType.String, almacenamiento typeof=text.
Reporte usa lotes512 y decimal exacto, no SUM/AVG SQL. Prueba REAL sintetica sigue
rechazada por fuente de caja. Ningun cambio a bases existentes o DDL versionado:
esa compatibilidad sigue pendiente de P3 y no habilita despliegue sobre FLOAT.

### Estado Posterior P3 - 2026-11-24

El DDL SQLite versionado para bases vacias ya declara TEXT en las15 columnas
financieras. No altera fechas, nulabilidad ni otros FLOAT; SQL Server sin cambio.
La prueba del script comprueba metadata y EF exacto sobre ese DDL, con escrituras
sinteticas revertidas y tablas vacias al terminar; bootstrap/DDL idempotentes.
Esto no describe el schema del original/respaldo/candidata, que no fueron abiertos
o modificados en P3. FLOAT existente requiere P4/P5 autorizados separadamente,
sin UPDATE/backfill/EnsureCreated operativo. Clientes compatibles verificados
solo en fixtures/builds TEMP; no despliegue ni migrador generado.

### Inventario Real P4 - 2026-11-24

Solo nueva copia TEMP del respaldo completo, no schema consultado en bases
protegidas.15 columnas objetivo declaradas float y nullable: CajaDiaria8 celdas,
Turnos108(27x4), TurnosMovimientos28, GastosCaja2, ValesOperarios0.146 REAL enteros
exactamente representables; candidatos TEXT son diagnosticos, no cambios aprobados.
DDL completo/sqlite_master, table_xinfo, foreign_key_list, index_list/index_xinfo,
rowcounts y sqlite_sequence inventariados;34 tablas,34 indices explicitos mas5
autoindices,0 vistas/triggers,22 secuencias y490 fechas(267 TEXT/223 NULL), sin
interpretar zona/formato ni modificar columnas no objetivo. Preservar watermarks
de tablas vacias: LiquidacionOperario1, RegistroPropinasOperarios5, ValesOperarios48
y JornadaOperario0; no resetear a MAX(id). Nulabilidad legacy no se elimina.
Seis referencias no nulas a turnos ausentes(378/382/402), incluidas retiro402 y
TurnoServicios458->402, aunque foreign_key_check devuelve0. Zona no confirmada,
conservacion de huerfanos y permiso P5 pendientes. Ninguna fila corregida/borrada.

Revision posterior2026-11-24: usuario confirma Bogota, Colombia, normalizada a
America/Bogota (UTC-05:00, sin DST), y conservar las seis referencias como
pendientes, sin recuperar, borrar ni reenviar. Supersede solo zona/politica sin
confirmar del preflight; no modifica ese JSON ni las filas. Conservacion no
repara vinculos, no cambia FK y no autoriza release. Configuracion efectiva no
leida/cambiada, fechas crudas sin reinterpretacion. Manifest por campo y P5 pendientes.

## Manifiesto Propuesto Decimal TEXT - 2026-11-24

**MANIFIESTO APROBADO DOCUMENTALMENTE, NO APLICADO. P5 NO ejecutada.** Fuente
exclusiva: preflight-complete.json del TEMP/CarWash.DecimalText.P4-a5d173bf5d274587aba3e9b2bd439957.
No se abrieron bases ni se escribio un migrador en esta revision. El JSON conserva
su snapshot anterior a las decisiones; zona confirmada America/Bogota UTC-05:00
sin DST y politica conservar seis referencias pendientes sin recuperar/borrar/
reenviar registradas por separado. No consultar/modificar configuracion operativa.

Identidad de origen propuesta: archivo del respaldo completo verificado,
SHA256 `DC92CC4F3E2FEA84CA8834FE122E428481CEE75409F0D76217445AC7A285CCB9`;
schema/sqlite_master serializado SHA256
`DFF5EA91D0B4022EDCF1314C35B96A06C92EED3410CE0158BBBD8A634E14909D`.
No sustituir origen por original operativo/candidata limpia/otro snapshot.
Destino de eventual ensayo: otra copia TEMP unica por autorizar, no autorizada
por este documento; preflight.db conservada sin escrituras. Un origen distinto
requiere preflight/manifiesto y permiso nuevos, no reutilizar146 candidatos.

### Allowlist Por Columna

Cada fila propone solo tipo declarado float -> TEXT y las conversiones exactas
de celdas identificadas por (tabla, PK, columna) en moneyCells del JSON. Todas
las15 columnas tienen notnull=0, dflt_value=NULL (sin DEFAULT SQL), pk=0 y hidden=0;
preservar estos atributos, nombre/case/posicion y restricciones existentes.
NULL -> NULL, sin inventar cero, DEFAULT o NOT NULL por el CLR no nullable.
Hoy146 REAL,0 NULL: no implica que sea admisible eliminar nulabilidad.

| Tabla | Columna | Origen | Propuesto | Nullable | DEFAULT | Celdas | Exactas |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CajaDiaria | MontoInicial | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalIngresosEfectivo | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalIngresosTransferencias | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalIngresosDatafono | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalIngresosCredito | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalEgresos | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalValesOperarios | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| CajaDiaria | TotalFinal | float | TEXT | SI | SIN DEFAULT | 1 | 1 |
| Turnos | Valor | float | TEXT | SI | SIN DEFAULT | 27 | 27 |
| Turnos | ValorBaseComision | float | TEXT | SI | SIN DEFAULT | 27 | 27 |
| Turnos | PorcentajeComision | float | TEXT | SI | SIN DEFAULT | 27 | 27 |
| Turnos | ValorComision | float | TEXT | SI | SIN DEFAULT | 27 | 27 |
| TurnosMovimientos | MontoPagado | float | TEXT | SI | SIN DEFAULT | 28 | 28 |
| GastosCaja | Valor | float | TEXT | SI | SIN DEFAULT | 2 | 2 |
| ValesOperarios | Valor | float | TEXT | SI | SIN DEFAULT | 0 | 0 |

Total146 candidatos, todos REAL con valor entero exacto; ValesOperarios vacio.
En un ensayo autorizado, cada destino no nulo deberia ser typeof=text con
exactDecimalCandidate identico al del JSON y mismo valor racional original,
signo e identidad; sin tolerancia, double round-trip, redondeo ni regla universal
de2 decimales (PorcentajeComision no es importe). NULL permanece typeof=null.
Un valor/tipo/identidad distinto, precision perdida o columna fuera de allowlist
bloquea sin corregir. Dinero/reglas de nuevos comandos y fuente REAL rechazada
no se relajan. Exactitud de almacenamiento no acredita cierre ni release.

### Preservacion Obligatoria

- Las34 tablas y384 filas mantienen PKs/contenido; no altas, bajas ni cambio de IDs.
  Fuera de las146 celdas/15 tipos objetivo, valores y clases SQLite identicos,
  incluidos snapshots fiscales, estado de notificaciones y clasificaciones NULL.
- Conservar nombres/orden/constraints/FK/indices existentes;34 indices explicitos
  y5 autoindices,0 vistas/triggers en este snapshot. No agregar nuevas FK o CHECK
  para reparar relaciones ni alterar otros FLOAT/SQL Server. El hash de schema
  previo identifica origen; despues solo difieren los15 tipos permitidos, no se
  exige hash de schema identico a pesar del cambio autorizado de tipos.
- Las490 celdas de fecha (267 TEXT/223 NULL) mantienen valor/clase exactos y sus
  tipos declarados legacy. No parsear/reformatear/reinterpretar con America/Bogota,
  desplazar a UTC o corregir fechas. Zona confirmada no prueba config efectiva.
- Conservar todas las entradas de sqlite_sequence, incluidas tablas no objetivo,
  sin resetear a MAX(id), crear o quitar entradas. Watermarks completos abajo.
- Conservar las seis referencias no nulas a turnos ausentes: facturas378/382,
  impresion/correo/retiro/servicio402; mismas tablas/PK/IdTurno del informe. No
  recuperar, borrar, reenviar ni declarar integridad resuelta. FK declaradas0
  antes/despues no sustituyen la comparacion de esos seis vinculos pendientes.
- Mantener28 movimientos y2 gastos con clasificacion incompleta; confirmaciones
  de26 recepciones31,388/391 credito y gastos25/26 cash no son permiso de aplicar
  normalizacion. Ningun dato de contacto o soporte WhatsApp al manifiesto.

| Tabla de sqlite_sequence | Watermark conservado |
| --- | --- |
| AsistenciaOperario | 48 |
| CajaDiaria | 31 |
| ClienteCredito | 2 |
| EmailNotifications | 43 |
| Festivos | 18 |
| FormaPago | 4 |
| GastosCaja | 26 |
| JornadaOperario | 0 |
| LiquidacionOperario | 1 |
| OperarioComisiones | 194 |
| Operarios | 15 |
| Perfiles | 1 |
| PrecioServicioVehiculo | 42 |
| RegistroPropinasOperarios | 5 |
| Servicios | 11 |
| TipoVehiculo | 9 |
| TurnoServicios | 471 |
| Turnos | 413 |
| TurnosDiarios | 10 |
| TurnosMovimientos | 409 |
| Usuarios | 1 |
| ValesOperarios | 48 |

JornadaOperario/LiquidacionOperario/RegistroPropinasOperarios/ValesOperarios estan
vacias; MAX(id)=NULL no reemplaza0/1/5/48. Evidencia de cantidades/candidatos y
watermarks revisada solo desde JSON, no desde SQLite en esta accion.

### Decision De Aprobacion - 2026-11-24

Usuario confirma: "Aprobar solo el manifiesto documental y sus condiciones de preservacion".
La aprobacion cubre exactamente las15 columnas/146 candidatos del informe P4 y
las invariantes documentadas: nulabilidad/defaults,22 secuencias,490 fechas,
valores/tipos no objetivo y seis referencias pendientes sin recuperar/borrar/
reenviar. No modifica tablas del manifiesto, JSON, datos o configuracion.
No declara integridad resuelta, ensayo exitoso ni permiso de aplicar cambios.
Revision de identificadores exactos15/15 coincidente con el JSON; condiciones
contrastadas en la verificacion documental previa, no nuevas lecturas SQLite.

### Autorizaciones Pendientes

Separadamente autorizar P5, origen/destino
nuevo TEMP y operaciones/pruebas del ensayo; no es permiso implicito por P4.
Rollback, no-op segundo pase, equivalencia de datos/schema/FK/referencias antes
del commit y comportamiento ante fallo siguen sin ensayar, no declararlos exitosos.
Compatibilidad de config horaria/fechas y habilitacion operativa siguen fuera de
esta revision. No mezclar ensayo de almacenamiento con clasificacion o despliegue.

### Resultado De Almacenamiento P5 - 2026-11-25

Manifiesto aplicado solo a trial/CarWash.db en nueva raiz TEMP P5-26c93fc7a4894cd199daefa3e29cff15,
no a bases protegidas ni baseline.15 tipos TEXT y146 candidatos exactos; NULL y
nullable/sin DEFAULT preservados,22 secuencias/490 fechas y todo dato/clase no
objetivo conservados. Fingerprint completo de schema/rowid/filas/clases/valores
coincide con esperado antes del commit y al reabrir.29 rollback equivalentes a
baseline y segundo pase no-op/hash cerrado igual. Schema fuera de allowlist sin
cambios; seis referencias/28 movimientos/2 gastos mantienen pendientes y NULL.
No reinterpretacion America/Bogota/config ni normalizacion, P6 o release.
Baseline/respaldo hashes intactos, respaldo nunca conectado SQLite. Informe JSON
P4 y matriz historica conservados. Evidencia y gates reales en quickstart.md.
Supersede estado NO APLICADO solo para esa copia TEMP, no autoriza operacion.

## Propuesta De Manifiesto Por ID P6 - 2026-11-25

**RESULTADO POSTERIOR 2026-11-25: P6 EJECUTADA/VERIFICADA SOLO EN TEMP.**
Instruccion de ejecucion posterior recibida; supera el estado autorizado/no
ejecutado de los antecedentes siguientes, no cambia manifiesto ni condiciones.
Raiz P6-a5ec2328e7ff4ea09f4492b55bc8cf1c, nuevas baseline/trial/33faults/fixtures;
solo archivo P5 trial leido/hash/copiado, nunca SQLite ni escritura al origen.
30filas/58celdas exactas aplicadas en trial; precommit snapshot tipado completo,
33rollbacks/reapertura/no-op hash igual verificados.51sinteticos,1ensayo,2guards,
366regresiones (incluyen51) aprobados, evidencia/identidad en quickstart.md.
Origen/baseline SHA517657EFE7601BC60B7363C8189E269170E4C5E1DC768AB0E512E63EF8DDE743
conservado; trial SHA83EF9AB1AF8937B14C18D51C945FFAFC0956A13F72FE5CF1B3BAAE69A3A0D001.
15TEXT/146valores22secuencias490fechas6referencias pendientes y todos datos/tipos/
esquema fuera de58 celdas iguales. Sin acumulados/estados/control/auditoria/cierre
modificados. Creditos388/391 IdCaja=NULL; diagnostico ASIGNACION_NO_VERIFICABLE
y saldo503 turnos390/396 conservados; TotalFinal discrepante no recalculado.
Efectivo685000,transferencia430000,gastos43450,credito65000,proyeccion efectivo641550
(no conteo). RO/query_only servicio directo con config/authorization double
solo de test, no host/sesion operativa/politicas cambiadas. Sin despliegue,
instalacion/API/otras bases protegidas/T066. Fase completa y detenida; siguiente
solo propuesta documental de bloqueos, no permiso de produccion o ensayo nuevo.

**DECISION POSTERIOR REGISTRADA 2026-11-25: MANIFIESTO APROBADO Y ENSAYO AISLADO
AUTORIZADO, NO APLICADO. P6 NO ejecutada.** Usuario selecciono explicitamente
"Aprobar manifiesto y autorizar ensayo aislado P6". Autoriza futura implementacion
y pruebas solo en nuevas copias TEMP conforme a estos30 IDs/58 celdas y todas
sus condiciones. Registro completo en quickstart.md, Decision P6 Registrada.
Sustituye expresiones de propuesta pendiente/por autorizar que siguen como
antecedentes abajo; tablas por ID y condiciones sin cambios. No modifica JSON
historico, no permite operacion/despliegue/instalacion/API. Esta accion solo
registra y se detiene, sin bases/hash/copias/normalizador/pruebas/ejecucion P6.
Instruccion posterior requerida para ejecutar, no nueva aprobacion del alcance.

Antecedente de preparacion documental (sin ejecucion): solo se
leen los informes conservados review-matrix.json/diagnostic-details.json del
TEMP CarWash.DiagnosticoLegado-20261124-d7bd9534ba2543dcae14e2e98ac69719,
preflight-complete.json de P4 y results/p5-storage-evidence.json de P5. Ninguna
base abierta/copiada/hasheada, ningun normalizador programado en esta revision.
Matriz original con approved=false y JSON historicos intactos; esta propuesta
derivada NO convierte aquellas filas en aprobadas ni autoriza mantenimiento real.

### Fundamento Humano Y Origen Propuesto

Puesto fisico1 no es IdCaja1. Usuario confirmo26 recepciones jornada31 del
21/11/2026 10:07-19:11, movimientos388/391 credito pendiente y gastos25/26 pagados
efectivo. Zona America/Bogota UTC-05:00 sin DST confirmada, sin reinterpretar
fechas o consultar/cambiar config operativa. Conservar seis referencias ausentes
378/382/402 pendientes sin recuperar, borrar ni reenviar. No repetir preguntas
ya resueltas; falta aprobar este manifiesto/ensayo, no esas declaraciones.

Origen futuro propuesto, solo archivo del ensayo P5 ya convertido:
`%TEMP%/CarWash.DecimalText.P5-26c93fc7a4894cd199daefa3e29cff15/trial/CarWash.db`.
SHA256 esperado del archivo cerrado, obtenido de evidencia existente:
`517657EFE7601BC60B7363C8189E269170E4C5E1DC768AB0E512E63EF8DDE743`;
fingerprint logico esperado P5
`D93EE009E1C1506389112843E24FAB2378A22D0DCFA574A4F196D37D234B7675`.
Se solicitaria leer/hash/copiar exclusivamente ese archivo, nunca normalizarlo
ni abrir SQLite sobre el origen. No copiar recursivamente la raiz P5 (contiene
junction de prueba). Original/respaldo/restore/candidata/P4/todas copias P5 quedan
conservados; ningun permiso previo se extiende automaticamente a P6.

Destino futuro por autorizar: `%TEMP%/CarWash.DecimalText.P6-<GUID-N-nuevo>/`,
baseline RO/query_only, trial RW, faults por caso y fixtures sinteticos; builds/
resultados en artifacts/results del mismo root. No creado ni reservado ahora.
Solo nuevas copias con hash/fingerprint igual al origen aprobado, sin reparse,
sidecars inesperados, rutas existentes o escape a bases protegidas. Si cambia
el archivo/estado, bloquear, no reinterpretar esta propuesta para otro snapshot.

### Cambios Propuestos En TurnosMovimientos

Estado previo P4/P5 para todos: IdCaja=NULL y Naturaleza=NULL. IdTurno,
IdFormaPago, MontoPagado TEXT exacto y FechaMovimiento se conservan; las columnas
de referencia no autorizan cambiarlos. Medio1=EFECTIVO,2=TRANSFERENCIA,4=CREDITO
son correspondencias observadas de este snapshot, NO IDs universales: validar
catalogo y unicidad por categoria antes del ensayo; no seed ni resolver a ciegas.
Importe en tabla es precondicion TEXT exacta P5, NO nuevo importe a escribir.

| Movimiento ID | Turno ID conservado | Medio ID conservado | Categoria conservada | Importe TEXT conservado | IdCaja antes | Naturaleza antes | IdCaja propuesto | Naturaleza propuesta |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 382 | 389 | 2 | TRANSFERENCIA | 30000 | NULL | NULL | 31 | COBRO |
| 383 | 387 | 2 | TRANSFERENCIA | 60000 | NULL | NULL | 31 | COBRO |
| 384 | 386 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 385 | 388 | 1 | EFECTIVO | 90000 | NULL | NULL | 31 | COBRO |
| 386 | 393 | 1 | EFECTIVO | 20000 | NULL | NULL | 31 | COBRO |
| 387 | 391 | 1 | EFECTIVO | 30000 | NULL | NULL | 31 | COBRO |
| 388 | 390 | 4 | CREDITO | 30000 | NULL | NULL | NULL | CREDITO |
| 389 | 392 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 390 | 394 | 1 | EFECTIVO | 30000 | NULL | NULL | 31 | COBRO |
| 391 | 396 | 4 | CREDITO | 35000 | NULL | NULL | NULL | CREDITO |
| 392 | 397 | 1 | EFECTIVO | 50000 | NULL | NULL | 31 | COBRO |
| 393 | 400 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 394 | 399 | 1 | EFECTIVO | 70000 | NULL | NULL | 31 | COBRO |
| 395 | 401 | 1 | EFECTIVO | 30000 | NULL | NULL | 31 | COBRO |
| 396 | 403 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 397 | 407 | 1 | EFECTIVO | 40000 | NULL | NULL | 31 | COBRO |
| 398 | 408 | 2 | TRANSFERENCIA | 30000 | NULL | NULL | 31 | COBRO |
| 399 | 404 | 1 | EFECTIVO | 30000 | NULL | NULL | 31 | COBRO |
| 400 | 406 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 401 | 405 | 2 | TRANSFERENCIA | 35000 | NULL | NULL | 31 | COBRO |
| 402 | 410 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |
| 403 | 409 | 2 | TRANSFERENCIA | 80000 | NULL | NULL | 31 | COBRO |
| 404 | 411 | 2 | TRANSFERENCIA | 25000 | NULL | NULL | 31 | COBRO |
| 405 | 398 | 1 | EFECTIVO | 50000 | NULL | NULL | 31 | COBRO |
| 406 | 398 | 2 | TRANSFERENCIA | 20000 | NULL | NULL | 31 | COBRO |
| 407 | 395 | 2 | TRANSFERENCIA | 70000 | NULL | NULL | 31 | COBRO |
| 408 | 412 | 2 | TRANSFERENCIA | 80000 | NULL | NULL | 31 | COBRO |
| 409 | 413 | 1 | EFECTIVO | 35000 | NULL | NULL | 31 | COBRO |

Creditos388/391: solo NULL->CREDITO en Naturaleza, sin caja receptora ni entrada
ficticia. Conservar MontoPagado30.000/35.000 como datos heredados, no nuevos cobros.
Si las reglas de lectura diagnostican IdCaja=NULL, registrar ese diagnostico
esperado y bloquear cierre; no asignar31 para hacer pasar el ensayo. La propuesta
no relaja SourceMoney, reglas de credito ni validaciones existentes.
Movimiento402->Turno410 NO es el turno ausente402; movimiento382->Turno389 NO es
el turno ausente382. Conservar ambos movimientos y sus vinculos sin confundir IDs.
Movimientos405/406 comparten Turno398: conservar sus cobros/medios distintos,
sin fusion, deduplicacion o cambio de importe/identidad.

### Cambios Propuestos En GastosCaja

| Gasto ID | idCaja conservado | Valor TEXT conservado | IdFormaPagoSalida antes | DesembolsoConfirmado antes | IdFormaPagoSalida propuesto | DesembolsoConfirmado propuesto |
| --- | --- | --- | --- | --- | --- | --- |
| 25 | 31 | 35000 | NULL | NULL | 1 | true |
| 26 | 31 | 8450 | NULL | NULL | 1 | true |

Medio1 propuesto solo tras validar categoria EFECTIVO unica del catalogo del
snapshot; true se almacenaria INTEGER1, no string. No cambiar idCaja, Concepto,
Observaciones, fechas o Valor. No tocar vales/descuentos de nomina.

### Allowlist De Efectos Y Preservacion P6

Total30 filas/58 celdas que cambiarian:26 cobros x2=52,2 creditos x1=2 y2 gastos
x2=4. Naturaleza nueva TEXT, IdCaja/medio nuevos INTEGER, desembolso INTEGER1;
IdCaja NULL de2 creditos no cuenta como cambio. No otros INSERT/DELETE/DDL ni
escrituras de importes o acumulados. Todo campo fuera de estas58 celdas conserva
valor y clase SQLite exactos; baseline y tablas de informes originales intactos.

Mantener15 tipos TEXT y146 valores financieros exactos de P5, nulabilidad/defaults,
34 tablas/384 filas,22 secuencias,490 fechas crudas, indices/FK/constraints y
snapshots/estados de notificaciones. Misma jornada31 cerrada/periodo, sin reapertura,
conteo inventado, recierre, nueva caja/control/revision, recalc de CajaDiaria,
Pagado/Estado de Turnos, cliente credito, comisiones o version fiscal. No insertar
CajaOperaciones/CajaAuditoria para simular autorizacion operativa; evidencia
tecnica separada antes/despues con responsable/motivo reales del ensayo por
registrar en futura autorizacion, sin suplantar autores historicos.

Seis referencias pendientes exactas del informe: Facturas4FD4CD8C-CA0B-4B0E-A242-C632EEEE13C6->378,
Facturas437474E4-9EBF-494C-BC35-77B9F1AD8EDC->382, ImpresionesComprobante
88c5e55e-12ea-2a52-4033-3c7dfa6da809->402, EmailNotifications32->402,
ComprobantesRetiro402->402, TurnoServicios458->402. Sin recuperar/borrar/reenviar,
inventar turnos/adjuntos/contactos o declarar integridad resuelta. No recopilar
soportes WhatsApp. El ensayo no habilita produccion aunque sus58 cambios pasen.

### Pruebas Propuestas Y Pendientes De Autorizacion

Solo tras aprobar manifiesto y autorizar implementacion/ensayo: fixtures aislados
primero, luego otra copia TEMP nueva del P5 trial, nunca normalizar P5 mismo.
Comparar30 identidades/estado previo/catalogo/fechas contra informes; rechazar
cualquier diferencia, ID duplicado/ajeno, importe/tipo cambiado o estado parcial.
Transaccion atomica de58 cambios condicionados al estado previo, verificacion
completa del resultado esperado ANTES de commit, fallos inyectados por etapa/
fila y lock con rollback completo; reapertura y no-op segundo pase sin DML y
hash cerrado igual. No aceptacion parcial ni completar un estado mixto.

Resultado esperado compara toda base con baseline excepto allowlist58, incluidas
22 secuencias/490 fechas/6 referencias y clases de todos valores. Mantener FK/
integrity y contrastar diagnosticos de caja/saldo con reglas existentes; no
prometer cierre sin diagnosticos o aplicar excepciones a creditos sin IdCaja.
Regresiones sinteticas de caja/reporte y casos de doble conteo de credito,
movimiento/turno homonimos, medios separados de405/406, gastos descontados una
sola vez, ruta/reparse/hash/precondiciones fallidas. P5 gates no prueban P6.

Mantener RunUsbPrintTests=false, RunPackagedIntegrationTests=false,
RunManualCashAcceptanceTests=false, RunDesktopCompatibilityTests=false,
RunReportIntegrationTests=false y RunDecimalTextStorageTrialTests=false (no
repetir copia/migrador P5). Sin T066/conectados/impresion/envios/API operativa/
instalaciones/despliegue. Builds/intermedios/TRX/evidencia tecnica minima en
TEMP nuevo; no volcar datos personales o cuerpos HTTP/notificacion.

Pendientes: aprobar o rechazar este manifiesto30 IDs/58 celdas y su alcance;
autorizar por separado lectura/copia del P5 trial, implementacion/pruebas y
ensayo clasificacion en nuevo TEMP, con responsable/motivo tecnico registrados.
Catalogo y compatibilidad de lecturas/diagnosticos se verificaran bajo ese
permiso, no con nuevas conexiones ahora; discrepancia bloquea sin inventar.
No instalacion, reemplazo de bases, API/escritorio/celular actualizado ni release
autorizados aqui. Detener esta accion tras presentar propuesta para autorizacion.

## CajaControl (Proposed)

- IdCaja: PK, relacion restrictiva con CajaDiaria.
- Revision: entero largo monotono >=0, incrementado por cambios relevantes.
- EnRevision: bool, solo para corregir una caja historica cerrada.
- RevisionAbiertaPor/RevisionAbiertaEnUtc/MotivoRevision: datos de reapertura.
- IdCierreVigente: identificador del ultimo cierre confirmado; no se elimina
  durante reapertura ni se modifican sus datos.
- Estado efectivo derivado: ABIERTA si Estado=true y no EnRevision; EN_REVISION
  si Estado=false y EnRevision; CERRADA si Estado=false y no EnRevision.
- Estado=true y EnRevision=true, o varias cajas operativas abiertas: conflicto
  de datos, nunca elegir FirstOrDefault arbitrariamente para un cierre.

Lectura de legado sin metadata no inserta filas: revision efectiva inicial0,
fuente declarada y hash del resumen. Crear control en la primera escritura
autorizada, dentro de transaccion, no mediante GET. Indice/control de apertura
impide dos cajas operativas nuevas; si ya existen duplicadas, diagnosticar sin borrar.

## CajaCierres (Proposed)

- Id: UUID PK; IdCaja con FK restrictiva; Version >=1.
- UNIQUE(IdCaja, Version); IdCierreAnterior opcional y restrictivo.
- Origen: VERIFICADO o LEGADO_NO_VERIFICADO.
- ConfirmadoPorId y fecha UTC; nombre de responsable capturado cuando conocido.
- RevisionFuentes y ResumenToken; datos del periodo/localidad/zona de negocio.
- SnapshotJson versionado: apertura, cobros por medio, credito pendiente,
  egresos/vales clasificados, efectivo esperado y detalle financiero minimo
  (identificadores, fecha, importe, categoria y nombre de medio capturado).
- EfectivoContado, Diferencia y JustificacionDiferencia; dinero invariante,
  diferencia firmada. En snapshot legado desconocidos permanecen null.
- MotivoRevision de origen para recierres; version reemplazada derivada del
  puntero de CajaControl, sin reescribir el snapshot previo.

No enlazar detalle del snapshot por FK a un cobro/turno borrable. Una consulta
historica lee snapshot, no hace JOIN con entidades actuales para recalcularlo.
El snapshot no necesita telefonos, correo, credenciales ni documentos del cliente.
Para un cierre antiguo, preservar cifras declaradas originales al reabrir con
autorizacion; mostrar su falta de verificacion y no inventar un conteo historico.
Sin snapshot, versionEsperada=0: reapertura crea snapshot legado version1 y
control de revision atomicos; el recierre verificado genera version2. La lectura
anterior no fabrica ni inserta version1.

## CajaAuditoria (Proposed)

- Id: UUID PK; IdOperacion unico; Accion: CIERRE, REAPERTURA, RECIERRE,
  CORRECCION_COBRO, BORRADO_COBRO, BORRADO_TURNO
  o correccion administrativa de gasto/vale.
- AutorId obtenido de sesion; fecha UTC; motivo obligatorio en correcciones.
- IdsCajaAfectadas e identificadores de entidades antes de borrar; no FK a
  entidades eliminables. Relacion con comando persistido/snapshots conservados.
- AntesJson/DespuesJson: importes, medios, referencias y estados necesarios para
  explicar impacto; no copiar secretos ni datos de clientes no necesarios.
- Auditoria append-only; sin endpoint general de UPDATE/DELETE.

Un borrado confirmado elimina filas operativas, no deja flags de anulacion.
La auditoria identifica la operacion aunque un reintento encuentre el registro ausente.

## CajaOperaciones (Proposed)

US4 evidence2026-11-23: independent SQLite writers confirm one result/audit and
monotonic revisions; exact replay remains stable after deletion and across
opening/reopening transitions. Different UUID payload/author/type/target conflicts.
Correction/deletion increments every affected jornada once. A blocked writer
returns503 without effect/evidence; original UUID can be reused explicitly after
the lock releases. Unknown in-flight lookup404 can later resolve to committed
evidence. No entity, index, retention or snapshot schema change was needed.

- IdOperacion: UUID global PK; Tipo, Objetivo, AutorId y PayloadHash canonico.
- IdsCajaAfectadas; ConfirmadaEnUtc; HttpStatus y ResultadoJson estable.
- Guardar resultado exitoso en la misma transaccion que efecto y auditoria.
- UUID repetido con autor/tipo/objetivo/payload iguales devuelve mismo resultado;
  diferente payload o alcance devuelve conflicto, nunca ejecuta otro efecto.
- No borrar comandos de operaciones financieras confirmadas dentro de esta
  funcionalidad: el borrado de un turno no borra su evidencia de idempotencia.
- No guardar fallo de infraestructura como exito. Ausencia del UUID no prueba
  que una solicitud aun en curso no vaya a confirmar; reintento usa el mismo UUID.

## Financial Invariants

1. Efectivo esperado = apertura + cobros COBRO/efectivo - gastos confirmados
   en efectivo - vales confirmados en efectivo. Diferencia = contado - esperado.
2. Transferencia/datafono son ingresos distintos del efectivo. CREDITO no es
   ingreso de dinero. Pendiente se calcula por turno de credito distinto usando
   su valor y cobros reales de todas sus jornadas, sin sumar deuda dos veces.
3. Un cobro posterior de deuda pertenece a la caja que lo recibe; no mover los
   cobros previos del turno. Mantener finalidad operativa de credito existente;
   Pagado por si solo no demuestra ingreso de efectivo.
4. Importes se leen como decimal y se suman exactamente, no mediante double/FLOAT.
   Entrada nueva: decimal invariante con hasta dos decimales; importe de movimiento
   positivo, conteo >=0, motivo trimmed1..500 y sin overflow. No redondear legado
   ambiguo para producir coincidencia. UI puede aceptar formato es-CO y convertir.
5. Ids validos, referencias existentes y clasificaciones univocas. Ausencia de
   relacion/fecha/monto verificable relevante bloquea, no se descarta de una suma.
6. Todo writer incrementa revision de las cajas afectadas. Hash de resumen cubre
   revision, valores de apertura, todas las fuentes relevantes y catalogos;
   cambio tras revisar exige nueva revision del usuario.
7. Cierre, reapertura, correccion y borrado se serializan con los otros writers
   en SQLite BEGIN IMMEDIATE; no permitir confirmacion en datos parciales.

## State Transitions

| Current state | Command | Result |
| --- | --- | --- |
| Sin caja operativa | Apertura autenticada | ABIERTA, sin cierre confirmado |
| ABIERTA | Cobro/gasto/vale nuevo | ABIERTA, revision++ |
| ABIERTA | Cierre con resumen vigente | CERRADA, Estado=false, snapshot nuevo |
| CERRADA | Reapertura admin con motivo | EN_REVISION, Estado sigue false, snapshot anterior intacto |
| EN_REVISION | Corregir/borrar existente admin | EN_REVISION, revision++, sin admitir operaciones nuevas |
| EN_REVISION | Recierre admin con resumen/conteo | CERRADA, snapshot siguiente y puntero vigente nuevo |
| CERRADA o EN_REVISION | Operacion nueva | Rechazo; no asignar a otra caja automaticamente |

Cerrar ventana de revision no cancela ni revierte correcciones confirmadas: la
revision queda identificada hasta el recierre. No agregar una cancelacion que
restaure filas borradas o altere snapshots sin regla expresamente solicitada.

## Deletion Graph And Multi-Jornada Safety

US2 checkpoint2026-11-23 enabled scoped physical deletion and payment/outflow
correction only for open jornadas. US3 now additionally permits authorized
EN_REVISION, preserving every immutable closure. Impact reads do not create metadata;
they include effective revision0/version0 for legacy without control/closure,
all origin/payment cajas, minimal child IDs and relevant financial values/states.
The fingerprint covers dependencies and catalogue as well as amounts/revisions.

Explicit IdTurno traversal does not depend on legacy FK cascades being present.
Unknown tables with IdTurno or unsupported FK paths, and unsupported payroll
rows for the assigned operator, block rather than guess ownership. Payroll
tables without a supported operator mapping block conservatively when nonempty.
Issued invoices and active/uncertain external rows remain blockers. Permitted
notification terminal states are ACCEPTED/FAILED/NOT_APPLICABLE, plus DELIVERED
for WhatsApp; print jobs only SUBMITTED/FAILED. Other states are not discarded.

Deletion/recalculation, audit, revision and persisted result share the existing
nondeferred transaction. Audit failure rolls back already executed child DELETEs.
UUID lookup precedes deleted-target lookup, enabling exact replay without
resurrecting rows. Correction of a final payment can clear Pagado/Estado/end date
when balance reopens; commission uses existing base/percentage, not client input.
Expenses/vouchers change only amount/medium. A discounted voucher or inconsistent
disbursement state blocks; no payroll discount/date rewrite or bank refund.

EF child saves verify parent existence within their write transaction, including
stale tracked-parent cases. Retirement issue/confirmation and service mutations
serialize parent/state checks; invoice issuance already owns that transaction.
Print enqueue/claim and notification claims require a parent atomically. Email
and WhatsApp persist SENDING before external I/O; no network call holds the cash
transaction. The shared worker delegates to these guards, not a process mutex.

- Cobro: factura del turno bloquea; bloquear si caja cerrada sin revision.
  Auditar, borrar movimiento y recalcular saldo coherente en una transaccion;
  no usar PUT fusionador general de Turnos para revertir banderas financieras.
- Turno completo: obtener todas las cajas de sus cobros. Todas deben estar
  abiertas o en revision autorizada; si una esta cerrada, solicitar reapertura
  de esa jornada. Validar versiones de todas, no solo caja de ingreso del turno.
- Alcance por IdTurno: TurnosMovimientos, TurnoServicios, ComprobantesRetiro,
  EmailNotifications, WhatsAppNotifications e ImpresionesComprobante, y padre.
  Bloquear factura y dependencias externas activas/inciertas; no enviar ni imprimir.
- GastosCaja, ValesOperarios, RegistroPropinasOperarios, JornadaOperario y
  LiquidacionOperario no se eliminan por coincidencia de caja/operario.
- Chequeo de factura y toma/creacion de hijos comparten transaccion/guardia de
  existencia con borrado; un hijo nuevo no puede quedar confirmado tras borrar padre.
- Nomina ya liquidada o relacion no soportada: DEPENDENCY_LOCKED; mantenimiento
  separado, no cascada inventada. No realizar devoluciones de dinero por DELETE.

## Schema Evolution And Compatibility

Aplicar DDL aditivo en inicializador idempotente de la API, con PRAGMA table_info
y transaccion; no recrear ni seedear tablas existentes. Sin backfill automatico
de cajas, medios o dinero operativo. Probar repeticion del bootstrap, rollback y
metadata PK/index sobre fixture nueva y copia sintetica del esquema versionado.
Indices propuestos: movimiento(IdCaja, FechaMovimiento, PK), gasto/vale(idCaja),
cierre(IdCaja,Version) unico, comando UUID PK y auditoria por caja/fecha.

Actualizar AppDbContext, SQL versionado SQLite y DDL SQLServer equivalente al
implementar; esto no agrega soporte SQLServer al runtime. Datos BIGINT/TEXT/FLOAT
heredados se reconocen solo en formatos comprobados; diagnostico ante ambiguedad.
La normalizacion de datos operativos es una puerta de mantenimiento con respaldo
y autorizacion separada, no una migracion silenciosa al arrancar.