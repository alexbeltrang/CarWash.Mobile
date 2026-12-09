# Tasks: API Installer Build Project

**Input**: Design documents from `specs/018-api-installer-build/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`

**Tests**: Build and temporary integration validation are required by the feature.

## Phase 1: Setup

**Purpose**: Make the supported build workflow discoverable.

- [X] T001 [P] Document the existing installer project, Release command, output directory property, and build prerequisites in `D:\WorkGitHub\CarWash\Installer\README.md`.

## Phase 2: Foundational

**Purpose**: Make output selection available to the existing release pipeline.

- [X] T002 Add the `InstallerOutputDir` MSBuild property to `D:\WorkGitHub\CarWash\Installer\CarWash.Installer.csproj` and pass it to `D:\WorkGitHub\CarWash\Installer\build.ps1`; remove the redundant desktop project reference and preserve `Installer\output` as the default.

## Phase 3: User Story 1 - Generar el instalador API (Priority: P1)

**Goal**: Build the existing installer using one Release action and allow validation output to be isolated.

**Independent Test**: Debug builds successfully without creating a package; Release generates `CarWash-Setup-x64.exe` in the selected output directory.

- [X] T003 [US1] Run Debug and Release builds of `D:\WorkGitHub\CarWash\Installer\CarWash.Installer.csproj`, with Release directed to a separate output path; verify success, artifact presence, and preservation of existing `Installer\output` files.
- [X] T004 [US1] Run `D:\WorkGitHub\CarWash\Installer\test.ps1 -VerifyPayload` and record results in `specs/018-api-installer-build/quickstart.md`.

## Phase 4: User Story 2 - Instalar API sin IIS (Priority: P1)

**Goal**: Retain the API-only setup option using Kestrel without installing or configuring IIS.

**Independent Test**: Verify the API-only component, Kestrel scheduled-task configuration, and temporary installer flow without IIS changes.

- [X] T005 [US2] Validate API-only selection and Kestrel scheduled-task behavior in `D:\WorkGitHub\CarWash\Installer\CarWash.iss`, `D:\WorkGitHub\CarWash\Installer\configure.ps1`, and `D:\WorkGitHub\CarWash\Installer\test.ps1`; document the no-IIS result in `specs/018-api-installer-build/quickstart.md`.

## Phase 5: Polish

**Purpose**: Confirm documentation and repository quality.

- [X] T006 Run `git diff --check` in `D:\WorkGitHub\CarWash` and `D:\WorkGitHub\CarWash.Mobile`; ensure no production database or pre-existing installer output was changed.

## Phase 6: User Story 3 - Generar instalador solo para API (Priority: P1)

**Goal**: Produce a separately named API-only installer while preserving the
combined installer as the default.

**Independent Test**: Build with `InstallerKind=ApiOnly`, verify the package
name and API-only manifest, and test API configuration with desktop disabled.

- [X] T007 [US3] Add the `InstallerKind` MSBuild property and API-only staging/output selection in `D:\WorkGitHub\CarWash\Installer\CarWash.Installer.csproj` and `D:\WorkGitHub\CarWash\Installer\build.ps1`.
- [X] T008 [P] [US3] Condition `D:\WorkGitHub\CarWash\Installer\CarWash.iss` so API-only packages omit desktop components, files, shortcuts, and desktop redistributables.
- [X] T009 [US3] Extend `D:\WorkGitHub\CarWash\Installer\test.ps1` to validate API-only manifest contents and API installation configuration with desktop disabled.
- [X] T010 [US3] Document the API-only command, artifact name, contents, and Windows 10/11 x64 target in `D:\WorkGitHub\CarWash\Installer\README.md` and `specs/018-api-installer-build/quickstart.md`.
- [X] T011 [US3] Build and validate both installer variants in isolated output directories; verify the combined default remains intact and record evidence in `specs/018-api-installer-build/quickstart.md`.

## Phase 7: User Story 4 - Configurar puerto y acceso por Wi-Fi local (Priority: P1)

