# Quickstart: Temporary Hosting Basic Authentication

## Automated validation

From `D:\WorkGitHub\CarWash.Mobile`:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

From `D:\WorkGitHub\CarWashApi`:

```powershell
dotnet test .\tests\Carwash.API.Tests\Carwash.API.Tests.csproj
dotnet build .\Carwash.API.csproj
```

## Validation results

- The temporary implementation was subsequently reverted while awaiting
  SmarterASP confirmation. The results below describe the pre-revert build and
  must be rerun if this feature is resumed.
- Android unit tests: passed with `.\gradlew.bat :app:testDebugUnitTest`.
- Android debug build and lint: passed with
  `.\gradlew.bat :app:assembleDebug :app:lintDebug`.
- API contract tests: 5 passed with
  `dotnet test .\tests\Carwash.API.Tests\Carwash.API.Tests.csproj`.
- API build: passed with `dotnet build .\Carwash.API.csproj`.
- Connected Android instrumentation tests were attempted, but Android
  cancelled installation with `INSTALL_FAILED_USER_RESTRICTED`; no
  instrumentation tests ran. Retry after enabling app installation on the
  connected device.

## Manual test

1. Use an HTTPS API base URL without `/swagger` and without credentials in the
   URL.
2. Enter both optional hosting Basic fields and the separate CarWash account
   credentials. Leave both hosting fields blank to use the normal API mode.
3. Sign in, load a catalog, and perform a protected read operation. Confirm
   that the host challenge is passed and the API accepts the CarWash session.
4. Confirm a partial Basic pair is rejected before a request and Basic
   credentials are not sent to an alternate origin.
5. Close and restart the app. A session that used Basic must require a fresh
   sign-in because the hosting password is not persisted.
6. Enter both site fields blank and verify existing Bearer-only behavior.

Do not use production hosting credentials for this temporary test mode and do
not capture or share request headers containing Authorization.
