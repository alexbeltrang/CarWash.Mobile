# Feature Specification: Cierre de caja sencillo y confiable

**Feature Branch**: Sin crear ni cambiar rama.

**Created**: 2026-11-22

**Status**: Fases1..7 completas,69/69 tareas; SC-002 manual/T066 validada el2026-11-24.
Entrega local PC/Android instalada el2026-11-25; alcance/evidencia en quickstart.md.

**Input**: User description: "Revise en el aplicativo de escritorio el cierre de caja diario. Quiero un cierre mas sencillo y confiable: cada movimiento actualiza CajaDiaria y una eliminacion o correccion puede dejarla inconsistente. Ajuste el cierre y la correccion de turnos y movimientos, o proponga un cierre con mejores practicas."

## Entrega Local Instalada Tras Correccion - 2026-11-25

### Correccion Android: autorizacion al cargar ingreso

Incidencia posterior: login exitoso seguido de mensaje de red. Diagnostico de
solo lectura: tipos y servicios HTTP200, getCajaActiva HTTP401 sin Bearer.
Ingreso debe enviar la sesion existente en sus solicitudes, incluida la
reconsulta de caja antes de guardar. Usar exclusivamente el servidor emisor
de la sesion (tambien cuando login uso el alterno), sin redirecciones ni
reenviar credenciales a otro servidor. Un401 o token ausente exige nuevo login,
no mensaje de fallo de red ni reintento alterno. Si ya comenzo una escritura,
priorizar revision del envio incierto y conservar su marcador. Conservar configuracion,
marcador pendiente y reglas de caja; sin escrituras operativas de prueba.
Validacion de esta correccion se registra en quickstart.md.

Por solicitud expresa posterior del usuario se corrigio aislamiento en la copia
de fuentes y se verificaron IDs/metadatos/manifiestos de ambos APK ANTES de
connectedDebugAndroidTest: paquete temporal separado,5/5 PASS, instalacion
operativa Android intacta durante esa prueba. API publicada saneada y escritorio
verificados sobre copias de candidata sin mutacion; respaldo fresco restaurado
y comparado antes de reemplazo atomico de base. Usuario libero conexion Letos
que bloqueaba el primer reemplazo; no se cerraron procesos ajenos.

API autocontenida instalada como tarea SYSTEM/Highest al iniciar Windows,
firewall solo Private/LocalSubnet/TCP5197, lecturas PC200 y proteccion401.
Escritorio instalado, hashes y arranque real verificados. Android actualizado
con install -r, hash exacto y firstInstallTime conservado; pantalla operativa
autenticada observada. TCP desde celular verificado, HTTP directo del helper
ADB no confirmado: no declarar E2E manual nuevo. Configuracion/contratos/reglas
sin cambios funcionales. Original de base y escritorio retenidos para reversion
y respaldo completo conservado. No recuperacion retroactiva de datos privados
del incidente anterior; ahora no nueva desinstalacion ni borrado local.
Detalle, hashes y limitaciones en quickstart.md; no nuevo Setup.exe/release general.

## Antecedente: Entrega Reanudada Y Detenida - 2026-11-25

Autorizacion de entrega con candidata limpia/respaldo integro y limites en
quickstart.md; token administrativo ahora comprobado. Respaldo consistente y
restauracion completos,14 maestros coincidentes y adaptacion aislada de15 tipos
monetarios en cinco tablas vacias aprobados, sin sustitucion de base PC.
Build escritorio,129 pruebas API/probe,122 JVM y APK/lint aprobados.

La prueba conectada de retiro5/5 NO cumple aislamiento: applicationId final
quedo operativo y Gradle desinstalo la app al terminar. Se reinstalo y abrio
el APK anterior respaldado, hash identico; datos/configuracion local anteriores
no conservados ni recuperacion certificada. Incumple actualizacion sin borrar
datos locales; entrega DETENIDA, no activada ni aprobada. API/escritorio/base PC
no reemplazados y preservacion posterior de base/candidata/respaldo verificada.
Resolver incidente y verificar ID final de pruebas antes de cualquier reanudacion.
No cambios de reglas/contratos funcionales ni reapertura de69 tareas historicas.

## C1+T1 Lecturas Compatibles Autorizadas - 2026-11-25

Alcance API/tests/documentos autorizado en quickstart.md; instruccion posterior
recibida para implementar y probar SOLO fixtures sinteticos nuevos. CREDITO con
medio/naturaleza/importe/fecha/turno/origen verificables puede leerse como deuda
sin caja receptora; COBRO y receptora indicada invalida no quedan exentos.
Fuentes/resumen/saldo deben coincidir y no descontar CREDITO como recepcion.
Los comandos y cierres conservan validaciones estrictas anteriores y no adquieren
permisos por mejorar lecturas; caja cerrada permanece cerrada.

T1 agrega conciliacion opcional de lectura, sin cambiar campos existentes:
declarado/proyectado/diferencia documental/conteo desconocido y procedencias,
preservando TotalFinal y su advertencia. Diferencia no equivale a arqueo ni
causa probada. Lecturas sin escrituras. No nueva ruta, UI, ajustes de datos,
acceso/hash/copias de bases conservadas, P5/P6/T066, despliegue o API operativa.
Seis referencias pendientes sin recuperar/borrar/reenviar. Pruebas nuevas deben
demostrar casos positivos/negativos, contrato compatible y guardas de comandos.

Resultado de esta fase: compilacion API/tests y30/30 nuevos casos C1/T1 aprobados;
regresion sintetica caja/reporte345/345 (incluye30 nuevos),0 fallos/omisiones.
Evidencia y limites en quickstart.md; fase API/tests/documentos completada,
sin nueva verificacion real ni entrega operativa. No avanzar automaticamente.

## Propuesta Documental P6 - 2026-11-25

