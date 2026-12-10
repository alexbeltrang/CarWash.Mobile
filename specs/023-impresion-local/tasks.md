# Tasks: Impresión local con API en la nube

**Input**: Design documents from `specs/023-impresion-local/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/`

**Tests**: Focused API and agent tests are required for new claim, authorization, idempotency, and recovery behavior. Use a fake printer; never create test records in the production database.

**Organization**: Tasks are grouped by user story and ordered by required dependencies.

## Phase 1: Setup

**Purpose**: Add the solution projects needed to share the print wire format and run a Windows-local worker.

- [x] T001 Create and add `Carwash.Printing.Contracts`, `Carwash.Printing.Windows`, and `Carwash.PrintAgent` projects to `D:\WorkGitHub\CarWashApi\Carwash.API.sln`, with references and target frameworks matching `specs/023-impresion-local/plan.md`.
- [x] T002 Define shared claim/result DTOs and the frozen receipt snapshot reader in `D:\WorkGitHub\CarWashApi\Carwash.Printing.Contracts\PrintJobContracts.cs`.

---

## Phase 2: Foundational

**Purpose**: Establish durable queue state and safe schema evolution before implementing any user story.

- [x] T003 Add the agent record and claim metadata to `D:\WorkGitHub\CarWashApi\Modelos\AgenteImpresion.cs`, `D:\WorkGitHub\CarWashApi\Modelos\ImpresionComprobante.cs`, and `D:\WorkGitHub\CarWashApi\Context\AppDbContext.cs`.
- [x] T004 Add idempotent SQLite schema creation and additive upgrades for agent records and claim columns in `D:\WorkGitHub\CarWashApi\Program.cs` and `D:\WorkGitHub\CarWashApi\Services\PrintAgentSchemaInitializer.cs`; preserve pending jobs and mark legacy `SUBMITTING` jobs `UNKNOWN`, covered by `D:\WorkGitHub\CarWashApi.Tests\PrintAgentSchemaTests.cs`.
- [x] T005 Establish named agent-only authentication and authorization policies in `D:\WorkGitHub\CarWashApi\Program.cs` and the new `D:\WorkGitHub\CarWashApi\Services\PrintAgentAuthenticationHandler.cs`, without granting user-session or administrator policies to agent credentials.

**Checkpoint**: Projects compile, existing queue records remain readable, and agent routes have a dedicated authorization boundary.

---

## Phase 3: User Story 1 - Imprimir desde el local (Priority: P1)

**Goal**: Preserve the Android enqueue flow while an outbound-only Windows agent claims and prints a frozen receipt snapshot locally.

**Independent Test**: With a disposable SQLite API and fake local printer, enqueue one job, run one authorized test agent, and verify one spooler submission, one `SUBMITTED` result, and unchanged receipt snapshot/width.

### Tests for User Story 1

- [x] T006 [P] [US1] Add API tests for atomic single-job claims, stable claim-request replay, empty queue, and unchanged Android-facing enqueue/status behavior in `D:\WorkGitHub\CarWashApi.Tests\PrintAgentQueueTests.cs`.
- [x] T007 [P] [US1] Add agent worker tests with a fake printer for one submission, local printer selection, and preservation of receipt width/snapshot in `D:\WorkGitHub\CarWashApi.Tests\PrintAgentWorkerTests.cs`.

### Implementation for User Story 1

- [x] T008 [US1] Implement session registration, atomic pending-job claim, and idempotent result reporting in `D:\WorkGitHub\CarWashApi\Services\PrintAgentQueueService.cs`.
- [x] T009 [US1] Expose the session, claim, and result routes with agent-only authorization and no-store responses in `D:\WorkGitHub\CarWashApi\Controllers\PrintAgentController.cs`.
- [x] T010 [US1] Keep enqueue and status retrieval on the existing mobile routes, remove host-printer lookup during enqueue, and stop registering the cloud-host worker in `D:\WorkGitHub\CarWashApi\Services\ImpresionComprobantesService.cs` and `D:\WorkGitHub\CarWashApi\Program.cs`.
- [x] T011 [US1] Move the Windows spooler adapter into `D:\WorkGitHub\CarWashApi\Carwash.Printing.Windows\WindowsReceiptPrinter.cs` and reference the shared snapshot contract without making the cloud API depend on a Windows-only target.
- [x] T012 [US1] Implement the outbound HTTPS polling worker, stable claim request IDs, local printer configuration, and bounded offline backoff in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\PrintAgentWorker.cs` and `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\Program.cs`.

**Checkpoint**: An isolated test receipt is claimed and submitted once through the fake local printer; no cloud host printer access or inbound local port is required.

---

## Phase 4: User Story 2 - Autorizar el equipo de impresión (Priority: P1)

**Goal**: Let an administrator provision and revoke a narrowly scoped machine identity, and let the Windows service store its token safely.

**Independent Test**: Create an agent as an administrator, authenticate only against agent routes, verify unrelated routes reject it, then revoke it and verify all subsequent agent requests are rejected without receipt content.

### Tests for User Story 2

- [x] T013 [P] [US2] Add tests for administrator-only enrollment/revocation, one-time token disclosure, token verification, cross-policy denial, and revocation in `D:\WorkGitHub\CarWashApi.Tests\PrintAgentAuthorizationTests.cs`.

### Implementation for User Story 2

- [x] T014 [US2] Implement high-entropy token creation, verifier-only storage, constant-time verification, last-seen tracking, and revocation checks in `D:\WorkGitHub\CarWashApi\Services\PrintAgentCredentialService.cs`.
- [x] T015 [US2] Add administrator-only list/create/revoke operations in `D:\WorkGitHub\CarWashApi\Controllers\PrintAgentsController.cs` using shared request/response records from `D:\WorkGitHub\CarWashApi\Carwash.Printing.Contracts\PrintJobContracts.cs`.
- [x] T016 [US2] Add a one-time local configuration command that protects the agent credential with DPAPI `CurrentUser` in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\AgentCredentialStore.cs` and `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\Program.cs`.

