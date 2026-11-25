# Research: Cierre de caja sencillo y confiable

**Date**: 2026-11-22
**Status**: Phase 0 complete; technical decisions resolved without operational access.
**Spec**: [spec.md](spec.md)

## Verified Local Evidence

- `../CarWashApi/Controllers/CajaDiariaController.cs`: `getCajaActiva` busca
  `Estado == true`; el endpoint `cerrar/{id}` tambien asigna `Estado = true`.
  La actualizacion recibe la entidad completa y recalcula `TotalFinal` desde
  los acumulados; no guarda conteo, revision o version de cierre.
- `../CarWash/Presentacion/Operacion/FrmGestionDetalleVehiculo.cs`:
  `btnFinalizar_Click` actualiza el turno, suma los acumulados de caja y despues
  registra `TurnosMovimientos` en solicitudes independientes. Si el medio es
  credito tambien registra `MontoPagado`; no implica dinero efectivamente recibido.
- `../CarWashApi/Modelos/TurnosMovimientos.cs`: tiene identificador, importe,
  fecha, turno y forma de pago, pero no identificador de caja propio. El identificador
  de turno es un entero no nullable; no asumir que esto garantiza FK en SQLite.
- `../CarWashApi/Modelos/GastosCaja.cs` y `Modelos/ValesOperarios.cs`: ambos
  incluyen `idCaja` e importe, pero no medio de desembolso. Vales incluye
  `FechaRegsitro` y `Descontado`; no equiparar descuento de nomina a salida de caja.
- `../CarWashApi/Controllers/TurnosMovimientosController.cs`: lecturas generales
  e historico usan policy Administrador; altas, actualizaciones y borrados no
  presentan esa proteccion. El historico filtra por ingreso del turno, no por
  fecha del cobro: no es fuente del nuevo cierre.
- `../CarWashApi/Controllers/TurnosController.cs`: actualizacion general fusiona
  campos y solo hace avanzar `Pagado`/`Estado`; no sirve para revertir un pago
  erroneo. Borrado actual elimina solo el turno, sin auditoria explicita.
- `../CarWashApi/Services/ReporteVentasService.cs`: dispone de lectura coherente
  SQLite mediante transaccion serializable diferida, consulta de movimientos con
  uniones externas y reloj/zona de negocio. Reutilizar convenciones, no su total
  bruto como total de efectivo ni su filtro diario como asignacion de jornada.
- `../CarWashApi/Carwash.API.csproj`: net9.0, EF Core/SQLite9.0.14.

## R1 - Resumen Derivado Y Propietario Unico

**Decision**: Calcular resumen y validar movimientos en la API. Mantener
`CajaDiaria` para identidad/apertura y compatibilidad; sus acumulados no son
autoridad financiera. Ningun cliente envia totales calculados para guardarlos.

**Rationale**: Los acumulados existentes pueden perder incrementos y permanecer
desactualizados ante fallos, borrados o solicitudes simultaneas.

**Alternatives considered**: Reparar sumas/restas manuales en cada formulario
mantendria la misma fragilidad. Sumar en el escritorio varias respuestas no
garantiza una lectura coherente ni protege frente a otros puestos.

## R2 - Asignacion Explicita Del Cobro A Jornada

**Decision**: Agregar caja del movimiento y registrar los cobros nuevos con la
jornada operativa verificada en el servidor. No usar solo caja del turno: un
turno puede tener cobros en diferentes jornadas. Para datos anteriores, detectar
asignacion ausente/ambigua y bloquear el cierre afectado con diagnostico; ninguna
normalizacion operativa automatica queda autorizada por este plan.

**Rationale**: La fecha de ingreso del turno no representa la fecha del ingreso
de dinero y los cobros parciales no deben contabilizarse dos veces.

**Alternatives considered**: Asociar por dia calendario o cambiar caja del turno
tras cada pago mezcla jornadas y rompe historicos. Un acumulado no permite
reconstruir la asignacion de cada cobro.

## R3 - Dinero Recibido, Credito Y Desembolsos

