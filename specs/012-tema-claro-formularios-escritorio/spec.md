# Feature Specification: Tema claro para formularios de escritorio

**Feature Branch**: `012-tema-claro-formularios-escritorio`

**Created**: 2026-11-28

**Status**: Implemented and validated

**Input**: User description: "La mayoría de formularios tiene el color azul como el que le acabo de pasar en la imagen, quite ese color y ponga un fondo blanco o uno que usted considere estéticamente agradable en todos los formularios."

## User Scenarios & Testing

### User Story 1 - Usar formularios con fondos claros (Priority: P1)

El personal utiliza cualquier ventana del escritorio y encuentra un fondo claro y uniforme, en lugar de paneles y fondos grandes azul oscuro.

**Why this priority**: La presentación legible y consistente aplica a los formularios que el personal utiliza durante toda la jornada.

**Independent Test**: Abrir cada formulario existente, incluidos inicio de sesión, operación, administración y consultas; verificar que sus superficies principales sean claras y que no quede un fondo azul dominante.

**Acceptance Scenarios**:

1. **Given** cualquier formulario existente del escritorio, **When** se abre, **Then** su fondo principal usa una superficie clara y sus paneles azules grandes se muestran claros.
2. **Given** un formulario que contiene texto blanco o claro sobre panel azul, **When** se aplica el tema claro, **Then** etiquetas, títulos, casillas y controles transparentes mantienen contraste legible.
3. **Given** un formulario con paneles o controles creados durante su uso, **When** esos controles se agregan, **Then** las superficies azules nuevas también adoptan el tema claro.

### User Story 2 - Conservar señales visuales de las acciones (Priority: P2)

El personal reconoce guardar, cancelar, advertencias y estados por sus colores semánticos aunque el fondo general sea claro.

**Why this priority**: El cambio visual no debe quitar señales que ayudan a evitar errores en acciones operativas.

**Independent Test**: Abrir formularios con botones de guardar/cancelar, estados de pago y validaciones; comprobar que conservan sus colores distintivos y siguen siendo legibles.

**Acceptance Scenarios**:

1. **Given** un botón o indicador que comunica una acción o estado, **When** se muestra el formulario claro, **Then** el color semántico del botón o indicador se conserva.
2. **Given** una tabla con encabezado azul, **When** se muestra en el formulario, **Then** el encabezado cambia a una superficie clara con texto legible.
3. **Given** un campo de texto que tenía fondo azul oscuro, **When** se muestra el formulario, **Then** el campo tiene fondo claro y texto legible.

### Edge Cases

- Formularios cuyo fondo ya es claro deben mantener una apariencia coherente.
- Colores de validación, advertencia, éxito, error y botones no deben confundirse con fondos decorativos.
- Formularios con controles agregados después de abrirse deben recibir el tema.
- Los controles transparentes de texto, incluidas las casillas y los botones sin fondo propio, deben seguir siendo legibles; las letras de botones con fondo semántico deben conservarse.
- Los campos de texto y las tablas deben distinguirse del fondo claro mediante un borde visible.
- El cambio de tema no debe modificar valores, navegación, validaciones ni resultados de operaciones.

## Requirements

### Functional Requirements

- **FR-001**: Todos los formularios existentes de escritorio MUST usar un fondo principal claro.
- **FR-002**: Los paneles y superficies decorativas con fondo azul oscuro o azul saturado MUST cambiar a una superficie blanca o clara.
- **FR-003**: El texto blanco o claro que contrastaba con una superficie azul MUST pasar a un color oscuro legible al aclarar esa superficie.
- **FR-004**: Los campos de entrada con fondo azul MUST mostrarse claros con texto legible.
- **FR-005**: Los botones y los indicadores que comunican guardar, cancelar, éxito, advertencia, error o selección MUST conservar sus colores semánticos.
- **FR-006**: Los encabezados azules de tablas MUST cambiar a un encabezado claro y conservar contraste suficiente.
- **FR-007**: El tema MUST aplicarse también a controles que se agreguen dinámicamente.
- **FR-008**: El cambio MUST limitarse a presentación; no debe alterar datos, reglas de negocio, permisos, navegación ni contratos de API.
- **FR-009**: Los campos de texto y las tablas sin borde visible MUST recibir un contorno que los separe claramente de la superficie clara.

### Key Entities

- **Formulario de escritorio**: ventana existente que el personal usa para iniciar sesión, gestionar operaciones, administrar datos o consultar información.
- **Superficie visual**: fondo de formulario, panel, campo o encabezado de tabla que puede ser claro u oscuro.
- **Color semántico**: color de botón o indicador que comunica una acción, advertencia o resultado y no debe tratarse como fondo decorativo.

## Success Criteria

### Measurable Outcomes

- **SC-001**: El 100 % de los formularios existentes muestra un fondo principal claro al abrirse.
- **SC-002**: Ningún formulario conserva paneles decorativos azul oscuro que cubran una parte dominante de la ventana.
- **SC-003**: En todos los formularios revisados, títulos, etiquetas y campos permanecen legibles sobre sus fondos.
- **SC-004**: Botones de acción e indicadores semánticos conservan sus colores y comportamiento actuales.
- **SC-005**: La compilación de escritorio termina correctamente y las pruebas existentes pasan sin cambios funcionales.

## Assumptions

- El alcance incluye todos los formularios existentes de la aplicación de escritorio, no solo el formulario de propinas de la imagen.
- Se usará un fondo general gris muy claro, superficies blancas y texto oscuro; el azul se conserva como acento en controles de acción cuando ya tenga ese significado.
- Los colores de botones e indicadores de estado se preservan, salvo los encabezados de tablas que son superficies decorativas.
- La aplicación móvil no cambia.
