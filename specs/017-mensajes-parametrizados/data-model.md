# Modelo de datos: Mensajes parametrizados

## PlantillaMensajeWhatsApp

Registro persistente de la configuración central para un tipo fijo de borrador.

| Campo | Tipo lógico | Reglas |
|---|---|---|
| `Id` | entero | Clave primaria generada por la base. |
| `Tipo` | código de texto | Obligatorio, único; uno de `INGRESO`, `VEHICULO_LISTO` o `RECORDATORIO_FIN_JORNADA`. |
| `Contenido` | texto | Obligatorio; plantilla de texto para WhatsApp. Debe usar solo marcadores permitidos para su tipo. |
| `Activa` | booleano | Determina si los clientes pueden preparar el borrador de ese tipo. |

La tabla se crea de manera idempotente. Las filas predeterminadas se insertan
solo si el código aún no existe; no se actualizan automáticamente y no se
eliminan filas o personalizaciones existentes.

### Reglas por tipo y marcadores

Marcadores comunes:

- `{NombreCliente}`
- `{NombreAutolavado}`
- `{Placa}`

Marcadores disponibles solo para el mensaje de ingreso:

- `{Marca}`
- `{Servicios}`: nombres y precios de servicios autorizados en el ingreso
  confirmado.
- `{Total}`: total confirmado con formato monetario local.
- `{CodigoRetiro}`: código de retiro cuando el recibo lo proporcione.

Validaciones funcionales al guardar:

- `INGRESO` debe conservar `{Placa}`, `{Servicios}` y `{Total}`.
- `VEHICULO_LISTO` debe conservar `{Placa}`.
- `RECORDATORIO_FIN_JORNADA` debe conservar `{NombreCliente}` y `{Placa}`.
- Los tres tipos rechazan marcadores no reconocidos o pertenecientes a otro
  tipo.
- Un marcador reconocido que no pueda resolverse para un turno impide abrir el
  borrador y genera un error visible; nunca se deja el marcador literal en el
  mensaje.
- Si una plantilla requerida está inactiva, el cliente informa que no está
  disponible. No se sustituye silenciosamente por un texto local.

## BorradorWhatsApp

Snapshot transitorio en el cliente, no persistido por la API.

| Campo | Tipo lógico | Reglas |
|---|---|---|
| `Tipo` | código de plantilla | Identifica el mensaje solicitado. |
| `IdTurno` | entero | Turno seleccionado o confirmado del que se derivan los valores. |
| `Destinatario` | teléfono | Debe poder utilizarse con el flujo manual existente de WhatsApp. |
| `Contenido` | texto renderizado | Debe estar libre de marcadores sin resolver. |

El snapshot se entrega a la interfaz de borrador existente para su revisión. La
preparación o apertura no registra un estado de envío y no equivale a enviado o
entregado. El recordatorio solo se prepara tras una solicitud explícita para el
turno seleccionado que aún no ha sido entregado.