**Checkpoint**: The production provisioning flow uses a dedicated revocable machine token and never stores or logs its plaintext after setup.

---

## Phase 5: User Story 3 - Resolver fallos sin duplicar papel (Priority: P1)

**Goal**: Distinguish spooler acceptance, confirmed failure, and uncertain outcomes; never reprint an ambiguous job automatically.

**Independent Test**: Simulate an agent restart after claim, spooler rejection, lost result response, and revoked credentials; verify pending work is retained and uncertain work is never submitted twice.

### Tests for User Story 3

- [x] T017 [P] [US3] Add API and agent tests for restart reconciliation, `FAILED` versus `UNKNOWN`, idempotent result replay, revoked-agent claims, and no retry after ambiguous spooler submission in `D:\WorkGitHub\CarWashApi.Tests\PrintAgentRecoveryTests.cs`.

### Implementation for User Story 3

- [x] T018 [US3] Mark claims from prior sessions `UNKNOWN` during idempotent session registration and restrict terminal status transitions in `D:\WorkGitHub\CarWashApi\Services\PrintAgentQueueService.cs`.
- [x] T019 [US3] Classify only confirmed pre-submission printer failures as `FAILED`, report ambiguous outcomes as `UNKNOWN`, and prevent automatic spooler retry in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\PrintAgentWorker.cs`.
- [x] T020 [US3] Handle revoked/unauthorized responses by stopping polling and emitting redacted operator diagnostics in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\PrintAgentWorker.cs`.

**Checkpoint**: Agent restart or lost acknowledgement cannot automatically submit the same receipt a second time; `SUBMITTED` is documented as spooler acceptance only.

---

## Phase 6: User Story 4 - Instalar el agente local (Priority: P1)

**Goal**: Install the agent independently, collect only its required settings, discover the local printer, protect the token, and run under the printer-owning Windows user.

**Independent Test**: Build and run the standalone installer on a Windows test machine; complete setup with API URL, agent token, and discovered printer without editing JSON; verify the token is protected for the current user and the scheduled task starts the agent at logon.

- [x] T021 [US4] Create `D:\WorkGitHub\CarWash.Mobile\installer\CarWashPrintAgent.iss` as a standalone Spanish-language installer for the staged agent payload.
- [x] T022 [US4] Add the post-install configurator with HTTPS URL validation, masked one-time token input, and editable printer selection in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent.Setup\SetupForm.cs`.
- [x] T023 [US4] Add installed-printer discovery and copyable printer, HTTPS, and scheduled-task diagnostic commands in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent.Setup\SetupForm.cs`.
- [x] T024 [US4] Save API/printer settings in the current user's profile and protect the one-time token through DPAPI `CurrentUser` in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent.Setup\SetupForm.cs`; load the user settings in `D:\WorkGitHub\CarWashApi\Carwash.PrintAgent\Program.cs`.
- [x] T025 [US4] Add install/uninstall scripts for a logon scheduled task under the configuring Windows user in `D:\WorkGitHub\CarWash.Mobile\installer\install-print-agent.ps1` and `D:\WorkGitHub\CarWash.Mobile\installer\uninstall-print-agent.ps1`.
- [x] T026 [US4] Extend `D:\WorkGitHub\CarWash.Mobile\installer\build.ps1` to publish the self-contained agent and configurator and emit both the existing API installer and separate `CarWashPrintAgent-Setup.exe`.

**Checkpoint**: The print agent installs separately from the API, starts at current-user logon, and reaches the configured cloud API without requiring manual JSON edits or Windows account passwords.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Document local operation and validate the complete feature without deploying to production.