**Decision**: Clasificar explicitamente dinero recibido frente a credito
pendiente. Excluir registros de credito del efectivo/transferencia/datafono y
no contar como cobro una venta pendiente. Registrar desembolsos nuevos con medio
verificable; un medio heredado desconocido produce diagnostico, no efectivo
supuesto. `Descontado` no excluye un vale que ya se pago de caja.

**Rationale**: La formula de FR-003 distingue efectivo, otros medios y deudas.
El flujo actual trata credito como `MontoPagado`, por lo que una suma indiscriminada
produciria cifras incorrectas.

**Alternatives considered**: Sumar `TotalFinal` o todo `MontoPagado` como ingreso,
o usar `Descontado` como indicador de pago, confunde ventas, cobros y nomina.

## R4 - Borrado Fisico Con Auditoria Independiente

**Decision**: Implementar el borrado definitivo elegido en la especificacion.
Validar alcance y factura antes de borrar, y guardar auditoria e impacto en la
misma transaccion que elimina registros operativos y sus dependencias permitidas.
La auditoria no tiene FK a los registros eliminados ni contiene credenciales.

**Rationale**: Anulacion logica fue rechazada por el usuario. La trazabilidad
necesaria debe sobrevivir al borrado sin mantener operaciones activas ficticias.

**Alternatives considered**: Soft-delete contradice FR-014; borrado simple sin
auditoria/cascada revisada puede destruir trazabilidad y dejar hijos huerfanos.

## R5 - Cierres Versionados Y Revision Historica Separada

**Decision**: Guardar snapshots de cierre inmutables y un puntero a la version
vigente. Reabrir solo un estado de revision administrativa separado, manteniendo
`CajaDiaria.Estado = false` para una jornada historica. Nuevas operaciones solo
pueden usar una caja operativa abierta; la revision no crea una segunda caja activa.

**Rationale**: Reusar `Estado=true` para reapertura historica haria que
`getCajaActiva` eligiera arbitrariamente una jornada de otro dia.

**Alternatives considered**: Sobrescribir cifras anteriores incumple FR-013.
Crear otra fila de CajaDiaria para cada version cambia la identidad de jornadas.

## R6 - Transacciones, Revision E Idempotencia

**Decision**: Resumen bajo lectura coherente; escrituras bajo transaccion SQLite
serializable no diferida (`BEGIN IMMEDIATE`), revalidando estado, revision y
dependencias dentro de ella. Revision monotona por jornada y token del resumen
revisado; UUID por comando con huella del payload y resultado persistido. Todos
los writers financieros deben pasar por este propietario antes de habilitar cierre.

**Rationale**: Un mutex solo del proceso no protege dos servidores. Una transaccion
de lectura diferida no es suficiente para coordinar confirmacion y escrituras.

**Alternatives considered**: Reintento automatico de POST con UUID nuevo duplica
efectos; confiar en una grilla antigua cierra importes no revisados. Una respuesta
desconocida exige consultar el UUID original, no repetir operaciones a ciegas.

## R7 - Autorizacion Y Compatibilidad

**Decision**: Reutilizar SessionAuthenticationHandler y policy Administrador.
Sesion para caja activa/apertura/cierre y altas financieras; administrador para
historico, correccion, borrado y reapertura. Autor se deriva de NameIdentifier,
no de idUsuario del payload. Usar clsConnection.AddSessionCredential en el escritorio.

**Rationale**: FrmPrincipal no limita abrir/cerrar a Administrador, pero si
movimientos/historico. CajaDiariaController antiguo carece de proteccion de sesion.

**Alternatives considered**: Todo admin-only quita acceso existente; solo menu
o identificador del cliente no protege la API.

## R8 - Schema Aditivo Y Legado

**Decision**: Seguir CREATE IF NOT EXISTS y PRAGMA/ALTER controlado de Program.cs,
en un inicializador dedicado y transaccional. No EnsureCreated en produccion ni
introducir EF migrations sobre la base existente. Columnas nuevas nullable e
indices; no backfill operativo automatico. Conservar typos heredados. Caja antigua
sin snapshot se presenta como legado; reapertura autorizada preserva primero
sus cifras originales declaradas, sin inventar conteo/diferencia/autor desconocidos.