Resultado posterior2026-11-25: P6 COMPLETA SOLO TEMP, ejecutada por instruccion
posterior y mismo manifiesto30 IDs/58celdas; no otras clasificaciones. Root
P6-a5ec2328e7ff4ea09f4492b55bc8cf1c; P5 trial solo FILE origen conservado, nuevas
baseline/trial/33faults/fixtures, evidencia en quickstart.md.51sinteticos1ensayo
2guards366regresiones aprobados (366incluye51),rollback/precommit/no-op validos.
15TEXT146valores22seq490fechas6referencias y todo no-target/schema/tipos iguales.
Solo26cobros31/COBRO,388/391CREDITO IdCaja=NULL,25/26efectivo/true; no recalc de
estados/cache/cierre/auditoria. Permanecen diagnosticos388/391/saldo503 y
discrepancia TotalFinal, CERRADA/PuedeCerrar=false; no produccion resuelta.
Lecturas RO con config/auth double solo test, sin API/politicas alteradas.
Sin instalacion/despliegue/T066/otras bases protegidas. Sustituye estados
no ejecutada siguientes, no autorizacion de operacion. Detener fase; proximo
solo propuesta documental de bloqueos, no mas ensayos o cambios automaticamente.

Decision posterior2026-11-25: usuario selecciono "Aprobar manifiesto y autorizar
ensayo aislado P6". Manifiesto30 IDs/58 celdas APROBADO y futura implementacion/
pruebas aisladas en nuevas copias TEMP AUTORIZADAS exactamente bajo condiciones
de data-model.md/quickstart.md; sustituye estado no aprobado del antecedente
siguiente. P6 NO ejecutada. Solo registrar y detenerse ahora; no bases/hash/
copias/normalizador/pruebas/API/instalacion. Ejecucion exige instruccion posterior,
no nueva aprobacion del mismo alcance; despliegue/operacion siguen excluidos.

Manifiesto por30 IDs/58 celdas en data-model.md, NO aprobado/aplicado:26 cobros
con IdCaja31/COBRO,388/391 solo CREDITO sin receptora, gastos25/26 efectivo/true.
Sin cambiar importes/medios de movimientos/fechas/estados, inventar caja de
credito o cierre. Nuevo TEMP propuesto desde archivo trial P5, protegido sin
SQLite/escrituras.15 tipos TEXT/146 valores y22 secuencias/490 fechas/6referencias
pendientes preservados; no integridad resuelta. Pruebas futuras/precondiciones
y autorizacion separados en quickstart.md; no bases/normalizador/ensayo P6/
instalaciones/API en esta accion. Detener tras presentar propuesta para decision.

## P5 Almacenamiento Verificado - 2026-11-25

P5 completa exclusivamente en copias TEMP nuevas del respaldo verificado,
sin SQLite en respaldo/original/candidata/restore/P4. Migrador manual sin startup
convierte15 tipos a TEXT y146 valores exactos; preserva nullable/sin DEFAULT,
22 secuencias,490 fechas y todo dato no objetivo.29 fallos revertidos completos,
reapertura/integridad/FK y segundo pase sin cambios verificados. Gate final51/51,
ensayo1/1 y regresiones caja/reporte315/315,0 omitidos. Seis referencias y
clasificaciones incompletas se conservan pendientes, no integridad resuelta.
Sin normalizacion, instalaciones, API operativa, T066 o P6. Evidencia/limites
y guardia junction Windows real1/1 en quickstart.md; no permiso de release.

## P4 Preflight De Lectura Completo - 2026-11-24

Autorizada solo copia de archivo del respaldo completo verificado a TEMP unico.
SQLite conectado exclusivamente a esa copia, ReadOnly/query_only y transaccion
de lectura; original, respaldo y candidata limpia sin conexiones ni escrituras.
Hash respaldo/copia conservado; integrity_check=ok y0 violaciones FK declaradas.
Inventario:34 tablas,34 indices explicitos,0 vistas/triggers,22 secuencias y490
valores de fecha crudos. Las15 columnas siguen FLOAT nullable;146 valores REAL,
todos enteros representables exactamente como decimal, verificados por igualdad
racional IEEE754 independiente. ValesOperarios vacio no prueba otros respaldos.
Revision humana posterior: zona Bogota, Colombia confirmada, America/Bogota
(UTC-05:00, sin horario de verano); politica confirmada: conservar las seis
referencias huerfanas a378/382/402 como pendientes, sin recuperar, borrar ni
reenviar. No declara integridad resuelta ni autoriza despliegue.28 movimientos y2 gastos siguen sin
clasificacion completa; declaraciones humanas previas conservadas, no aplicadas.
Sin normalizacion, migrador, pruebas conectadas, instalaciones, T066 o API
operativa. P4 completa como diagnostico, P5 bloqueada/no autorizada, no despliegue.
Evidencia, IDs y limites en quickstart.md; sin soportes WhatsApp ni datos de contacto.

### Decisiones P4 Registradas - 2026-11-24

Usuario: "BOGOTA - COLOMBIA" y conservar las seis referencias como pendientes,
sin recuperar, borrar ni reenviar. America/Bogota verificada con TimeZoneInfo;
configuracion operativa no consultada/modificada, fechas no reinterpretadas.
El informe JSON original permanece como snapshot anterior a las confirmaciones.
Manifest de cambios por campo, preservacion de nulabilidad/secuencias y permiso
P5 siguen pendientes. Solo revision documental; ninguna base abierta, ningun
migrador/normalizacion/instalacion/API operativa ni P5 ejecutados en esta accion.

### Manifiesto P4 Propuesto - 2026-11-24

Revision exclusivamente documental del JSON y decisiones: allowlist15 columnas
float -> TEXT y146 candidatos exactos, sin aplicar. Preservar notnull=0/sin
DEFAULT, todas22 secuencias,490 fechas crudas,34 tablas/384 filas y seis referencias
pendientes; mantener clasificaciones NULL y otros valores/tipos. Tabla por campo,
watermarks completos y condiciones en data-model.md. Usuario aprueba posteriormente
solo el manifiesto documental y preservacion el2026-11-24, no aplicado;
P5/rollback/idempotencia/ensayo/deployment no ejecutados. No bases abiertas,
normalizacion, migradores, instalaciones ni API operativa en esta revision.

## P3 Decimal TEXT Verificada - 2026-11-24

