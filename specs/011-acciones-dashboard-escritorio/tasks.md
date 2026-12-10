# Tasks: Acciones del dashboard de escritorio

**Input**: Design documents from `specs/011-acciones-dashboard-escritorio/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md), [contracts/ui.md](./contracts/ui.md), [contracts/api.md](./contracts/api.md), [quickstart.md](./quickstart.md)

**Tests**: The desktop repository has a dependency-free action-routing runner in `..\CarWash\CarWash.ActionRouting.Tests` and an isolated mock harness in `..\CarWash\TestSupport\DashboardAcceptance` with synthetic fixtures, a loopback-only API, Microsoft Print to PDF, and an offline WhatsApp-link check. T005, T009, T013, T014, and T020 passed the documented manual acceptance. T021 verified UTF-8 accents in the dashboard, T022 covers the WhatsApp launcher offline, and T023 passed the revised one-user usability criterion. The dashboard and new-entry modal passed the user's manual acceptance on 2026-11-27; the vertical-card update builds and all 296 routing checks pass. The user visually accepted T036 on 2026-11-28: four columns at desktop width and three at reduced resolution with all seven actions visible. The user's 2026-11-27 clarification supersedes the earlier service-level cancellation behavior; T046-T052 track turn-level cancellation. Real WhatsApp delivery and physical printing were not tested.

**Organization**: Tasks are grouped by the four user stories in `spec.md`, retaining completed dashboard work and adding the cancellation/API phase. Source changes target the sibling repositories `..\CarWash` and `..\CarWashApi`; specification and validation documents stay in this repository.

## Phase 1: Setup

**Purpose**: Confirm the existing desktop build and safe validation environment.

- [x] T001 Confirm the .NET Framework 4.8.1 x64 build prerequisites and baseline command for `..\CarWash\CarWash.csproj`; record any correction in `specs/011-acciones-dashboard-escritorio/quickstart.md`

---

## Phase 2: Foundational

**Purpose**: Preserve the identity of the selected turn for every card action.

- [x] T002 Keep the existing turn/entry identifier in the dashboard action context, and refresh the current dashboard data only after a confirmed modal result in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`

**Checkpoint**: All card actions can target a selected turn without looking it up by plate.

---

## Phase 3: User Story 1 - Consultar vehículos y sus acciones (Priority: P1)

**Goal**: Show the currently listed vehicles as identifiable cards with the six requested actions.

**Independent Test**: Load multiple isolated turn records, including two with the same plate; verify their details and all six action callbacks remain bound to the correct turn.

- [x] T003 [P] [US1] Create a reusable vehicle card with the requested entry fields and six action controls in `..\CarWash\Presentacion\Principal\VehiculoCard.cs` and `..\CarWash\Presentacion\Principal\VehiculoCard.Designer.cs`
- [x] T004 [US1] Render and populate cards from the existing dashboard query while preserving its record scope, refresh, empty, loading, error, and scrolling behavior in `..\CarWash\Presentacion\Principal\FrmDashboard.cs` and `..\CarWash\Presentacion\Principal\FrmDashboard.Designer.cs`
- [x] T005 [US1] Validate card contents, scrolling, six visible non-overlapping actions, duplicate-plate identity, and action-to-turn association using the US1 scenarios in `specs/011-acciones-dashboard-escritorio/quickstart.md`

**Checkpoint**: The dashboard shows all current records as cards, and each card exposes actions associated with its own turn.

---

## Phase 4: User Story 2 - Gestionar el ingreso, el operario y el pago (Priority: P1)

**Goal**: Edit the selected entry, assign its operator, or open the existing payment flow without creating parallel business logic.

**Independent Test**: From a selected card, save and cancel an entry edit, assign an operator, and open/cancel the existing payment form; verify only confirmed changes appear on the matching card.

