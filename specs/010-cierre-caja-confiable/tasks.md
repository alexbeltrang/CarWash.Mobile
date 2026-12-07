---
description: "Tareas ejecutables para cierre de caja, correccion y reapertura versionada"
---

# Tasks: Cierre de caja sencillo y confiable

## Correccion autorizada: propinas QR en cierre - 2026-12-05

- [x] C075 Agregar regresiones aisladas para registrar propina QR con revision, reflejarla en el resumen/snapshot como transferencia y confirmar que no aumenta el efectivo esperado; rechazar importe cero y operario inactivo.
- [x] C076 Implementar POST versionado de propina QR en la API y lectura validada en caja; mantener las rutas legacy bloqueadas y documentar contrato/fuentes.
- [x] C077 Migrar FrmRegistroPropinasOperarios al comando atomico con UUID y resultado desconocido recuperable; retirar escrituras separadas de registro/acumulados.
- [x] C078 Mostrar propinas QR separadas y sumar al total de ingresos/transferencias del cierre, sin alterar efectivo esperado; validar API, escritorio y diff.
- [x] C079 Verificar importes QR almacenados como SQLite REAL contra el resultado atomico confirmado de la misma propina/caja/operario; conservar rechazo para REAL sin evidencia o discrepante y cubrir regresion.
- [x] C080 Mostrar "Propinas por QR" con la sumatoria diaria de la caja abierta a la derecha, descontar su entrega del efectivo esperado y su conciliacion; validar resumen, snapshot y cierre de escritorio.
- [x] C081 Vincular el medio visible del formulario de gastos con su ID de catalogo, confirmar el medio antes de enviar, verificar el ID de respuesta y validar que solo el gasto guardado como efectivo descuente el efectivo esperado.
- [x] C082 Restringir registro y correccion de gastos a Efectivo en el formulario y la API; rechazar otros medios con regresiones y conservar los medios permitidos para vales.
- [x] C083 Imprimir la version de cierre seleccionada desde su snapshot persistido y habilitarlo solo despues de cargar el detalle; validar la compilacion del escritorio.
- [x] C084 Crear consulta dedicada de cierres historicos con grilla paginada, popup de detalle formateado por doble clic/boton e impresion del snapshot en papel de 60 mm.
- [x] C085 Alinear CajaPaginaDTO con fuentesInvalidas opcional/null en respuestas paginadas y evitar NullReferenceException en las consultas de movimientos e historial; validar build.
- [x] C086 Archivar pagos, totales y turnos finalizados por operario en cada nuevo snapshot; mostrar el reporte en popup/impresion historica, presentar solo los totales guardados para snapshots antiguos y ofrecer vista previa con zoom y longitud de papel ajustada.
- [x] C087 Alinear la impresion historica al formato solicitado: pagos por medio, gastos y vales agregados, y logo configurado centrado solo en la primera pagina; validar compilacion del escritorio y formato del diff.

## Correccion posterior: ingreso Android autenticado - 2026-11-25

- [x] C070 Diagnosticar rechazo401 de getCajaActiva tras login y actualizar contrato.
- [x] C071 Enviar Bearer existente desde ingreso y fijar servidor emisor sin alternos/redirecciones.
- [x] C072 Distinguir sesion requerida de fallo de red al cargar el formulario.
- [x] C073 Verificar regresiones simuladas60/60, APK/lint y UI aislada2/2 sin desinstalar app operativa.
- [x] C074 Actualizar con autorizacion el APK mediante install -r y verificar Conectado en el celular, preservando configuracion e instalacion.

**Input**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/caja.md](contracts/caja.md) y
[quickstart.md](quickstart.md).
**Date**: 2026-11-22. **Status**: T001-T069 completas (69/69) tras aceptacion
manual SC-002/T066 el2026-11-24 en27.63710s, sin incidencias. Entrega local
PC/Android instalada el2026-11-25; evidencia y limites en quickstart.md.
Historial de fases: Fase 1 ejecutada; CS0535 corregido en tres
dobles de impresora y compatibilidad aprobada de 60 mm implementada en fuente.
Baseline API: 106/106 pasan; probe: 1/1 pasa; suite impresion/factura/empresa:
52/52 pasan. Android JVM 13/13, APK/lint/test APK aprobados el 2026-11-22;
UI fake RetiroScreenTest 5/5 aprobada el 2026-11-23 en celular con paquetes
temporales aislados y app operativa intacta.
Fase 2 autorizada y completada el 2026-11-23 sin despliegue ni datos operativos.
T004-T016 comprobadas: 168/168 casos aislados (62 caja y106 regresiones API),
sin omisiones. Checkpoint historico de fase2; autorizacion posterior limitada
a fase3/US1 completada el2026-11-23:192/192 API (86 caja y106 regresiones),
MSBuild x64 aislado y probe compilado1/1 pasan. Autorizacion posterior limitada
a fase4/US2 completada:30/30 casos US2,245/245 API incluida regresion de
notificaciones, MSBuild x64 salida0 y probe compilado1/1. Checkpoint de fase4.
Fase5/US3 autorizada y completada:21/21 casos nuevos,266/266 API, MSBuild x64
salida0 y probe compilado1/1; historico/reapertura/recierre y legado comprobados.
Checkpoint historico fase5: T001-T055 completas;14 pendientes T056-T069 entonces.
Autorizacion posterior limitada a fase6/US4 completada:43 nuevos casos,
61/61 matriz+legacy,309/309 API (175 caja y134 regresiones), MSBuild x64 aislado
y probe compilado1/1 pasan. Controles de produccion verificados sin necesidad
de repararlos; cambios solo en pruebas/probe y evidencia. T001-T063 completas;
6 pendientes T064-T069. Fase7/gates finales no ejecutados.
Sin despliegue/datos operativos; no avanzar a fase7 automaticamente.
**Prerequisites**: Revisar estos artefactos y constitucion1.3.0; no crear ramas,
commits, despliegues ni reparaciones operativas automaticamente.
**Tests**: Incluidos porque la especificacion exige pruebas independientes por
historia y SC-001..006 exige evidencia de conciliacion, atomicidad y concurrencia.
**Organization**: Historias en orden P1, P1, P2, P2; infraestructura compartida
primero. UUID/revision/atomicidad son obligatorios desde US1, no pospuestos a US4.

## Entrega Local Instalada Tras Reintento - 2026-11-25

Accion posterior explicita del usuario: desinstalar la app movil e instalar
el APK nuevo validado. Desinstalacion confirmada; primer install rechazado
por permiso del celular, segundo autorizado por usuario SUCCESS. Hash instalado
exacto y apertura MainActivity aprobados; nueva instalacion13:12:19.
No conservar configuracion/sesion local por esta solicitud; servidor/base/
escritorio sin cambios. Evidencia en quickstart.md y
android-explicit-reinstall-results.json, sin nuevas tareas funcionales.

Solicitud expresa del usuario para corregir y terminar. ID de app y test APK
temporales fijados en defaultConfig de copia, comprobados en metadatos Y
manifiestos antes de conectar; UI5/5 y tiempos de instalacion operativa intactos.
API publicada saneada/smoke y bootstrap escritorio sobre candidata aislada
sin mutaciones. Conexion Letos liberada por usuario; respaldo fresco/restauracion
exactos antes de activar candidata por reemplazo atomico, originales retenidos.
API instalada tarea SYSTEM/Highest con Windows, Private/LocalSubnet/TCP5197,
HTTP PC200/401; escritorio actualizado y arranque real sin cambiar esquema/maestros.
Android actualizado SOLO install -r, hash exacto y firstInstallTime conservado;
UI autenticada observada, TCP celular verificado. HTTP helper ADB no confirmado,
no afirmar E2E/aceptacion financiera/impresion nueva o recuperacion de datos
privados perdidos en el primer intento. No reglas/contratos funcionales nuevos.
Entrega local completada; hashes, respaldo y limites en quickstart.md.
T001-T069 historicas no se reabren/renumeran; no Setup.exe nuevo/release general.

## Antecedente: Entrega Reanudada: Incidente Y Parada - 2026-11-25

