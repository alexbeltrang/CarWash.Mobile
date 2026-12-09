# Quickstart: API Installer Build Project

## Prerequisites

- Windows x64 build host.
- Visual Studio/MSBuild with .NET Framework 4.8.1 developer pack.
- .NET SDK 9 or later and Inno Setup 6.
- Sibling `CarWash`, `CarWashApi`, and `CarWash.Mobile` source repositories.

See `../../../CarWash/Installer/README.md` for the full prerequisite and deployment
details.

## Build

From the `CarWash` repository root, build without producing the installer:

```powershell
dotnet build .\Installer\CarWash.Installer.csproj -c Debug
```

Generate the existing combined installer in its standard location:

```powershell
dotnet build .\Installer\CarWash.Installer.csproj -c Release
```

Expected output: `Installer\output\CarWash-Setup-x64.exe`. This remains the
default package and includes the selectable desktop/API components.

Generate a separate package containing only the API for a Windows 10/11 x64
server:

```powershell
dotnet build .\Installer\CarWash.Installer.csproj -c Release -p:InstallerKind=ApiOnly
```

Expected output: `Installer\output\CarWash-API-Setup-x64.exe`. The API-only
package excludes the desktop and its .NET Framework/Visual C++ prerequisites.
Both packages configure API hosting with Kestrel and scheduled tasks, not IIS.
Building does not install either package.

When API is selected, the setup asks for a TCP port from 1 to 65535 (default
5197) and propagates it to Kestrel, the startup task and the API firewall rule.
It requires a connected interface with alias `Wi-Fi`, changes that profile to
Private, and limits the inbound rule to the selected port and `LocalSubnet`.
This profile change remains after uninstall; use it only on a trusted Wi-Fi.
For a desktop installed on another machine, enter
`http://<server-ip>:<selected-port>` in the desktop setup.

For isolated validation, direct either generated executable to a temporary path:

```powershell
$output = Join-Path $env:TEMP 'CarWash-Installer-Validation'
dotnet build .\Installer\CarWash.Installer.csproj -c Release "-p:InstallerOutputDir=$output"
```

Use the same output property with `-p:InstallerKind=ApiOnly` to validate the
separate API-only artifact without replacing either standard package.

## Validate

Run the installer payload test from the CarWash repository root:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Installer\test.ps1 -VerifyPayload
```

For the API-only variant, first build it, then run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\Installer\test.ps1 -VerifyPayload -ApiOnly
```

The test uses temporary databases and simulated task/firewall operations. It
does not install the package or modify a production database.

## Validation Executed

- Debug build: `dotnet build .\Installer\CarWash.Installer.csproj -c Debug`
  succeeded with 0 warnings and 0 errors; it did not package the installer.
- Release build: `dotnet build .\Installer\CarWash.Installer.csproj -c Release
  -p:InstallerOutputDir=<separate-output-directory>` succeeded with 0 errors
  and produced `CarWash-Setup-x64.exe`. Existing files in `Installer/output`
  were preserved. The build reported pre-existing warnings in desktop/API code.
- Generated package:
  `Installer/output/api-release-20261206-b33ab67410b54a1e91ec6426b3ac7f50/CarWash-Setup-x64.exe`
  (142,645,770 bytes; SHA256
  `5E841DDCDC5F57309FF38A269E8DFA0E24C629DFC638B6FA41EC739966B4D401`).
- `Installer/test.ps1 -VerifyPayload` passed with temporary databases and
  simulated task/firewall operations. It verifies creation of the initial
  `master` account and successful authentication against the packaged API.
- The setup source offers API-only installation and configures Kestrel through
  the `CarWashApi` scheduled task. No IIS installation was performed.

## API-only Variant Validation

- Debug build completed with 0 warnings and 0 errors; it did not package an
  installer.
- Combined Release build completed with 0 warnings and 0 errors and retained
  the `CarWash-Setup-x64.exe` output name. Its payload tests passed.
- Release build with `InstallerKind=ApiOnly` completed with 0 warnings and 0
  errors and generated `CarWash-API-Setup-x64.exe`. The payload manifest and
  staging checks confirmed desktop files and desktop-only redistributables are
  absent. API setup tests passed for new, empty-existing, and populated
  databases, with tasks and firewall simulated; the packaged API also started
  and authenticated the temporary master account.
- The generated validation artifact is
  `../../../CarWash/Installer/output/api-only-release-ddf98be71f0b43de942b0e7bb087dbd4/CarWash-API-Setup-x64.exe`
  (38,837,050 bytes; SHA256
  `8D7815B81B2D9C1B81514BA1209FF82CA26DCFF264F79C3E51A3E84AAFDD76CD`).
- An unsupported `InstallerKind` was rejected with a nonzero build result.
- No installer was run on a server or production database. Full installation
  and restart validation remain for a clean Windows 10/11 x64 VM.

## Port and Wi-Fi Validation

The installer configuration tests cover valid port bounds, rejection of
non-numeric/out-of-range values, propagation of port 5473 to the scheduled task,
localhost URL and firewall rule, and the Private/LocalSubnet Wi-Fi command.
The disconnected-Wi-Fi case fails preflight, and desktop-only validation neither
queries nor changes the Wi-Fi profile. All network cmdlets are simulated; no
network profile or firewall rule on the build host is changed.

- Debug, combined Release and API-only Release builds succeeded. Both
  `test.ps1 -VerifyPayload` and `test.ps1 -VerifyPayload -ApiOnly` passed,
  including the custom-port, occupied-port, Wi-Fi preflight, and simulated
  firewall cases.
- Updated combined installer:
  `../../../CarWash/Installer/output/port-wifi-release-19f88c81dcef454a99ccffbe067afc82/combined/CarWash-Setup-x64.exe`
  (142,650,147 bytes; SHA256
  `9CAA6F4D994C4CC782B50BD286A1F1DB2FFA970A11C12505CBAD532DF62FBCF8`).
- Updated API-only installer:
  `../../../CarWash/Installer/output/port-wifi-release-19f88c81dcef454a99ccffbe067afc82/api-only/CarWash-API-Setup-x64.exe`
  (38,848,169 bytes; SHA256
  `B8828FC515CF00B7933C17A2D6F4399978C58F183A4BCBB152F070DD029CC55D`).
- The installers were not run on the build host or a production server; the
  real Wi-Fi category change and firewall rule still need validation on the
  target Windows computer.

## Uninstall cleanup validation

- `Installer\test.ps1 -VerifyPayload -ApiOnly` passed. Simulated API and backup
  tasks in `Running` state are stopped before removal; tasks in `Ready` state
  are unregistered without an invalid stop attempt. Foreign tasks and directory
  links still block cleanup, preserve unrelated data, and leave the detailed
  `uninstall.log`.
- Cleanup also passed when `installation.json` had no database path, while
  `backup-settings.json` held the matching installation and valid database
  path; the test API configuration deliberately contained a directory path.
- The API-only Inno Setup source compiled successfully to a temporary output;
  that temporary package was not installed.
- The combined payload test was not rerun because the current staging folder
  contains the API-only payload and no `staging\desktop\CarWash.exe.config`.