- [x] T006 [P] [US2] Add an entry-update modal in `..\CarWash\Presentacion\Operacion\FrmActualizarEntrada.cs` and `..\CarWash\Presentacion\Operacion\FrmActualizarEntrada.Designer.cs` when the existing detail form does not cover the editable turn/service fields; reuse existing validation and persistence and do not create a new turn
- [x] T007 [US2] Connect **Actualizar entrada** to the existing editor or the new modal, pass the selected turn identifier, and refresh the card after confirmed save in `..\CarWash\Presentacion\Principal\VehiculoCard.cs` and `..\CarWash\Presentacion\Principal\FrmDashboard.cs`
- [x] T008 [P] [US2] Route **Salida vehículo** and **Cambiar operario** from the selected card to the existing payment and assignment flows in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`, `..\CarWash\Presentacion\Operacion\FrmGestionDetalleVehiculo.cs`, and `..\CarWash\Presentacion\Operacion\FrmAsignarOperador.cs`
- [x] T009 [US2] Validate entry save/cancel, operator assignment, payment-form routing, and cancellation against the US2 scenarios in `specs/011-acciones-dashboard-escritorio/quickstart.md`; use isolated data and do not register real payments

**Checkpoint**: Editing and assignment refresh only the selected turn after confirmation; payment uses the existing form and rules.

---

## Phase 5: User Story 3 - Imprimir el ticket y contactar al dueño (Priority: P2)

**Goal**: Print the selected entry receipt and prepare incoming/outgoing WhatsApp messages without claiming delivery.

**Independent Test**: For an isolated entry, verify its receipt preview and review both WhatsApp drafts; cancel message actions and confirm no payment or vehicle state changes.

- [x] T010 [P] [US3] Create a review-and-cancel WhatsApp message dialog for the existing incoming-message content and the outgoing “vehicle ready” message in `..\CarWash\Presentacion\Operacion\FrmMensajeWhatsApp.cs` and `..\CarWash\Presentacion\Operacion\FrmMensajeWhatsApp.Designer.cs`; keep drafts transient and require user confirmation
- [x] T011 [P] [US3] Identify and expose the existing entry-ticket print action for the selected turn in `..\CarWash\Presentacion\Operacion\FrmFactura.cs` or its current receipt source; do not substitute a payment invoice if it is not the requested entry ticket
- [x] T012 [US3] Connect **Imprimir ticket**, **Mensaje de ingreso**, and **Mensaje de salida** to their existing/created flows from `..\CarWash\Presentacion\Principal\VehiculoCard.cs` and `..\CarWash\Presentacion\Principal\FrmDashboard.cs`; report an unavailable WhatsApp handler without claiming a send
- [x] T013 [US3] Validate receipt-to-turn association, both message contents, missing contact, cancellation, and external WhatsApp failure using the US3 scenarios in `specs/011-acciones-dashboard-escritorio/quickstart.md`; do not print real paper or send real customer messages

**Checkpoint**: Print and WhatsApp actions use the selected entry; draft preparation is not reported as message delivery.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Complete cross-story validation and record actual evidence.

- [x] T014 Run the x64 desktop build and the complete acceptance scenarios in `specs/011-acciones-dashboard-escritorio/quickstart.md`; record exact commands and outcomes without marking unrun checks successful
- [x] T015 Update `specs/011-acciones-dashboard-escritorio/quickstart.md` with verified build/test evidence, remaining limitations, and the final supported WhatsApp handoff behavior

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: T001 confirms build prerequisites before source changes.
- **Foundational (Phase 2)**: T002 depends on the baseline and blocks the card/action work.
- **User Story 1 (Phase 3)**: Depends on T002; delivers the card dashboard MVP.
- **User Story 2 (Phase 4)**: Depends on the card/action context from US1. The edit-modal work (T006) can start after T002, but its card integration waits for US1.
- **User Story 3 (Phase 5)**: Depends on the card/action context from US1. Its message dialog and receipt-path investigation can proceed independently of each other.
- **Polish (Phase 6)**: Depends on the desired user stories being complete.
- **Dashboard redesign (Phase 14 / US1)**: T025-T027 are sequential because they change the main form host, dashboard layout, and card sizing; T028 validates the completed layout.
- **New-entry modal (Phase 15 / US2)**: Depends on the full-width dashboard from Phase 14. T029 adds the button, T030 adds save/close/refresh behavior, and T031 validates cancel/save.
- **Final validation (Phase 16)**: T032 depends on T025-T031.

### User Story Dependencies

- **US1 (P1)**: Can start after T002; no dependency on another user story.
- **US2 (P1)**: Needs US1's card action controls and selected-turn context.
- **US3 (P2)**: Needs US1's card action controls and selected-turn context. US3's dialog and receipt-source work can run in parallel; the final dashboard wiring is sequential.
- **Dashboard redesign (US1, Phase 14)**: Extends the existing vehicle-card story; does not change action semantics or record scope.
- **New registration (US2, Phase 15)**: Uses the full-width dashboard delivered by Phase 14 and reuses the existing entry form.
- Android is not a dependency: the existing desktop project contains the dashboard and existing payment/operator/printing flows. No mobile payment work is planned.

### Within Each User Story

- Create the card before binding it to dashboard results.
- Implement entry editor and existing action routes before running US2 acceptance.
- Create the message dialog and confirm the receipt-print source before wiring the card actions.
- Complete the story's independent acceptance scenarios before marking its checkpoint done.

### Parallel Opportunities

- After T002, T003 (card component) and T006 (entry-update modal) touch separate files and can be developed in parallel; T006 integration remains gated on US1.
- Within US2, T006 (new modal files) and T008 (existing payment/operator routing) can proceed in parallel after the card action contract is established; T007 and T009 follow.
- Within US3, T010 (new WhatsApp dialog files) and T011 (receipt-print source) can proceed in parallel; T012 integrates them afterward.
- Avoid parallel edits to `FrmDashboard.cs` or `VehiculoCard.cs`.
- No safe parallel tasks are defined in Phases 14-16: the dashboard layout and modal integration share files and require sequential validation.

## Parallel Examples

### User Story 1

No safe parallel implementation tasks are defined within US1: card creation precedes its dashboard binding. Validate only after T004.

### User Story 2

```text
Task: T006 Create the separate entry-update modal in FrmActualizarEntrada.cs and its Designer file
Task: T008 Route the existing payment and operator actions from the dashboard
```

Run these in parallel after the card action contract is established; integrate/update the entry button in T007 afterward.

### User Story 3

```text
Task: T010 Create the WhatsApp review dialog in FrmMensajeWhatsApp.cs and its Designer file
Task: T011 Identify/expose the existing entry-ticket print action in FrmFactura.cs or its current receipt source
```

Run these in parallel after US1; connect them to the card in T012.

## Implementation Strategy

### MVP First

1. Complete T001-T002.
2. Complete US1 (T003-T005) and validate the card dashboard independently.
3. Stop for review: confirm that the card fields and action-to-turn identity match the reference.

### Incremental Delivery

1. Add US2 after the card MVP; validate edit, operator, and existing payment routing.
2. Add US3; validate the entry receipt and manual WhatsApp drafts.
3. Run T014-T015 and report any unavailable Windows WhatsApp handler or test harness explicitly.
4. Complete Phases 14-15 to move registration behind the top button and give the vehicle-card grid the full dashboard area; run T032 before accepting the redesign.
5. For US4, test API persistence and guards first, then wire cancellation, the operator-gated exit action, and history into the dashboard before running T044-T045.

### Completion Criteria

- All tasks use the required checkbox, sequential ID, optional `[P]`, story label for story phases, and an exact file/document path.
- Story validation tasks use isolated data and avoid real payments, customer messaging, and unauthorized printing.

## Phase 7: Convergence

**Purpose**: Satisfy the repository's verification requirement with regression coverage for the modified behavior.

- [x] T016 CRITICAL Add focused automated regression coverage for selected-turn binding and confirmed/cancelled outcomes across the six dashboard actions, reusing a compatible test harness or establishing the smallest justified test setup, per Constitution III (partial)

## Phase 8: Convergence

**Purpose**: Close the remaining production-integration test and task-metadata gaps.

- [x] T017 CRITICAL Add automated tests through a testable production dispatch seam for all six dashboard actions, selected `IdTurno` routing, and refresh only after accepted results in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`, per Constitution III (partial)
- [x] T018 Update the Tests summary at the top of `specs/011-acciones-dashboard-escritorio/tasks.md` to reflect the `CarWash.ActionRouting.Tests` runner and distinguish it from pending manual UI acceptance, per plan: Testing (partial)