P3 completa exclusivamente en aislamiento: DDL SQLite vacio alinea15 columnas
TEXT con EF; tipo, escritura/lectura exacta y rollback sintetico verificados.
No se alteran contratos HTTP/JSON o reglas de negocio. API386/386, escritorio
compilado/probe1/1, Android JVM122/122 y APK/lint correctos, sin omisiones.
No repetir T066, instalar, ejecutar pruebas conectadas ni abrir original/respaldo/
candidata. SQL Server/columnas ajenas conservados. P4 y despliegue pendientes,
sin permiso implicito; este DDL no migra ni convierte FLOAT preexistente.
Evidencia/comandos actualizados en quickstart.md.

## Clarifications

### Session 2026-11-22

- Q: Como retirar turnos y cobros errados? A: Borrado definitivo de registros
  operativos, no anulacion; conservar auditoria independiente del impacto.
- Q: Como corregir una caja cerrada? A: Reapertura controlada por administrador,
  seguida de nuevo cierre, conservando las versiones anteriores.
- Q: Se permite cerrar con diferencia entre efectivo contado y esperado?
  A: Si, confirmado por el usuario el 2026-11-22; exigir justificacion cuando
  la diferencia no sea cero y conservar conteo, esperado y diferencia firmada,
  sin modificar cobros ni saldos para hacerlos coincidir.

- Compatibilidad autorizada de fase 1: el usuario confirma "debe ser en 60mm".
  Alinear nuevos trabajos de ingreso, copias y factura a 60 mm, conservar
  lectura/snapshots historicos y no imprimir fisicamente ni desplegar.
  No cambia reglas de caja ni autoriza comenzar fase 2. Android JVM/APK/lint
  validados el 2026-11-22; UI fake RetiroScreenTest 5/5 aprobada en celular el
  2026-11-23 con paquetes temporales aislados, app operativa sin reemplazo ni
  borrado de datos. No imprimir ni desplegar; evidencia en quickstart.md.

### Session 2026-11-23

- Autorizacion: ejecutar unicamente fase 2 con pruebas aisladas, sin desplegar
  ni modificar datos operativos. T004-T016 implementadas; 168/168 casos API
  pasan (62 fundacionales y106 regresiones), evidencia en quickstart.md.
- Disponible en fuente: persistencia aditiva, frontera SQLite/revisiones/UUID,
  lector diagnostico sin escrituras y rechazo de writers financieros legacy.
  GET caja conserva objeto/404/fallo con sesion; ingreso Android conserva su
  payload, valida caja operativa e incrementa revision atomicamente.
- Checkpoint historico de fase2: aun no se habilitaban comandos ni UI de US1.
  Los clientes financieros antiguos no son compatibles con esta API en
  desarrollo. No desplegar una mezcla de versiones.
- Autorizacion posterior: ejecutar unicamente fase3/US1 con pruebas aisladas,
  sin desplegar ni modificar datos operativos. T017-T032 completadas: apertura,
  resumen, cierre version1, cobros/gastos/vales atomicos y cinco formularios
  existentes migrados a cliente tipado; 192/192 pruebas API y probe1/1 pasan.
- Integracion de US1: lectura autenticada de saldo por turno y comando de
  asignacion/liberacion de operario con revision de caja y reglas existentes
  de comision diaria calculadas en servidor. No se modifica payload Android.
- Confirmaciones solo tras resultado persistido; respuesta perdida o lookup
  denegado conservan UUID/entradas, y resumen obsoleto exige refrescar y volver
  a confirmar. Factura opcional solo despues de pago final confirmado.
- Checkpoint historico de fase3: US2/US3 y matriz completa US4 pendientes; sin correccion/borrado
  administrativo, historico consultable ni reapertura/recierre habilitados.
  Evidencia, limites y puerta de release separada en quickstart.md.
- Autorizacion posterior limitada a fase4/US2, T033-T044: impacto administrativo,
  movimientos paginados, correccion/borrado de cobro, borrado fisico de turno y
  correccion de gasto/vale implementados. Motivo, confirmacion, token/revisiones,
  auditoria independiente y UUID se validan en una unica transaccion.
- Factura, nomina liquidada/no mapeada y trabajos/notificaciones activos o
  inciertos bloquean; caja cerrada tambien. Coordinacion de padres/hijos y
  claims antes de efectos externos; no devoluciones, envios ni impresiones
  como consecuencia de corregir/borrar. Caja y fecha de cobro no se reasignan.
- FrmConsultaMovimientosCaja conserva su consulta existente e integra seleccion
  de jornada/cobro, impacto de cobro o turno, nuevo importe/medio, motivo y
  confirmacion destructiva default No. Conserva datos/UUID ante incertidumbre
  y consulta resultado persistido antes de reintento explicito.
- Evidencia US2: 30/30 casos focales, regresion API245/245, MSBuild x64 aislado
  salida0 y probe compilado1/1; capturas normal/minima revisadas. T001-T044
  completas,25 pendientes en el checkpoint historico de fase4; entonces no se
  ejecutaron US3/US4 ni gates de release.
- Autorizacion posterior limitada a fase5/US3, T045-T055: historico paginado por
  rango y detalle por version, reapertura administrativa y recierre implementados
  en API y formularios existentes. Cada version conserva snapshot inmutable,
  responsable, conteo, diferencia y motivo; solo cambia el puntero vigente.
- La reapertura mantiene Estado=false y habilita exclusivamente correcciones
  de existentes en EN_REVISION; caja operativa, altas nuevas y Android no cambian.
  Borrado multijornada exige reabrir cada caja cerrada afectada. Cerrar la ventana
  no cancela revision ni restaura registros eliminados.
- Legado sin snapshot se consulta como version0 no verificada sin escribir.
  Reapertura autorizada captura cifras declaradas version1 con conteo/autor/fecha
  de confirmacion desconocidos null; recierre genera version2 verificada.
- Evidencia US3:21/21 nuevos casos, regresion API266/266, MSBuild x64 salida0,
  probe compilado1/1 y capturas normal/minima revisadas. T001-T055 completas,
  14 pendientes T056-T069. Sin fase6, despliegue ni cambios operativos.

- Autorizacion posterior limitada a fase6/US4, T056-T063:43 casos nuevos con
  conexiones independientes, barreras y fakes verifican UUID global, cierre frente
  a cobro/gasto/vale, apertura/reapertura, correccion/borrado multijornada,
  hijos/factura/notificaciones/trabajos, tokens y timeout SQLite. Las guardias
  existentes pasan; no fue necesaria una reparacion de fuente de produccion.