Token elevado comprobado; respaldo/restauracion completos y candidata nueva
adaptada15TEXT aprobados,14 maestros y22 secuencias conservados. Build escritorio,
129 pruebas API/probe,122 JVM y APK/lint aprobados. NO entrega completa.
RetiroScreenTest5/5 ejecutado con applicationId operativo por error del init
script; Gradle desinstalo app al terminar, incumpliendo conservacion local.
APK anterior respaldado reinstalado/abierto, SHA256 identico; datos privados/
configuracion anteriores no conservados ni recuperacion certificada.
Entrega DETENIDA; no activar API/escritorio/base PC, todos sin reemplazo y base/
candidata/respaldo verificados intactos. Resolver incidente y verificar ID final
de prueba antes de reanudar. Publicacion API no apta para distribucion.
Evidencia en quickstart.md; T001-T069 historicas no se reabren/renumeran.

## Seguimiento HTTP Sintetico C1+T1 - 2026-11-25

Fase autorizada independientemente y ejecutada por instruccion posterior:
SOLO pruebas/documentos y compilacion API/tests necesaria. Reutilizados helpers
de fixture/login/captura completa y cobertura anterior; agregados23 casos HTTP
en CajaDiariaTests, sin producto/DTOs/politicas/endpoints/clientes/UI modificados.
Rutas existentes resumen/movimientos/saldo; no existe /fuentes ni se creo.
TestServer sin TCP, usuarios/sesiones sinteticos, baseline despues de login,
despues solo GET; sin comandos de caja. JSON exacto/null/procedencia, permisos,
negativos, deuda entre jornadas y estado tipado/esquema/secuencias/cache/control/
auditoria/tablas de snapshots antes/despues aprobados. No cierres ejecutados.
Primer caso1/1 incluido en filtro final23/23,0 fallos/omisiones;345 anteriores no
repetidos. Evidencia y alcance exacto en quickstart.md; root NUEVO
CarWash.C1T1-9aedd968c7594a3caa1fb9528f3fd9bf, restore local/outputs aislados,
7 opt-ins false, variables TEMP/TMP/telemetria restauradas. Sin bases conservadas
ni hash/copias, ensayos P5/P6/T066, T2/normalizacion/migracion, despliegue/instalacion
o API operativa. Seis referencias pendientes/TotalFinal-aviso/conteo desconocido
y guardas conservados. T001-T069 siguen cerradas e intactas; no nuevos IDs ni
reapertura/renumeracion. Fase completada sin bloqueo; siguiente solo documental.

## Seguimiento C1+T1 - 2026-11-25

Suplemento autorizado API/tests/documentos; NO reabrir/renumerar T001-T069.
Contrato/criterios definidos antes de implementar. C1 implementada solo para
fuentes/resumen/saldo; comandos/cierre estrictos y bloqueo de elegibilidad
preservados. T1 opcional con declarado/proyeccion/diferencia exacta/conteo null
y procedencias; constructores/campos anteriores/snapshots conservados. Sin T2.
Prueba inicial reprodujo INVALID_SOURCE_DATA; tras implementacion,30/30 nuevos
casos sinteticos aprobados, sin omisiones. Comparacion completa de esquema/tipos/
datos/fechas/secuencias/cache/control/auditoria/snapshots y guardas de escritura.
Regresion caja/reporte345/345 (incluye30 nuevos),0 fallos/omisiones; evidencia en
quickstart.md. Root C1T1 nuevo, restore offline local, outputs/TEMP aislados,
7 flagsfalse. No bases conservadas ni hash/copias, clientes/UI, ensayos P5/P6/T066,
despliegue/instalacion o API operativa. Seis referencias pendientes sin recuperar/
borrar/reenviar. Fase API/tests/documentos completada; siguiente solo documental.

## Format: `[ID] [P?] [Story] Description`

- Cada tarea empieza con checkbox pendiente e ID secuencial.
- [P] solo identifica trabajo en archivos diferentes dentro de un grupo listo;
  no elimina dependencias ni autoriza agentes paralelos automaticamente.
- [US1]..[US4] es obligatorio en fases de historia y ausente en fases compartidas.
- Las referencias Txxx dentro de una descripcion son dependencias, no tareas nuevas.

## Path Conventions

Rutas relativas a CarWash.Mobile: `../CarWash/` escritorio WinForms net481/x64;
`../CarWashApi/` API net9/SQLite; `../CarWashApi.Tests/` xUnit/VSTest existentes;
`app/` Android, solo regresion; `docs/database/` DDL versionado.
Archivos nuevos propuestos se nombran explicitamente; no crear proyectos nuevos.
Reusar Designer/resx, fixtures, reloj, sesiones y clientes fake existentes.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Preparar una implementacion segura sin reinicializar los proyectos.

- [x] T001 Registrar en specs/010-cierre-caja-confiable/quickstart.md un inventario acotado de rutas/callers financieros desde ../CarWashApi/Controllers/CajaDiariaController.cs y ../CarWash/Presentacion/Operacion/FrmGestionDetalleVehiculo.cs, incluyendo gastos, vales, cambios de turno, catalogo, hijos, nomina y codigo legado que podria eludir estado/revision; identificar sus archivos exactos sin consultar datos o configuraciones operativas.
- [x] T002 Comprobar toolchain y propiedades x64/Designer en ../CarWash/CarWash.csproj y plataforma de pruebas en ../CarWashApi.Tests/Carwash.API.Tests.csproj; ejecutar baseline aislado segun specs/010-cierre-caja-confiable/quickstart.md, salidas TEMP y RunUsbPrintTests=false, y registrar resultado o bloqueo sin detener servicios ni modificar SDK/rutas locales en Git.
- [x] T003 Registrar en specs/010-cierre-caja-confiable/spec.md la aprobacion del usuario del 2026-11-22 para FR-004: permitir cierre con diferencia justificada, conservar conteo menos esperado con su signo y no alterar movimientos para cuadrarlo. Completada solo la confirmacion documental, no implementacion ni pruebas; este registro no bloquea infraestructura ni pruebas de otros requisitos.

**Checkpoint**: Baseline y mapa de propietarios disponibles al completar T001/T002;
FR-004 tiene aprobacion documentada en T003, sin bloqueo de infraestructura.
T002 registra toolchain/escritorio validos. El bloqueo inicial CS0535 se corrigio
con autorizacion en tres dobles. La revision aprobada de 60 mm supera baseline
(106/106), suite de impresion/factura/empresa (52/52) y probe (1/1). Android JVM
(13/13), APK/lint/test APK aprobados; UI fake 5/5 aprobada el 2026-11-23 con
paquetes temporales aislados y app operativa intacta. Validacion de compatibilidad
completada; papel termico real sigue pendiente en007/T013. No iniciar fase 2
automaticamente ni desplegar; requiere nueva autorizacion de alcance.
Checkpoint historico de fase1: T001-T003 completadas;66 tareas pendientes entonces.
La autorizacion posterior del2026-11-23 cubrio solo fase2 (resultado abajo).
No se accedio a la base real ni se desplego/imprimio.

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Persistencia aditiva y frontera compartida para toda operacion.
**CRITICAL**: Completar esta fase antes de historias. No activar nuevos cierres
mientras sobreviva un writer sin guardia; rechazar payload financiero antiguo
es aceptable durante desarrollo aislado, nunca desplegar una mezcla inadvertida.