## Phase 9: Convergence

**Purpose**: Unblock safe acceptance validation.

- [x] T019 Provision isolated non-production turn/service/operator fixtures and a test printer, and document a safe WhatsApp-link test method so T005, T009, T013, and T014 can be completed without production data or external side effects, per SC-001–SC-004 and Constitution IV (partial)

## Phase 10: Convergence

**Purpose**: Complete the isolated UI acceptance validation.

- [x] T020 Run the manual acceptance scenarios tracked by T005, T009, T013, and T014 using the local mock harness; first ensure the test login and UI activity are attributable, then record exact outcomes and remaining blockers in `specs/011-acciones-dashboard-escritorio/quickstart.md`, per SC-001–SC-004 and Constitution III (partial)

## Phase 11: Convergence

**Purpose**: Close test-harness encoding and offline WhatsApp failure-validation gaps.

- [x] T021 Read `fixtures.json` explicitly as UTF-8 in `..\CarWash\TestSupport\DashboardAcceptance\MockApi.ps1` and verify accented fixture values render correctly in the dashboard, per FR-002 / US1-AC1 (partial)
- [x] T022 Add a replaceable WhatsApp URL launcher in `..\CarWash\Presentacion\Operacion\FrmMensajeWhatsApp.cs` and an offline test that verifies launch failure is reported without invoking an external application, per FR-012 / US3-AC4 (partial)

