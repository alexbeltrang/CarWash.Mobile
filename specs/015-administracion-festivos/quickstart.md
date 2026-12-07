# Quickstart: Administracion de festivos

## Prerequisites

- Windows desktop build environment and the local CarWash SQLite configuration.
- Sign in with an administrator account.

## Manual verification

1. Open `Sistema > Festivos`; confirm the existing dates and descriptions are
   listed in ascending date order and the initially selected first row is
   loaded into the editor.
2. Create a holiday with a new date and description; confirm it appears after
   saving and remains after reopening the form.
3. Attempt to add the same calendar date; confirm it is rejected and the
   existing record remains unchanged.
4. Edit a selected holiday; confirm it updates rather than creating another
   row. Try an empty description and confirm saving is blocked.
5. Select a holiday and cancel its deletion prompt; confirm it remains. Confirm
   deletion on another item and confirm it is removed.
6. Sign in as a non-administrator; confirm `Festivos` is unavailable and
   cannot be opened.
7. Calculate a new payroll over a date containing a saved holiday and confirm
   the existing holiday treatment is applied. Existing saved payroll records
   must remain unchanged.
8. Open the form and reduce it to its minimum supported size; confirm both
   headers, complete dates, editor, and all bottom buttons remain visible.
9. Select an existing record with an invalid stored date; confirm it is labeled
   `Fecha inválida` without an exception. Confirm saving is blocked until a
   valid replacement date is explicitly confirmed; verify deletion still asks
   for confirmation.

## Build validation

From `D:\WorkGitHub\CarWash`, run the desktop project build with an isolated
output directory:

```powershell
$output = Join-Path $env:TEMP "CarWash-festivos"
dotnet build .\CarWash.csproj --no-restore "-p:OutDir=$output\"
```

Expected: build exits with code 0. No production payroll data is edited for
validation.

## Database date normalization

The configured database `C:\ProgramData\SplashCar\CarWash.db` was inspected
read-only on 2026-12-06. `Festivos.Fecha` is declared `bigint`, while all 18
stored values are valid ISO text dates from 2026 (`yyyy-MM-dd`). SQLite-net
maps `DateTime` to ticks and therefore read those text values as
`DateTime.MinValue`, which caused the form exception.

On the next full application start, `LoginController` runs an idempotent
transaction that converts those text values to .NET `DateTime.Ticks`, retaining
the same calendar dates. Unsupported text causes the complete transaction to
roll back and login displays an error. The database file was not modified
directly during inspection because `CarWash.exe` was running; close and restart
the app with the updated build to apply the migration.

An isolated SQLite fixture verified that two valid text dates become their
exact expected `DateTime.Ticks`, a second run makes no changes, an invalid ISO
value leaves the entire batch untouched, and a missing table reports an
explicit database initialization error. No live database was used for this
test.

## Validation record

- 2026-12-06: initial desktop `dotnet build` completed with exit code 0 using a
  unique temporary output directory. The build reported nullable/compiler
  warnings in other files; none were reported for the new form.
- 2026-12-06: after the screenshot layout and invalid-date fixes, desktop
  `dotnet build` again completed with exit code 0; no compiler errors or
  diagnostics referenced `FrmAdministracionFestivos.cs`.
- 2026-12-06: after fixing initial row/editor synchronization, the desktop
  `dotnet build` completed with exit code 0 and no diagnostics referenced the
  festivos form.
- 2026-12-06: `git diff --check` passed in both `CarWash` and `CarWash.Mobile`,
  including after the follow-up fixes.
- Manual create/edit/delete and role checks were not run because they require
  the configured local database; no production records were changed for this
  validation.
- The screenshot-driven layout correction sets an initial usable list width and
  reserves a fixed bottom action area. Historical dates outside the selector's
  range are identified without assigning a replacement silently. The build and
  `git diff --check` after these follow-up changes passed. The UI was not
  reopened against the configured local database; manual visual and legacy-row
  checks remain for an approved test copy.
- The latest screenshot showed an initially highlighted row with an empty
  editor. Loading now explicitly chooses the first row and fills the editor;
  the follow-up build and diff checks passed.
- The displayed `Fecha inválida` values are the dates currently stored in the
  local table as text, not missing calendar dates. The exact dates are valid
  ISO values and will be preserved by the startup conversion; they were not
  replaced with guessed calendar dates.