- [X] T004 [P] Crear ../CarWashApi/Modelos/CajaControl.cs con PK IdCaja, Revision monotona, EnRevision, actor/fecha/motivo e IdCierreVigente segun data-model.md; Estado=true exclusivamente operativo y relaciones restrictivas, no reapertura mediante caja activa.
- [X] T005 [P] Crear ../CarWashApi/Modelos/CajaCierre.cs para tabla CajaCierres con UUID, IdCaja/Version unicos, puntero anterior, origen, revision/token y snapshot monetario versionado; permitir null solo para datos historicos desconocidos y no FK a turnos/cobros borrables.
- [X] T006 [P] Crear ../CarWashApi/Modelos/CajaAuditoria.cs con UUID, IdOperacion unico, accion, autor de sesion, motivo, cajas/identificadores afectados y antes/despues minimos; auditoria append-only e independiente de entidades eliminables, sin datos personales innecesarios.
- [X] T007 [P] Crear ../CarWashApi/Modelos/CajaOperacion.cs con UUID global, tipo/objetivo/autor, payload hash canonico, cajas y respuesta confirmada persistida; sin retencion que permita repetir efectos ni cascada al borrar turno.
- [X] T008 Agregar IdCaja/Naturaleza nullable de legado en ../CarWashApi/Modelos/TurnosMovimientos.cs e IdFormaPagoSalida/DesembolsoConfirmado nullable en ../CarWashApi/Modelos/GastosCaja.cs y ../CarWashApi/Modelos/ValesOperarios.cs; nuevas operaciones requieren clasificacion verificable, conservar FechaRegsitro y significado de Descontado.
- [X] T009 Mapear entidades, relaciones restrictivas e indices en ../CarWashApi/Context/AppDbContext.cs tras T004..T008; dinero decimal/cadenas invariantes para snapshots, unique cierre(IdCaja,Version), indice de movimientos por caja/fecha e idempotencia global, sin asumir FK ya presentes en SQLite.
- [X] T010 Crear ../CarWashApi/Services/CajaSchemaInitializer.cs e integrarlo en ../CarWashApi/Program.cs con bootstrap aditivo transaccional/idempotente PRAGMA/ALTER; sin EnsureCreated de produccion, EF migrations nuevas, seeds o backfill operativo. Duplicados abiertos o schema ambiguo generan diagnostico, no borrado/recreacion para instalar indice.
- [X] T011 Extender ../CarWashApi.Tests/Fixtures/CarWashApiFactory.cs para jornadas/movimientos nuevos y schema legado sintetico, reloj inyectado, conexiones separadas y fallos de transaccion; conservar guardia de ruta, mensajes deshabilitados e impresora fake, sin leer/clonar DB real.
- [X] T012 Crear ../CarWashApi/Services/CajaDiariaService.cs como propietario compartido de transaccion SQLite no diferida, validacion de estado, revision de todas las cajas, UUID/huella/resultado y auditoria atomica; comprobar UUID tras autorizar y antes de rechazar un objetivo ya borrado, commit antes de exito y rollback integral ante fallo.
- [X] T013 Crear ../CarWashApi/DTOs/CajaContracts.cs con comandos/resultados/resumen/impacto/historial del contrato caja.md, dinero invariante, errores seguros, IDs/UUID, motivos trimmed1..500 y revision esperada; actor solo servidor, sin aceptar acumulados del cliente ni cuerpos de excepcion.
- [X] T014 Incorporar en ../CarWashApi/Services/CajaDiariaService.cs lectura coherente y diagnostico de fechas/referencias/asignacion/medios; catalogo validado sin IDs constantes, decimal exacto sin double ni redondeo de legado ambiguo, metadata ausente revision0 sin escritura en GET y token que cubre todas las fuentes relevantes.
- [X] T015 Registrar servicio/reloj/sesion/policy en ../CarWashApi/Program.cs y proteger rutas heredadas en ../CarWashApi/Controllers/CajaDiariaController.cs, ../CarWashApi/Controllers/TurnosController.cs, ../CarWashApi/Controllers/TurnosMovimientosController.cs, ../CarWashApi/Controllers/GastosCajaController.cs y ../CarWashApi/Controllers/ValesOperariosController.cs: nuevos comandos delegan; payloads financieros antiguos y DELETE caja devuelven CLIENT_UPDATE_REQUIRED sin escribir; preservar GET caja Android y campos no financieros necesarios.
- [X] T016 Escribir y ejecutar casos fundacionales en ../CarWashApi.Tests/CajaDiariaTests.cs para bootstrap nuevo/legado dos veces, rollback DDL, indices/PK, GET sin escrituras, dinero/categorias (ID2=Credito), fuentes ambiguas, sesiones y rechazo legacy; rojo antes de reparar defectos y evidencia real en specs/010-cierre-caja-confiable/quickstart.md.

**Checkpoint**: Base transaccional comprobada; sin backfill ni bypass. Las nuevas
altas/flujo de cliente se completan en US1 antes de considerar utilizable el MVP.
Resultado2026-11-23:62/62 fundacionales y106/106 regresiones API,168/168 total,
sin fallos/omisiones. Writers financieros legacy y PUT especializados de turno/
propinas rechazados; nuevas rutas financieras no expuestas. T001-T016 completas,
53 pendientes. No se avanzo a fase3, ni se desplego o modificaron datos operativos.

## Phase 3: User Story 1 - Revisar y cerrar jornada (Priority: P1) MVP

**Goal**: Resumen verificable, conteo unico y cierre confirmado sin editar acumulados.
**Independent Test**: En SQLite temporal: apertura100, efectivo200,
transferencia80, datafono50, credito40, gasto efectivo20 y vale efectivo10 ->
cobros330, efectivo270, deuda40. Contado265 ->diferencia-5 con motivo; fallo no
anuncia cierre y conserva entradas/UUID. Jornada vacia permite apertura sola.

### Tests for User Story 1

Escribir casos que fallen por comportamiento antes de implementar; no usar
un fallo de compilacion o un filtro sin pruebas como evidencia funcional.

- [X] T017 [P] [US1] Agregar en ../CarWashApi.Tests/CajaDiariaTests.cs pruebas de contrato para apertura/resumen/cierre/operaciones/cobros/gastos/vales: conciliacion330/270/40/-5, vacia, cache discrepante, tipos monetarios, motivo/limites, fuente invalida, cruzar medianoche y cobros parciales en distintas jornadas; UUID basico y guardias de cerrado deben funcionar ya en MVP.
- [X] T018 [P] [US1] Extender ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs con cierre/apertura en API aislada, roles, un solo conteo, mensajes de ausencia frente a fallo, carga Designer normal/minima, errores/cancelacion y entradas retenidas; referenciar controles por reflexion para comprobar comportamiento, sin UI de produccion ni impresiones.

### Implementation for User Story 1

- [X] T019 [US1] Implementar serializacion de snapshot verificable en ../CarWashApi/Modelos/CajaCierre.cs y ../CarWashApi/DTOs/CajaContracts.cs: cifras/detalle minimo capturado, responsable servidor, zona/fecha y conteo/diferencia firmada; no recalcular snapshots mediante JOIN con filas borrables.
- [X] T020 [US1] Completar resumen en ../CarWashApi/Services/CajaDiariaService.cs desde COBRO por IdCaja, credito pendiente por turno sin duplicacion y gastos/vales confirmados por medio; separar credito/transferencia/datafono del efectivo, advertir acumulados obsoletos y bloquear fuentes incompletas, no filtrar jornada por fecha ingreso o medianoche.
- [X] T021 [US1] Implementar apertura unica y cierre en ../CarWashApi/Services/CajaDiariaService.cs con revalidacion de revision/token, conteo>=0, motivo si diferencia no cero tras T003, snapshot/auditoria/resultado juntos, puntero vigente y Estado=false; duplicado no genera otra version, sin escribir movimiento para cuadrar diferencia.
- [X] T022 [US1] Exponer GET getCajaActiva/resumen/operaciones y POST apertura/cierre en ../CarWashApi/Controllers/CajaDiariaController.cs segun caja.md, sesion ordinaria para caja operativa y author/admin para resultado; multiples activas conflicto, no caja404 distinto de falla503, Cache-Control no-store y errores sanitizados.
- [X] T023 [US1] Implementar POST Turnos/{id}/cobros en ../CarWashApi/Controllers/TurnosController.cs y ../CarWashApi/Services/CajaDiariaService.cs: validar caja receptora/saldo/medio, guardar movimiento COBRO o CREDITO y cambios financieros de turno/comision existentes junto al UUID/revision, sin factura/envio/impresion; RegistrarTurno y cambios relevantes de turno revalidan jornada y revision conservando contrato Android.
- [X] T024 [US1] Implementar POST gastos/vales por caja en ../CarWashApi/Controllers/CajaDiariaController.cs y delegacion segura de ../CarWashApi/Controllers/GastosCajaController.cs y ../CarWashApi/Controllers/ValesOperariosController.cs al servicio: medio explicito, DesembolsoConfirmado, referencias y caja abierta, sin deducir efectivo de Descontado ni aceptar una escritura financiera paralela.
- [X] T025 [US1] Crear ../CarWash/DTOs/CajaContracts.cs y ../CarWash/Controladores/CajaComandosClient.cs para comandos tipados, respuesta HTTP estructurada, UUID/revision/token y dinero decimal; registrar ambos archivos explicitamente en ../CarWash/CarWash.csproj y validar compilacion aislada antes de T026. Usar clsConnection.AddSessionCredential con comprobacion de origen, async HttpClient/cancelacion, no reintentos POST genericos ni bool que oculte fallos.
- [X] T026 [US1] Migrar ../CarWash/Presentacion/Administracion/FrmAperturaCaja.cs a apertura controlada mediante CajaComandosClient, conservando Designer/resx y acceso actual; conservar monto ante respuesta desconocida, recuperar UUID y no crear segunda caja por doble clic.
- [X] T027 [US1] Sustituir secuencia de actualizacion turno/PUT acumulados/POST movimiento en ../CarWash/Presentacion/Operacion/FrmGestionDetalleVehiculo.cs por cobro atomico; preservar reglas existentes de parcial/final/credito/comision y pregunta de factura solo tras pago final confirmado, no repetir cobro por fallo de factura.
- [X] T028 [US1] Migrar ../CarWash/Presentacion/Operacion/FrmGastoCaja.cs y su Designer/resx a salida clasificada y cliente atomico; integrar tambien los callers de vales identificados en T001 mediante ../CarWash/Controladores/CajaComandosClient.cs, preservando permisos y descuento de nomina, sin suponer efectivo por defecto ni continuar PUT acumulados.
- [X] T029 [US1] Simplificar ../CarWash/Presentacion/Administracion/FrmCierreCaja.cs, FrmCierreCaja.Designer.cs y FrmCierreCaja.resx: resumen solo lectura, conteo numerico unico, diferencia calculada y motivo condicionado, detalle/diagnosticos, refrescar/confirmar; conservar estilo nativo, tab order/Escape y dimensiones normal/minima sin solapamientos.
- [X] T030 [US1] Implementar recuperacion de resultado desconocido en ../CarWash/Controladores/CajaComandosClient.cs y ../CarWash/Presentacion/Administracion/FrmCierreCaja.cs: retener conteo/motivo/UUID, consultar operacion antes de reintento explicito con mismo UUID, exigir nueva revision ante STALE_SUMMARY y anunciar exito solo tras resultado confirmado; proteger controles in-flight y callbacks tras Dispose.
- [X] T031 [US1] Integrar menus/permisos en ../CarWash/Presentacion/Principal/FrmPrincipal.cs, manteniendo apertura/cierre operativos y opciones administrativas existentes; verificar en ../CarWash/CarWash.csproj que DTO/client ya quedaron registrados en T025, sin posponer su inclusion, recrear formularios ni alterar App.config o credenciales.
- [X] T032 [US1] Ejecutar pruebas US1/fundacionales, MSBuild aislado y probe WinForms segun specs/010-cierre-caja-confiable/quickstart.md; registrar conteos/TRX, conciliacion y ausencia de falsas confirmaciones, reparar la misma porcion y repetir; demostrar cierre MVP sin endpoint legacy financiero habilitado.

