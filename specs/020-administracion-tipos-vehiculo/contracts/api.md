# Contrato API: administracion de tipos de vehiculo

Todas las rutas administrativas requieren una sesion Bearer valida de un
administrador. Los cuerpos y respuestas usan JSON camelCase.

| Metodo | Ruta | Resultado |
|---|---|---|
| GET | `/api/TipoVehiculo/Administracion` | `200`, tipos activos e inactivos |
| GET | `/api/TipoVehiculo/Administracion/{id}` | `200` o `404` |
| POST | `/api/TipoVehiculo/Administracion` | `201` con `Location` y recurso |
| PUT | `/api/TipoVehiculo/Administracion/{id}` | `200` o `404`; actualiza nombre y estado |
| DELETE | `/api/TipoVehiculo/Administracion/{id}` | `204` o `404`; marca `IsDelete=true` |

Ejemplo de creacion:

```json
{"nombre":"Automovil"}
```

Ejemplo de actualizacion/reactivacion:

```json
{"nombre":"Automovil","isDelete":false}
```

El nombre es requerido, se recorta y admite hasta 50 caracteres. Las rutas
existentes, incluido `GET /api/TipoVehiculo/GetAll`, no cambian.
