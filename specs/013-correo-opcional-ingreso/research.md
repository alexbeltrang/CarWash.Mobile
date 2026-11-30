# Research: Correo opcional en ingreso móvil

## Findings

- **Decision**: Mantener la validación del correo en el modelo de ingreso, pero aplicarla solo cuando el valor no esté vacío o compuesto por espacios.
  - **Rationale**: `IngresoForm.errors()` centraliza la validación usada antes de guardar; el usuario solo pidió que el campo correo sea opcional.
  - **Evidence**: `app/src/main/java/com/carwash/mobile/ingreso/IngresoModels.kt`.

- **Decision**: Omitir la llamada de notificación cuando no se proporciona correo y mantener la llamada asíncrona existente cuando sí se proporciona.
  - **Rationale**: La API ya tiene `notifyEmail(idTurno)` separado del registro; no llamarlo evita cualquier intento de envío sin dirección y conserva que la confirmación del registro no espere al email.
  - **Evidence**: `IngresoRepository.kt` define `POST api/Turnos/{idTurno}/notificacion-email`; `IngresoViewModel.save()` actualmente lo llama después de confirmar el registro.

- **Decision**: Reutilizar el campo `correoElectronico` del registro y los endpoints actuales.
  - **Rationale**: El DTO y la solicitud actual ya llevan la dirección, y el contrato API no requiere un endpoint nuevo.
  - **Evidence**: `TurnRequest`, `ApiIngresoRepository.register()` y el contrato de `specs/002-ingreso-vehiculo/contracts/api.md`.

- **Decision**: Mantener validación de formato para direcciones no vacías; quitar el marcador visual de obligatorio.
  - **Rationale**: Un correo mal formado no puede servir como destino de la notificación; el campo vacío sí es una opción válida.
  - **Evidence**: El formulario Compose ya muestra `invalid_email` ligado a `FormError.EMAIL`.

## Alternatives considered

- Enviar una solicitud de notificación sin dirección y depender de que el servidor la rechace: rechazado porque el requisito exige cero envíos cuando el campo está vacío.
- Agregar un endpoint o cambiar autenticación: rechazado porque el repositorio ya ofrece el endpoint de notificación existente y la constitución prohíbe inventar contratos.

## Unresolved questions

None. The change uses the existing registration and email-notification flow.
