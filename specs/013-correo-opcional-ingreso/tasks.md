# Tasks: Correo opcional en ingreso móvil

**Input**: Design documents from `specs/013-correo-opcional-ingreso/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/api.md`, `quickstart.md`

## Phase 1: Setup

**Purpose**: Reuse the current Android module and email-notification API; no new dependencies or endpoints.

- [x] T001 Confirm existing email field, validation, notification route, and test seams in `app/src/main/java/com/carwash/mobile/ingreso/`.

## Phase 2: Foundational

**Purpose**: No new shared infrastructure is required. Existing registration safety and asynchronous notification behavior remain in place.

## Phase 3: User Story 1 - Registrar sin correo (Priority: P1) 🎯 MVP

**Goal**: Accept blank/whitespace email and complete a valid vehicle registration without making an email-notification request.

**Independent Test**: Save with email empty and whitespace in unit tests; both registrations succeed and call `notifyEmail` zero times.

### Tests for User Story 1

- [x] T002 [P] [US1] Cover empty, whitespace, and invalid non-empty email validation in `app/src/test/java/com/carwash/mobile/ingreso/IngresoRepositoryTest.kt`.
- [x] T003 [P] [US1] Cover successful registration with blank/whitespace email, no email status, and zero email notification calls in `app/src/test/java/com/carwash/mobile/ingreso/IngresoViewModelTest.kt`.
- [x] T004 [P] [US1] Cover the optional email label and successful no-email form flow in `app/src/androidTest/java/com/carwash/mobile/MainActivityTest.kt`.

### Implementation for User Story 1

- [x] T005 [US1] Make blank or whitespace email optional while retaining format validation for non-empty values in `app/src/main/java/com/carwash/mobile/ingreso/IngresoModels.kt`.
- [x] T006 [US1] Skip email notification and email status state when the successful registration has no email in `app/src/main/java/com/carwash/mobile/ingreso/IngresoViewModel.kt`.
- [x] T007 [US1] Remove the required marker from the email label in `app/src/main/res/values/strings.xml`.

**Checkpoint**: A valid registration succeeds with no email and performs no email-notification call.

## Phase 4: User Story 2 - Enviar correo cuando se proporciona (Priority: P1)

**Goal**: Keep email validation and send one notification after a complete registration when a valid email is provided.

**Independent Test**: Register with a valid email and verify one notification call after all registration writes succeed; partial registration produces none.

### Tests for User Story 2

- [x] T008 [US2] Verify valid email still triggers exactly one asynchronous notification and exposes its result in `app/src/test/java/com/carwash/mobile/ingreso/IngresoViewModelTest.kt`.

### Implementation for User Story 2

- [x] T009 [US2] Preserve email in the existing registration request and notification API contract in `specs/002-ingreso-vehiculo/contracts/api.md` and `specs/013-correo-opcional-ingreso/contracts/api.md`.

**Checkpoint**: A valid provided email receives the existing notification after full registration; no new API route is introduced.

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Verify the two email paths and update the originating mobile-ingress specification.

- [x] T010 Update optional-email requirements and acceptance scenarios in `specs/002-ingreso-vehiculo/spec.md`.
- [x] T011 Run `.\gradlew.bat :app:testDebugUnitTest` and record results.
- [x] T012 Run `.\gradlew.bat :app:assembleDebug :app:lintDebug` and record results.
- [x] T013 Run `.\gradlew.bat :app:connectedDebugAndroidTest` with an available emulator/device and record results or the connection blocker.
- [x] T014 Mark the spec, contract, and tasks with verified results in `specs/013-correo-opcional-ingreso/`.

## Dependencies & Execution Order

### Phase Dependencies

- Setup and Foundational require no changes; existing infrastructure is reused.
- User Story 1 tests (T002-T004) should be written before implementation (T005-T007).
- User Story 2 verification (T008) depends on the conditional behavior from T006.
- Cross-cutting validation (T010-T014) follows implementation.

### User Story Dependencies

- **US1 (P1)**: Independent MVP; makes no-email registration possible without a notification.
- **US2 (P1)**: Reuses the existing email branch and remains independently verifiable with a valid address.

### Parallel Opportunities

- T002, T003, and T004 edit distinct test files and can be prepared independently.
- T005 and T007 edit distinct files; T006 is kept separate because it owns notification sequencing.

## Implementation Strategy

Deliver US1 first by making the field optional and proving that no email request is made when it is absent. Then verify US2 continues sending email for a valid address, followed by unit tests, Android build/lint, and instrumented tests.

## Validation Results

- `:app:testDebugUnitTest`: passed.
- `:app:assembleDebug :app:lintDebug`: passed.
- `ReporteVentasScreenTest` instrumented class: 20 tests passed on the connected phone, including the corrected navigation labels and encrypted-session preference test.
- Full `:app:connectedDebugAndroidTest`: passed on the connected phone; 71 tests reported, zero failures, and one skipped integration test. The no-email UI test explicitly clears the email prepopulated by vehicle lookup and checks the optional label before saving. The earlier WhatsApp phone-correction failure did not recur.
