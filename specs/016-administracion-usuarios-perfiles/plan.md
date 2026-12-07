# Implementation Plan: Administración de usuarios y perfiles

**Branch**: `[016-administracion-usuarios-perfiles]` | **Date**: 2026-12-06 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/016-administracion-usuarios-perfiles/spec.md`

## Summary

Add an administrator-only WinForms user-maintenance form backed by the same
central SQLite database used by the login API. Add API operations for listing
users and active profiles, creating and updating users, and soft-deactivating
users. Reuse the existing administrator policy and existing login credential
representation; never return a stored password. Profile records themselves
remain unchanged.

## Technical Context

**Language/Version**: C#; desktop project targets .NET Framework 4.8.1, API targets .NET 9.0.

**Primary Dependencies**: WinForms, ASP.NET Core MVC, Entity Framework Core 9, SQLite, Newtonsoft.Json.

**Storage**: Existing `Usuarios` and `Perfiles` tables in the API SQLite database; no schema change.

**Testing**: xUnit and `WebApplicationFactory` integration tests in `Carwash.API.Tests`; Windows desktop build and manual form validation.

**Target Platform**: Windows desktop application with the existing ASP.NET Core API.

**Project Type**: Legacy desktop client plus API service.

**Performance Goals**: Load the user and active-profile catalog in one request; ordinary CRUD actions should return within the existing API timeout.

**Constraints**: Use the existing administrator session policy; preserve login compatibility; do not expose credentials; permit assignment only to existing, active profiles; protect the final active administrator; leave the unrelated Android client and profile catalog unchanged.

**Scale/Scope**: One administrative form, one API controller and DTO set, focused API integration tests; no new database tables or authentication system.

## Constitution Check

- **I. Specification before functionality**: PASS. The feature specification and quality checklist are complete before implementation.
- **II. Android native and simplicity**: NOT APPLICABLE to this change. The requested UI belongs to the existing Windows desktop product and its API; no Android application code or dependencies are changed.
- **III. Verifiable quality**: PASS. Focused API integration tests, desktop/API builds, and documented manual scenarios are planned.
- **IV. Privacy and security**: PASS. Reuse the existing authenticated administrator policy and trusted session transport. Passwords are write-only in this feature: no listing, response, or error contains them.
- **V. Mobile accessibility**: NOT APPLICABLE to the Windows desktop form.

## Project Structure

### Documentation (this feature)

```text
specs/016-administracion-usuarios-perfiles/
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── users-administration.md
├── quickstart.md
└── tasks.md
```

### Source Code

```text
D:/WorkGitHub/CarWash/
├── Controladores/
│   └── UsuarioAdministracionController.cs
├── DTOs/
│   └── UsuarioAdministracionDTOs.cs
├── Presentacion/
│   ├── Administracion/
│   │   └── FrmAdministracionUsuarios.cs
│   └── Principal/
│       ├── FrmPrincipal.cs
│       └── FrmPrincipal.Designer.cs
└── CarWash.csproj

D:/WorkGitHub/CarWashApi/
├── Controllers/
│   └── UsuariosController.cs
└── DTOs/
    └── UsuarioAdministracionDtos.cs

D:/WorkGitHub/CarWashApi.Tests/
└── UsuariosAdministracionTests.cs
```

**Structure Decision**: Follow the existing `OperarioAdministracionController`,
administrator menu, API administrator policy, and `WebApplicationFactory`
fixture patterns. Use the existing profile table through a read-only catalog
query; do not add a profile CRUD layer or database migration.

## Complexity Tracking

No constitution violations or new projects are required. The implementation
spans the existing desktop and API projects because the API is the source of
truth for the login accounts.
