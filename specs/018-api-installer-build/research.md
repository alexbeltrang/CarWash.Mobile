# Research: API Installer Build Project

## Decision: Reuse the existing installer project

**Finding**: `../CarWash/Installer/CarWash.Installer.csproj` already belongs to
`CarWash.slnx`. Its Release build invokes `build.ps1`; Debug skips packaging.

**Rationale**: The repository already has the build project the request calls
for. A second project would duplicate the same staging, publishing, and
packaging responsibilities.

**Alternatives considered**: Add another API-only project. Rejected because
the current installer already exposes API-only selection and its pipeline
publishes the local API and database seeder.

The project also referenced the desktop project even though `build.ps1`
already builds it to a staging directory. Removing that duplicate project
reference avoids an extra build into the tracked desktop `bin` folders.

## Decision: Keep the current no-IIS deployment

**Finding**: The installer README and setup scripts configure the API through
Kestrel and the `CarWashApi` scheduled task. They do not create an IIS site or
application pool.

**Rationale**: This preserves the requested local API deployment and avoids
introducing a new host dependency.

**Alternatives considered**: IIS hosting. Rejected because it is not part of
the existing installer behavior and is unnecessary for the selected deployment.

## Decision: Allow an isolated installer output directory

**Finding**: The project currently writes the package to the fixed
`Installer/output/CarWash-Setup-x64.exe` path.

**Rationale**: An MSBuild output-directory property will let developers and
tests generate a package without replacing a previously generated deliverable.
The default path remains unchanged for normal use.

**Alternatives considered**: Change the default output name or add another
installer executable. Rejected because it would alter delivery conventions or
duplicate the package.

## Build prerequisites

The current build script requires Windows PowerShell, Visual Studio/MSBuild,
the .NET SDK, Inno Setup 6, and the sibling CarWash, CarWashApi, and CarWash.Mobile
source trees. It stages the desktop, self-contained API, seeder, empty schema,
and Microsoft redistributables before packaging.

## Decision: Add an API-only package variant to the existing project

**Finding**: The current Inno Setup script can select the API component, but the
generated executable still contains desktop files and desktop prerequisites.

**Decision**: Add `InstallerKind=ApiOnly` to the existing MSBuild project and
packaging script. Keep `Combined` as the default. API-only staging and the
compiled installer omit desktop files, shortcuts, .NET Framework 4.8.1 and
Visual C++ redistributables; the API, seeder, empty schema, and shared
configuration/uninstall scripts remain available.

**Rationale**: The server receives a separately named executable containing
only the API installation path, while existing combined-package builds retain
their established output and behavior.

**Validation**: Verify the API-only payload manifest, exercise the API
configuration with desktop selection disabled, build the separate Inno package,
and confirm the combined default still builds.

## Decision: Make the API port configurable and enable local Wi-Fi access

**Finding**: The launcher already binds Kestrel to `0.0.0.0` using a `-Port`
argument, but the installer hardcodes 5197 in its wizard URL, scheduled task,
port-conflict check, and firewall rule. The firewall rule is limited to Private
networks and `LocalSubnet`.

**Decision**: Prompt for a TCP port when API is selected, defaulting to 5197,
and validate 1-65535. Propagate it to the API task, conflict check, firewall
rule, and localhost URL when desktop and API are installed together. Before
installation, verify a connected interface alias `Wi-Fi` exists. During API
configuration, run `Set-NetConnectionProfile -InterfaceAlias 'Wi-Fi'
-NetworkCategory Private`; create or refresh the `CarWash API LAN` rule for
only the selected port, Private profile, and LocalSubnet.

**Rationale**: This follows the administrator's requested PowerShell command,
avoids opening the API to public networks, and keeps the existing 5197 behavior
as the default. The profile category remains Private after uninstall; the
installer removes its firewall rule but does not reverse a user-approved
network trust setting.

**Validation**: Test invalid ports, a non-default port through all generated
configuration, Wi-Fi profile and firewall invocations, and desktop-only
behavior with test doubles. Do not change the build host's real network profile.
