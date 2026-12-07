# Tasks: Mensajes parametrizados y recordatorio de recogida

**Input**: Design documents from `specs/017-mensajes-parametrizados/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`,
`contracts/plantillas-whatsapp-manual.md`, `quickstart.md`

**Organization**: Tasks are grouped by approved user story. API, WinForms and
Android source files live in sibling repositories under `D:\WorkGitHub`.

## Format

- **[P]**: Tasks can run in parallel because they touch independent files and
  have no incomplete prerequisites.
- **[US1]/[US2]**: User-story traceability labels from `spec.md`.
- Every task names its target file path.

## Phase 1: Setup

**Purpose**: Establish isolated verification for the shared template store.

- [X] T001 [P] Add a PowerShell smoke-test harness using a uniquely named temporary SQLite database, with assertions for the three fixed template codes, default reminder wording/required markers/no fixed closing time, and non-destructive repeated initialization, in `D:\WorkGitHub\CarWashApi\Database\Repairs\Test-WhatsAppManualTemplates.ps1`.

## Phase 2: Foundational

**Purpose**: Add the central persisted template catalogue and authenticated API
contract required by both user stories.

- [X] T002 Add the `PlantillaWhatsAppManual` entity and its unique template-code mapping in `D:\WorkGitHub\CarWashApi\Modelos\PlantillaWhatsAppManual.cs` and register its `DbSet` in `D:\WorkGitHub\CarWashApi\Context\AppDbContext.cs`.
- [X] T003 Add idempotent SQLite table/index creation and insert-if-missing defaults for `INGRESO`, `VEHICULO_LISTO` and `RECORDATORIO_FIN_JORNADA` in `D:\WorkGitHub\CarWashApi\Program.cs`; preserve administrator edits on API restart.
- [X] T004 Add request/response DTOs and authenticated active-template, admin-catalogue and admin-update routes with fixed-code, required-marker and unknown-marker validation in `D:\WorkGitHub\CarWashApi\DTOs\PlantillaWhatsAppManualDto.cs` and `D:\WorkGitHub\CarWashApi\Controllers\PlantillasWhatsAppManualController.cs`.

**Checkpoint**: The API exposes active templates to authenticated users and
allows only administrators to inspect inactive templates or update content.

## Phase 3: User Story 1 - Configure entry and ready messages (Priority: P1)

**Goal**: Administrators can edit/activate the entry and ready templates, and
the next manual draft uses the current central text in WinForms and Android.

**Independent Test**: Update the entry template as administrator, then prepare
entry drafts in Android and WinForms and a ready draft in WinForms. Verify the
configured text and matching turn data are used, while no message is sent
automatically and no unresolved marker reaches WhatsApp.

### Tests for User Story 1

- [X] T005 [P] [US1] Add API tests for active/admin reads, authorization, required markers and template persistence in `D:\WorkGitHub\CarWashApi.Tests\PlantillasWhatsAppManualTests.cs`.
- [X] T006 [P] [US1] Add and run renderer checks for marker substitution, missing/empty values and unresolved-marker rejection without launching WhatsApp in `D:\WorkGitHub\CarWash\CarWash.ActionRouting.Tests\Program.cs`.
- [X] T007 [P] [US1] Add MockWebServer tests for authenticated template retrieval, response parsing and session/HTTP failures in `D:\WorkGitHub\CarWash.Mobile\app\src\test\java\com\carwash\mobile\ingreso\IngresoRepositoryTest.kt`.
- [X] T008 [P] [US1] Add ViewModel tests proving a configured template is used for a confirmed manual receipt, template failure does not undo a saved turn, and manual mode does not call automatic WhatsApp in `D:\WorkGitHub\CarWash.Mobile\app\src\test\java\com\carwash\mobile\ingreso\IngresoViewModelTest.kt`.

### Implementation for User Story 1

