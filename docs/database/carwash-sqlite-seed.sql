PRAGMA foreign_keys = ON;
BEGIN IMMEDIATE;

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
