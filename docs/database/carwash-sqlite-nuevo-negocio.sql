PRAGMA foreign_keys = ON;
BEGIN IMMEDIATE;

-- Full schema for a new CarWash operation.
CREATE TABLE IF NOT EXISTS "AsistenciaOperario" (
    "idAsistenciaOperario" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idOperario" INTEGER,
    "Fecha" BIGINT,
    "Asistio" INTEGER,
    "Autorizado" INTEGER,
    "Observacion" VARCHAR
);
CREATE TABLE IF NOT EXISTS "CajaDiaria" (
    "idCaja" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "FechaApertura" BIGINT,
    "FechaCierre" BIGINT,
    "MontoInicial" TEXT,
    "TotalIngresosEfectivo" TEXT,
    "TotalIngresosTransferencias" TEXT,
    "TotalIngresosDatafono" TEXT,
    "TotalIngresosCredito" TEXT,
    "TotalEgresos" TEXT,
    "TotalValesOperarios" TEXT,
    "TotalFinal" TEXT,
    "Estado" INTEGER
);
CREATE TABLE IF NOT EXISTS "CajaOperaciones" (
    "IdOperacion" TEXT NOT NULL PRIMARY KEY,
    "Tipo" TEXT NOT NULL,
    "Objetivo" TEXT NOT NULL,
    "AutorId" INTEGER NOT NULL,
    "PayloadHash" TEXT NOT NULL,
    "IdsCajaAfectadasJson" TEXT NOT NULL,
    "ConfirmadaEnUtc" TEXT NOT NULL,
    "HttpStatus" INTEGER NOT NULL,
    "ResultadoJson" TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS "CajaCierres" (
    "Id" TEXT NOT NULL PRIMARY KEY,
    "IdCaja" INTEGER NOT NULL,
    "Version" INTEGER NOT NULL,
    "IdCierreAnterior" TEXT NULL,
    "Origen" TEXT NOT NULL,
    "ConfirmadoPorId" INTEGER NULL,
    "Responsable" TEXT NULL,
    "ConfirmadoEnUtc" TEXT NULL,
    "RevisionFuentes" INTEGER NULL,
    "ResumenToken" TEXT NULL,
    "PeriodoInicio" TEXT NULL,
    "PeriodoFin" TEXT NULL,
    "Zona" TEXT NULL,
    "SnapshotVersion" INTEGER NOT NULL,
    "SnapshotJson" TEXT NOT NULL,
    "EfectivoContado" TEXT NULL,
    "Diferencia" TEXT NULL,
    "JustificacionDiferencia" TEXT NULL,
    "MotivoRevision" TEXT NULL,
    CONSTRAINT "CK_CajaCierres_Version" CHECK (Version >= 1 AND SnapshotVersion >= 1),
    FOREIGN KEY (IdCaja) REFERENCES CajaDiaria(idCaja) ON DELETE RESTRICT,
    FOREIGN KEY (IdCierreAnterior) REFERENCES CajaCierres(Id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS "CajaControl" (
    "IdCaja" INTEGER NOT NULL PRIMARY KEY,
    "Revision" INTEGER NOT NULL,
    "EnRevision" INTEGER NOT NULL,
    "RevisionAbiertaPor" INTEGER NULL,
    "RevisionAbiertaEnUtc" TEXT NULL,
    "MotivoRevision" TEXT NULL,
    "IdCierreVigente" TEXT NULL,
    CONSTRAINT "CK_CajaControl_Revision" CHECK (Revision >= 0),
    FOREIGN KEY (IdCaja) REFERENCES CajaDiaria(idCaja) ON DELETE RESTRICT,
    FOREIGN KEY (IdCierreVigente) REFERENCES CajaCierres(Id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS "CajaAuditoria" (
    "Id" TEXT NOT NULL PRIMARY KEY,
    "IdOperacion" TEXT NOT NULL,
    "Accion" TEXT NOT NULL,
    "AutorId" INTEGER NOT NULL,
    "FechaUtc" TEXT NOT NULL,
    "Motivo" TEXT NULL,
    "IdsCajaAfectadasJson" TEXT NOT NULL,
    "IdentificadoresJson" TEXT NOT NULL,
    "AntesJson" TEXT NOT NULL,
    "DespuesJson" TEXT NOT NULL,
    FOREIGN KEY (IdOperacion) REFERENCES CajaOperaciones(IdOperacion) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS "ClienteCredito" (
    "idClienteCredito" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Nombre" VARCHAR,
    "Telefono" VARCHAR,
    "Direcion" VARCHAR,
    "Correo" VARCHAR,
    "ciudad" VARCHAR,
    "Estado" INTEGER
);
CREATE TABLE IF NOT EXISTS "ComprobantesRetiro" (
    "IdTurno" INTEGER NOT NULL CONSTRAINT "PK_ComprobantesRetiro" PRIMARY KEY,
    "Codigo" TEXT NOT NULL,
    "CreadoEn" TEXT NOT NULL,
    "EntregadoEn" TEXT NULL,
    "EntregadoPor" INTEGER NULL
);
CREATE TABLE IF NOT EXISTS "ConfiguracionFacturacion" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_ConfiguracionFacturacion" PRIMARY KEY CHECK (Id = 1),
    "DatosJson" TEXT NOT NULL,
    "Revision" INTEGER NOT NULL,
    "SiguienteNumero" INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS "ConfiguracionNomina" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_ConfiguracionNomina" PRIMARY KEY CHECK (Id = 1),
    "AplicarAjusteInasistencia" INTEGER NOT NULL DEFAULT 1,
    "PorcentajeInasistenciaNoAutorizada" TEXT NOT NULL DEFAULT '35'
);
CREATE TABLE IF NOT EXISTS "EmailNotifications" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_EmailNotifications" PRIMARY KEY AUTOINCREMENT,
    "IdTurno" INTEGER NOT NULL,
    "Destinatario" TEXT NOT NULL,
    "Estado" TEXT NOT NULL,
    "Intentos" INTEGER NOT NULL,
    "UltimoErrorCodigo" TEXT NULL,
    "CreadoEn" TEXT NOT NULL,
    "ActualizadoEn" TEXT NOT NULL,
    "ProximoIntentoEn" TEXT NULL
);
CREATE TABLE IF NOT EXISTS "Empresa" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_Empresa" PRIMARY KEY CHECK (Id = 1),
    "DatosJson" TEXT NOT NULL,
    "Revision" INTEGER NOT NULL
);
CREATE TABLE IF NOT EXISTS "Facturas" (
    "Id" TEXT NOT NULL CONSTRAINT "PK_Facturas" PRIMARY KEY,
    "IdTurno" INTEGER NOT NULL,
    "Prefijo" TEXT NOT NULL,
    "Numero" INTEGER NOT NULL,
    "Fecha" TEXT NOT NULL,
    "Placa" TEXT NOT NULL,
    "DatosJson" TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS "Festivos" (
    "IdFestivo" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Fecha" BIGINT,
    "Descripcion" VARCHAR
);
CREATE TABLE IF NOT EXISTS "FormaPago" (
    "IdFormaPago" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Nombre" VARCHAR
);
CREATE TABLE IF NOT EXISTS "GastosCaja" (
    "IdGasto" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idCaja" INTEGER,
    "FechaRegistro" BIGINT,
    "Concepto" VARCHAR,
    "Valor" TEXT,
    "Observaciones" VARCHAR,
    "IdFormaPagoSalida" INTEGER NULL,
    "DesembolsoConfirmado" INTEGER NULL
);
CREATE TABLE IF NOT EXISTS "ImpresionesComprobante" (
    "SolicitudId" TEXT NOT NULL CONSTRAINT "PK_ImpresionesComprobante" PRIMARY KEY,
    "IdTurno" INTEGER NOT NULL,
    "AnchoMm" INTEGER NOT NULL,
    "SolicitadoPor" INTEGER NOT NULL,
    "Impresora" TEXT NOT NULL,
    "Estado" TEXT NOT NULL,
    "Texto" TEXT NOT NULL,
    "CreadoEn" TEXT NOT NULL,
    "ActualizadoEn" TEXT NOT NULL,
    "ErrorCodigo" TEXT NULL
);
CREATE TABLE IF NOT EXISTS "JornadaOperario" (
    "idJornada" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "HoraIngreso" BIGINT,
    "HoraSalida" BIGINT,
    "Estado" INTEGER,
    "idCaja" INTEGER,
    "idOperario" INTEGER
);
CREATE TABLE IF NOT EXISTS "LiquidacionOperario" (
    "idLiquidacionOperario" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idOperario" INTEGER,
    "FechaInicial" BIGINT,
    "FechaFinal" BIGINT,
    "TotalServicios" INTEGER,
    "TotalFacturado" FLOAT,
    "Comision" FLOAT,
    "Vales" FLOAT,
    "TotalPagado" FLOAT,
    "FechaLiquidacion" BIGINT,
    "DetalleJson" TEXT
);
CREATE TABLE IF NOT EXISTS "Modulos" (
    "ModuloId" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Descripcion" VARCHAR(150),
    "IsDelete" INTEGER,
    "ModuloPadre" INTEGER,
    "OrdenPresentacion" INTEGER,
    "NombreMenuApp" VARCHAR(300)
);
CREATE TABLE IF NOT EXISTS "OperarioComisiones" (
    "IdOperarioComision" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idOperario" INTEGER,
    "Porcentaje" FLOAT,
    "DiaSemana" INTEGER
);
CREATE TABLE IF NOT EXISTS "Operarios" (
    "idOperario" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Nombres" VARCHAR(80),
    "Apellidos" VARCHAR(80),
    "Email" VARCHAR(150),
    "Celular" VARCHAR(20),
    "isDelete" INTEGER,
    "UltimaAsignacion" BIGINT,
    "CargaTrabajo" INTEGER
);
CREATE TABLE IF NOT EXISTS "PerfilModulo" (
    "PerfilModuloId" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "ModuloId" INTEGER,
    "PerfilId" INTEGER,
    "isDeleted" INTEGER
);
CREATE TABLE IF NOT EXISTS "Perfiles" (
    "PerfilId" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "NombrePerfil" VARCHAR(150),
    "isDelete" INTEGER
);
CREATE TABLE IF NOT EXISTS "PlantillasWhatsAppManual" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_PlantillasWhatsAppManual" PRIMARY KEY AUTOINCREMENT,
    "Tipo" TEXT NOT NULL,
    "Contenido" TEXT NOT NULL,
    "Activa" INTEGER NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS "PrecioServicioVehiculo" (
    "IdServicioVehiculo " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idServicio" INTEGER,
    "IdTipoVehiculo" INTEGER,
    "Precio" FLOAT,
    "PrecioBaseComision" FLOAT
);
CREATE TABLE IF NOT EXISTS "RegistroPropinasOperarios" (
    "idPropina" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idOperario" INTEGER,
    "fechaRegistro" BIGINT,
    "valorPropina" FLOAT,
    "observaciones" VARCHAR,
    "idCaja" INTEGER,
    "isDelete" INTEGER
);
CREATE TABLE IF NOT EXISTS "Servicios" (
    "idServicio" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Nombre" VARCHAR,
    "IsDelete" INTEGER
);
CREATE TABLE IF NOT EXISTS "ServicioCancelaciones" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_ServicioCancelaciones" PRIMARY KEY AUTOINCREMENT,
    "IdTurnoServicio" INTEGER NOT NULL,
    "IdTurno" INTEGER NOT NULL,
    "IdServicio" INTEGER NOT NULL,
    "NombreServicio" TEXT NOT NULL,
    "NumeroTurno" TEXT NULL,
    "FechaHoraCancelacionUtc" TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS "TipoVehiculo" (
    "idTipoVehiculo" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Nombre" VARCHAR(50),
    "IsDelete" INTEGER
);
CREATE TABLE IF NOT EXISTS "TurnoServicios" (
    "idTunoServicios" INTEGER PRIMARY KEY AUTOINCREMENT,
    "idServicios" INTEGER,
    "IdTurno" INTEGER,
    "IsDeleted" INTEGER
);
CREATE TABLE IF NOT EXISTS "TurnoCancelaciones" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_TurnoCancelaciones" PRIMARY KEY AUTOINCREMENT,
    "IdTurno" INTEGER NOT NULL,
    "NumeroTurno" TEXT NULL,
    "Observacion" TEXT NOT NULL DEFAULT '',
    "ServiciosJson" TEXT NOT NULL,
    "SaldoPendienteAnulado" TEXT NOT NULL,
    "FechaHoraCancelacionUtc" TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS "Turnos" (
    "IdTurno" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "NumeroTurno" VARCHAR,
    "NombreCliente" VARCHAR,
    "NumeroCelular" VARCHAR,
    "CorreoElectronico" VARCHAR,
    "Placa" VARCHAR,
    "FechaHoraIngreso" BIGINT,
    "FechaHoraFin" BIGINT,
    "Marca" VARCHAR,
    "NumeroOrden" VARCHAR,
    "Valor" TEXT,
    "ValorBaseComision" TEXT,
    "PorcentajeComision" TEXT,
    "ValorComision" TEXT,
    "Pagado" INTEGER,
    "PagadoNomina" INTEGER,
    "Observaciones" VARCHAR,
    "FechaHoraAsignacionOperario" BIGINT,
    "Estado" INTEGER,
    "IdTipoVehiculo" INTEGER,
    "idOperario" INTEGER,
    "OperadorOcupado" INTEGER,
    "idCajaDiaria" INTEGER,
    "idClienteCredito" INTEGER
);
CREATE TABLE IF NOT EXISTS "TurnosDiarios" (
    "Id" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "Fecha" VARCHAR,
    "Consecutivo" INTEGER
);
CREATE TABLE IF NOT EXISTS "TurnosMovimientos" (
    "IdTurnoMovimientos" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "MontoPagado" TEXT,
    "FechaMovimiento" BIGINT,
    "IdTurno" INTEGER,
    "IdFormaPago" INTEGER,
    "IdCaja" INTEGER NULL,
    "Naturaleza" TEXT NULL
);
CREATE TABLE IF NOT EXISTS "Usuarios" (
    "idUser" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "UserName" VARCHAR,
    "password" VARCHAR,
    "Nombres" VARCHAR(80),
    "Apellidos" VARCHAR(80),
    "DisplayName" VARCHAR(150),
    "Email" VARCHAR(500),
    "isDelete" INTEGER,
    "PerfilId" INTEGER
);
CREATE TABLE IF NOT EXISTS "ValesOperarios" (
    "IdValeOperario" INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    "idOperario" INTEGER,
    "idCaja" INTEGER,
    "FechaRegsitro" BIGINT,
    "Valor" TEXT,
    "Motivo" VARCHAR,
    "Descontado" INTEGER,
    "FechaDescuento" BIGINT,
    "IdFormaPagoSalida" INTEGER NULL,
    "DesembolsoConfirmado" INTEGER NULL
);
CREATE TABLE IF NOT EXISTS "WhatsAppNotifications" (
    "Id" INTEGER NOT NULL CONSTRAINT "PK_WhatsAppNotifications" PRIMARY KEY AUTOINCREMENT,
    "IdTurno" INTEGER NOT NULL,
    "DestinatarioNormalizado" TEXT NOT NULL,
    "Estado" TEXT NOT NULL,
    "Intentos" INTEGER NOT NULL,
    "MessageIdExterno" TEXT NULL,
    "FbTraceId" TEXT NULL,
    "UltimoErrorCodigo" TEXT NULL,
    "CreadoEn" TEXT NOT NULL,
    "ActualizadoEn" TEXT NOT NULL,
    "ProximoIntentoEn" TEXT NULL
);

CREATE INDEX IF NOT EXISTS "AsistenciaOperario_idOperario" ON "AsistenciaOperario"("idOperario");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_CajaDiaria_Estado" ON "CajaDiaria"("Estado") WHERE Estado = 1;
CREATE UNIQUE INDEX IF NOT EXISTS "IX_CajaCierres_IdCaja_Version" ON "CajaCierres"("IdCaja", "Version");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_CajaAuditoria_IdOperacion" ON "CajaAuditoria"("IdOperacion");
CREATE INDEX IF NOT EXISTS "IX_CajaAuditoria_IdsCajaAfectadasJson_FechaUtc" ON "CajaAuditoria"("IdsCajaAfectadasJson", "FechaUtc");
CREATE INDEX IF NOT EXISTS "IX_TurnosMovimientos_IdCaja_FechaMovimiento_IdTurnoMovimientos" ON "TurnosMovimientos"("IdCaja", "FechaMovimiento", "IdTurnoMovimientos");
CREATE INDEX IF NOT EXISTS "IX_GastosCaja_idCaja" ON "GastosCaja"("idCaja");
CREATE INDEX IF NOT EXISTS "IX_valesOperarios_idCaja" ON "ValesOperarios"("idCaja");
CREATE INDEX IF NOT EXISTS "IX_ServicioCancelaciones_FechaHoraCancelacionUtc_Id" ON "ServicioCancelaciones"("FechaHoraCancelacionUtc", "Id");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_TurnoCancelaciones_IdTurno" ON "TurnoCancelaciones"("IdTurno");
CREATE INDEX IF NOT EXISTS "IX_TurnoCancelaciones_FechaHoraCancelacionUtc_Id" ON "TurnoCancelaciones"("FechaHoraCancelacionUtc", "Id");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_PlantillasWhatsAppManual_Tipo" ON "PlantillasWhatsAppManual"("Tipo");
CREATE UNIQUE INDEX IF NOT EXISTS "UX_OperarioComisiones_Operario_DiaSemana" ON "OperarioComisiones"("idOperario", "DiaSemana");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_ComprobantesRetiro_Codigo" ON "ComprobantesRetiro"("Codigo");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_EmailNotifications_IdTurno" ON "EmailNotifications"("IdTurno");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_Facturas_IdTurno" ON "Facturas"("IdTurno");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_Facturas_Prefijo_Numero" ON "Facturas"("Prefijo", "Numero");
CREATE INDEX IF NOT EXISTS "IX_ImpresionesComprobante_IdTurno_CreadoEn" ON "ImpresionesComprobante"("IdTurno", "CreadoEn");
CREATE UNIQUE INDEX IF NOT EXISTS "IX_WhatsAppNotifications_IdTurno" ON "WhatsAppNotifications"("IdTurno");
CREATE INDEX IF NOT EXISTS "JornadaOperario_idCaja" ON "JornadaOperario"("idCaja");
CREATE INDEX IF NOT EXISTS "JornadaOperario_idOperario" ON "JornadaOperario"("idOperario");
CREATE INDEX IF NOT EXISTS "LiquidacionOperario_idOperario" ON "LiquidacionOperario"("idOperario");
CREATE INDEX IF NOT EXISTS "PerfilModulo_ModuloId" ON "PerfilModulo"("ModuloId");
CREATE INDEX IF NOT EXISTS "PerfilModulo_PerfilId" ON "PerfilModulo"("PerfilId");
CREATE INDEX IF NOT EXISTS "PrecioServicioVehiculo_IdTipoVehiculo" ON "PrecioServicioVehiculo"("IdTipoVehiculo");
CREATE INDEX IF NOT EXISTS "PrecioServicioVehiculo_idServicio" ON "PrecioServicioVehiculo"("idServicio");
CREATE INDEX IF NOT EXISTS "RegistroPropinasOperarios_idCaja" ON "RegistroPropinasOperarios"("idCaja");
CREATE INDEX IF NOT EXISTS "RegistroPropinasOperarios_idOperario" ON "RegistroPropinasOperarios"("idOperario");
CREATE INDEX IF NOT EXISTS "TurnoServicios_IdTurno" ON "TurnoServicios"("IdTurno");
CREATE INDEX IF NOT EXISTS "TurnosMovimientos_IdFormaPago" ON "TurnosMovimientos"("IdFormaPago");
CREATE INDEX IF NOT EXISTS "TurnosMovimientos_IdTurno" ON "TurnosMovimientos"("IdTurno");
CREATE INDEX IF NOT EXISTS "IX_Turnos_PlacaUpper_FechaHoraIngreso_IdTurno" ON "Turnos"(upper("Placa"), "FechaHoraIngreso" DESC, "IdTurno" DESC);
CREATE INDEX IF NOT EXISTS "Turnos_IdTipoVehiculo" ON "Turnos"("IdTipoVehiculo");
CREATE INDEX IF NOT EXISTS "Turnos_idCajaDiaria" ON "Turnos"("idCajaDiaria");
CREATE INDEX IF NOT EXISTS "Turnos_idClienteCredito" ON "Turnos"("idClienteCredito");
CREATE INDEX IF NOT EXISTS "Turnos_idOperario" ON "Turnos"("idOperario");
CREATE INDEX IF NOT EXISTS "Usuarios_PerfilId" ON "Usuarios"("PerfilId");
CREATE INDEX IF NOT EXISTS "ValesOperarios_idOperario" ON "ValesOperarios"("idOperario");

-- Approved starter catalogs only; no users, prices, or operational records.
WITH seed(id, name, is_deleted) AS (
    VALUES
        (1, 'Administrador', 0)
)
INSERT INTO "Perfiles"("PerfilId", "NombrePerfil", "isDelete")
SELECT seed.id, seed.name, seed.is_deleted
FROM seed
WHERE NOT EXISTS (
    SELECT 1 FROM "Perfiles" existing
    WHERE existing."PerfilId" = seed.id
       OR existing."NombrePerfil" COLLATE NOCASE = seed.name COLLATE NOCASE
);

WITH seed(id, name, is_deleted) AS (
    VALUES
        (1, 'Moto hasta 250 c.c', 0),
        (3, 'Automóviles', 0),
        (4, 'Camionetas', 0),
        (7, 'Camioneta Doble Cabina', 0),
        (8, 'Moto Grande', 0),
        (9, 'Moto Eléctrica', 0)
)
INSERT INTO "TipoVehiculo"("idTipoVehiculo", "Nombre", "IsDelete")
SELECT seed.id, seed.name, seed.is_deleted
FROM seed
WHERE NOT EXISTS (
    SELECT 1 FROM "TipoVehiculo" existing
    WHERE existing."idTipoVehiculo" = seed.id
       OR existing."Nombre" COLLATE NOCASE = seed.name COLLATE NOCASE
);

WITH seed(id, name, is_deleted) AS (
    VALUES
        (1, 'Lavado Exterior y Aspirado', 0),
        (2, 'Lavado Express', 0),
        (3, 'Lavado Exterior + Chasis + Aspirado', 0),
        (4, 'Lavado Motor', 0),
        (5, 'Grafito', 0),
        (6, 'Polichado Americano', 0),
        (7, 'Restauración de Pintura', 0),
        (8, 'Desmanchado', 0),
        (9, 'Restaurador partes negras', 0),
        (10, 'Lavado Tapiceria', 0),
        (11, 'Limpieza de Sillas', 0),
        (12, 'Polichado a Mano', 0)
)
INSERT INTO "Servicios"("idServicio", "Nombre", "IsDelete")
SELECT seed.id, seed.name, seed.is_deleted
FROM seed
WHERE NOT EXISTS (
    SELECT 1 FROM "Servicios" existing
    WHERE existing."idServicio" = seed.id
       OR existing."Nombre" COLLATE NOCASE = seed.name COLLATE NOCASE
);

WITH seed(id, name) AS (
    VALUES
        (1, 'Efectivo'),
        (2, 'Transferencia'),
        (3, 'Datafono'),
        (4, 'Crédito')
)
INSERT INTO "FormaPago"("IdFormaPago", "Nombre")
SELECT seed.id, seed.name
FROM seed
WHERE NOT EXISTS (
    SELECT 1 FROM "FormaPago" existing
    WHERE existing."IdFormaPago" = seed.id
       OR existing."Nombre" COLLATE NOCASE = seed.name COLLATE NOCASE
);

COMMIT;
