# Tasks: Tema claro para formularios de escritorio

**Input**: Design documents from `specs/012-tema-claro-formularios-escritorio/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [contracts/ui.md](./contracts/ui.md)

## Phase 1: Shared theme

- [x] T001 Create the shared light palette and recursive theme behavior in `..\CarWash\Presentacion\FormularioConTema.cs`, including dynamically added controls and preservation of semantic colors.
- [x] T002 [P] Add the shared theme class to `..\CarWash\CarWash.csproj`.

## Phase 2: Apply theme to all desktop windows

- [x] T003 Update every existing desktop form class under `..\CarWash\Presentacion\` to use the shared theme, including the login designer declaration where it supplies the base type.
- [x] T004 Validate the propina form, login, dashboard, cash forms, and other colored forms for clear surfaces, readable text, and preserved button/state colors. The focused Windows Forms runner passed 14/14 checks, including light text contrast, input borders, dynamic surfaces, table headers, and semantic colors.

## Phase 3: Verification

- [x] T005 Run the x64 desktop build and the existing action-routing checks; record actual results in this task file. The desktop build completed with 0 errors (125 warnings); the action-routing runner passed 345 checks; all 23 desktop form classes use the shared theme.
- [x] T006 Recolor light foreground text that loses contrast on lightened surfaces, including labels, checkboxes, and transparent buttons, without changing text on semantically colored buttons.
- [x] T007 Add focused regression cases for pale-blue and gray labels, checkboxes, transparent buttons, and preserved semantic button/status colors; rerun the theme checks and desktop build.
- [x] T008 Apply visible outlines to text fields and tables whose borderless styling blends into light surfaces; remove the overridden underline-only styling from vehicle-entry fields.
- [x] T009 Add regression checks for text-field and table outlines; rerun the focused theme tests and desktop build.

## Validation Evidence

- `dotnet run --project ..\CarWash\TestSupport\FormTheme.Tests\FormTheme.Tests.csproj --configuration Debug`: 14 checks passed.
- `dotnet run --project ..\CarWash\CarWash.ActionRouting.Tests\CarWash.ActionRouting.Tests.csproj --configuration Debug`: 345 checks passed.
- `dotnet build ..\CarWash\CarWash.csproj --no-restore --configuration Debug -p:Platform=x64` with `BuildResources.targets` supplied through `CustomAfterMicrosoftCommonTargets`: build succeeded, 0 errors and 125 warnings. No failures remained.
- Static form coverage: 23/23 form classes derive from `FormularioConTema`.
- Contrast and border follow-up: focused checks passed 14/14; x64 desktop build succeeded with 0 errors and 125 warnings.

## Dependencies

- T001 precedes T003 and T004.
- T002 and T003 must both complete before the desktop build in T005.
- T004 can run after T003 and before the final build.