- Consulta404 de un UUID en curso no prueba fallo: el comando puede confirmar
  despues. Probe ampliado comprueba doble clic, cancelacion local/Dispose,
  respuesta perdida y recuperacion del cierre/recierre con el UUID original,
  sin otro efecto, version ni auditoria. Reintento sigue siendo explicito.
- Evidencia US4:61/61 matriz+writers legacy,309/309 regresiones API (175 caja
  y134 regresiones), MSBuild x64 aislado y probe compilado1/1. Diagnosticos
  sin errores. T001-T063 completas; T064-T069 pendientes. Detenerse en fase6:
  sin DDL versionado, gates finales, despliegue ni datos/configuracion operativa.

## User Scenarios & Testing *(mandatory)*

### Evidencia De Fase7 - 2026-11-24

- Solo T064-T069 autorizadas. DDL SQLite sincronizado con inicializador aditivo;
  base vacia34 tablas/34 indices, repeticion y metadata pasan sin seeds ni
  backfill. SQL Server es equivalencia documental, no motor habilitado ni
  validacion runtime; dinero nuevo como texto y JSON de auditoria en INCLUDE.
- Contrato movil sin cambios: objeto/404/fallo de caja, RegistrarTurno y
  exclusion de revision historica pasan. Dos pruebas JVM nuevas verifican
  que503 no es caja cerrada y que un objeto historico no inicia escrituras.
  No cambios en fuente de produccion Android, API ni escritorio en esta fase.
- Gate API327/327 (177 caja+150 regresiones); escritorio MSBuild x64 salida0
  y probe1/1; Android ingreso58/58 y final122/122 JVM, assembleDebug/lintDebug
  exitosos en TEMP. Lint18 advertencias,0 errores; no UI fisica ejecutada.
- Resumen HTTP con10.000 movimientos sinteticos0.10/0.20:30 muestras tras3
  calentamientos, p95=277.99ms en gate final, total exacto1500/esperado1600,
  sin escrituras. No se requirio optimizar ni alterar reglas financieras.
- Probe: tab order/nombres accesibles/cancelacion y capturas normal/minimas
  verificadas; recorrido automatizado de cierre268.41ms, NO medicion humana.
  SC-002 sigue abierto: falta cajero en sesion manual aislada para confirmar
  revision/confirmacion<2min tras el conteo, sin incidencias. T066 no completada;
  T064/T065/T067/T068/T069 completas,68/69 total. No entrega operativa.
- Evidencia, intentos fallidos y reanudacion limitada en quickstart.md.

- Reanudacion solo T066 el2026-11-24: preflight/compilacion1/1 y MSBuild x64
  salida0; harness interactivo opt-in, sin fuente de produccion cambiada.
  Intento manual1/1 fallido por timeout600s, sin observacion/XML/captura ni
  evidencia de cierre persistido. El usuario aclara que no estaba presente:
  sesion desatendida, no defecto de UI ni tiempo humano>2min demostrado.
  Probe normal1/1 pasa con modo manual deshabilitado. SC-002/T066 pendientes,
  68/69; confirmar presencia antes de otro arranque. Sin entrega operativa.

- Reanudacion atendida solo T066 el2026-11-24: cajero confirma presencia/listo
  antes de preparar y justo antes de abrir nueva fixture TEMP. Preflight1/1,
  MSBuild x64 salida0/manual1/1 pasan. Observacion humana27637.10ms (<2min),
  conteo270, diferencia0, version1 visible/persistida, actor3 y una operacion/
  auditoria; sin efectos externos. Cajero confirma "Si, sin incidencias";
  captura revisada sin solapamientos. P95/capturas/accesibilidad anteriores
  conservados, no simulacion automatica del conteo. SC-002/T066 completas,
  69/69; bloqueo previo historico. Sin cambios funcionales ni entrega operativa.

- Solicitud posterior de despliegue2026-11-24: diagnostico operativo solo lectura
  y respaldo/restauracion aislada autorizados y ejecutados.28 movimientos y2
  gastos presentan clasificacion incompleta; no cajas activas. Puerta de release
  BLOQUEADA, sin instalar clientes ni iniciar API Wi-Fi/normalizar.69/69 tareas
  siguen completas; no hay cambio de requisitos ni entrega realizada.

- Diagnostico posterior autorizado solo en copia2026-11-24:28 movimientos con
  IdCaja/Naturaleza nulos, gastos25/26 sin medio/desembolso. Referencias de turno
  existen y apuntan a origen31, pero eso no autoriza caja receptora. Importes
  REAL/FLOAT incompatibles con lector exacto; normalizacion requiere diseno de
  almacenamiento y aprobacion humana.2 facturas sin padre y1 trabajo/correo sin
  padre deben conservarse, no reconstruirse. Copia/respaldo sin cambios; matriz
  de30 filas sin propuestas/aprobaciones, plan por fases en quickstart.md.
  No cambios funcionales, migracion, originales o entrega;69/69 conservadas.

- Revision humana posterior2026-11-24: usuario declara caja receptora1 para
  movimientos382..409, confirma medios registrados y gastos25/26 pagados en
  efectivo. Soportes externos por WhatsApp no se almacenan ni se solicitan aqui;
  solo declaraciones/pendientes, sin nuevo flujo de mensajes. La copia contiene
  solo idCaja31: identidad1/puesto/jornada y significado COBRO/CREDITO pendientes,
  sin equivalencia inferida. Referencias ausentes y REAL/FLOAT siguen bloqueantes.
  Declaraciones separadas de matriz diagnostica inmutable; sin aplicar valores,
  migrar, instalar o iniciar API. Detalle en quickstart.md;69/69 conservadas.

- Aclaracion humana posterior2026-11-24: caja1 es el puesto fisico, no ID de
  jornada;388/391 declarados credito pendiente y los otros26 movimientos cobros
  recibidos. Gastos25/26 pagados en efectivo. Pendiente confirmar asignacion a
  jornada31, sin equivalencia automatica; referencias ausentes/REAL siguen
  bloqueantes. Solo declaraciones, sin soportes ni valores aplicados o entrega.

