# API Contract: Correo opcional en ingreso móvil

No se agregan rutas ni cambia la autenticación.

## Registro

- Se reutiliza `POST /api/Turnos/RegistrarTurno` con el campo existente `correoElectronico`.
- El cliente móvil permite que dicho valor esté vacío; los demás datos requeridos y el flujo de servicios no cambian.
- El email se solicita al usuario solo si se proporcionó una dirección no vacía válida y solo después de que el registro y sus servicios queden confirmados.

## Notificación por email

- Se reutiliza `POST /api/Turnos/{idTurno}/notificacion-email`.
- Si `correoElectronico` está vacío o solo contiene espacios, el cliente no invoca esta ruta.
- Si se proporcionó una dirección válida, el cliente invoca la ruta una vez después del registro completo y conserva la consulta/estado/reintento existentes.
- Una falla o estado incierto del registro no dispara la notificación.