**Goal**: Configure the API on a selected TCP port and allow access only from
the trusted local Wi-Fi subnet.

**Independent Test**: Select a non-default port and verify its propagation to
Kestrel/task/URL/firewall; verify the Wi-Fi Private command is run only for API
installations and network changes are simulated.

- [X] T012 [US4] Add a validated API port page with default 5197 and propagate `ApiPort` to the scheduled task, port-conflict check, and combined localhost URL in `D:\WorkGitHub\CarWash\Installer\CarWash.iss` and `D:\WorkGitHub\CarWash\Installer\configure.ps1`.
- [X] T013 [US4] Preflight the connected `Wi-Fi` profile and run `Set-NetConnectionProfile` plus the TCP/Private/LocalSubnet firewall rule using the selected port in `D:\WorkGitHub\CarWash\Installer\CarWash.iss` and `D:\WorkGitHub\CarWash\Installer\configure.ps1`.
- [X] T014 [US4] Extend `D:\WorkGitHub\CarWash\Installer\test.ps1` for invalid/custom ports, Wi-Fi profile and firewall parameters, and no network changes when API is not selected.
- [X] T015 [US4] Document the port prompt, Wi-Fi profile side effect, local-subnet scope, and separate desktop connection URL in `D:\WorkGitHub\CarWash\Installer\README.md` and `specs/018-api-installer-build/quickstart.md`.
- [X] T016 [US4] Build and run payload/configuration tests for both `Combined` and `ApiOnly`, verify the existing 5197 default and selected-port path, then record results in `specs/018-api-installer-build/quickstart.md`.

## Phase 8: Uninstall Reliability

**Purpose**: Avoid aborting cleanup when owned scheduled tasks are idle and
preserve actionable diagnostics if cleanup fails.

- [X] T017 Update `D:\WorkGitHub\CarWash\Installer\uninstall.ps1` to stop only
  running owned tasks, retain a failure log, and show its path from
  `D:\WorkGitHub\CarWash\Installer\CarWash.iss`; extend uninstall tests for
  `Running`/`Ready` tasks and logged failures in
  `D:\WorkGitHub\CarWash\Installer\test.ps1`.
- [X] T018 Resolve a missing database path from installation-owned
  `backup-settings.json` before the API configuration fallback in
  `D:\WorkGitHub\CarWash\Installer\uninstall.ps1`; add a test with blank
  installation metadata and an invalid API connection path in
  `D:\WorkGitHub\CarWash\Installer\test.ps1`.

## Dependencies & Execution Order

### Phase Dependencies

- Setup (Phase 1) and Foundational (Phase 2) establish the command and output option.
- User Stories 1 and 2 depend on the existing project and the output-property change.
- User Story 3 depends on the existing package pipeline; its build option and Inno
  setup conditionals can be developed independently after requirements are set.
- User Story 4 depends on the API package variants from User Story 3.
- Polish and cross-variant validation follow all user-story implementations.

### User Story Dependencies

- US1 (P1): Depends on T002; implements and validates the build workflow.
- US2 (P1): Depends on T002; confirms the existing API-only/no-IIS behavior is preserved.
- US3 (P1): Depends on T002; adds the separately generated API-only package.
- US4 (P1): Depends on US3; adds port and Wi-Fi network configuration to both packages.
- US1, US2, and US3 are otherwise independent.

### Parallel Opportunities

- T001 can run in parallel with T002 because documentation and build project files are separate.
- T003 and T005 may run in parallel after T002; both use isolated validation paths.
- T007 and T008 touch separate files and can be implemented in parallel; T009
  depends on both variants being available.
- T012 and T013 are sequential because the network rule consumes the validated
  port selected in T012; T014 and T015 depend on the implementation.
- T017 depends on the existing uninstall validation in T009 and is verified
  with isolated fixtures rather than an actual machine installation.

## Implementation Strategy

Deliver the build workflow first by reusing the existing integrated project,
then generate and validate the separate API-only package. Add configurable
network settings with mocked test doubles; use temporary output directories
so existing installer deliverables and real network profiles remain untouched.