**Checkpoint**: US1 utilizable y demostrable en entorno aislado. No despliegue
automatico: este MVP aun no entrega correccion historica ni todas las pruebas US4.
Resultado2026-11-23:192/192 API, MSBuild x64 aislado y probe1/1 pasan; evidencia
US1 en quickstart.md. Recuperacion tras commit perdido/lookup403, resumen
obsoleto y Dispose comprobados. Menus existentes preservados sin cambio de
fuente; recursos resx sin necesidad de cambios. T001-T032 completas,37 pendientes.
No iniciar fase4 automaticamente ni desplegar/modificar datos operativos.

## Phase 4: User Story 2 - Corregir o borrar operacion errada (Priority: P1)

**Goal**: Correccion/borrado definitivo administrativo, atomico y trazable.
**Independent Test**: Efectivo80 corregido a transferencia cambia clasificacion
sin cambiar cobro total; duplicado50 borrado reduce caja50 una sola vez. Borrar
turno elimina solo su grafo, auditoria sobrevive; fallo revierte todo y factura
o dependencia externa/nomina bloquea. Hasta US3, cajas cerradas se rechazan.

### Tests for User Story 2

- [X] T033 [P] [US2] Agregar en ../CarWashApi.Tests/CajaDiariaTests.cs contratos de impacto/correccion/borrado y correccion gasto/vale: 401/403, motivo/confirmacion/revision/token, before/after80 y -50, grafo fisico/auditoria, multi-jornada cerrada bloqueada, hijos ajenos intactos, UUID de objetivo borrado y rollback en cada punto; escribir antes de endpoints nuevos.
- [X] T034 [P] [US2] Extender ../CarWashApi.Tests/FacturacionTests.cs y ../CarWashApi.Tests/RetiroVehiculosTests.cs con factura/retiro contra borrado/correccion, dependencias SUBMITTING/UNKNOWN o nomina liquidada y conservacion del documento; usar solo fixtures/fakes, sin cancelar envios o ejecutar pagos para desbloquear.

### Implementation for User Story 2

- [X] T035 [US2] Implementar impacto/paginacion de movimientos en ../CarWashApi/Services/CajaDiariaService.cs con identificadores de hijos, importes/medios, todas las cajas de pagos, revision/version e impactoToken; detectar FK ausente, factura, jobs/notificaciones inciertos y relacion nomina no soportada; no cascada por compartir caja/operario.
- [X] T036 [US2] Implementar correccion y borrado de un cobro en ../CarWashApi/Services/CajaDiariaService.cs: importe/medio, caja/fecha original inmutables, validacion fiscal, saldo/banderas financieras coherentes sin PUT fusionador, auditoria y UUID atomicos, revision de cajas afectadas y fuentes reflejadas inmediatamente en resumen.
- [X] T037 [US2] Implementar borrado fisico de turno en ../CarWashApi/Services/CajaDiariaService.cs con previsualizacion confirmada y revalidacion transaccional de todas las cajas/hijos/factura; eliminar solo pagos/servicios/notificaciones/comprobante/jobs permitidos por IdTurno y padre, conservar auditoria/snapshots/UUID y gastos/vales/propinas/nomina ajenos, sin devoluciones reales.
- [X] T038 [US2] Coordinar existencia/estado financiero del turno en ../CarWashApi/Services/FacturacionService.cs, ../CarWashApi/Services/RetiroVehiculosService.cs y ../CarWashApi/Controllers/TurnoServiciosController.cs con la frontera de escritura de borrado; no comprobar factura/hijos solo fuera de transaccion ni confirmar documento/hijo de padre inexistente.
- [X] T039 [US2] Coordinar creacion/toma de trabajos en ../CarWashApi/Services/EmailNotificationService.cs, ../CarWashApi/Services/WhatsAppNotificationService.cs, ../CarWashApi/Services/ImpresionComprobantesService.cs y ../CarWashApi/Services/ReceiptPrintWorker.cs con existencia de turno y guardia de borrado; estados activos/inciertos bloquean, no nuevos envios/impresiones como efecto del borrado ni reintentos externos automaticos.
- [X] T040 [US2] Exponer GET impacto/POST correccion/borrado en ../CarWashApi/Controllers/TurnosController.cs y ../CarWashApi/Controllers/TurnosMovimientosController.cs con Administrador server-side y author de sesion; delegar o rechazar DELETE/PUT antiguos sin duplicar implementaciones ni convertir borrado en anulacion.
- [X] T041 [US2] Implementar correccion administrativa de gastos/vales existente en ../CarWashApi/Controllers/CajaDiariaController.cs y ../CarWashApi/Services/CajaDiariaService.cs con importe/medio/motivo, revision/auditoria, estado valido y sin reescribir nomina; mantener bloqueadas rutas legacy que salten este comando.
- [X] T042 [US2] Agregar consultas/commands de impacto/correccion/borrado a ../CarWash/Controladores/CajaComandosClient.cs e integrarlos en ../CarWash/Presentacion/Consultas/FrmConsultaMovimientosCaja.cs, su Designer/resx y handlers de T001: seleccion explicita, valores/cajas/hijos visibles, motivo obligatorio y confirmacion destructiva default No; quitar DELETE directo y mantener UUID ante respuesta incierta.
- [X] T043 [US2] Extender ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs para operador sin acciones administrativas, preview antes de confirmar, cancelacion sin efectos, cambio80 y borrado50/grafo en API temporal; comprobar auditoria despues de DELETE y refresh del resumen sin imprimir/enviar.
- [X] T044 [US2] Ejecutar suite de correccion/borrado y regresiones fiscales/retiro/probe con outputs TEMP segun specs/010-cierre-caja-confiable/quickstart.md; registrar pruebas de rollback/no huerfanos/no efectos duplicados y diagnosticos concretos de bloqueo, sin activar mantenimiento operativo.

