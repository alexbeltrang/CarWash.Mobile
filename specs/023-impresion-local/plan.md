# Implementation Plan: Impresión local con API en la nube

**Branch**: `023-impresion-local` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/023-impresion-local/spec.md`

## Summary

Keep the cloud API as the durable queue and preserve the existing Android print-request flow. Replace printing on the API host with a Windows Worker Service that polls over outbound HTTPS, atomically claims one job, submits the frozen receipt snapshot to the locally configured Windows printer, and reports a terminal result. Give the service a dedicated revocable machine credential with access only to its session, claim, and result operations. Extend the existing Inno Setup build to produce a separate print-agent installer that prompts for its configuration and starts under the printer-owning Windows user at logon.

## Technical Context

**Language/Version**: C# / .NET 9; the local service targets `net9.0-windows`.

**Primary Dependencies**: ASP.NET Core, EF Core SQLite, existing xUnit API tests, `Microsoft.Extensions.Hosting.WindowsServices`, Windows printing APIs, Windows Forms configurator, Inno Setup 6, Windows Task Scheduler.

**Storage**: Existing cloud SQLite database and `ImpresionesComprobante` queue; add agent authorization/session data and claim metadata. No receipt content is persisted on the agent.

**Testing**: Existing `Carwash.API.Tests` xUnit suite with temporary SQLite and fake printer; focused API authentication/claim/idempotency tests; agent service tests using a fake printer; Windows build and manual acceptance with an explicitly configured printer.

**Target Platform**: Cloud ASP.NET Core host (Linux or Windows) plus Windows 10/11 local print host; no inbound network listener on the local host.

**Project Type**: Existing API and test solution, extended with shared print contracts, a Windows print-agent worker, and its Windows Forms configurator.

**Performance Goals**: Meet SC-001 under connected test conditions: at least 95% of eligible jobs accepted by the local spooler within 30 seconds. Poll promptly when work exists and back off while offline.

**Constraints**: Preserve the Android request contract and receipt snapshot; only one active claim per job; retry HTTP operations only where idempotent; never automatically retry spooler submission or `UNKNOWN` jobs; do not log credentials or receipt content; the installer must not collect Windows or administrator credentials; store the agent token with DPAPI `CurrentUser`; run the agent at the current user's logon; do not publish or configure the cloud host as part of implementation.

**Scale/Scope**: MVP is one authorized agent for the single configured business. No network printer discovery, multi-site routing, automatic uncertain-job recovery, inbound tunnel, or changes to vehicle intake/payment behavior. The configurator only lists printers already installed for the current Windows user.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Check |
|---|---|
| I. Specification before functionality | PASS — feature spec and requirements checklist exist before implementation. |
| II. Android native and simplicity | PASS — Android remains on the existing API request flow; new .NET components are limited to the approved cloud/local printing boundary. |
| III. Verifiable quality | PASS — add focused API/agent tests and run the relevant .NET build/test commands; report physical printer validation separately. |
| IV. Privacy and security | PASS — dedicated revocable agent credential, outbound HTTPS only, no secrets or receipt bodies in logs, and no receipt persistence on the agent. |
| V. Accessible mobile experience | PASS — no new mobile screen or visible text is introduced. |

No constitution violations are proposed.

## Project Structure

### Documentation (this feature)

```text
specs/023-impresion-local/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── print-agent-api.md
└── tasks.md                 # generated in Phase 2
```

### Source Code

```text
D:\WorkGitHub\CarWashApi\
├── Carwash.API.csproj
├── Carwash.API.sln
├── Carwash.Printing.Contracts\       # wire DTOs and snapshot contract
├── Carwash.Printing.Windows\         # local Windows spooler adapter
├── Controllers\                      # agent-only and admin management endpoints
├── Services\                         # queue claim/result and credential services
├── Carwash.PrintAgent\               # self-contained Windows worker
└── Carwash.PrintAgent.Setup\         # Windows Forms configuration wizard

D:\WorkGitHub\CarWash.Mobile\installer\
├── CarWashApi.iss                    # existing API installer
├── CarWashPrintAgent.iss             # separate print-agent installer
├── install-print-agent.ps1           # current-user logon task
├── uninstall-print-agent.ps1         # task and local credential cleanup
└── build.ps1                         # builds and emits both installers

D:\WorkGitHub\CarWashApi.Tests\
└── ImpresionComprobantesTests.cs     # API contract, auth, concurrency and recovery tests

D:\WorkGitHub\CarWash.Mobile\
└── specs\023-impresion-local\        # contract, data model, plan and validation guide
```

**Structure Decision**: Keep the user-facing Android app unchanged. Implement the cloud queue and credential controls in the existing API, and add contracts, Windows printing, and the local worker to its solution. Keep the existing API installer independent; the installer build also emits a separate agent installer. The agent installer prompts for cloud API URL, one-time agent token, and installed printer, provides copyable discovery/diagnostic commands, and schedules the agent under the current Windows user at logon.

## Design Overview

- The mobile client continues to enqueue and poll the existing receipt job; the cloud host never needs a route into the establishment network.
- Admin-authenticated API operations create and revoke agent records. The creation response discloses a high-entropy agent token once; only its verifier is stored by the API.
- Agent-only endpoints use a dedicated authentication scheme and policy, separate from user sessions and the administrator policy.
- An agent session-start call marks claims left by an earlier session `UNKNOWN`. A stable claim-request ID makes a retried claim return the same job rather than claiming another.
- The database performs the pending-to-processing transition atomically. The report endpoint is idempotent and only accepts a result for the matching agent/session/claim.
- The agent uses outbound HTTPS, a local configured printer, and a short polling interval with backoff during API failure. It does not retry the physical spooler operation after an ambiguous outcome.
- The local printer adapter reports spooler acceptance as `SUBMITTED`, not physical paper delivery.
- Retain the current receipt layout and frozen snapshot format. Extract only the transport/snapshot contract needed by both API and agent; do not make the API depend on a Windows-only target.
- The standalone agent installer launches a Windows Forms configurator after copying its files. The user can select an installed Windows printer or enter its name, and copy printer and HTTPS diagnostic commands. The configurator stores settings under the current user's local application data and protects the one-time token with DPAPI `CurrentUser`. A logon scheduled task avoids collecting or storing the Windows account password.
- The combined desktop installer creates Start menu and desktop shortcuts, offers to launch the desktop app at completion, and guides the user through pinning it to the taskbar. It does not force taskbar pins through Windows policy or unsupported shell changes.

## Complexity Tracking

No constitution violations requiring justification.