**Rationale**: AppDbContext convierte fechas a texto, pero el schema versionado
tiene BIGINT/FLOAT; tipos y fechas ambiguos se diagnostican, no se adivinan.

**Alternatives considered**: Recrear tablas o rellenar datos por heuristicas puede
perder operaciones y dar por verificadas cifras antiguas que no lo son.

## R9 - Catalogo Y Dinero Exacto

**Decision**: Resolver FormaPago por catalogo validado, no por IDs1/2/3/4. Usar
categorias existentes Efectivo, Transferencia(s), Datafono y Credito mediante
nombres normalizados; categorias desconocidas/ambiguas bloquean el cierre. Decimal
en calculos y cadenas invariantes en contratos/snapshots; no sumar double/FLOAT.
Nuevas entradas monetarias admiten hasta dos decimales dentro de decimal; valores
heredados verificables preservan precision y los ambiguos no se redondean implicitamente.

**Rationale**: CarWashApiFactory usa IdFormaPago2 para Credito, no Transferencia.
No se pueden inventar seeds ni cambiar catalogos de trabajo para ajustar el cierre.

**Alternatives considered**: IDs fijos y conversiones double dependen del equipo
y pueden introducir diferencias de dinero.

## R10 - Dependencias Del Borrado

**Decision**: Previsualizar cobros, TurnoServicios, notificaciones Email/WhatsApp,
comprobante y trabajos de impresion del turno. Factura bloquea borrado/correccion
de sus cobros. Dependencia externa en curso/incierta o nomina irreversible
bloquea con diagnostico; no cancelar/reintentar envios o pagos para desbloquear.
Altas de hijos, emision fiscal, retiro y toma de trabajos revalidan dentro de
una frontera coordinada con borrado. Gastos, vales, propinas y nomina no se
borran por compartir caja: no tienen relacion por IdTurno comprobada.

**Rationale**: AppDbContext no declara cascadas de estos hijos; SQL versionado
incluye tablas de nomina fuera de esos DbSets. No asumir que FK protegera el padre.

**Alternatives considered**: DELETE simple del padre deja huerfanos. Cascada por
idCaja elimina datos ajenos; chequeo de factura fuera de transaccion pierde carreras.

## R11 - Android Y Rutas Antiguas

**Decision**: Conservar objeto/404 de getCajaActiva y comprobar caja abierta al
registrar turnos. Android consulta caja y manda idCajaDiaria, pero no cobra ni
cierra: regresion sin nueva pantalla. Escritorio actualizado deja de enviar PUT
acumulados y usa un cobro atomico. Rutas antiguas financieras delegan con el
contrato nuevo o rechazan CLIENT_UPDATE_REQUIRED sin escribir; no quedan bypass.

**Rationale**: app/.../ingreso/IngresoRepository.kt consulta caja antes del turno.
Una reapertura historica activa desviaria los registros nuevos del celular.

**Alternatives considered**: Romper todas las rutas afecta Android; mantener
writers antiguos silenciosos conserva el problema de origen.

## R12 - Pruebas Y Despliegue

**Decision**: Reusar CarWashApiFactory SQLite temporal, TestClock y guardia de
conexion; clientes de mensajes deshabilitados/printer fake. Una suite nueva
CajaDiariaTests en el proyecto existente y extender DesktopSessionProbe para
UI/roles/contratos. No otro proyecto de pruebas ni PDF/exportacion nueva.

**Rationale**: Las fixtures existentes ya prueban sesiones, concurrencia y
facturacion aisladas; DesktopCompatibilityTests compila el probe del escritorio.

**Alternatives considered**: Ejecutar DELETE/cierre sobre API real, detener
workers operativos o realizar impresiones fisicas viola la puerta de autorizacion.

## Research Completion

- Borrado definitivo y reapertura con versiones son decisiones aprobadas.
- Los faltantes heredados tienen diagnostico bloqueante, no reglas inventadas.
- No hay nuevas credenciales, catalogos predeterminados, devoluciones o flujos fiscales.
- Escritorio net481/x64/Designer y API net9.0/SQLite se conservan.
- No se ejecutaron pruebas funcionales, compilacion ni despliegue durante el plan.