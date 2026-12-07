# Quickstart: Administración de usuarios y perfiles

## Prerequisites

- API and desktop projects checked out at `D:\WorkGitHub\CarWashApi` and
  `D:\WorkGitHub\CarWash`.
- API configured for its existing SQLite database.
- A valid administrator account and session.

## Automated validation

Run the focused user-administration API tests:

```powershell
dotnet test D:\WorkGitHub\CarWashApi.Tests\Carwash.API.Tests.csproj --filter "FullyQualifiedName~UsuariosAdministracionTests|FullyQualifiedName~UsuariosAdministracionStatusTests" -p:DefaultItemExcludesInProjectFolder=RetiroVehiculosTests.cs
```

The unrelated `RetiroVehiculosTests.cs` currently contains a syntax error, so
the command above excludes only that file while compiling the test project.
The focused tests passed: 4 passed, 0 failed. The complete test suite remains
blocked until that separate file is corrected.

Build the API (verified: 0 warnings, 0 errors):

```powershell
dotnet build D:\WorkGitHub\CarWashApi\Carwash.API.csproj --no-restore
```

Build the Windows desktop application from PowerShell after closing any running
instance (the normal output executable cannot be overwritten while it is open):

```powershell
dotnet build D:\WorkGitHub\CarWash\CarWash.csproj
```

After the splitter adjustment, compilation succeeded with 0 errors. The normal
output copy was blocked because `CarWash.exe` was still running; building the
same project to a temporary output directory succeeded:

```powershell
dotnet build D:\WorkGitHub\CarWash\CarWash.csproj --no-restore --verbosity quiet -p:OutDir=C:\Users\hbeltran\AppData\Local\Temp\CarWashResizeBuild\
```

`git diff --check` passed in the API, desktop, tests, and mobile-specification
repositories.

## Manual end-to-end checks

1. Sign in as an administrator and open **Sistema > Usuarios**.
2. Confirm the list starts at 470 WinForms logical units (scaled for the
   display DPI), then drag the vertical divider to expand and shrink the list
   and editor panels.
3. Confirm active and deactivated accounts are listed with profile names and
   no password values.
4. Create a user with a unique username, required password, and active profile;
   confirm the account appears and can use the existing login.
5. Attempt a duplicate username and confirm the API rejects it without
   changing the saved account.
6. Edit an account with the password blank and confirm its current credential
   still works; then enter a replacement password and confirm only the new one
   works.
7. Deactivate and reactivate an account; confirm the login result follows the
   account status.
8. With only one active administrator remaining, attempt to deactivate it or
   change its profile and confirm the change is rejected.
9. Sign in with a non-administrator session and confirm the API rejects direct
   catalog and mutation requests and the form does not open.
10. Simulate an expired session or unavailable API and confirm the form shows an
   error without a success message.

Tests use isolated SQLite fixtures; do not create synthetic users in the
configured production database.
