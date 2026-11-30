# Data Model: Correo opcional en ingreso móvil

No se agrega una entidad ni persistencia.

## IngresoForm

- `email`: dirección de contacto existente, de tipo texto.
- **Validation**: vacío y solo espacios significan ausencia; un valor no vacío debe cumplir el formato de email vigente.
- **Registration**: el valor normalizado se envía en el campo existente `correoElectronico`.
- **Notification**: se llama al endpoint actual de notificación solo después de confirmar registro completo y si `email` no está vacío.

## State behavior

- Sin email: registro normal, sin estado ni acción de notificación email.
- Con email válido: registro normal; al confirmarse, el envío y estado de email siguen siendo asíncronos.
- Con email inválido: no se inicia ninguna escritura y el formulario muestra el error existente.
- Registro parcial o incierto: no se notifica; conserva las protecciones existentes.
