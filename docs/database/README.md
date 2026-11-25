# Creacion De Base De Datos

Scripts de estructura vacia, sincronizados con CajaSchemaInitializer
el 2026-11-24: 34 tablas y 34 indices explicitos, incluidos perfiles/modulos,
cobros, notificaciones, comprobantes, impresion, empresa, facturacion y caja
con control de revision, cierres inmutables, operaciones y auditoria.
No incluyen usuarios, claves, catalogos, clientes ni datos fiscales.
No son scripts de migracion o reparacion. Respaldar antes de trabajar con bases
existentes; no ejecutar pruebas sobre la base operativa.

## SQLite

[carwash-sqlite.sql](carwash-sqlite.sql) se ejecuta con SQLite 3. Desde la raiz
del repositorio, este comando crea un archivo nuevo:

```powershell
sqlite3 -bail "CarWash.nueva.db" ".read docs/database/carwash-sqlite.sql"
```

Tambien puede abrir una base nueva en DB Browser for SQLite, ejecutar el archivo
SQL en la pestaña Execute SQL y guardar los cambios.
SQLite crea el archivo; no utiliza CREATE DATABASE ni requiere servidor.
El script es transaccional y permite repetirlo con IF NOT EXISTS. No borra filas,
pero tampoco corrige columnas o restricciones de una base preexistente.

P3 decimal TEXT (2026-11-24): solo las15 columnas financieras de CajaDiaria,
Turnos, TurnosMovimientos, GastosCaja y ValesOperarios usan TEXT invariante
compatible con las conversiones EF explicitas. Es un DDL de base vacia: repetirlo
NO convierte columnas FLOAT existentes ni valida un respaldo para despliegue.
No ejecutar sobre original, respaldo o candidata conservada sin nueva autorizacion.

Conserva los demas tipos/nombres del legado, incluidas fechas declaradas BIGINT
(SQLite acepta tambien los textos de fecha que escribe la API), FLOAT fuera de
esas15 columnas, sin convertir precios/propinas/nomina/comisiones de catalogo, y la columna
`IdServicioVehiculo ` con espacio final. Conserva `Direcion`, `FechaRegsitro`
e `idTunoServicios` sin renombrar campos que utiliza el aplicativo.

## SQL Server

[carwash-sqlserver.sql](carwash-sqlserver.sql) requiere SQL Server 2016 o posterior,
sqlcmd y una cuenta con permiso para crear bases. Usa autenticacion integrada,
sin contrasenas en el script. Desde la raiz:

```powershell
sqlcmd -S "SERVIDOR\INSTANCIA" -E -b -v DatabaseName="CarWash" -i "docs/database/carwash-sqlserver.sql"
```

Reemplazar SERVIDOR\INSTANCIA por la instancia de destino; para una instancia
local predeterminada usar localhost. DatabaseName debe ser un nombre sencillo,
solo letras ASCII, numeros y guion bajo. No usar el nombre de una base existente.
Si existe, el script rechaza la ejecucion y se detiene con ON ERROR EXIT.
No elimina ni sustituye bases. Un fallo despues de CREATE DATABASE revierte
las tablas de la transaccion, pero puede dejar la base nueva vacia.

En SSMS, habilitar Query > SQLCMD Mode y anteponer esta linea al ejecutar:

```sql
:setvar DatabaseName "CarWash"
```

Para conexiones cifradas usar un certificado de servidor valido. Solo en una
prueba local con certificado autofirmado puede agregarse -C a sqlcmd.

SQL Server usa IDENTITY, UNIQUEIDENTIFIER, NVARCHAR, DATE, DATETIME2(3) y
DATETIMEOFFSET(7). Conserva FLOAT(53) para importes/porcentajes flotantes del
legado y flags INT, sin introducir redondeos o nuevas reglas de negocio.
Numero de factura y siguiente numero usan BIGINT. Los indices unicos de codigo
y prefijo conservan comparacion binaria para cadenas ASCII del contrato actual.
Ambos esquemas conservan las dos restricciones de registro unico Id=1.
El legado conserva sus relaciones originales; las tablas nuevas de evidencia
agregan cinco claves foraneas restrictivas (NO ACTION en SQL Server), sin cascada
hacia turnos/cobros borrables. Version y revision tienen CHECK; Estado=1 tiene
indice unico filtrado. Columnas nuevas de movimientos/gastos/vales son nullable,
sin backfill ni valores que clasifiquen artificialmente el legado.

