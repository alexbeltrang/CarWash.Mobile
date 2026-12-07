# Implementation Plan: API Installer Build Project

**Branch**: `018-api-installer-build` | **Date**: 2026-12-06 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/018-api-installer-build/spec.md`

## Summary

The existing `Installer/CarWash.Installer.csproj` is already part of
`CarWash.slnx` and invokes the packaging pipeline on Release. Reuse it rather
than creating a duplicate project. Preserve the existing combined installer as
the default and add an `InstallerKind=ApiOnly` Release variant that packages
only the local API, seeder, schema, and shared setup scripts. Keep the output
directory configurable and retain Kestrel deployment without IIS.
When API is selected, prompt for a TCP port and use it consistently for Kestrel,
the scheduled task, local desktop URL, and a Private/LocalSubnet firewall rule.
At API configuration, set the connected `Wi-Fi` interface profile to Private.

## Technical Context

**Language/Version**: MSBuild project XML, Windows PowerShell 5.1, Inno Setup 6;
the existing API targets .NET 9 and desktop targets .NET Framework 4.8.1.

**Primary Dependencies**: Visual Studio MSBuild, .NET SDK, Inno Setup 6, existing
CarWash API/desktop/mobile repositories and their current publish/package scripts.
API-only staging does not build the desktop or download its redistributables.

**Storage**: Combined installer at `Installer/output/CarWash-Setup-x64.exe`
by default; API-only installer at `Installer/output/CarWash-API-Setup-x64.exe`.
Build staging and prerequisite cache remain under the existing Installer
directory. Either output can be redirected for isolated builds.

**Testing**: `dotnet build` Debug and Release for the installer project, plus
`Installer/test.ps1 -VerifyPayload` using temporary databases and simulated
machine changes. Exercise both `Combined` and `ApiOnly` payloads, custom port
propagation, and the Wi-Fi/firewall commands using test doubles.

**Target Platform**: Windows x64 build host and Windows 10 22H2/Windows 11 x64
installer target.

**Project Type**: Existing packaging project integrated into the desktop solution.

**Performance Goals**: No new runtime performance requirements; build must
complete through the documented single Release action.

**Constraints**: Do not add IIS; do not install the package on the build host;
do not alter production databases/configuration during validation; preserve
Debug as a non-package build; do not overwrite existing output during validation.
When installed, change only the `Wi-Fi` profile to Private and restrict inbound
firewall access to the selected TCP port and `LocalSubnet`.

**Scale/Scope**: One existing CarWash installer project with combined and
API-only packaging variants.

## Constitution Check

PASS: The change is limited to installer build and deployment configuration.
It introduces no application authentication, customer data, or secrets.
Validation uses the existing isolated installer harness and temporary
output/database paths; network settings are mocked rather than changed.

## Project Structure

### Documentation (this feature)

```text
specs/018-api-installer-build/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── checklists/requirements.md
└── tasks.md
```

### Source Code

```text
CarWash.slnx
Installer/
├── CarWash.Installer.csproj
├── build.ps1
├── CarWash.iss
├── configure.ps1
├── test.ps1
└── README.md
CarWash.csproj
../CarWashApi/Carwash.API.csproj
../CarWash.Mobile/installer/seeder/CarWashSeeder.csproj
```

**Structure Decision**: Extend the existing project under `../CarWash/Installer`;
the project is already included by `../CarWash/CarWash.slnx`. Do not create a
second installer project or replace the Inno Setup package design.

## Complexity Tracking

No constitution violations or additional architectural components are required.