- Confirmacion posterior2026-11-24: el usuario confirma que los26 cobros recibidos
  corresponden a jornada31 del21/11/2026 entre10:07 y19:11. Asignacion/naturaleza
  de esos cobros confirmadas solo en revision, sin volver a preguntarlas;388/391
  siguen credito pendiente y gastos25/26 pagados en efectivo. Referencias ausentes
  y REAL/FLOAT pendientes; matriz/bases intactas, sin ensayo/migracion o entrega.

- Revision posterior2026-11-24 de referencias378/382/402 y plan monetario: informe
  guardado identifica2 facturas huerfanas, solicitud de impresion SUBMITTED y
  correo32 ACCEPTED; no prueban impresion/entrega ni causa de ausencia. Propuesta
  de conservacion sin reconstruir/borrar/reenviar y diseno TEXT exacto por campo,
  evitando REAL en parametros/agregados futuros. Solo lectura de informe/codigo
  y documentacion; no bases abiertas, conversion, ensayo o soportes almacenados.
  Confirmaciones humanas y69/69 conservadas; pendientes y siguiente fase de
  diseno en quickstart.md, sin autorizacion de normalizacion o entrega.

Checkpoint de diseno posterior2026-11-24: almacenamiento TEXT detallado en
data-model.md/quickstart.md,15 propiedades/conversores propuestos, inventario de
lectores/escritores y precondiciones de reconstruccion/ensayo. No requisitos
financieros nuevos, cambios de endpoint o pruebas ejecutadas; solo fuente/reportes
guardados, sin bases abiertas. Confirmaciones humanas y huerfanos conservados.
Schema completo/valores restantes/zona/politica huerfanos siguen pendientes;
no aprobacion de implementacion, migracion o entrega.69/69 previas conservadas.

Checkpoint posterior de planificacion2026-11-24: plan.md propone P1..P6 con
archivos, pruebas/gates aislados y autorizaciones separadas. P1 puro sin bases
ni mapeos activos, distinto de fixtures P2/P3, preflight P4, migrador/ensayo P5
y normalizacion/release P6. Solo documentos/verificacion estatica; sin codigo,
migradores, pruebas ejecutadas o bases abiertas. Confirmaciones/referencias
historicas conservadas,69/69 sin tareas nuevas; siguiente fase no automatica.

Solicitud posterior2026-11-24: respaldo de base actual y copia limpia con solo
maestros/catalogos necesarios. Ejecutado original ReadOnly y limpieza solo en
nueva candidata:14 tablas conservadas,20 historicas vacias/191 filas retiradas,
compactacion e integridad verificada. Confirmaciones/registros/referencias
historicas en original/respaldo intactos. Sin cambios funcionales, afinidad
decimal, reemplazo operativo o entrega;69/69 previas. Detalle en quickstart.md.

P1 decimal posterior2026-11-24 autorizada/ejecutada: helper puro Format/Parse y45
pruebas filtradas correctas,0 fallos/omitidos; evidencia TEMP en quickstart.md.
No mapping EF activo, schema/HTTP/regla financiera nueva, bases abiertas o
migradores. Respaldo/candidata/confirmaciones historicas conservados. P2 y entrega
pendientes;69/69 tareas previas no reabiertas ni confundidas con nuevos gates.

P2 decimal2026-11-24 completada solo con datos sinteticos TEMP:15 propiedades EF
TEXT explicitas, sin alterar contratos JSON ni reglas de caja. Ventas suma decimal
exacto por lotes512 en lectura coherente, sin SUM SQL ni excluir credito.264/264
regresiones correctas, incluidos14 casos P2; evidencia en quickstart.md. Bases
original/respaldo/candidata no abiertas. Sin migradores, clientes o API operativa.
P3 y entrega pendientes; no usar nuevos mappings contra schema FLOAT conservado.

### User Story 1 - Revisar y cerrar una jornada sin desajustes (Priority: P1)

Como responsable de caja quiero ver un resumen de la jornada sustentado en los
movimientos validos, ingresar el efectivo contado y confirmar el cierre desde
una sola pantalla, sin editar acumulados ni sumar manualmente cada medio de pago.

**Why this priority**: El cierre debe reflejar lo que realmente se cobro y pago,
incluso cuando un acumulado anterior no coincide con los movimientos.

**Independent Test**: Preparar una jornada aislada con apertura, cobros de
distintos medios, gastos y vales; contrastar el resumen con una conciliacion
manual e intentar cerrar tanto con guardado exitoso como con un fallo.

**Acceptance Scenarios**:

1. **Given** apertura de 100, cobros en efectivo de 200, transferencia de 80,
   datafono de 50, ventas a credito pendientes de 40, gasto en efectivo de 20
   y vale pagado en efectivo de 10, **When** se revisa la jornada, **Then** el
   efectivo esperado es 270, los cobros reales son 330 y la deuda pendiente
   de 40 se muestra aparte; transferencia y datafono no se suman al efectivo.
2. **Given** acumulados historicos distintos de los movimientos validos,
   **When** se revisa el cierre, **Then** los importes verificables prevalecen,
   se advierte la discrepancia y no se exige editar manualmente una tabla.
3. **Given** efectivo esperado de 270 y contado de 265, **When** se confirma
   el cierre con una justificacion, **Then** se conservan ambos valores,
   diferencia de -5, responsable, fecha y justificacion; no se cambia un cobro
   para forzar que la diferencia sea cero.
4. **Given** la jornada abierta, **When** falla la confirmacion del guardado,
   **Then** no se anuncia exito; se conserva el conteo introducido y se consulta
   el estado antes de permitir un reintento que pueda duplicar el cierre.
5. **Given** propinas QR registradas para una jornada, **When** se revisa y
   confirma el cierre, **Then** se muestran desglosadas como transferencia,
   suman a los ingresos por transferencia y su entrega inmediata en efectivo
   al operario reduce el efectivo esperado en el mismo importe; el resumen muestra
   una fila titulada "Propinas por QR" con la sumatoria de las propinas de la caja
   abierta a la derecha. El registro valida operario y revision de caja y queda
   incluido en el snapshot.
   Si SQLite las almacena como REAL, solo se acepta el importe cuando coincide
   exactamente con el resultado de su operacion QR versionada confirmada; un REAL
   sin esa evidencia o con valor distinto sigue bloqueando el cierre.