## Phase 12: Convergence

**Purpose**: Verify the specified desktop usability threshold.

- [x] T023 Conduct and record a one-user desktop acceptance test measuring whether the participant completes a requested card action without help in under 30 seconds, per SC-005 (missing)

## Phase 13: Convergence

**Purpose**: Keep vehicle data visually separate from card actions.

- [x] T024 Increase the vehicle-card data region so the value and all six action buttons remain fully visible without overlap; rebuild x64 and verify the rendered card, per FR-014 / US1-AC4 (partial)

## Phase 14: User Story 1 - Dashboard de vehículos a ancho completo (Priority: P1)

**Goal**: Dedicate the desktop content area to the vehicle-card dashboard, retain the white summary indicators, remove yellow operator tiles, and adapt the card grid to the available window size.

**Independent Test**: Open the dashboard at desktop width and resize it; verify the registration form is not embedded, the operator tiles are absent, all three white indicators remain, and vehicle cards expand into multiple columns without clipping.

- [x] T025 [US1] Stop embedding `FrmIngresoVehiculo` in the left split panel and show `FrmDashboard` across the full content area in `..\CarWash\Presentacion\Principal\FrmPrincipal.cs`
- [x] T026 [US1] Remove the yellow operator-card rendering while retaining the white summary indicators, and reflow search/status/cards so the vehicle list fills available height in `..\CarWash\Presentacion\Principal\FrmDashboard.cs` and `..\CarWash\Presentacion\Principal\FrmDashboard.Designer.cs`
- [x] T027 [US1] Make vehicle-card widths and three-column action buttons adapt to the dashboard viewport while preserving readable labels and the minimum card width in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`, `..\CarWash\Presentacion\Principal\VehiculoCard.cs`, and `..\CarWash\Presentacion\Principal\VehiculoCard.Designer.cs`
- [x] T028 [US1] Validate full-width layout, retained summaries, removed operator tiles, adaptive columns, and all six card actions at desktop and narrow window sizes; record evidence in `specs/011-acciones-dashboard-escritorio/quickstart.md`

## Phase 15: User Story 2 - Nuevo ingreso desde el dashboard (Priority: P1)

**Goal**: Open the existing vehicle-entry form from a top-level dashboard button and return to the refreshed vehicle cards after a successful save.

**Independent Test**: Cancel a new-entry modal and confirm no vehicle is added; save a synthetic entry and confirm the modal closes and its card appears, without changing the existing registration validation or print behavior.

- [x] T029 [US2] Add a top-level **Nuevo registro** button that opens the existing `FrmIngresoVehiculo` as a modal from `..\CarWash\Presentacion\Principal\FrmDashboard.cs` and `..\CarWash\Presentacion\Principal\FrmDashboard.Designer.cs`
- [x] T030 [US2] Add opt-in modal behavior so cancellation closes with `DialogResult.Cancel`, a successful ingreso closes with `DialogResult.OK`, and existing non-modal callers keep their current behavior in `..\CarWash\Presentacion\Operacion\FrmIngresoVehiculo.cs`; refresh the dashboard only after OK in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`
- [x] T031 [US2] Validate modal cancel/save with the local synthetic harness and record that cancellation creates no entry and a saved entry appears as a card in `specs/011-acciones-dashboard-escritorio/quickstart.md`

## Phase 16: Polish & Cross-Cutting Concerns

**Purpose**: Verify the dashboard redesign without regressing existing vehicle actions.

