# Data Model: API Installer Build Project

This feature adds no application or persistent domain data.

The build produces one of two installer artifacts from the existing project:

- `Combined` (default): `../CarWash/Installer/output/CarWash-Setup-x64.exe`.
- `ApiOnly`: `../CarWash/Installer/output/CarWash-API-Setup-x64.exe`.

Callers may select another output directory for isolated builds. Build staging
and cache are existing packaging inputs, not application data. The API-only
manifest describes only API files, the seeder, empty schema, and shared setup
scripts; it excludes desktop files and desktop-only redistributables.

The temporary installer selection now includes `ApiPort` (integer, 1-65535,
default 5197). The selected value configures Kestrel, the startup task, the
firewall rule, and the localhost API URL for a combined desktop/API install.
It is not a credential or a new persistent business entity.