---

### User Story 2 - Corregir un turno o cobro errado sin descuadrar caja (Priority: P1)

Como administrador quiero corregir o retirar una operacion equivocada con motivo
y trazabilidad, manteniendo coherentes el turno, sus cobros y los totales de caja.

**Why this priority**: Una correccion parcial puede dejar dinero contabilizado
sin operacion, eliminar cobros legitimos o modificar el total dos veces.

**Independent Test**: Corregir importe y medio de pago, retirar un cobro
duplicado y retirar un turno errado en una jornada aislada; verificar el
resultado monetario y la ausencia de cambios parciales ante fallos.

**Acceptance Scenarios**:

1. **Given** un cobro duplicado en efectivo de 50, **When** se confirma su
   correccion, **Then** el ingreso y el efectivo esperado disminuyen exactamente
   50 una sola vez, sin alterar otros cobros del mismo turno.
2. **Given** un cobro de 80 clasificado como efectivo por error, **When** se
   corrige a transferencia, **Then** el efectivo disminuye 80, transferencia
   aumenta 80 y el total cobrado permanece igual.
3. **Given** un turno con varios cobros y servicios asociados, **When** se
   solicita retirarlo por error, **Then** se muestran los elementos afectados,
   se exige confirmacion y motivo, y no quedan cobros activos desligados de un
   turno ni se pierden asociaciones de otras operaciones.
4. **Given** una correccion en curso, **When** ocurre un fallo antes de terminar,
   **Then** se conserva el estado anterior completo o se registra la correccion
   completa; nunca un turno retirado con sus cobros aun incluidos en el cierre.
5. **Given** un turno errado sin documento fiscal emitido, **When** un
  administrador confirma su borrado definitivo con motivo, **Then** se eliminan
  sus registros operativos y los cobros/asociaciones que correspondan al alcance
  confirmado, sin afectar otras operaciones; permanece auditoria del impacto.
6. **Given** un turno con factura emitida, **When** se intenta borrarlo,
  **Then** se bloquea el borrado y no se elimina el turno ni sus cobros asociados.

---

### User Story 3 - Conservar y consultar cierres verificables (Priority: P2)

Como responsable quiero consultar un cierre confirmado con sus cifras, conteo,
diferencia y responsable, y distinguirlo de cualquier correccion posterior.

**Why this priority**: Un cierre ya revisado no debe cambiar silenciosamente
ni perder su explicacion cuando se descubre un error dias despues.

**Independent Test**: Consultar el mismo cierre antes y despues de una solicitud
de correccion posterior, verificando que se conserva el resultado originalmente
confirmado y que todo cambio permitido queda identificado.

**Acceptance Scenarios**:

1. **Given** un cierre confirmado, **When** se consulta su detalle o resumen,
   **Then** se muestran los mismos importes, conteo, diferencia, motivo,
   responsable y fecha que se confirmaron.
2. **Given** un error descubierto despues del cierre, **When** se solicita su
   correccion, **Then** no se sobrescribe ni borra silenciosamente el cierre;
  un administrador debe reabrir para correccion con motivo antes de cambiar datos.
3. **Given** una jornada reabierta para correccion, **When** se corrige o borra
  una operacion y se vuelve a cerrar, **Then** se genera una nueva version con
  resumen revisado, conteo, diferencia, responsable y motivo, mientras la
  version anterior permanece consultable e identificada como reemplazada.
4. **Given** una jornada historica reabierta y otra caja operativa actual,
  **When** se registra una operacion nueva, **Then** no se asigna a la historica;
  la reapertura habilita solo correcciones de sus operaciones existentes.
5. **Given** un usuario sin permisos de administrador, **When** intenta reabrir
  o borrar registros financieros, **Then** se rechaza sin modificar datos.
6. **Given** un administrador consulta una version con su detalle cargado,
  **When** solicita imprimirla, **Then** se imprime su metadata y snapshot
  persistido sin recalcular desde movimientos actuales; los valores
  desconocidos de cierres legado permanecen identificados como desconocidos.
7. **Given** un administrador abre el historial de cierres, **When** consulta
  un rango, **Then** ve las versiones en una tabla y puede abrir el detalle
  formateado con doble clic o con un boton; desde ese dialogo puede imprimir
  el snapshot seleccionado en papel de 60 mm.
8. **Given** un cierre nuevo, **When** se conserva su snapshot, **Then** el
  reporte historico archiva pagos por medio, producido total, comisiones,
  gastos, vales, servicios finalizados y produccion/comision por operario.
  Producido suma `Turnos.Valor` y comisiones suma `Turnos.ValorComision` solo
  para turnos de la caja finalizados (`Estado` y `FechaHoraFin`).
9. **Given** una version cuyo snapshot contiene el reporte, **When** se abre o
  imprime el detalle, **Then** presenta un resumen de autolavado y la tabla
  por operario con los totales guardados, sin consultar movimientos actuales.
10. **Given** un snapshot antiguo sin reporte por operario, **When** se abre o
  imprime, **Then** muestra los pagos, gastos, vales y totales disponibles en
  el propio snapshot, informa que producción/comisiones por operario no fueron
  archivadas y no consulta las tablas operativas actuales.
11. **Given** el detalle de una versión histórica cargado, **When** el
  administrador solicita imprimir, **Then** ve primero una vista preliminar
  del reporte de 60 mm con selector de zoom y longitud ajustada al contenido,
  y solo se envía a la impresora al confirmar Imprimir.
12. **Given** la empresa tiene un logo configurado, **When** se abre la vista
  preliminar del cierre, **Then** el logo aparece centrado antes del contenido
  y solo en la primera página, sin superponerse al texto; gastos y vales se
  muestran cada uno como un total agregado, mientras los pagos mantienen el
  detalle por medio. Sin logo configurado, el reporte conserva su encabezado
  textual y contenido.

---

### User Story 4 - Evitar duplicados y conflictos entre puestos (Priority: P2)

Como cajero quiero que un doble clic, un reintento o un cobro simultaneo no
duplique el cierre ni deje dinero fuera de la jornada sin advertencia.