**Checkpoint**: US2 corregible/borrable en caja abierta; caja cerrada sigue
bloqueada. Reapertura y casos multi-jornada habilitados se prueban en US3.
Resultado2026-11-23:30/30 casos US2,245/245 API (111 caja y134 regresiones),
MSBuild x64 aislado salida0 y probe1/1 pasan; evidencia en quickstart.md.
Rollback de cada comando/grafo, auditoria sobreviviente, factura/nomina/jobs
bloqueantes, hijos ajenos y rechazo de hijos tras borrar comprobados. Formulario
existente con preview y recuperacion de UUID; capturas normal/minima revisadas.
Referencias del editor en pruebas de retiro revalidadas sin errores, ademas de
compilacion/pruebas aisladas exitosas. Checklist sin modificar; sin post-hooks.
T001-T044 completas,25 pendientes. Detenerse aqui: no fase5/despliegue/datos reales.

## Phase 5: User Story 3 - Historico y reapertura controlada (Priority: P2)

**Goal**: Consultar snapshots y corregir una jornada historica sin perder versiones.
**Independent Test**: Guardar version1, reabrir como admin, corregir/borrar y
recerrar version2. Version1 permanece identica y consultable; solo version2
vigente. Caja historica Estado=false no recibe operaciones nuevas, aun con caja
actual abierta. Legado captura version1 no verificada sin inventar conteo/autor.

### Tests for User Story 3

- [X] T045 [P] [US3] Agregar en ../CarWashApi.Tests/CajaDiariaTests.cs contratos de lista/detalle/reapertura/recierre: acceso admin, snapshots invariantes, version vigente unica, doble reapertura, legacy versionEsperada=0 ->snapshot declarado1/recierre2, rollback y nuevas altas rechazadas en EN_REVISION; incluir borrado de turno con pagos en varias jornadas tras reaperturas necesarias.
- [X] T046 [P] [US3] Extender ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs con listado/seleccion de version, diferencias/autor/motivo, etiqueta legado y modo revision historica; confirmar que cerrar ventana no restaura filas ni cancela revision y que operador no puede reabrir.

### Implementation for User Story 3

- [X] T047 [US3] Implementar historico paginado y detalle en ../CarWashApi/Services/CajaDiariaService.cs con limites50/200, rango/orden estable y version reemplazada derivada de CajaControl; leer exclusivamente snapshot confirmado y mostrar legado sin insertar metadata ni recalcular historicos desde fuentes modificadas.
- [X] T048 [US3] Implementar reapertura en ../CarWashApi/Services/CajaDiariaService.cs con admin/motivo, revision/version esperadas, UUID, auditoria y EnRevision; conservar Estado=false/puntero anterior y snapshot original. Legado sin snapshot captura cifras declaradas version1 en esa misma transaccion, desconocidos null.
- [X] T049 [US3] Implementar recierre en ../CarWashApi/Services/CajaDiariaService.cs con conteo/token actualizados, snapshot siguiente y puntero unico atomicos, auditoria/motivo de revision; fallo conserva ultimo cierre y revision, sin sobrescribir version previa ni cancelar/reconstruir borrados.
- [X] T050 [US3] Integrar correccion/borrado US2 en EN_REVISION dentro de ../CarWashApi/Services/CajaDiariaService.cs validando todas las cajas/revisiones; no admitir nuevas altas, reasignacion de jornada ni caja historica como receptora, y mantener diagnostico si una jornada afectada permanece cerrada.
- [X] T051 [US3] Exponer GET cierres/lista/detalle y POST reapertura/recierre en ../CarWashApi/Controllers/CajaDiariaController.cs con policy Administrador y errores del contrato; GetAll y GetById historico requieren Administrador, sin bypass heredado. getCajaActiva conserva exclusivamente caja operativa actual con sesion ordinaria.
- [X] T052 [US3] Agregar historico/versions/reapertura/recierre a ../CarWash/Controladores/CajaComandosClient.cs con UUID/revision esperada y consulta de resultados inciertos; no reutilizar endpoint de apertura operativa para revision historica.
- [X] T053 [US3] Integrar historico compacto en ../CarWash/Presentacion/Consultas/FrmConsultaMovimientosCaja.cs y su Designer/resx: rango/listado/versiones, cifras inmutables, responsable/motivo, etiqueta no verificado y accion reapertura admin con default No; no nuevas pantallas redundantes ni PDF.
- [X] T054 [US3] Adaptar ../CarWash/Presentacion/Administracion/FrmCierreCaja.cs y su Designer/resx a modo revision con ID historico explicito/recierre; menus de ../CarWash/Presentacion/Principal/FrmPrincipal.cs conservan roles, caja actual no cambia y cerrar formulario no cancela correcciones confirmadas.
- [X] T055 [US3] Ejecutar pruebas de historico/reapertura/recierre/multi-jornada y probe segun specs/010-cierre-caja-confiable/quickstart.md; comparar snapshots originales antes/despues de cambios fisicos y registrar evidencia de versiones/legado sin modificar base real.

**Checkpoint**: US3 preserva todas las versiones y permite corregir solo
operaciones existentes; ninguna revision historica se publica como caja activa.

## Phase 6: User Story 4 - Concurrencia y resultados desconocidos (Priority: P2)

**Goal**: Verificar y endurecer los controles ya obligatorios desde US1 ante
puestos simultaneos, doble clic, bloqueo SQLite y perdida de respuesta.
**Independent Test**: Dos conexiones cierran misma caja: un resultado/version;
cobro gana antes del cierre ->resumen obsoleto, cierre gana ->cobro rechazado.
Respuesta perdida se recupera por UUID sin otro efecto, incluso tras borrar padre.

### Tests for User Story 4

- [X] T056 [P] [US4] Agregar en ../CarWashApi.Tests/CajaDiariaTests.cs carreras reproducibles mediante conexiones SQLite separadas/barriers: cierre-cierre, cierre-cobro/gasto/vale, apertura-apertura, reapertura-reapertura, correccion-borrado, hijos/factura/job-borrado, catalogo modificado contra token y cambios en varias cajas; comprobar revision, snapshot, command/audit y filas, no solo HTTP.
- [X] T057 [P] [US4] Extender ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs con doble clic/in-flight, respuesta perdida despues de commit, 404 de operacion aun en curso, cancelacion/Dispose y STALE_SUMMARY; conservar inputs/UUID y verificar que no hay falso exito, nuevo UUID automatico ni duplicado de cobro/recierre.

### Implementation And Hardening for User Story 4

- [X] T058 [US4] Revisar y reparar con pruebas T056 la serializacion no diferida, orden de validacion UUID/estado/revision y huella completa en ../CarWashApi/Services/CajaDiariaService.cs; incluir cambios relevantes de catalogo/turno y todas las cajas, sin depender de mutex del proceso, retry ciego ni SUM de FLOAT.
- [X] T059 [US4] Endurecer resultado estable/global UUID y errores de bloqueo en ../CarWashApi/Controllers/CajaDiariaController.cs y ../CarWashApi/Services/CajaDiariaService.cs: mismo comando devuelve resultado anterior, payload distinto conflicto, timeout no confirma nada y 404 de resultado no es fracaso definitivo de una solicitud en curso; autorizar antes de revelar datos.
- [X] T060 [US4] Reparar productores relevantes identificados por T001 y carreras T056 en ../CarWashApi/Controllers/TurnosController.cs, ../CarWashApi/Controllers/TurnosMovimientosController.cs y servicios fiscales/notificaciones/impresion de T038..T039 para cerrar bypasses concretos; no ampliar flujos de negocio ni efectos externos.
- [X] T061 [US4] Endurecer ../CarWash/Controladores/CajaComandosClient.cs y handlers de ../CarWash/Presentacion/Administracion/FrmCierreCaja.cs y ../CarWash/Presentacion/Consultas/FrmConsultaMovimientosCaja.cs segun T057: cancelar solo espera local, UUID original para resultado incierto, confirmacion nueva para resumen actualizado y UI habilitada coherentemente tras fallo/Dispose.
- [X] T062 [US4] Ejecutar matriz concurrente y rechazo de cada writer legacy de T001 en ../CarWashApi.Tests/CajaDiariaTests.cs; comprobar integridad/auditoria/snapshots y que ninguna operacion aceptada quede fuera de caja, RunUsbPrintTests=false y solo fixtures, reparando/regresando el mismo caso que falle.
- [X] T063 [US4] Ejecutar probe compilado con escenarios inciertos/concurrentes y registrar resultados, conteos reales y limites de verificacion en specs/010-cierre-caja-confiable/quickstart.md; no afirmar duplicados resueltos por inspeccion de codigo ni ejecutar comandos contra API instalada.

