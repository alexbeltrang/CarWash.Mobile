# Tasks: Administracion de festivos

**Input**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/festivos-ui.md](contracts/festivos-ui.md)
and [quickstart.md](quickstart.md).

## Phase 1: Setup

**Purpose**: Reuse the existing Windows Forms project, local database, and
Festivos entity; no project initialization or dependencies are required.

## Phase 2: Foundational

**Purpose**: Prerequisites already exist: the Festivos table is initialized at
login and the administrator role is available. No schema migration is required.

## Phase 3: User Story 1 - Mantener festivos (Priority: P1)

**Goal**: Administrators can find the holiday form under Sistema and create,
edit, and delete the holidays consumed by future payroll calculations.

**Independent Test**: Complete list/create/duplicate/edit/delete/cancel flows
from the quickstart and verify that a non-administrator cannot open the form.

- [x] T001 [US1] Create the holiday administration form with sorted listing, date and description editing, duplicate/date/description validation, confirmed deletion, database error feedback, and administrator guard in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionFestivos.cs`.
- [x] T002 [US1] Add the `Festivos` entry under `Sistema`, its authorized click handler, and the explicit compile include for the new form in `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.Designer.cs`, `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.cs`, and `D:\WorkGitHub\CarWash\CarWash.csproj`.

## Phase 4: Polish & Validation

**Purpose**: Verify the independently testable user story and record actual results.

- [x] T003 Run the desktop build and `git diff --check` for `D:\WorkGitHub\CarWash`; update `D:\WorkGitHub\CarWash.Mobile\specs\015-administracion-festivos\quickstart.md` with actual outcomes and any limitations.
- [x] T004 Correct the initial split-panel width and reserve adequate space for the bottom action buttons in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionFestivos.cs`.
- [x] T005 Handle stored dates outside the date picker's range without crashing, clearly flag them, and require explicit confirmation before correction in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionFestivos.cs`.
- [x] T006 Rebuild the desktop project, run `git diff --check`, and record the screenshot/invalid-date validation and any limitations in `D:\WorkGitHub\CarWash.Mobile\specs\015-administracion-festivos\quickstart.md`.
- [x] T007 Load the initially selected festivo into the editor when binding the sorted list in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmAdministracionFestivos.cs`.
- [x] T008 Rebuild the desktop project, run `git diff --check`, and record the latest screenshot-driven validation in `D:\WorkGitHub\CarWash.Mobile\specs\015-administracion-festivos\quickstart.md`.
- [x] T009 Add an idempotent transactional migration for valid ISO-text festivo dates and run it after table initialization in `D:\WorkGitHub\CarWash\Database\DatabaseHelper.cs` and `D:\WorkGitHub\CarWash\Controladores\LoginController.cs`.
- [x] T010 Surface migration failures before login can continue in `D:\WorkGitHub\CarWash\Presentacion\Login\FrmLogin.cs`; verify conversion against an isolated SQLite fixture without changing the open local database.
- [x] T011 Build the desktop project, run `git diff --check`, and record database inspection/migration validation in `D:\WorkGitHub\CarWash.Mobile\specs\015-administracion-festivos\quickstart.md`.

## Dependencies & Execution Order

### Phase Dependencies

- Setup and Foundational require no changes because the existing project,
  entity, table initialization, and administrator role are present.
- User Story 1 depends on those existing prerequisites.
- Polish depends on the form and menu integration.

### User Story Dependencies

- **User Story 1 (P1)**: Independent; it is the entire MVP.

### Parallel Opportunities

- T001 and T002 touch separate files and can be implemented in parallel.
- T003 depends on both implementation tasks.

## Parallel Example: User Story 1

```text
Task: Implement FrmAdministracionFestivos.cs
Task: Add the Sistema menu item, handler, and project compile entry
```

## Implementation Strategy

Deliver User Story 1 as the MVP, reusing local persistence and the existing
administrator access pattern. Validate with the manual scenarios and a Windows
desktop build; do not modify payroll rules, saved liquidations, or API contracts.