**Why this priority**: Varios puestos o una conexion inestable no deben cambiar
el resultado por el orden en que se confirman las operaciones.

**Independent Test**: Intentar dos cierres de la misma jornada y un cobro
simultaneo a la confirmacion; comprobar que existe un solo cierre y ninguna
operacion queda aceptada sin una jornada valida.

**Acceptance Scenarios**:

1. **Given** dos solicitudes para cerrar la misma jornada, **When** se procesan,
   **Then** se confirma un solo cierre y la segunda solicitud devuelve el estado
   existente o un conflicto claro, sin crear otro resultado.
2. **Given** el resumen revisado por el cajero, **When** entra otro movimiento
   antes de confirmar, **Then** se exige revisar el resumen actualizado; no se
   confirma automaticamente un resultado distinto del revisado.
3. **Given** una jornada recien cerrada, **When** otro puesto intenta agregarle
   un movimiento, **Then** este se rechaza con indicacion del estado; no se
   asigna silenciosamente a otra jornada ni queda contabilizado parcialmente.

### Edge Cases

- No hay caja abierta: mostrar ese estado, impedir cierre y conservar acceso a
  la apertura existente; un fallo de consulta no debe confundirse con ausencia.
- Jornada sin movimientos: efectivo esperado igual a la apertura; cierre valido
  con conteo y diferencia, sin exigir operaciones ficticias.
- Dos cajas aparentemente abiertas o movimiento sin asignacion fiable: avisar
  inconsistencia y bloquear confirmacion hasta resolverla; no elegir arbitrariamente.
- Jornada que cruza medianoche: mantener su periodo de apertura a cierre y
  evitar contar un movimiento en dos jornadas; no efectuar cierre automatico.
- Cobros parciales y posterior cobro de una deuda: incluir solo importes
  efectivamente recibidos en su jornada y medio; no contar otra vez la venta.
- Gasto o vale no pagado en efectivo: no descontarlo del efectivo esperado;
  exigir clasificacion verificable antes de incluirlo en el cierre.
- Conteos negativos, formatos invalidos o cantidades fuera de rango: rechazar
  antes de confirmar y conservar los otros campos validos.
- Operacion ya borrada: un reintento no debe volver a descontar su importe ni
  borrar otra operacion; su auditoria identifica el resultado previo.
- Reapertura simultanea o con respuesta desconocida: un solo estado de revision
  por jornada y consulta del estado antes de repetir, sin perder versiones previas.
- Turno con factura emitida: no permitir que una correccion de caja elimine o
  altere el documento fiscal; mostrar la restriccion y mantener su historial.
- Cierre o correccion con respuesta desconocida: consultar su estado antes de
  repetir; no declarar exito o fracaso definitivo sin confirmacion.
- Diferencias en datos heredados: informar las operaciones afectadas, no reparar
  registros operativos ni borrar historicos automaticamente.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El escritorio DEBE ofrecer un cierre de la jornada abierta en una
  pantalla con resumen, efectivo esperado, efectivo contado y diferencia; no
  exigir copiar todos los totales del resumen en campos de entrada redundantes.
- **FR-002**: Los importes DEBEN corresponder a los movimientos validos de esa
  jornada, independientemente de acumulados desactualizados; mostrar su detalle
  y discrepancias detectadas sin pedir edicion manual de datos al cajero.
- **FR-003**: Separar apertura, cobros por medio, deuda pendiente, gastos y vales.
  Efectivo esperado = apertura + cobros netos validos en efectivo - gastos netos
  validos en efectivo - vales netos validos pagados en efectivo - propinas QR
  verificadas entregadas en efectivo. Mostrar el ingreso QR como transferencia,
  informar su entrega separada y no descontar dos veces un mismo desembolso. El
  formulario de gastos DEBE enviar el ID del medio asociado a la opcion visible
  seleccionada y mostrar ese medio en la confirmacion antes de registrar; solo
  anunciar exito si la respuesta confirma el mismo ID enviado. Todo gasto y
  correccion de gasto DEBE usar exclusivamente el medio Efectivo; la API debe
  rechazar otros medios, independientemente de las restricciones del formulario.
- **FR-004**: La diferencia DEBE ser efectivo contado menos efectivo esperado;
  conservarla con su signo. Permitir cerrar con diferencia justificada, sin
  modificar cobros ni saldos automaticamente para hacerlos coincidir.
- **FR-005**: Antes de cerrar, mostrar el resumen actualizado y exigir
  confirmacion; guardar conteo, diferencia, justificacion cuando no sea cero,
  responsable y fecha del cierre junto a los importes confirmados.
- **FR-006**: Un cierre DEBE confirmar todos sus datos juntos o ninguno; no
  anunciar exito sin confirmacion, conservar entradas ante fallo y recuperar
  el estado ante una respuesta desconocida antes de permitir reintentos.
- **FR-007**: Solo DEBE existir un cierre confirmado vigente por jornada;
  doble clic, reintento o dos puestos no deben duplicar sus efectos.
- **FR-008**: Si cambia la jornada desde la revision, exigir una nueva revision
  antes de confirmar; impedir agregar cobros, gastos, vales o propinas a una caja cerrada.
- **FR-009**: Conservar los permisos vigentes de apertura, consulta y cierre.
  Las correcciones financieras DEBEN requerir administrador, confirmacion y
  motivo; ninguna opcion nueva debe ampliar permisos a otros perfiles.
- **FR-010**: Permitir corregir importe o medio de pago y retirar cobros errados,
  identificando jornada y turno afectados; conservar importes y clasificacion
  anteriores y posteriores, autor, fecha y motivo de cada correccion.
- **FR-011**: Retirar un turno errado DEBE tratar coherentemente sus cobros y
  asociaciones, mostrando el alcance antes de confirmar; no dejar operaciones
  huerfanas ni modificar cobros o servicios de otros turnos.
- **FR-012**: Una correccion DEBE afectar una sola vez todos los datos relacionados
  o no cambiar ninguno, y reflejarse inmediatamente en el resumen de caja abierta.
- **FR-013**: Un cierre confirmado DEBE conservar su resultado original para
  consulta; ninguna correccion posterior debe sobrescribirlo silenciosamente.