**Checkpoint**: Todas las historias pasan de forma independiente con
infraestructura compartida. Sin alteraciones fiscales, mensajes o pagos reales.

Resultado2026-11-23:43 nuevos casos US4;61/61 US4+18 writers legacy;309/309 API
(175 caja y134 regresiones), MSBuild x64 aislado y probe1/1 pasan. T058-T061
verificados mediante carreras y probe sin defectos de produccion que reparar;
no nuevos endpoints, reglas, locks de proceso ni reintentos automaticos.
Errores de expectativa/setup del test y contadores/orden del probe corregidos
y reejecutados; evidencia real en quickstart.md. T001-T063 completas,6 pendientes.
Detenerse aqui: no fase7, despliegue, datos/configuracion operativa ni post-hooks.

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Cerrar evidencia, compatibilidad y puertas de entrega, sin despliegue.

- [X] T064 Sincronizar docs/database/carwash-sqlite.sql y docs/database/carwash-sqlserver.sql con schema aditivo implementado y probar creacion/repeticion/metadata SQLite temporal segun ../CarWashApi/Services/CajaSchemaInitializer.cs; DDL SQLServer es equivalencia documental, no nuevo motor runtime, sin seeds ni normalizacion de datos reales.
- [X] T065 Comprobar contrato movil en ../CarWashApi.Tests/CajaDiariaTests.cs y pruebas existentes bajo app/src/test/java/com/carwash/mobile/ingreso/: GET caja objeto/404/fallo, RegistrarTurno sin cambio de payload y revision historica excluida. Ejecutar regresiones Android y, si se toca fuente movil, ./gradlew.bat :app:assembleDebug :app:lintDebug y pruebas de UI fake en dispositivo autorizado; documentar falta de dispositivo sin enviar/registrar operaciones reales.
- [X] T066 Medir en ../CarWashApi.Tests/CajaDiariaTests.cs resumen p95<=2s con10.000 movimientos sinteticos/decimal exacto y documentar en specs/010-cierre-caja-confiable/quickstart.md el flujo conteo-a-confirmacion<2min, capturas normal/minimas, accesibilidad/tab order y ausencia de bloqueos UI; optimizar solo defectos medidos sin alterar semantica financiera.
- [X] T067 Ejecutar gates finales de specs/010-cierre-caja-confiable/quickstart.md: suite caja/sesion/fiscal/retiro/servicios/impresion fake y probe con RunUsbPrintTests=false, MSBuild x64 aislado y diagnosticos; verificar conteos no cero/TRX y conservar evidencia, sin detener procesos, imprimir, usar configuracion operativa ni declarar exitosos gates bloqueados.
- [X] T068 Actualizar specs/010-cierre-caja-confiable/spec.md, plan.md, data-model.md, contracts/caja.md, quickstart.md y tasks.md con diferencias realmente implementadas, trazabilidad/evidencia y tareas completadas solo tras validacion; no marcar el conjunto terminado por tener compilacion exitosa o redactar esta lista.
- [X] T069 Documentar en specs/010-cierre-caja-confiable/quickstart.md una puerta separada de release: diagnostico de legado, clientes coordinados API/escritorio, backup y autorizacion nueva para despliegue o normalizacion; parar ante clasificacion/asignacion/nomina incierta, sin instalar, reiniciar ni reparar automaticamente.

**Checkpoint**: Evidencia disponible y bloqueos declarados. Entrega operativa es
otra accion autorizada; completar tareas no otorga permiso de despliegue.

Resultado ejecutado2026-11-24: T064/T065/T067/T068/T069 completas; T066 parcial
y BLOQUEADA por aceptacion manual SC-002. Total68/69, una pendiente. API327/327
(177 caja), probe1/1 y MSBuild x64 salida0, Android ingreso58/58/final122/122 JVM
y assembleDebug/lintDebug pasan en TEMP; lint18 advertencias/0 errores. DDL34
tablas/34 indices sin seeds y bootstrap repetido sin cambios. Resumen10.000
movimientos, p95=277.99ms; recorrido SCRIPT268.41ms/tab/accessibilidad/capturas
pasan, pero no prueban tiempo humano<2min. No fuente de produccion modificada,
no UI Android fisica ejecutada ni permisos de instalacion/release otorgados.
STOP: falta cajero para observacion en fixture manual aislada, sin datos reales.
No marcar fase7/conjunto terminado ni ejecutar entrega. Comando exacto para
retomar solo T066 y puerta separada de release en quickstart.md.

Reanudacion solo T066,2026-11-24: harness manual opt-in/preflight y compilacion
1/1, MSBuild x64 salida0, probe normal1/1 con modo manual deshabilitado.
Intento interactivo1 ejecutado/0 aprobado/1 fallido por600s de espera, sin XML,
captura ni resultado persistido registrado. El usuario aclara: "no estaba
presente para la prueba". Sesion desatendida, no observacion humana ni defecto
UI demostrado; el timeout no mide SC-002 ni prueba rollback. T066 sigue sin
marcar;68/69. STOP: confirmar presencia inmediata antes de una nueva sesion,
sin relanzar automaticamente ni entregar. Evidencia/comando en quickstart.md.

Reanudacion atendida solo T066,2026-11-24: presencia/listo confirmados antes de
preparar y justo antes de abrir una NUEVA fixture TEMP. MSBuild x64 salida0,
preflight/compilacion1/1 y manual1/1, sin fallos/omisiones. Tiempo humano27637.10ms,
conteo270, diferencia0, version1 visible/persistida; cajero confirma "Si, sin
incidencias" y captura revisada sin solapamientos. Una operacion/auditoria,
revision1, caja inactiva,4 movimientos originales, ningun efecto externo.
Combinado con p95=277.99ms/10.000 movimientos y accesibilidad/capturas anteriores,
T066 COMPLETA;69/69, fase7 completa. El bloqueo anterior queda como historial.
STOP sin entrega operativa; evidencia y siguiente comando de revision solo
lectura en quickstart.md. No otras fases, backup, normalizacion o despliegue.

Entrega posterior autorizada2026-11-24, separada de T001-T069: diagnostico solo
lectura y respaldo WAL-consistente/restauracion verificada ejecutados. Detecta
28 movimientos y2 gastos con clasificacion incompleta; cero cajas activas.
STOP de T069 antes de instalar movil/escritorio o iniciar API Wi-Fi. Originales
sin modificar, sin normalizacion ni efectos externos. Implementacion69/69 se
mantiene completa; entrega BLOQUEADA. Detalle y siguiente accion en quickstart.md.

Diagnostico detallado solo en copia2026-11-24 completado: hashes iguales y
integridad ok;28 movimientos382..409 sin caja receptora/naturaleza, gastos25/26
sin medio/desembolso,30 importes REAL bajo FLOAT incompatibles con lector.
Plan revisable incluye evidencia humana, almacenamiento exacto, ensayo en otra
copia, mantenimiento/backup fresco y despliegue coordinado/rollback.2 facturas
y1 trabajo/correo tienen padres ausentes; no borrados/reconstruidos. Matriz30
filas sin valores propuestos/aprobados. No tareas de implementacion agregadas o
ejecutadas:69/69 previas, entrega bloqueada; no originales, migracion o API/clientes.

Revision humana2026-11-24 registrada en quickstart.md: usuario declara caja1
para28 movimientos y confirma medios; gastos25/26 pagados en efectivo. Sin
soportes WhatsApp almacenados/solicitados ni efectos externos. Pendiente aclarar
puesto fisico vs ID de jornada (informe solo idCaja31), naturaleza y referencias
ausentes. Matriz diagnostica inmutable; no asignaciones aplicadas, migracion o
entrega,69/69 sin tareas nuevas. Siguiente comando de aclaracion en quickstart.md.

Aclaracion posterior2026-11-24 registrada: caja1 es puesto fisico,388/391 credito
pendiente y los otros26 movimientos cobros recibidos; gastos25/26 pagados en
efectivo. No volver a preguntar puesto/naturaleza. Asignacion a jornada31 aun
sin confirmar, referencias ausentes y almacenamiento pendientes. Sin valores
aplicados, soportes, migracion o entrega;69/69 previa conservada.

Confirmacion posterior2026-11-24 registrada:26 cobros pertenecen a jornada31
del21/11/2026 entre10:07 y19:11. No volver a preguntar asignacion/naturaleza de
esos cobros;388/391 credito pendiente, gastos25/26 pagados en efectivo.
Declaraciones separadas de matriz diagnostica inmutable. Pendientes referencias
ausentes/almacenamiento exacto; sin bases modificadas, ensayo, migracion o entrega.
69/69 sin tareas nuevas; siguiente comando de revision en quickstart.md.

