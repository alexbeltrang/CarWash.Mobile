---
description: "Task list for temporary hosting Basic Authentication support"
---

# Tasks: Temporary Hosting Basic Authentication

**Input**: Design documents from `specs/019-smarterasp-basic-testing/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`,
`contracts/api-auth.md`, `quickstart.md`

## Phase 1: Setup

- [ ] T001 Create the focused API contract test project in `D:\WorkGitHub\CarWashApi\tests\Carwash.API.Tests\Carwash.API.Tests.csproj` referencing `Carwash.API.csproj`.

## Phase 2: User Story 1 - Reach the hosted API with optional site credentials (Priority: P1)

**Goal**: Allow test users to enter optional hosting credentials separately
from CarWash credentials and use them only for the primary HTTPS server.

**Independent Test**: Complete an API login with Basic credentials; verify blank
fields add no Basic header, partial fields send no request, and the alternate
origin never receives the credentials.

### Tests for User Story 1

- [ ] T002 [P] [US1] Add MockWebServer tests in `app/src/test/java/com/carwash/mobile/auth/AuthRepositoryTest.kt` for Basic login, blank credentials, and never sending Basic to a backup URL.
- [ ] T003 [P] [US1] Add OkHttp tests in `app/src/test/java/com/carwash/mobile/auth/HostingBasicAuthTest.kt` for Basic header generation, HTTPS enforcement, origin binding, and Bearer-to-session-header transfer.
- [ ] T004 [US1] Add `LoginViewModel` tests in `app/src/test/java/com/carwash/mobile/auth/LoginViewModelTest.kt` for optional/partial credentials and requiring fresh sign-in when a Basic-dependent session is restored without its transient credentials.

- [ ] T005 [US1] Implement transient hosting credential models and a redacted Basic-auth interceptor in `app/src/main/java/com/carwash/mobile/auth/HostingBasicAuth.kt`.
- [ ] T006 [US1] Extend `LoginState`, `LoginViewModel`, and `ApiAuthRepository` in `app/src/main/java/com/carwash/mobile/auth/LoginViewModel.kt` and `app/src/main/java/com/carwash/mobile/auth/AuthRepository.kt` to accept a complete optional pair, reject partial/insecure input, bind credentials to the primary origin, and keep them out of persisted sessions.
- [ ] T007 [US1] Add optional hosting username/password fields and localized validation in `app/src/main/java/com/carwash/mobile/auth/LoginScreen.kt` and `app/src/main/res/values/strings.xml`; keep the form usable on small screens.
- [ ] T008 [US1] Apply the optional Basic interceptor to the connection probe in `app/src/main/java/com/carwash/mobile/ingreso/IngresoRepository.kt` and ensure `app/src/main/java/com/carwash/mobile/ingreso/IngresoViewModel.kt` never sends credentials to a backup origin.

## Phase 3: User Story 2 - Preserve CarWash session authorization behind Basic (Priority: P1)

**Goal**: Let IIS use Basic Authentication while protected CarWash API
operations continue using the API-issued token.

**Independent Test**: Sign in, then call a protected API route; verify the
request carries Basic for IIS and the token in `X-CarWash-Session`, while
requests without site credentials continue using Bearer.

### Tests for User Story 2

- [ ] T009 [US2] Add tests in `D:\WorkGitHub\CarWashApi\tests\Carwash.API.Tests\SessionAuthenticationHandlerTests.cs` for `X-CarWash-Session`, unchanged Bearer behavior, and invalid tokens.

- [ ] T010 [US2] Extend `SessionAuthenticationHandler.TryReadToken` in `D:\WorkGitHub\CarWashApi\Services\SessionAuthenticationHandler.cs` to accept `X-CarWash-Session` without breaking `Authorization: Bearer`.
- [ ] T011 [US2] Update shared and custom API clients in `app/src/main/java/com/carwash/mobile/asignacion/AsignacionRepository.kt`, `app/src/main/java/com/carwash/mobile/ingreso/IngresoRepository.kt`, `app/src/main/java/com/carwash/mobile/empresa/Empresa.kt`, `app/src/main/java/com/carwash/mobile/retiro/RetiroRepository.kt`, `app/src/main/java/com/carwash/mobile/reportes/ReporteVentasRepository.kt`, and `app/src/main/java/com/carwash/mobile/auth/AuthRepository.kt` to send the session token separately when Basic occupies Authorization.

## Phase 4: Polish & Validation

- [ ] T012 [P] Update `specs/019-smarterasp-basic-testing/contracts/api-auth.md`, `specs/019-smarterasp-basic-testing/data-model.md`, and `specs/019-smarterasp-basic-testing/quickstart.md` with the final header and credential-lifecycle behavior.
- [ ] T013 Run Android unit tests, debug assemble, and lint; run API tests and build; record actual results in `specs/019-smarterasp-basic-testing/quickstart.md`.

## Dependencies & Execution Order

- T001 precedes T009 because the API test project must exist before its tests.
- T002-T004 establish failing behavior tests before implementation.
- T005-T008 implement User Story 1.
- T009 precedes T010; T011 also depends on the credentials model from T005.
- T012-T013 follow implementation and test completion.

## Parallel Opportunities

- T002, T003, and T004 affect separate Android test files and may be prepared in parallel.
- T005 can follow T001 while Android tests are prepared.
- T010 and Android work in T011 affect separate repositories, but integration validation must wait until both are complete.

## Implementation Strategy

1. Add focused tests for credential omission, Basic requests, origin isolation,
   transient storage, and the API token-header contract.
2. Implement the optional hosting auth and session-header bridge.
3. Validate each story independently, then run the repository checks listed in
   `quickstart.md`.
