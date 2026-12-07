# Users Administration Contract

All operations use the existing authenticated API session and require the
existing administrator authorization policy. The desktop client uses the
configured API origin and the existing session credential helper.

## Read catalog

`GET /api/Usuarios/Administracion`

Returns active and deactivated users plus assignable profiles. User data
includes `IdUser`, `UserName`, `Nombres`, `Apellidos`, `DisplayName`, `Email`,
`PerfilId`, `NombrePerfil`, and `IsDelete`. The response MUST NOT include a
password or credential field.

Profiles include only active `PerfilId` and `NombrePerfil` values.

## Create user

`POST /api/Usuarios/Administracion`

Request fields: `UserName`, `Password`, `Nombres`, `Apellidos`, `DisplayName`,
`Email`, and `PerfilId`. Required text values must be non-empty, the profile
must be active, and the username must not already exist. Password is required.

Success returns the created public user representation without a password.
Validation failures return an explicit client error; duplicate username
returns a conflict. Credentials MUST NOT appear in error responses.

## Update user

`PUT /api/Usuarios/Administracion/{id}`

Request fields: `UserName`, `Password` (optional), `Nombres`, `Apellidos`,
`DisplayName`, `Email`, `PerfilId`, and `IsDelete`. Empty or omitted `Password`
preserves the current credential. A provided password replaces it. The profile
must be active and username unique, excluding the current user.

The operation may reactivate a deactivated user by setting `IsDelete` to false.
It must reject a change that would deactivate or demote the last active
administrator. Unknown IDs return not found.

## Deactivate user

`DELETE /api/Usuarios/Administracion/{id}`

Sets `IsDelete` to true; it does not remove the row. The operation must reject
deactivation of the final active administrator. The user can later be restored
through the update operation.

## Error behavior

- `401`: session missing, expired, or invalid.
- `403`: caller does not have the active administrator profile.
- `404`: requested user does not exist.
- `400`: invalid required fields or inactive/nonexistent profile.
- `409`: duplicate username or final-administrator constraint.
- Unexpected storage or transport failures are surfaced explicitly by the
  desktop form and are never reported as a successful save.
