# Feature Specification: Correo opcional en ingreso móvil

**Feature Branch**: `013-correo-opcional-ingreso`

**Created**: 2026-11-28

**Status**: Implemented; instrumented suite passed with one skipped integration test

**Input**: User description: "necesito que en el aplicativo movil el correo electronico no sea obligatorio, y si se ingresa sin correo no envie el correo, si ingreso el correo si envie email"

## User Scenarios & Testing

### User Story 1 - Registrar sin correo (Priority: P1)

El recepcionista puede registrar un vehículo aunque el cliente no proporcione una dirección de correo electrónico.

**Why this priority**: La ausencia de correo no debe impedir el registro operativo del vehículo.

**Independent Test**: Completar un registro válido sin correo y verificar que se guarda sin mostrar errores por ese campo ni iniciar el envío de correo.

**Acceptance Scenarios**:

1. **Given** los demás datos requeridos son válidos y el correo está vacío, **When** se registra el vehículo, **Then** el registro puede completarse y no se envía un correo.
2. **Given** el campo contiene solo espacios, **When** se registra el vehículo, **Then** se trata como ausente y no se envía un correo.

### User Story 2 - Recibir correo cuando se proporciona (Priority: P1)

Si el recepcionista ingresa un correo válido, el propietario recibe por correo la notificación asociada al ingreso del vehículo.

**Why this priority**: Permite conservar la comunicación por correo para los clientes que sí lo proporcionan.

**Independent Test**: Completar un registro válido con un correo y verificar que la notificación se dirige a esa dirección.

**Acceptance Scenarios**:

1. **Given** el correo ingresado tiene formato válido y los demás datos son correctos, **When** el registro se completa, **Then** se envía la notificación a la dirección proporcionada.
2. **Given** el correo ingresado tiene formato inválido, **When** se intenta registrar, **Then** se indica el error y no se inicia el registro.

### Edge Cases

- El campo vacío o compuesto solo de espacios equivale a no proporcionar correo.
- La validación del correo no debe alterar la validación de los demás campos obligatorios.
- Los fallos del registro deben conservar el comportamiento actual y no producir una notificación de un ingreso no confirmado.
- El cambio no debe duplicar el registro ni la notificación al repetir una consulta o actualizar la pantalla.

## Requirements

### Functional Requirements

- **FR-001**: La dirección de correo electrónico MUST ser opcional para registrar un vehículo.
- **FR-002**: Un correo vacío o compuesto solo de espacios MUST permitir continuar si los demás datos son válidos y MUST no generar un envío de correo.
- **FR-003**: Un correo válido proporcionado MUST recibir la notificación por correo asociada al registro confirmado.
- **FR-004**: Un correo no vacío con formato inválido MUST mostrar una validación clara y MUST impedir iniciar el registro.
- **FR-005**: Los demás datos requeridos, validaciones y resultados del registro MUST conservar su comportamiento actual.
- **FR-006**: No se MUST enviar una notificación de correo cuando el registro no haya sido confirmado.

### Key Entities

- **Ingreso de vehículo**: registro operativo con los datos del vehículo, servicios y contacto proporcionado.
- **Correo de contacto**: dirección opcional a la que se envía la notificación del ingreso cuando el usuario la proporciona.

## Success Criteria

### Measurable Outcomes

- **SC-001**: El 100 % de los registros válidos sin correo puede completarse sin errores de validación asociados al correo.
- **SC-002**: El 100 % de los registros confirmados con correo válido genera la notificación a la dirección ingresada.
- **SC-003**: El 100 % de los intentos con correo inválido se detiene antes de iniciar el registro.
- **SC-004**: Los registros sin correo generan cero intentos de envío de correo.

## Assumptions

- Se reutiliza el flujo existente de ingreso y notificación; el cambio no agrega nuevos tipos de notificación ni altera otros canales.
- El correo se envía solo después de confirmar el registro del vehículo.
- La aplicación debe tratar espacios en blanco como un campo vacío.