Conteo/diferencia y snapshots nuevos no usan FLOAT: SQLite conserva dinero
invariante en TEXT; la equivalencia SQL Server usa NVARCHAR(MAX). Revision es
BIGINT en SQL Server. El indice de auditoria de SQL Server tiene FechaUtc como
clave e IdsCajaAfectadasJson como INCLUDE: NVARCHAR(MAX) no puede ser clave de
indice. No se limita ni trunca ese JSON; no se afirma identidad de plan de consulta
entre motores. Las columnas monetarias flotantes del legado no se normalizan.

**La API actual solo usa SQLite.** Este script crea el esquema SQL Server, pero
no habilita ese motor en la aplicacion ni migra registros. Para usarlo se debe
adaptar el proveedor EF, las consultas SQL nativas, el arranque y las conversiones
de fechas; no basta con cambiar la cadena de conexion.

## Verificacion Ejecutada

### P3 Decimal TEXT - 2026-11-24

- Prueba reforzada FinalVersionedSqliteSchemaCreatesAndRepeatsWithoutBootstrapChangesOrSeeds:
  1/1 enfocada y dentro de386/386 regresiones API sinteticas. Verifica15 tipos TEXT,
  Precio y Porcentaje de catalogo FLOAT sin cambios,34 tablas vacias/34 indices,
  repeticion DDL y bootstrap dos veces sin cambiar sqlite_master, integridad/FK.
  Ampliacion final1/1 verifica escritura/lectura EF exacta de15 campos sobre este
  script dentro de transaccion sintetica revertida y todas las tablas vacias al final.
- Solo archivos nuevos de fixture en TEMP; ningun dato original/respaldo/candidata
  abierto o modificado. No migrador, SQL Server, instalacion o API operativa.
- Evidencia TEMP/CarWash.DecimalText.P3-14ec8fa524e344f594963710f6a3a973/results/:
  p3-empty-ddl.trx, p3-empty-ddl-ef-final.trx y p3-api-regressions.trx. Gates de clientes y cierre completo
  de P3 registrados por separado en specs/010-cierre-caja-confiable/quickstart.md.

### Caja - 2026-11-24

- FinalVersionedSqliteSchemaCreatesAndRepeatsWithoutBootstrapChangesOrSeeds
  pasa dentro del gate API327/327: base SQLite nueva y protegida en TEMP,
  34 tablas vacias y34 indices explicitos; repeticion del script y dos arranques
  del inicializador sin cambiar sqlite_master. El inicializador valida metadata
  de columnas, PK, nulabilidad, FKs e indices de caja; integrity_check=ok y
  foreign_key_check sin resultados. No semillas ni normalizacion.
- SQL Server: equivalencia documental revisada; no se ejecuto SQL Server,
  sqlcmd ni un parser en esta fase. La evidencia SQL Server de2026-11-06
  corresponde a la version anterior y NO valida las tablas nuevas.
- Evidencia y limites: specs/010-cierre-caja-confiable/quickstart.md,
  TEMP/CarWash.Caja.Phase7-accffefe1d6645dcaa98fe6b4ebc2b53.
- Scripts solo para bases nuevas. Bases existentes requieren diagnostico del
  inicializador y autorizacion separada; no ejecutar estos comandos como entrega
  operativa de fase7. No se consultaron ni modificaron datos/configuracion real.

### Evidencia Historica - 2026-11-06

- SQLite: creacion y repeticion sin errores; 30 tablas vacias, 27 indices,
  integrity_check correcto y foreign_key_check sin resultados. Columnas, tipos,
  nulabilidad, claves primarias y columnas de indices comparados en solo lectura
  con el esquema existente.
- SQL Server 17.0.1145.4: base temporal unica, 30 tablas vacias, 27 indices,
  dos restricciones CHECK y DBCC CHECKDB correcto. Reejecucion rechazada;
  ON ERROR EXIT probado tambien sin -b. Base de prueba eliminada.
- No se modificaron bases operativas, configuraciones ni procesos de la API.
  No se ejecutaron cobros, facturas, mensajes ni impresiones reales.