# Research: Administración de usuarios y perfiles

## Decisions

### Use the central account store through administrator-only API operations

- **Decision**: The desktop form reads and writes user accounts through the API
  using the same SQLite database as login.
- **Rationale**: Login already authenticates against `CarWashApi`'s `Usuarios`
  table. Writing only to the desktop's local SQLite copy would not change the
  accounts that can sign in.
- **Alternatives considered**: Local `DatabaseHelper` CRUD was rejected because
  local copies are not the authentication source of truth.

### Reuse existing administrator authentication and authorization

- **Decision**: Protect every account-management operation with the API's
  existing `Administrador` authorization policy and the desktop's existing
  session credential helper.
- **Rationale**: The server derives the current user from the session and
  checks the active profile in the database; no new roles or authentication
  scheme are needed.
- **Alternatives considered**: Client-only menu visibility was rejected because
  it does not protect API operations.

### Assign existing active profiles only

- **Decision**: Return current profiles from `Perfiles` where `isDelete` is
  false and allow assignment by `PerfilId`; do not implement profile CRUD.
- **Rationale**: The user confirmed assignment-only scope. Existing
  administrator recognition also reads the same `Perfiles` table.
- **Alternatives considered**: A new profile entity/table or profile editor was
  rejected as unnecessary scope.

### Preserve existing credential compatibility without returning passwords

- **Decision**: The desktop uses its existing login credential representation
  for account creation and explicit password changes. A blank password on an
  update means unchanged. The API's read DTOs omit the password field.
- **Rationale**: The existing login API compares the received credential value
  to the stored value. Replacing the authentication mechanism is outside this
  feature and could invalidate existing accounts.
- **Alternatives considered**: Returning the stored password or changing the
  login credential format was rejected.

### Use reversible deactivation and protect the final administrator

- **Decision**: Deactivation sets the existing `isDelete` flag; reactivation
  clears it. Reject changes that would leave zero active users with the
  administrator profile.
- **Rationale**: Login and session authorization already ignore deactivated
  users, while preserving the row retains its existing references. The user
  explicitly approved the final-administrator safeguard.
- **Alternatives considered**: Physical deletion was rejected because it
  removes account history and can break references.

### Validate uniqueness and profile validity at the API boundary

- **Decision**: Reject duplicate stored usernames and profile IDs that do not
  refer to an active profile on both create and update.
- **Rationale**: API-side checks remain authoritative if another client
  submits data concurrently or bypasses the form.
- **Alternatives considered**: Client-only validation was rejected because it
  is bypassable and race-prone.

## Existing Patterns Verified

- Desktop login uses the API session and establishes whether the current user
  is an administrator.
- The desktop `OperarioAdministracionController` adds session credentials,
  handles expired sessions and API errors, and is the closest client-side
  pattern.
- The API exposes administrator operations in `OperariosController` and uses
  `AdministradorAuthorizationHandler.PolicyName`.
- The existing API fixture creates `Usuarios` plus a `Perfiles` lookup table,
  and tests administrator versus non-administrator sessions.
- The current API models `Usuario`; the API accesses `Perfiles` with a
  parameterized scalar query. No new schema or migration is required.
