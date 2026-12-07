# Feature Specification: Administración de usuarios y perfiles

**Feature Branch**: `[016-administracion-usuarios-perfiles]`

**Created**: 2026-12-06

**Status**: Draft

**Input**: User description: "ahora cree un formulario para administrar \"CRUD\" usuarios con sus perfiles"

## User Scenarios & Testing

### User Story 1 - Mantener cuentas de usuario (Priority: P1)

Como administrador, quiero consultar, crear y editar usuarios, asignándoles un
perfil existente, para administrar quién puede ingresar al sistema.

**Why this priority**: Las cuentas y perfiles determinan el acceso vigente al
sistema y son el valor principal solicitado.

**Independent Test**: Un administrador puede consultar usuarios, crear una
cuenta con perfil, editar sus datos y volver a consultar los cambios; un
usuario no administrador no puede realizar estas operaciones.

**Acceptance Scenarios**:

1. **Given** un administrador abre Sistema > Usuarios, **When** hay cuentas
   registradas, **Then** se muestran sus datos de identificación, estado y
   perfil, sin mostrar contraseñas.
2. **Given** un administrador completa los datos obligatorios y selecciona un
   perfil vigente, **When** crea el usuario con contraseña, **Then** la cuenta
   queda disponible para el inicio de sesión existente.
3. **Given** ya existe el nombre de usuario, **When** se intenta crear o
   renombrar otra cuenta con el mismo valor, **Then** se rechaza el cambio sin
   alterar las cuentas guardadas.
4. **Given** un usuario existente, **When** el administrador lo edita y deja
   vacía la contraseña, **Then** la contraseña vigente se conserva; si ingresa
   una nueva, esta reemplaza la anterior.
5. **Given** un usuario existente, **When** el perfil seleccionado ya no está
   vigente, **Then** se rechaza la asignación y se mantienen los datos guardados.
6. **Given** el formulario de usuarios está abierto, **When** el administrador
   arrastra el divisor entre la lista y el editor, **Then** puede ampliar o
   reducir ambos paneles partiendo del ancho inicial de la lista.

### User Story 2 - Activar y desactivar cuentas (Priority: P2)

Como administrador, quiero desactivar una cuenta sin borrar sus datos y poder
reactivarla, para controlar su acceso y conservar su historial.

**Why this priority**: El modelo existente contempla cuentas desactivadas y el
inicio de sesión ya las excluye.

**Independent Test**: Un administrador desactiva una cuenta, comprueba que ya no
puede iniciar sesión, y después la reactiva y verifica que vuelve a estar
disponible.

**Acceptance Scenarios**:

1. **Given** una cuenta activa, **When** el administrador confirma su
   desactivación, **Then** deja de poder iniciar sesión y permanece disponible
   en la lista de cuentas desactivadas.
2. **Given** una cuenta desactivada, **When** el administrador la reactiva,
   **Then** vuelve a estar disponible para el inicio de sesión.
3. **Given** solo queda un administrador activo, **When** se intenta
   desactivarlo o cambiarlo a un perfil no administrador, **Then** se rechaza
   el cambio y el sistema conserva al menos un administrador activo.

### Edge Cases

- El servicio de perfiles no devuelve perfiles vigentes: el formulario informa
  que no se puede asignar un perfil y no permite crear o guardar el usuario.
- La cuenta cambió o fue desactivada por otra sesión: el formulario informa el
  conflicto y permite recargar los datos antes de continuar.
- La sesión expiró, el usuario no tiene permisos o el servicio no está
  disponible: la operación no se presenta como exitosa y se informa el motivo.
- Un fallo al guardar no debe exponer ni registrar la contraseña introducida.
- La última cuenta de administrador no se puede desactivar ni degradar.

## Requirements

### Functional Requirements

- **FR-001**: El administrador MUST abrir el mantenimiento de usuarios desde
  Sistema > Usuarios.
- **FR-002**: El formulario MUST mostrar las cuentas activas y desactivadas con
  nombre de usuario, nombre, apellido, nombre visible, correo, perfil y estado;
  MUST NOT mostrar la contraseña.
- **FR-003**: El administrador MUST poder crear y editar cuentas con los datos
  requeridos y un perfil existente y vigente.
- **FR-004**: Una contraseña MUST ser requerida al crear una cuenta. Al editar,
  una contraseña vacía MUST conservar la vigente y un valor ingresado MUST
  reemplazarla.
- **FR-005**: El nombre de usuario MUST ser único y los valores repetidos MUST
  rechazarse sin modificar los datos almacenados.
- **FR-006**: El mantenimiento MUST permitir asignar perfiles vigentes; crear,
  modificar o borrar el catálogo de perfiles queda fuera de alcance.
- **FR-007**: El administrador MUST poder desactivar y reactivar cuentas sin
  borrar físicamente sus datos.
- **FR-008**: El sistema MUST rechazar cualquier cambio que deje cero cuentas
  activas con el perfil Administrador.
- **FR-009**: Solo una sesión autenticada con el perfil Administrador MUST poder
  consultar o modificar este mantenimiento.
- **FR-010**: Las operaciones MUST utilizar la fuente central de cuentas usada
  por el inicio de sesión existente; cambios locales que no afecten esas
  cuentas no satisfacen esta funcionalidad.
- **FR-011**: Los fallos de validación, autorización, conexión y persistencia
  MUST mostrarse claramente y nunca presentarse como una operación exitosa.
- **FR-012**: Las contraseñas MUST permanecer ocultas en listas, detalles,
  respuestas y mensajes de error.
- **FR-013**: El formulario MUST iniciar la lista con un ancho de 470 unidades
  lógicas de WinForms (escaladas según DPI) y MUST permitir ajustar manualmente
  el ancho de ambos paneles mediante el divisor.

### Key Entities

- **Usuario**: Cuenta con nombre de usuario, credencial, datos personales,
  estado de acceso y un perfil asignado.
- **Perfil**: Categoría de acceso existente que puede asignarse a una cuenta
  cuando está vigente.

## Success Criteria

### Measurable Outcomes

- **SC-001**: Un administrador puede encontrar una cuenta y guardar un alta o
  edición ordinaria en menos de un minuto.
- **SC-002**: El 100% de nombres de usuario duplicados se rechaza sin cambiar
  las cuentas existentes.
- **SC-003**: Una cuenta desactivada no puede iniciar sesión; al reactivarla,
  vuelve a ser elegible para el inicio de sesión existente.
- **SC-004**: Una edición sin contraseña conserva la credencial actual y una
  edición con contraseña la reemplaza sin exponerla en respuestas visibles.
- **SC-005**: Los intentos de consulta o modificación sin privilegios de
  administrador son rechazados.
- **SC-006**: El sistema nunca queda sin una cuenta activa con perfil
  Administrador como resultado de este mantenimiento.

## Assumptions

- La administración opera sobre las cuentas centrales que ya consume el inicio
  de sesión; el almacenamiento local de escritorio no es la fuente de verdad.
- Los perfiles se asignan desde los perfiles existentes y vigentes; el catálogo
  de perfiles no se modifica en este alcance.
- Desactivar es una baja lógica reversible; no se elimina físicamente un
  usuario.
- Al editar, dejar la contraseña vacía conserva la credencial actual.
- Se mantiene el mecanismo de autenticación y representación de credenciales ya
  utilizado por el inicio de sesión; no se crea un flujo alternativo.
- No se permite que el mantenimiento elimine o degrade al último administrador
  activo.
