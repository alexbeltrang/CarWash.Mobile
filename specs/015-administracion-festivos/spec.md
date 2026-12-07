# Feature Specification: Administración de festivos

**Feature Branch**: `[015-administracion-festivos]`

**Created**: 2026-12-06

**Status**: Draft

**Input**: User description: "necesito crear el formularios para festivos y ponga el acceso en el menu de sistema"

## User Scenarios & Testing

### User Story 1 - Mantener festivos (Priority: P1)

Como administrador, quiero consultar y mantener las fechas festivas con su
descripción para que la liquidación de nómina pueda reconocerlas.

**Why this priority**: La administración de fechas permite mantener correcto el
insumo ya utilizado por la liquidación de nómina.

**Independent Test**: Desde el menú Sistema, un administrador puede listar,
crear, editar y eliminar festivos; los cambios guardados aparecen al volver a
consultar el formulario.

**Acceptance Scenarios**:

1. **Given** un administrador abre Sistema > Festivos, **When** hay fechas
   registradas, **Then** se muestra cada fecha con su descripción ordenada por
   fecha.
2. **Given** un administrador ingresa una fecha y una descripción válidas,
   **When** guarda el festivo, **Then** queda registrado y visible en la lista.
3. **Given** ya existe un festivo para una fecha, **When** se intenta guardar
   otro para esa fecha, **Then** el formulario informa el duplicado y conserva
   la información existente.
4. **Given** un festivo existente, **When** el administrador lo edita y guarda,
   **Then** se actualizan sus datos sin crear un segundo registro.
5. **Given** un festivo existente, **When** el administrador solicita
   eliminarlo y confirma, **Then** deja de aparecer en la lista; si cancela,
   permanece sin cambios.
6. **Given** un usuario que no es administrador, **When** intenta acceder a
   Sistema > Festivos, **Then** no puede abrir ni modificar el mantenimiento.
7. **Given** se abre el formulario en el tamaño mínimo permitido, **When** se
   muestra la lista y las acciones, **Then** el título y las fechas quedan
   legibles y todos los botones quedan visibles sin recortarse.
8. **Given** un registro existente tiene una fecha fuera del rango admitido por
   el selector, **When** se selecciona, **Then** el formulario sigue disponible,
   identifica la fecha inválida y permite eliminarlo o corregirlo solo después
   de confirmar una fecha válida.
9. **Given** el listado contiene festivos, **When** el formulario termina de
   cargar, **Then** la primera fila visible queda seleccionada y sus datos
   aparecen en el editor.
10. **Given** una fecha festiva válida está almacenada como texto ISO en una
    base heredada, **When** se inicializa la base, **Then** su representación
    se normaliza al formato de fecha esperado sin cambiar el día calendario y
    nómina vuelve a leerla correctamente.

### Edge Cases

- Una fecha pasada puede registrarse o editarse para mantener información
  histórica; no se limita el formulario al año actual.
- Una fecha inválida o una descripción vacía impide guardar y muestra qué dato
  debe corregirse.
- Los registros históricos con fecha inválida se identifican sin asignarles
  silenciosamente una fecha nueva; se pueden eliminar o reparar con
  confirmación explícita.
- Si una fecha textual heredada no tiene un formato reconocido, la migración
  no cambia ningún registro y muestra un error que impide usar datos de nómina
  incorrectos.
- Cancelar la edición no altera el festivo guardado.
- Un fallo al guardar o eliminar se informa y no se presenta como operación
  exitosa.

## Requirements

### Functional Requirements

- **FR-001**: El administrador MUST poder abrir el mantenimiento de festivos
  desde el menú Sistema.
- **FR-002**: El formulario MUST mostrar los festivos existentes con fecha y
  descripción, ordenados por fecha.
- **FR-003**: El administrador MUST poder crear y editar festivos con una fecha
  y una descripción obligatorias.
- **FR-004**: El formulario MUST rechazar fechas duplicadas y conservar el
  registro existente cuando ocurre un duplicado.
- **FR-005**: El administrador MUST poder eliminar un festivo después de
  confirmar la acción; cancelar debe conservarlo.
- **FR-006**: Solo los administradores MUST poder abrir y modificar este
  mantenimiento.
- **FR-007**: Los errores de validación y persistencia MUST comunicarse sin
  informar éxito cuando el cambio no se guardó.
- **FR-008**: Los festivos guardados MUST permanecer disponibles para la
  liquidación de nómina que consulta las fechas registradas.
- **FR-009**: El formulario MUST distribuir el espacio inicial entre la lista,
  el editor y las acciones para que sus encabezados y botones no queden
  recortados al abrirlo ni al reducirlo al tamaño mínimo permitido.
- **FR-010**: El formulario MUST seguir disponible cuando seleccione un
  registro histórico con fecha fuera del rango del selector, identificarlo y
  requerir confirmación explícita de una fecha válida antes de reemplazarla.
  La fecha inválida también MUST poder eliminarse con confirmación.
- **FR-011**: Al cargar el listado, si contiene registros, el formulario MUST
  cargar en el editor el festivo seleccionado inicialmente; si está vacío,
  debe mostrar el editor de un nuevo registro.
- **FR-012**: Al inicializar la base, el sistema MUST convertir fechas ISO
  `yyyy-MM-dd` almacenadas como texto a la representación numérica usada por el
  modelo, conservando el mismo día calendario y ejecutando la conversión de
  forma transaccional e idempotente.
- **FR-013**: Si una fecha heredada no se puede interpretar, el sistema MUST
  cancelar toda la conversión, informar el error y no permitir continuar con
  una fecha falsa.

### Key Entities

- **Festivo**: Fecha calendario y descripción que identifican un día festivo
  usado por la liquidación de nómina.

## Success Criteria

### Measurable Outcomes

- **SC-001**: Un administrador puede abrir el mantenimiento desde Sistema y
  completar una operación de alta, edición o eliminación en menos de un minuto.
- **SC-002**: El 100% de fechas duplicadas y descripciones vacías se rechaza sin
  alterar los registros previamente guardados.
- **SC-003**: El 100% de eliminaciones canceladas conserva el festivo.
- **SC-004**: Los festivos guardados aparecen al volver a abrir el formulario y
  están disponibles en una nueva liquidación de nómina.
- **SC-005**: Los usuarios no administradores no pueden abrir ni modificar el
  mantenimiento.
- **SC-006**: En el tamaño mínimo permitido, el 100% de los encabezados,
  campos y botones principales permanece visible y legible.
- **SC-007**: El 100% de registros con fecha no representable puede consultarse
  y eliminarse sin excepción; corregir uno requiere confirmar su nueva fecha.
- **SC-008**: Al abrir el formulario con registros existentes, los valores del
  editor coinciden con la primera fila seleccionada.
- **SC-009**: El 100% de fechas ISO válidas se conserva en el mismo día tras la
  normalización; una migración repetida no cambia los datos.
- **SC-010**: Si existe una fecha textual no reconocida, ningún registro del
  lote queda parcialmente convertido y se informa el motivo.

## Assumptions

- El mantenimiento usa los datos de festivos que ya consume la liquidación de
  nómina; no introduce reglas nuevas de cálculo salarial.
- La fecha es única por festivo y la descripción no puede quedar vacía.
- Se permite mantener fechas pasadas; guardar cambios no recalcula ni modifica
  liquidaciones ya guardadas.
- Se conserva la autorización administrativa existente en el sistema.
- El modelo actual espera fechas numéricas de SQLite-net; los valores ISO
  textuales encontrados se convierten en ticks `DateTime`, sin alterar la
  fecha calendario ni cambiar el esquema.