- [X] T009 [P] [US1] Add the WinForms API client and DTO mapping for active and administrative template routes in `D:\WorkGitHub\CarWash\Controladores\PlantillasWhatsAppManualController.cs` and `D:\WorkGitHub\CarWash\DTOs\PlantillaWhatsAppManualDTO.cs`.
- [X] T010 [P] [US1] Implement a typed WinForms template renderer that substitutes only the contract markers and reports missing or unresolved values in `D:\WorkGitHub\CarWash\Presentacion\Operacion\WhatsAppManualTemplateRenderer.cs`.
- [X] T011 [US1] Implement the administrator form to load all three templates, edit content and activate/deactivate them through the API client in `D:\WorkGitHub\CarWash\Presentacion\Administracion\FrmPlantillasWhatsAppManual.cs`.
- [X] T012 [US1] Add the message-template form under Sistema and apply the existing administrator visibility/enabled pattern in `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.cs` and `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmPrincipal.Designer.cs`.
- [X] T013 [US1] Replace hard-coded WinForms entry and ready message bodies with current API templates and the typed renderer while retaining the existing manual WhatsApp draft dialog in `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmDashboard.cs`.
- [X] T014 [P] [US1] Add the active-template response model and authenticated Retrofit endpoint/repository method for `INGRESO` in `D:\WorkGitHub\CarWash.Mobile\app\src\main\java\com\carwash\mobile\ingreso\IngresoModels.kt` and `D:\WorkGitHub\CarWash.Mobile\app\src\main\java\com\carwash\mobile\ingreso\IngresoRepository.kt`.
- [X] T015 [US1] Update manual receipt preparation to fetch the current entry template and build a confirmed-data snapshot without turning template-fetch failures into registration failures in `D:\WorkGitHub\CarWash.Mobile\app\src\main\java\com\carwash\mobile\ingreso\IngresoViewModel.kt`.
- [X] T016 [US1] Render the fetched template in the existing Android manual WhatsApp draft and add localized resource strings for unavailable templates and missing values in `D:\WorkGitHub\CarWash.Mobile\app\src\main\java\com\carwash\mobile\ingreso\IngresoScreen.kt`, `D:\WorkGitHub\CarWash.Mobile\app\src\main\java\com\carwash\mobile\ingreso\ManualWhatsAppTemplateRenderer.kt` and `D:\WorkGitHub\CarWash.Mobile\app\src\main\res\values\strings.xml`.

**Checkpoint**: The administrator can change the entry/ready text, the next
manual draft uses that text on the applicable clients, and automatic WhatsApp
and email behavior remain unchanged.

## Phase 4: User Story 2 - Remind customer to collect vehicle (Priority: P1)

**Goal**: A recepcionist can explicitly prepare a friendly end-of-day reminder
for one selected vehicle that is still pending collection.

**Independent Test**: For a pending selected turn, prepare a draft containing
that customer's name and plate. Confirm a delivered/stale selection, invalid
phone or unresolved marker is rejected with a clear message, and no automated
send is triggered.

### Tests for User Story 2

- [X] T017 [US2] Add dashboard dispatch tests proving the reminder action receives the selected turn ID and that revalidation rejects a delivered or mismatched turn in `D:\WorkGitHub\CarWash\CarWash.ActionRouting.Tests\Program.cs`.

### Implementation for User Story 2

- [X] T018 [US2] Add a distinct reminder action, key and handler slot to the dashboard action routing in `D:\WorkGitHub\CarWash\Presentacion\Principal\DashboardActionRouting.cs`.
- [X] T019 [US2] Add the reminder action to the vehicle card and wire it to the selected turn in `D:\WorkGitHub\CarWash\Presentacion\Principal\VehiculoCard.Designer.cs` and `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmDashboard.cs`.
- [X] T020 [US2] Fetch `RECORDATORIO_FIN_JORNADA`, revalidate the selected turn against its latest receipt before preparing the draft, render the configured message, and surface invalid phone/missing-marker errors without claiming delivery in `D:\WorkGitHub\CarWash\Presentacion\Principal\FrmDashboard.cs` and `D:\WorkGitHub\CarWash\Presentacion\Operacion\WhatsAppManualTemplateRenderer.cs`.

