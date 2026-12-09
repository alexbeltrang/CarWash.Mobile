# Contrato API: Administración de formas de pago

## Acceso

- Las operaciones administrativas requieren el perfil Administrador.
- El catálogo existente `GET /api/FormaPago/GetAll` conserva su contrato y comportamiento para los clientes actuales.

## Catálogo administrativo

### `GET /api/FormaPago/Administracion`

Devuelve la lista administrativa de formas de pago existentes:

```json
[
  { "idFormaPago": 1, "nombre": "Efectivo" }
]
```

Respuestas: `200 OK`, `401 Unauthorized`, `403 Forbidden`.

### `GET /api/FormaPago/Administracion/{id}`

Devuelve una forma de pago existente.

Respuestas: `200 OK`, `404 Not Found`, `401 Unauthorized`, `403 Forbidden`.

### `POST /api/FormaPago/Administracion`

Crea únicamente una categoría estándar faltante. El nombre debe ser uno de `Efectivo`, `Transferencia`, `Datafono` o `Credito`; se almacena con su forma canónica.

```json
{ "nombre": "Datafono" }
```

Respuestas: `201 Created` con encabezado `Location`, `400 Bad Request` para nombres no permitidos, `409 Conflict` si la categoría ya existe, `401 Unauthorized` y `403 Forbidden`.

El catálogo reconoce los nombres históricos de una categoría al validar duplicados. No se exponen operaciones de actualización, desactivación ni eliminación.