- [x] T027 [P] [US4] Update `D:\WorkGitHub\CarWash.Mobile\specs\023-impresion-local\quickstart.md` with installer workflow, copyable diagnostic commands, and account/token requirements.
- [x] T028 Run `dotnet build .\Carwash.API.sln`, focused `dotnet test`, and Windows agent publish validation from `D:\WorkGitHub\CarWashApi`; record any physical printer acceptance as pending unless actually performed.
- [x] T029 Build both Inno Setup packages from `D:\WorkGitHub\CarWash.Mobile\installer\build.ps1`, compile the updated solution, and verify package contents without installing the agent on the development machine.
- [x] T030 [US4] Load `System.Security`, verify a DPAPI `CurrentUser` round-trip, and preflight a current-user `Interactive` logon task before configuring the PrintAgent in `Installer\configure.ps1`; add regression checks in `Installer\test.ps1`.
- [x] T031 [US4] Add a final-page launch option and supported manual taskbar-pin guidance while retaining desktop and Start menu shortcuts in `C:\Work\CarWash\Installer\CarWash.iss`; update installer documentation and compile the combined package.
- [x] T032 [US4] Fix the PowerShell parse error preventing cleanup in `C:\Work\CarWash\Installer\uninstall.ps1`; add a Windows PowerShell parser regression check, rerun uninstall fixtures, and rebuild the combined installer.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on Setup; blocks all user stories.
- **User Story 1**: Depends on the shared queue schema and agent-only policy foundation. A test credential fixture allows isolated testing before production enrollment is implemented.
- **User Story 2**: Depends on the agent authentication boundary; enables production provisioning for User Story 1.
- **User Story 3**: Depends on the claim/report state machine from User Story 1 and the credential lifecycle from User Story 2.
- **User Story 4**: Depends on the working agent and the revocable credential flow from User Story 2.
- **Polish**: Depends on all four stories.

### User Story Dependencies

```text
Setup -> Foundational -> US1 (local queue/printing)
                       -> US2 (agent provisioning/revocation)
US1 + US2 -> US3 (uncertain outcomes and restart/revocation handling)
US1 + US2 + US3 -> US4 (standalone setup)
US1 + US2 + US3 + US4 -> Polish
```

### Parallel Opportunities

- T006 and T007 can be written in parallel because they touch separate test files.
- After the foundational checkpoint, API queue tests/implementation and agent fake-printer tests/implementation can proceed in parallel where file ownership is separate.
- T013 authorization tests can be prepared independently from the worker implementation after the dedicated policy exists.
- T017 recovery tests can be developed independently of docs, but implementation depends on US1/US2 completion.

## Implementation Strategy

1. Complete setup and durable queue/auth foundations.
2. Deliver US1 with fake-printer end-to-end coverage; do not deploy.
3. Add US2 enrollment and revocation, then validate the installation flow.
4. Add US3 recovery and no-duplicate behavior; run automated tests.
5. Add US4 as a separate installer and current-user logon task; validate package generation without installing it on the production machine.
6. Update docs and publish the agent locally for operator-controlled installation. Production cloud publishing and physical printer acceptance remain outside this task.

## Format Validation

All implementation tasks follow the checklist format and include a file path; user-story tasks use `[US1]` through `[US4]`. Completed tasks are checked; tasks T006, T007, T013, T017, and T027 are marked parallelizable.

## Validation Results

- `dotnet build D:\WorkGitHub\CarWashApi\Carwash.API.sln`: passed with 71 warnings and 0 errors; no warnings were reported from the new configurator.
- Focused agent and invoice-queue tests: 8 passed.
- Full API test suite: 27 failed and 596 passed; remaining failures are outside printing (cash-register/financial mapping and fixture floating-point assertions). All printing-related tests passed. No physical printer test or cloud deployment was performed.
- Windows self-contained agent publish (`win-x64`): passed.
- `installer\build.ps1`: generated `CarWashApi-Setup.exe` and `CarWashPrintAgent-Setup.exe`; Inno Setup output confirms the configurator and install/uninstall scripts are included. Both PowerShell scripts parse successfully.
- Desktop installer PrintAgent validation, DPAPI `CurrentUser` round-trip, and current-user `Interactive` logon-task construction passed in Windows PowerShell 5.1. The full `Installer\test.ps1 -VerifyPayload` run stops at its cleanup assertion in `Installer\test.ps1`; that failure is separate from these PrintAgent checks.
- Combined desktop installer build passed in a fresh temporary directory; the verified binary is `C:\Work\CarWash\Installer\output\CarWash-Setup-x64-PrintAgent-Fix.exe`. Earlier compile attempts hit Inno Setup resource update error 110 while an installer was open.
- The new installer was not run on the development machine; scheduled-task behavior and physical printer acceptance remain to be verified on the target Windows account/device.
- T031: Inno Setup 6.7.3 compiled the combined installer successfully (exit code 0) as `C:\Work\CarWash\Installer\output\CarWash-Setup-x64-1.1.2.exe`; `git diff --check` passed in both repositories. The installer was not run, and taskbar pinning remains an explicit user action.
- T032: The installed 1.1.1 `uninstall.ps1` matched the source and failed PowerShell parsing at the nested process-selection condition before `Start-Transcript`; this explains the missing `uninstall.log` and why cleanup had not started. The corrected script passed its Windows PowerShell parser regression, `Installer\test.ps1`, and `Installer\test.ps1 -VerifyPayload`, including cleanup fixtures. Inno Setup 6.7.3 compiled `C:\Work\CarWash\Installer\output\CarWash-Setup-x64-1.1.3.exe` successfully; the user's registered installation was not modified or uninstalled.
