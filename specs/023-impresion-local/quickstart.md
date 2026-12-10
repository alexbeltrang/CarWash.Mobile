# Quickstart: Validar impresión local

## Prerequisites

- .NET 9 SDK.
- Windows 10/11 host for building/running the print agent.
- API and test repositories available at `D:\WorkGitHub\CarWashApi` and `D:\WorkGitHub\CarWashApi.Tests`.
- A temporary SQLite database for automated API tests.
- For manual acceptance only: an administrator-created agent token and a printer installed for the Windows identity that runs the agent.

Do not use the production API or real customer records in automated tests. Do not publish/restart the cloud API as part of this validation.

## Automated validation

From `D:\WorkGitHub\CarWashApi`:

```powershell
dotnet build .\Carwash.API.sln
dotnet test .\Carwash.API.sln --no-build
dotnet publish .\Carwash.PrintAgent\Carwash.PrintAgent.csproj -c Release -r win-x64 --self-contained true
```

The tests must cover:

- agent requests rejected without a valid credential and after revocation;
- a user/admin credential cannot use agent endpoints, and an agent credential cannot use other API routes;
- concurrent claims produce only one claimant for a pending job;
- repeating a claim/report request is idempotent;
- starting a new service session turns old `PROCESSING` jobs into `UNKNOWN`;
- unavailable or ambiguous printing never triggers an automatic second spooler submission;
- receipt snapshot, width, and company branding remain unchanged.

Automated agent tests use a fake printer and make no physical print.

## Local API + fake agent scenario

1. Start the API against a disposable SQLite database with printing queueing enabled.
2. In Swagger, call `POST /api/Auth/login`, authorize with the returned `accessToken`, then create an agent through the administrator-only management endpoint and capture its one-time token in a test secret store. Use the agent token only for `/api/print-agent` routes.
3. Enqueue a known test receipt through the existing API operation.
4. Run the agent against the local API with a fake printer, then assert one `SUBMITTED` result and no second submission after polling/restart.
5. Simulate printer failure and response loss; assert `FAILED` or `UNKNOWN` as appropriate and verify no automatic reprint.
6. Revoke the agent; verify the next agent operation is rejected without returning a receipt.

Expected: existing Android-facing request/response behavior is unchanged; job snapshots stay frozen; the API does not attempt to open a local printer.

## Standalone print-agent installer

1. From `D:\WorkGitHub\CarWash.Mobile`, run `.\installer\build.ps1`. The default API path is the sibling `D:\WorkGitHub\CarWashApi`; use `-ApiPath` if the checkout is elsewhere. The script emits `installer\output\CarWashApi-Setup.exe` and `installer\output\CarWashPrintAgent-Setup.exe`.
2. Obtain an agent token using the administrator-only enrollment route in Swagger. The API returns it once; do not save it in source control, a command-line argument, or a log.
3. Run `CarWashPrintAgent-Setup.exe`. When installation finishes, its included configurator opens. Confirm the HTTPS API URL, select an installed printer or enter its exact name, and paste the one-time token. The token field is masked; settings are stored for the current Windows user and the token is protected with DPAPI `CurrentUser`.
4. Use the configurator's copy buttons for `Get-Printer | Format-Table Name, DriverName, PortName, PrinterStatus -AutoSize`, the HTTPS connectivity test, or the scheduled-task query. The agent runs as the same Windows user at logon and is started once immediately after configuration. No Windows password or inbound firewall rule is required.
5. To reconfigure, open **CarWash Print Agent > Configurar agente** from the Start menu; the existing URL and printer are preloaded, and leaving the token blank preserves its protected credential. To rotate credentials, revoke the old agent through the administrator API and enroll a replacement before pasting the new token.

## Manual printer acceptance

Only after automated validation, install the agent on a Windows test machine and run it under the intended interactive user. Verify the printer is visible to that account and that an explicit test job reaches the spooler once. Confirm the application reports `SUBMITTED` rather than claiming physical paper delivery. Then stop the scheduled task, enqueue a test-only job, start it again, and verify pending work is processed without opening inbound firewall ports.

Production enrollment, cloud deployment, printer installation, and physical acceptance remain operator-controlled activities and are not performed by this guide.

## Combined desktop installer shortcuts

When the `Aplicacion de escritorio` component is selected, the combined
`CarWash-Setup-x64.exe` installer creates shortcuts in the Windows Start menu
and on the desktop. On the final page, leave `Iniciar CarWash ahora para
anclarlo a la barra de tareas` selected to launch the application. Right-click
its running taskbar icon and choose **Anclar a la barra de tareas**. The Start
menu shortcut can also be used to pin it.

Windows requires the user to confirm taskbar pins. The installer therefore
does not silently alter the taskbar layout or apply a device policy.