Revision de referencias/almacenamiento2026-11-24 documentada: IDs concretos de
2 facturas,1 solicitud SUBMITTED y correo32 ACCEPTED sin padres378/382/402.
Conservar sin reconstruir/borrar/reenvios; falta decision aprobada sobre legado.
Plan TEXT exacto incluye inventario por campo, parametros/agregacion decimal,
conversion verificable y ensayo separado aun no autorizado. Solo informe/codigo
y hashes; no consultas a bases, conversiones, migraciones, ensayos, soportes o
API/clientes. Confirmaciones humanas y69/69 intactas; no tareas nuevas ni entrega.

Diseno detallado TEXT2026-11-24 completado solo en documentos: inventario de15
propiedades, EF/SQL/lectores/escritores/clientes, precision historica vs nuevas
entradas y precondiciones de ensayo/reconstruccion atomica. Confirmaciones y
huerfanos intactos; verificacion estatica, sin bases abiertas/pruebas/migrador.
No tareas nuevas, conversiones, ensayo o entrega;69/69 previas conservadas.
Siguiente propuesta de implementacion requiere autorizacion y no se ejecuta.

Plan de implementacion/pruebas2026-11-24 preparado en plan.md: P1..P6 propuestas,
gates/archivos/autorizaciones y comandos futuros, no tareas nuevas ejecutables.
P1 puro sin bases/mapping activo distinto de fixtures, preflight, migrador/ensayo
y normalizacion/release.69/69 previas intactas; confirmaciones y huerfanos
conservados. No codigo/pruebas/migrador/bases/soportes/instalacion/API ejecutados.
Siguiente comando solicita solo P1, nunca avanza automaticamente a otras fases.

Solicitud de copia limpia2026-11-24 ejecutada: respaldo actual/restauracion
verificados,14 tablas maestras conservadas y20 historicas vacias/191 filas solo
en candidata TEMP compactada. Original/respaldo completo y evidencia historica
intactos. Sin codigo/TEXT/entrega o tareas nuevas;69/69 previas. P1/gates y permiso
de reemplazo operativo pendientes. Incidente FK de conteo vacio corregido/validado;
ubicaciones e informes en quickstart.md. No instalacion/API o soportes guardados.

P1 decimal2026-11-24 autorizada y COMPLETA: helper puro DecimalText en API Context
y45 casos DecimalTextPure reutilizando CajaDiariaTests. Ejecucion filtrada45/45,
0 fallos/omitidos, artefactos TEMP, sin factories/bases/EF activo/migrador/entrega.
Hashes respaldo/candidata conservados;69/69 previas, sin IDs nuevos inventados.
P2 integra mapping/lectores con fixtures solo tras autorizacion; no avance automatico.

P2 decimal2026-11-24 COMPLETA bajo autorizacion separada:15 conversiones EF TEXT,
lectores/escritores de caja revisados sin relajar REAL/reglas y reporte decimal
exacto por lotes512.14 casos nuevos pasan;264/264 regresiones caja/reporte,0
fallos/omitidos. P95 reporte312.99ms/caja482.06ms para10000 filas. Evidencia y
fallos iniciales corregidos en quickstart.md. T001-T069 conservadas69/69.
No DDL/P3, migradores, acceso a bases conservadas, instalaciones o API operativa.
Detener tras P2; siguiente fase requiere nueva autorizacion.

P3 decimal2026-11-24 COMPLETA bajo autorizacion separada: DDL SQLite vacio TEXT
para15 campos, prueba metadata/idempotencia/EF exacto con rollback y vacio final.
API386/386, build desktop x64/probe1/1, Android JVM122/122/APK/lint pasan;127
warnings desktop y18 lint/0 errores. No T066/conectados/USB/packaged/instalacion,
migrador o API operativa. Bases protegidas no abiertas/modificadas. T001-T069
siguen69/69, sin nuevas casillas inventadas. P4 no ejecutada ni autorizada;
comandos/evidencia y siguiente autorizacion separada en quickstart.md.

P4 decimal2026-11-24 COMPLETA como preflight autorizado: copia nueva TEMP de
respaldo completo verificado, SQLite exclusivamente ReadOnly/query_only en copia.
Schema completo/34 tablas/34 indices explicitos/22 secuencias/490 fechas,15
columnas nullable FLOAT y146 REAL enteros exactos por racional independiente.
Hash igual antes/despues, integrity ok,0 FK declaradas,6 huerfanos logicos.
Revision posterior: Bogota, Colombia/America/Bogota UTC-05:00 sin DST y conservar
las seis referencias como pendientes sin recuperar/borrar/reenviar, confirmados.
Manifest de cambios y autorizacion P5 pendientes; integridad no declarada resuelta.
No escrituras SQLite, migrador/normalizacion/instalaciones/API operativa/conectados
ni T066.28 movimientos/2 gastos pendientes no corregidos, confirmaciones previas
retenidas. T001-T069 siguen69/69 sin nuevas casillas; detener tras P4, no P5.
Evidencia/comandos y siguiente revision limitada en quickstart.md.

Decision documental2026-11-24 registrada tras consultar solo informe JSON y
preguntar al usuario. Identificador horario validado con TimeZoneInfo, sin
config operativa/bases/normalizacion/migradores/P5. JSON preflight anterior
retenido,69/69 tareas sin cambios; detener tras decisiones/pendientes.

Revision documental de manifiesto P4,2026-11-24:15 columnas/146 candidatos del
JSON detallados en data-model.md con nulabilidad/sin DEFAULT,22 watermarks,
490 fechas y seis referencias pendientes conservados. Usuario posteriormente
aprueba solo manifiesto documental/preservacion el2026-11-24, no aplicado;
P5 no ejecutada; no bases/copia nueva/migrador/normalizacion/API/instalaciones.
69 tareas historicas intactas, sin inventar nuevas casillas o declarar ensayo
rollback/no-op exitoso. Detener tras decision; autorizacion P5 por separado.

Solicitud independiente P5 documentada2026-11-25: origen respaldo verificado
solo como archivo, destino TEMP P5-GUID nuevo con baseline/trial/faults/fixtures,
preservacion del manifiesto aprobado y pruebas aisladas propuestas (exactitud,
rollback/fallos/no-op/regresiones) detalladas en quickstart.md. NO autorizada ni
ejecutada; no bases abiertas/copiadas, migradores, normalizacion, instalaciones
o API operativa.69 tareas intactas. Detener tras presentar alcance; decision futura
no implica ejecucion automatica de P5 o P6 ni reaprobacion del manifiesto P4.

Decision independiente P5 registrada2026-11-25: usuario selecciona "Autorizar P5
exactamente bajo el alcance documentado". Autorizada solo solicitud completa de
quickstart.md, NO ejecutada. Esta accion solo registra decision, sin bases/copias/
hashes/migradores/pruebas/normalizacion/instalacion/API. Iniciar con instruccion
posterior; conservar flags false y todas las invariantes. No P6/despliegue.
Supersede estado pendiente anterior;69 tareas historicas intactas, detener aqui.

P5 almacenamiento2026-11-25 COMPLETA solo TEMP: conversor IEEE754 exacto,
migrador manual no startup,15 tipos/146 candidatos,29 rollback y no-op/reapertura.
Gate final51/51,ensayo autorizado1/1 y regresiones315/315,0 fallos/omitidos.
Nulabilidad/defaults22secuencias490fechas/datos no objetivo y seis referencias
pendientes conservados. Baseline/respaldo hash igual, sin SQLite en respaldo o
bases protegidas; flagsfalse, no normalizacion/instalacion/API/T066/P6. Guardias
reparse comprobadas con junction Windows real1/1.69 tareas intactas,
sin nuevos IDs/casillas; evidencia y proximo alcance documental en quickstart.md.
Detener tras P5; P6/instalacion/despliegue no autorizados por este resultado.

