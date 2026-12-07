# Contrato: Plantillas de WhatsApp manual

Base URL: la dirección configurada para la API de CarWash. Todas las rutas
requieren una sesión autenticada; las rutas administrativas requieren además
el perfil de administrador.

## Lectura de plantillas activas

`GET /api/PlantillasWhatsAppManual`

Devuelve las plantillas activas disponibles para consumidores autenticados,
incluyendo Android y WinForms.

Respuesta `200 OK`:

```json
[
  {
    "tipo": "INGRESO",
    "contenido": "Hola, {NombreCliente}. Recibimos tu vehículo {Placa}.",
    "activa": true
  }
]
```

No se devuelven filas inactivas en esta ruta.

## Lectura administrativa

`GET /api/PlantillasWhatsAppManual/administracion`

Solo administrador. Devuelve los tres tipos, incluidos los inactivos, para
presentarlos en el formulario de Sistema.

## Actualización administrativa

`PUT /api/PlantillasWhatsAppManual/{tipo}`

Solo administrador. Actualiza únicamente el contenido y el estado del tipo
fijo indicado; no crea ni elimina tipos.

Solicitud:

```json
{
  "contenido": "¡Hola, {NombreCliente}! Tu vehículo {Placa} sigue pendiente.",
  "activa": true
}
```

Respuesta `200 OK`: plantilla actualizada.

## Marcadores

| Tipo | Marcadores permitidos | Marcadores obligatorios |
|---|---|---|
| `INGRESO` | `{NombreCliente}`, `{NombreAutolavado}`, `{Placa}`, `{Marca}`, `{Servicios}`, `{Total}`, `{CodigoRetiro}` | `{Placa}`, `{Servicios}`, `{Total}` |
| `VEHICULO_LISTO` | `{NombreCliente}`, `{NombreAutolavado}`, `{Placa}` | `{Placa}` |
| `RECORDATORIO_FIN_JORNADA` | `{NombreCliente}`, `{NombreAutolavado}`, `{Placa}` | `{NombreCliente}`, `{Placa}` |

La sustitución usa valores del turno seleccionado/confirmado. Un valor ausente o
vacío para un marcador incluido genera un error de preparación visible en el
cliente; no se devuelve ni se abre un texto con marcadores sin resolver. Los
servicios se representan como líneas con nombre y precio; el total usa formato
monetario local.

Antes de preparar cualquiera de los borradores de vehículo en WinForms, el
cliente consulta `GET /api/RetiroVehiculos/{idTurno}`. Solo prepara el mensaje si
el comprobante corresponde al turno seleccionado y `entregadoEn` es nulo. La
revalidación ocurre antes de abrir el diálogo; no hay una ruta API separada para
preparar ni enviar estos mensajes.

## Errores

| HTTP | Uso |
|---|---|
| `400 Bad Request` | Cuerpo vacío, marcador no permitido o marcador obligatorio ausente. |
| `401 Unauthorized` | No hay sesión válida. |
| `403 Forbidden` | Usuario sin perfil administrativo intenta leer el catálogo administrativo o actualizar. |
| `404 Not Found` | Tipo fijo inexistente o no se encuentra el comprobante consultado. |

La preparación del borrador no utiliza los endpoints de notificación automática
de WhatsApp Business y no declara el mensaje como enviado o entregado.