**Checkpoint**: Reminder creation is one explicit action for one still-pending
vehicle; delivered vehicles cannot receive a reminder draft.

## Phase 5: Polish and cross-cutting validation

**Purpose**: Keep design artifacts accurate and verify each affected repository.

- [X] T021 Update the final endpoint behavior, reminder revalidation and executed validation evidence in `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\spec.md`, `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\contracts\plantillas-whatsapp-manual.md` and `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\quickstart.md`.
- [X] T022 [P] Run the isolated SQLite template checks, API `dotnet build` and focused `PlantillasWhatsAppManualTests`; record actual results in `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\quickstart.md`.
- [X] T023 [P] Run `dotnet run --project .\CarWash.ActionRouting.Tests` and desktop `dotnet build` from `D:\WorkGitHub\CarWash`; record actual results in `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\quickstart.md`.
- [X] T024 [P] Run `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug` from `D:\WorkGitHub\CarWash.Mobile`; record actual results in `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\quickstart.md`.
- [X] T025 Run `.\gradlew.bat :app:connectedDebugAndroidTest` from `D:\WorkGitHub\CarWash.Mobile`; verify the connected-device instrumentation suite and record the result in `D:\WorkGitHub\CarWash.Mobile\specs\017-mensajes-parametrizados\quickstart.md`.

## Dependencies and execution order

### Phase dependencies

- Setup has no prerequisites.
- Foundational tasks depend on the Setup test harness and block both stories.
- User Story 1 starts after the API foundation; its independent Android and
  WinForms test/client work can proceed in parallel where marked `[P]`.
- User Story 2 starts after the shared API foundation and follows User Story 1's
  WinForms dashboard integration because both stories extend
  `FrmDashboard.cs` and the action-routing test harness.
- Polish starts after both stories.

### User-story dependencies

- **US1 (P1)**: Depends on the API entity, schema and routes in Phase 2.
- **US2 (P1)**: Depends on the API template catalogue in Phase 2 and is
  sequenced after US1's shared dashboard integration to avoid conflicting
  edits to the same WinForms files.

### Parallel opportunities

- T005, T006, T007 and T008 use separate test files and can be authored in
  parallel after the API contract is fixed.
- T009 and T010 are independent WinForms files; T014 is independent Android
  repository work after the API contract is available.
- The WinForms administration form and Android repository/ViewModel/UI tasks
  can proceed independently after their respective prerequisites.
- API, desktop and Android final build/test tasks (T022-T024) can run in
  parallel after implementation; instrumented Android tests require a connected
  device and follow the Android build/test setup.

## Parallel example

```text
After T004:
Task T005: API template authorization and validation checks
Task T006: WinForms template-renderer tests
Task T007: Android repository contract tests
Task T008: Android ViewModel behavior tests

After T009/T010/T014:
Task T011-T013: WinForms administration and existing draft integration
Task T015-T016: Android template-backed manual receipt
```

## Implementation strategy

### MVP

Complete the shared API foundation and **User Story 1** first. This gives
administrators editable entry/ready templates and proves the central entry
template is shared by WinForms and Android. Validate the story independently
before adding the reminder action.

### Incremental delivery

1. Establish isolated verification, schema, defaults, and API authorization.
2. Deliver US1 and validate administration plus both client draft flows.
3. Deliver US2 and validate explicit reminder selection/revalidation.
4. Run all repository checks and update the quickstart with executed evidence.

## Notes

- Every task follows the required `- [ ] T### [P?] [US?] Description with file path` format.
- Tests use temporary SQLite or simulated HTTP/WhatsApp launch seams only; no real customer messages are sent.
- The pre-existing truncated authentication call in `D:\WorkGitHub\CarWashApi.Tests\RetiroVehiculosTests.cs:22` was corrected only to restore test-project compilation; unrelated test behavior was not changed.
- The connected Android instrumentation suite passed on the physical phone: 74 tests reported, 1 skipped, 0 failures. The focused API template tests passed: 2 tests, 0 failures.