Resultado posterior P6 registrado2026-11-25: IMPLEMENTADA/EJECUTADA SOLO TEMP por
instruccion posterior;30IDs58celdas exactas, nuevos baseline/trial/33faults/
fixtures rootP6-a5ec2328e7ff4ea09f4492b55bc8cf1c. OrigenP5 trial FILE conservado,
sin otras bases protegidas.51sinteticos1ensayo2guards366regresiones pasan
(366incluye51),rollback/precommit/no-op y15TEXT146valores22seq490fechas6refs/
allnon-targetschema/tipos preservados. Creditos sin receptora/diag/saldo503,
TotalFinal discrepante permanecen; sin cierre/recalc/operacion autorizados.
Opt-inP6 separado/otrosfalse,sinP5/T066/API/instalacion/despliegue. Evidencia
quickstart.md.69casillas historicas intactas/sin nuevos IDs. Sustituye el estado
no ejecutado de antecedentes, no condiciones; detener fase, proximo solo
propuesta documental de bloqueos conservando6pendientes, sin mas ejecucion.

Decision posterior P6 registrada2026-11-25: usuario selecciono "Aprobar manifiesto
y autorizar ensayo aislado P6". Manifiesto30 IDs/58 celdas APROBADO y futura
implementacion/pruebas solo en nuevas copias TEMP AUTORIZADAS con alcance y
preservacion completos de data-model.md/quickstart.md. Sustituye el estado
pendiente del antecedente siguiente;69 tareas intactas, sin nuevos IDs/casillas.
P6 NO ejecutada; hoy solo registrar y detenerse, sin bases/hash/copias/
normalizador/pruebas/instalacion/API. Ejecucion requiere instruccion posterior,
no nueva aprobacion del mismo alcance; sin permiso operativo/despliegue.

Propuesta documental P6 por ID2026-11-25 registrada:28movimientos+2gastos,
58celdas allowlist en data-model.md; origen futuro P5 trial/copia TEMP nueva.
26recepciones31/COBRO,388/391CREDITO con IdCaja=NULL,25/26efectivo/true; no alterar
importes,fechas,22secuencias o6referencias. Sin bases/hash/copias/normalizador/
ensayo/pruebasP6/instalacion/API;flagsfalse,69 tareas historicas intactas.
Manifiesto/implementacion/ensayo P6 pendientes de aprobacion/autorizacion,
detener tras propuesta. No nuevos IDs/casillas ni permiso de despliegue.

## Dependencies & Execution Order

### Phase Dependencies

1. Setup tecnico T001/T002 -> Foundational T004..T016 -> US1 T017..T032.
   T003 documenta la aprobacion de FR-004, ya completada; no es una dependencia
   de infraestructura ni de pruebas de otros requisitos.
2. US2 T033..T044 requiere US1 para resumen/altas/cliente transaccional; se
   prueba en caja abierta y no depende de reapertura aun no implementada.
3. US3 T045..T055 requiere US1 snapshots y US2 correcciones; sus pruebas cubren
   la integracion multi-jornada despues de habilitar revision historica.
4. US4 T056..T063 requiere las tres historias para probar carreras completas,
   sin posponer las guardias basicas de T012/T015/T021 a esta fase.
5. Polish T064..T069 requiere historias completas. Antes de implementar la regla
   de diferencia en T021, verificar la aprobacion registrada por T003; esta
   comprobacion no introduce una nueva solicitud de aprobacion ni cambia FR-004.

```mermaid
flowchart LR
    Setup[Setup] --> Base[Foundational]
    Base --> US1[US1 P1: cierre MVP]
    US1 --> US2[US2 P1: correccion y borrado]
    US2 --> US3[US3 P2: historico y reapertura]
    US3 --> US4[US4 P2: concurrencia completa]
    US4 --> Polish[Polish y evidencia]
```

### Within Each User Story

Pruebas de contrato/aceptacion antes de implementacion; modelos/DTOs antes de
servicio, servicio antes de endpoints y cliente/UI; ejecutar caso acotado tras
cada cambio, reparar antes de ampliar. Escribir pruebas en CajaDiariaTests.cs
de historias distintas es secuencial, igual que el servicio y formularios comunes.
No ejecutar tareas [P] si dependen de otro grupo incompleto.

### Parallel Opportunities

Grupos disjuntos, previa finalizacion de dependencias de fase:
T004/T005/T006/T007 (modelos, juntar antes de T009), T017/T018 (API/probe US1),
T033/T034 (API caja/regresiones fiscales US2), T045/T046 (API/probe US3),
T056/T057 (API/probe US4). No marcar endpoints/formularios del mismo archivo [P].
Son doce tareas [P] en cinco grupos, no historias completas paralelas.

## Parallel Example: User Story 1

```text
Despues de T016:
T017: pruebas de caja/contratos en ../CarWashApi.Tests/CajaDiariaTests.cs
T018: prueba WinForms en ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs
Juntar ambos antes de T019..T032; no editar servicio/UI mientras se prueba su cambio.
```

## Parallel Example: User Story 2

```text
Despues de T032:
T033: contratos de impacto/borrado en ../CarWashApi.Tests/CajaDiariaTests.cs
T034: restricciones en ../CarWashApi.Tests/FacturacionTests.cs y RetiroVehiculosTests.cs
Juntar antes de T035; mismo archivo de tests no se comparte entre historias.
```

## Parallel Example: User Story 3

```text
Despues de T044:
T045: versiones/reapertura en ../CarWashApi.Tests/CajaDiariaTests.cs
T046: historico/mode revision en ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs
Juntar antes de T047; servicio e interfaces de US2 ya deben estar validados.
```

## Parallel Example: User Story 4

```text
Despues de T055:
T056: conexiones/barriers en ../CarWashApi.Tests/CajaDiariaTests.cs
T057: respuesta incierta/doble clic en ../CarWashApi.Tests/Fixtures/DesktopSessionProbe.cs
Juntar antes de T058; repetir casos fallidos sobre la misma porcion reparada.
```

## Implementation Strategy

### MVP First (User Story 1 Only)

Completar fases1..3 y validar US1 en entorno aislado: cierre sencillo y
verificable con toda escritura financiera controlada. No reducir MVP quitando
sesiones/revision/UUID/rollback o dejando actualizacion manual de acumulados.
Demostracion aislada no implica habilitarlo en produccion; datos legados ambiguos
son bloqueos, no permiso de backfill. FR-004 ya tiene aprobacion documentada.

### Incremental Delivery

US1 -> US2 abierta -> US3 historica -> US4 carreras completas -> evidencia final.
En cada checkpoint verificar su prueba independiente y regresiones anteriores;
detenerse en frontera de fase solicitada, conservar fallos/bloqueos como pendientes.
Ninguna fase dispara automaticamente implementacion de la siguiente ni despliegue.

### Parallel Team Strategy

Repartir solo los cinco grupos [P] descritos; propietario unico para
CajaDiariaService.cs, CajaDiariaTests.cs y cada formulario. No lanzar agentes
sin solicitud/autorizacion aplicable; los ejemplos documentan posibilidades.

## Traceability And Counts

| Scope | Tasks | Acceptance |
| --- | --- | --- |
| Setup | T001..T003 (3) | Reglas/propietarios/baseline, FR-018 |
| Foundational | T004..T016 (13) | Schema, seguridad, atomicidad, FR-006/007/008/009/016/018 |
| US1 | T017..T032 (16) | FR-001/002/003/004/005/006/007/008/009/016; SC-001/002/006 |
| US2 | T033..T044 (12) | FR-009/010/011/012/014/017; SC-001/003/005 |
| US3 | T045..T055 (11) | FR-005/009/013/015/016; SC-003/004/005/006 |
| US4 | T056..T063 (8) | FR-006/007/008/011/012/015/017; SC-003/004/006 |
| Polish | T064..T069 (6) | FR-018 y evidencia SC-001..006 |

**Total**: 69 tareas; 47 de historias, 22 compartidas; 12 [P].
**Progress**: T001-T016 completadas;53 tareas de fases3..7 pendientes.
Fase2 gate168/168 (62 caja y106 regresiones), evidencia en quickstart.md.
No iniciar US1/fase3 automaticamente: requiere nueva autorizacion de alcance.

## Notes

T003 registra la decision aprobada; las tareas de implementacion siguen pendientes.
La fase1 verifico47 rutas y compilo escritorio aislado (0 errores,133 warnings).
Sus fallos iniciales y la posterior correccion autorizada60mm son evidencia
historica en quickstart.md; baseline106/106,probe1/1 y UI fake5/5 resueltos antes
de fase2. Esta fase2 agrega infraestructura API, no UI ni flujos US1-US4.
No comandos operativos, despliegue, impresion o normalizacion. No ejecutar fase
siguiente automaticamente. No commits/rama ni secretos/rutas SDK en Git.