- [x] T032 Run the x64 Debug build, all 296 action-routing checks, and the updated dashboard acceptance scenarios; record exact outcomes and remaining limitations in `specs/011-acciones-dashboard-escritorio/quickstart.md`

## Phase 17: User Story 1 - Fichas verticales y angostas (Priority: P1)

**Goal**: Match the initial reference with narrow portrait vehicle cards and all seven current actions stacked at full width.

**Independent Test**: At desktop width, verify four portrait cards fit in a row when space permits, all seven actions are vertically stacked and readable, and narrower windows reduce the number of columns without clipping.

- [x] T033 [US1] Change vehicle card sizing and action controls to portrait layout with all seven current actions as full-width stacked buttons; keep long vehicle details visible in `..\CarWash\Presentacion\Principal\VehiculoCard.Designer.cs` and `..\CarWash\Presentacion\Principal\VehiculoCard.cs`
- [x] T034 [US1] Recalculate the responsive vehicle grid using a 280 px minimum card width so four columns fit when the dashboard has enough space in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`
- [x] T035 [US1] Run the x64 Debug build and all 296 action-routing checks; record exact outcomes in `specs/011-acciones-dashboard-escritorio/quickstart.md`
- [X] T036 [US1] Validate portrait cards, four-column desktop layout, all seven stacked actions, and three-column narrow-window reflow with the isolated harness; record visual evidence in `specs/011-acciones-dashboard-escritorio/quickstart.md`

## Phase 18: Diseño anterior de cancelación individual (supersedido por Phase 19)

**Goal**: Registro histórico de la implementación individual anterior. La aclaración del usuario reemplaza el alcance de cancelación por servicio con cancelación de turno completo en Phase 19.

**Independent Test**: Superseded. La aceptación vigente es T047-T053; los resultados anteriores de cancelación individual no demuestran el nuevo comportamiento.

- [X] T037 [US4] Add focused API regression tests for single-service cancellation, payment and last-active-service guards, recalculated pending values, no cash mutations, duplicate attempts, history totals/paging, and removals through `ActualizarEnProceso` in `..\CarWashApi.Tests\TurnoServicioCancellationTests.cs`
- [X] T038 [US4] Add the `ServicioCancelacion` entity with service/turn snapshots, DbSet/configuration, and additive SQLite SQL migration in `..\CarWashApi\Modelos\ServicioCancelacion.cs`, `..\CarWashApi\Context\AppDbContext.cs`, and `..\CarWashApi\Migrations\`
- [X] T039 [US4] Change `DELETE /api/TurnoServicios/{id}` to an atomic logical cancellation using the `long` relation ID, turn-level payment and last-active-service guards, existing pending-value/commission recalculation, and one audit event; add paginated `GET /api/TurnoServicios/Cancelaciones` in `..\CarWashApi\Controllers\TurnoServiciosController.cs`
- [X] T040 [US4] Apply the same payment guard and one-event-per-removed-service audit to `PUT /api/Turnos/{id}/EnProceso` in `..\CarWashApi\Controllers\TurnosController.cs`; preserve its existing `CajaLegacyWrite` HTTP block
- [X] T041 [US4] Include the turn-service relation ID in the existing active-services-by-turn projection and DTO so the cancellation selector targets the exact relation in `..\CarWashApi\Controllers\ServiciosController.cs`, `..\CarWashApi\DTOs\ServicioListaDTO.cs`, and `..\CarWash\DTOs\ServicioListaDTO.cs`
- [X] T042 [US4] Add `FrmCancelarServicio` for selection/confirmation, connect **Cancelar servicio** to the card, pass the relation ID, refresh after success, and keep **Salida vehículo** disabled unless `idOperario` is valid in `..\CarWash\Presentacion\Operacion\FrmCancelarServicio.cs`, `..\CarWash\Presentacion\Operacion\FrmCancelarServicio.Designer.cs`, `..\CarWash\Presentacion\Principal\VehiculoCard.cs`, `..\CarWash\Presentacion\Principal\VehiculoCard.Designer.cs`, and `..\CarWash\Presentacion\Principal\FrmDashboard.cs`
- [X] T043 [US4] Show the API's accumulated cancellation count on the dashboard and add `FrmHistorialCancelaciones` with paginated service, turn, and local date/time in `..\CarWash\Presentacion\Principal\FrmDashboard.cs`, `..\CarWash\Presentacion\Principal\FrmDashboard.Designer.cs`, `..\CarWash\Presentacion\Operacion\FrmHistorialCancelaciones.cs`, and `..\CarWash\Presentacion\Operacion\FrmHistorialCancelaciones.Designer.cs`
- [X] T044 [US4] Complete manual desktop acceptance with isolated data: the user confirmed successful cancellation and updated history for turn 104, and the mock log recorded no cash write; record evidence in `specs/011-acciones-dashboard-escritorio/quickstart.md`
- [X] T045 [US4] Run focused `Carwash.API.Tests`, the complete action-routing runner, and the x64 Debug desktop build; record results and any environment blockers in `specs/011-acciones-dashboard-escritorio/quickstart.md`

### Phase 18 dependencies

- T037 defines regression expectations before the API behavior is implemented.
- T038 supplies persistence required by T039 and T040.
- T039 and T040 depend on T037-T038 and must both pass before desktop cancellation is wired.
- T041 depends on the API's exact relation identifier and precedes the desktop selector in T042.
- T042 and T043 depend on the API contracts from T039-T041; they touch separate UI areas but share `FrmDashboard.cs`, so integrate sequentially.
- T044 depends on all functional work; T045 is the final cross-project verification.

## Phase 19: Cancelar el turno completo desde su tarjeta

**Goal**: Replace service-level cancellation with one audited turn cancellation. All service links become inactive, the card leaves the active dashboard, payments/cash stay unchanged, and the remaining balance is waived. El filtro actual `Estado=false` del dashboard no cambia ni se agrega una vista de turnos completados.

- [X] T046 Update spec, plan, research, data model, UI/API contracts, tasks, and quickstart for the clarified turn-level behavior and payment/waiver rules.
- [X] T047 Add API regression tests for full-turn cancellation, paid turns, unchanged turn/payment/cash data, one audit event, removal from active lists, and duplicate protection; the focused four-test class passes.
- [X] T048 Add the turn-level cancellation event model, DbSet, unique turn constraint, and additive SQLite migration; retain service-removal audit events from entry editing separately.
- [X] T049 Change the existing cancellation operation to cancel the complete owning turn atomically, record the waived balance without changing turn payments/cash, and prevent canceled turns from reappearing or receiving further payments.
- [X] T050 Replace the service selector with a whole-turn confirmation; rename the card action to **Cancelar turno**, refresh the card/list/metrics after success, and show turn-level history.
- [X] T051 Update the local mock for turn-level history, multi-service cancellation, removal from active lists, and no cash writes; validate the PowerShell parser.
- [X] T052 Run focused API tests (4 passed), desktop action-routing checks (345 passed), and the x64 Debug build with MSBuild (succeeded).
- [X] T053 Complete manual mock acceptance: turn 104 disappeared from the dashboard, the history showed its observation and both services, and the mock recorded `synthetic-turn-cancelled-no-cash-write` with `services=2;waivedBalance=18000;observationLength=29`.
- [X] T054 Persist a required nonblank cancellation observation in the turn audit and expose it in the paginated history; add API validation coverage.
- [X] T055 Require the observation in the desktop confirmation form and display it in cancellation history.
- [X] T056 Fix the mock contract for relation IDs/history and scalar service snapshots, validate readiness to reject stale listeners, and record observations without logging their content.
- [X] T057 Re-run focused API tests (5 passed), build the desktop x64 Debug project with MSBuild, and verify mock rejection of blank observations, history persistence, service IDs, and privacy-safe event logs.

### Phase 19 dependencies

- T047 defines regression expectations before T048-T049 implement persistence and API behavior.
- T048 precedes T049; T049 precedes the UI changes in T050.
- T051 can proceed after T047 defines the expected mock cases.
- T052 depends on T049-T051.
- T053 depends on T050-T052 and requires a user-run desktop session.

## Phase 20: Mantener métricas coherentes con cancelaciones

**Goal**: No contar en las métricas de proceso turnos que la lista de vehículos ya excluye por cancelación.

- [X] T058 [US1] Excluir turnos con evento de cancelación de `DashboardOperadores` para que no afecten el conteo ni el promedio en `..\CarWashApi\Controllers\TurnosController.cs`; validar compilación de la API y registrar la falta de pruebas API disponibles en quickstart.
