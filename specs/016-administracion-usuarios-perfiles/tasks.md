# Tasks: Administración de usuarios y perfiles

**Input**: Design documents from `/specs/016-administracion-usuarios-perfiles/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, and `contracts/users-administration.md`

**Tests**: Focused API integration tests are required by the project quality principles and this feature's acceptance criteria.

**Organization**: Tasks are grouped by user story. API operations are the source of truth; the desktop form consumes them.

## Phase 1: Setup

**Purpose**: Add shared request/response types used by the desktop and API.

- [x] T001 [P] Define public API user/profile catalog and save request DTOs without a password in response types in `D:\WorkGitHub\CarWashApi\DTOs\UsuarioAdministracionDtos.cs`.
- [x] T002 [P] Define desktop catalog, user, profile, and save request DTOs matching `contracts/users-administration.md` in `D:\WorkGitHub\CarWash\DTOs\UsuarioAdministracionDTOs.cs`.

## Phase 2: Foundational

**Purpose**: Reuse the existing session authentication, administrator policy, and profile table; no new schema, auth scheme, or project dependencies are required.

No separate foundational code changes are required. The existing infrastructure is verified in `research.md`.

## Phase 3: User Story 1 - Maintain accounts (Priority: P1)

**Goal**: Administrators can list users, create accounts, edit user data, and assign an active existing profile.

**Independent Test**: Using an isolated API database, an administrator can create and edit a user; duplicate usernames and inactive profile assignments are rejected, and no response contains a password. Non-administrators cannot access the catalog or mutate accounts.

### Tests for User Story 1

- [x] T003 [P] [US1] Add API integration tests for administrator catalog access, active profiles, create/update, duplicate username, invalid profile, write-only password, 401, and 403 behavior in `D:\WorkGitHub\CarWashApi.Tests\UsuariosAdministracionTests.cs`.

### Implementation for User Story 1

- [x] T004 [US1] Implement the administrator-only user catalog, create, and update actions with validation and password-free response mapping in `D:\WorkGitHub\CarWashApi\Controllers\UsuariosController.cs`.
- [x] T005 [US1] Implement the authenticated desktop API client, credential compatibility, error parsing, and catalog mapping in `D:\WorkGitHub\CarWash\Controladores\UsuarioAdministracionController.cs`.
- [x] T006 [US1] Create the users form with account listing, editor, active-profile selection, required create password, optional password change, and validation in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionUsuarios.cs`.
- [x] T007 [US1] Register the form in the project and add an administrator-gated `Sistema > Usuarios` entry in `D:\WorkGitHub\CarWash\CarWash.csproj`, `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.cs`, and `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.Designer.cs`.
- [x] T012 [US1] Preserve the initial list width while allowing the administrator to resize both user form panels with the splitter in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionUsuarios.cs`.

## Phase 4: User Story 2 - Activate and deactivate accounts (Priority: P2)

**Goal**: Administrators can reversibly deactivate and reactivate accounts while preserving at least one active administrator.

**Independent Test**: In an isolated API database, an account can be deactivated and reactivated; any operation that would remove the last active administrator is rejected without changing the account.

### Tests for User Story 2

- [x] T008 [P] [US2] Add API tests for soft deactivation, reactivation, and rejecting deactivation or demotion of the final administrator in `D:\WorkGitHub\CarWashApi.Tests\UsuariosAdministracionStatusTests.cs`.

### Implementation for User Story 2

- [x] T009 [US2] Add soft deactivation and status updates, validating the active administrator count transactionally in `D:\WorkGitHub\CarWashApi\Controllers\UsuariosController.cs`.
- [x] T010 [US2] Add account status actions and refresh/confirmation behavior to the user editor in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionUsuarios.cs`.

## Phase 5: Polish and validation

**Purpose**: Verify the full flow and keep the design guide aligned with the implementation.

- [x] T011 Build the API and desktop projects, run both focused API test classes and `git diff --check`, then record actual results in `D:\WorkGitHub\CarWash.Mobile\specs\016-administracion-usuarios-perfiles\quickstart.md`.

## Dependencies & Execution Order

### Phase Dependencies

- **Setup**: T001 and T002 are independent and can run in parallel.
- **Foundational**: No new code is required; the existing authentication policy and SQLite test fixture are reused.
- **US1**: Depends on the shared DTOs in T001/T002. T003 is written before T004. T005–T007 follow the API contract.
- **US2**: Depends on the user listing/editor and API in US1; T008 is written before T009/T010.
- **Polish**: T011 runs after both user stories.

### User Story Dependencies

- **US1 (P1)**: Depends only on the shared DTO types; delivers the MVP account listing, create, edit, and profile assignment.
- **US2 (P2)**: Depends on US1's form and API routes so status changes can be performed and refreshed in the same maintenance flow.

### Parallel Opportunities

- T001 and T002 can run in parallel because they modify different DTO files.
- T003 can be developed alongside the DTO tasks; it uses HTTP contracts and the isolated API fixture.
- T008 can be prepared independently from desktop UI changes after US1's test fixture exists.
- API and desktop work can proceed in separate files once their DTO contracts are fixed; the integrated build is sequential after both are complete.

## Parallel Example: User Story 1

```text
Task: T003 API integration tests in CarWashApi.Tests/UsuariosAdministracionTests.cs
Task: T005 desktop API client in CarWash/Controladores/UsuarioAdministracionController.cs
```

## Implementation Strategy

### MVP First

1. Add the shared DTO contracts.
2. Implement and test US1: authenticated API catalog/create/update, then desktop client and form access.
3. Validate US1 independently before adding account status actions.

### Incremental Delivery

1. US1 delivers user administration and profile assignment.
2. US2 adds reversible deactivation/reactivation and last-administrator protection.
3. Run automated API tests, both builds, and the documented manual checks.