- **FR-014**: Permitir borrado definitivo de registros operativos de turnos o
  cobros errados, solo por administrador con motivo, alcance visible y
  confirmacion. Aplicar juntos el borrado, su efecto financiero y la auditoria
  independiente de identificadores afectados, importes/medios anteriores,
  autor, fecha y motivo. No conservar los registros borrados como operaciones
  activas ni sustituir la decision del usuario por anulacion. No producir
  devoluciones reales, transferencias ni movimientos ficticios por el borrado.
  Bloquear borrado de un turno o cobro vinculado a factura emitida; ninguna
  dependencia debe quedar huerfana. En caja cerrada exigir primero FR-015.
- **FR-015**: Permitir reapertura controlada de una jornada cerrada solo por
  administrador con motivo y confirmacion. Conservar sus versiones de cierre
  anteriores sin cambios y auditar apertura de revision, correcciones y nuevo
  cierre. Durante revision permitir solo correccion/borrado de operaciones
  existentes; no convertirla en caja receptora de nuevas operaciones ni
  sustituir la jornada operativa actual. Al cerrar de nuevo, exigir resumen
  actualizado y conteo, generar una nueva version y designarla unico cierre
  vigente. Reintentos o revisiones simultaneas no deben duplicar reaperturas,
  borrados ni versiones; un fallo no debe destruir el ultimo cierre confirmado.
- **FR-016**: Detectar ausencia de jornada, conflictos y datos incompletos;
  distinguir fallo de consulta de ausencia y bloquear cierres no verificables
  con un mensaje concreto, sin fabricar importes ni cerrar una caja arbitraria.
- **FR-017**: Conservar facturas emitidas y su historial; esta funcionalidad no
  autoriza borrar documentos fiscales, cambiar impuestos o implementar notas
  fiscales, devoluciones reales ni envio de nuevos mensajes.
- **FR-018**: Revisar compatibilidad de jornadas, turnos, cobros, gastos, vales y propinas
  existentes antes de habilitar el nuevo cierre; cualquier normalizacion de
  datos operativos requiere revision, respaldo y autorizacion separada.
- **FR-019**: Registrar propinas recibidas por QR mediante un comando atomico
  con revision de caja y operario activo; mostrarlas como ingreso por transferencia
  y como entrega en efectivo al operario, descontando esa entrega del efectivo
  esperado y mostrandola en una fila separada del cierre y del snapshot.
  Un importe SQLite REAL solo es verificable si coincide con la operacion QR
  confirmada que identifica la misma propina, caja y operario; no relajar la
  validacion de importes REAL historicos sin evidencia versionada.

### Key Entities *(include if feature involves data)*

- **Jornada de caja**: Periodo operativo abierto por un responsable, con monto
  inicial, movimientos asociados y estado abierto o cerrado.
- **Movimiento financiero**: Cobro, gasto o vale efectivamente registrado,
  con importe, medio, jornada, estado y relacion con la operacion correspondiente.
- **Propina QR**: Importe recibido por transferencia y asociado a un operario y
  jornada, que se entrega inmediatamente en efectivo al operario; se suma a
  transferencias y se resta del efectivo esperado.
- **Turno**: Operacion de servicio con cobros y asociaciones cuya correccion
  debe preservar la coherencia del historial operativo y financiero.
- **Cierre confirmado**: Version del resultado verificable de una jornada, con
  resumen, conteo, diferencia, responsable, fecha y justificacion; identifica
  si es la vigente o fue reemplazada tras una reapertura.
- **Correccion**: Cambio autorizado con motivo e identificacion de los valores
  anteriores/posteriores y de la operacion afectada, sujeto a FR-014 y FR-015.
- **Auditoria de borrado/reapertura**: Evidencia independiente de las acciones
  autorizadas y su impacto; no equivale a conservar activos los registros borrados.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: En el 100% de escenarios de aceptacion, el resumen coincide
  exactamente con una conciliacion independiente de los movimientos validos.
- **SC-002**: En una jornada sin incidencias, el cajero completa la revision y
  confirmacion en menos de 2 minutos despues de contar el efectivo, sin editar
  acumulados ni volver a introducir los totales por medio de pago.
- **SC-003**: En el 100% de pruebas de correccion y fallos, no quedan operaciones
  financieras huerfanas, efectos duplicados ni cambios parcialmente aplicados.
- **SC-004**: En el 100% de intentos duplicados o simultaneos, se conserva un
  unico resultado de cierre y se advierte cualquier cambio no revisado.
- **SC-005**: El 100% de correcciones permitidas y cierres consultados permiten
  identificar responsable, fecha y motivo, sin perder el resultado original.
- **SC-006**: No se muestra cierre exitoso en ningun escenario de fallo o
  respuesta desconocida sin confirmacion del resultado guardado.

## Assumptions

- El alcance solicitado es el escritorio y la coherencia de las operaciones que
  comparte con otros puestos; no incluye una pantalla nueva de cierre en celular.
- Se conserva la jornada existente desde su apertura hasta su cierre, con
  fecha/hora local del negocio; no se introduce corte automatico a medianoche
  ni un nuevo sistema de multiples cajas o sucursales.
- El conteo fisico de efectivo es la entrada principal del cierre. Los totales
  de transferencia/datafono y las deudas se muestran separados; no se requiere
  conciliacion bancaria automatica en este alcance.
- El cierre con diferencia justificada fue aprobado por el usuario el 2026-11-22.
  Se conserva la diferencia firmada sin ocultar faltantes o sobrantes ni alterar
  los movimientos para cuadrarla; FR-004 no requiere otra aprobacion pendiente.
- No se inventan nuevas modalidades de cobro, devoluciones ni reglas fiscales.
  Clasificaciones de gastos/vales no verificables bloquean el cierre hasta aclararlas.
- Aperturas, cobros parciales, gastos, vales y permisos existentes son dependencias.
  Las pruebas usaran datos aislados, nunca operaciones ficticias en produccion.
- El usuario eligio borrado definitivo y reapertura con versiones. Se conserva
  auditoria minima del impacto sin mantener los registros operativos borrados.
  Las restricciones fiscales siguen vigentes; no se amplian a notas fiscales.
- Esta especificacion no autoriza despliegue ni reparacion operativa.