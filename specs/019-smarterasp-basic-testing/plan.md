# Implementation Plan: Temporary Hosting Basic Authentication

**Branch**: `019-smarterasp-basic-testing` | **Date**: 2026-12-06 | **Spec**: [spec.md](./spec.md)

## Summary

Add optional, runtime-only HTTP Basic credentials to the mobile login flow for
testing the SmarterASP site. When present, send Basic only to the configured
primary HTTPS origin. Since Basic and the API's existing Bearer token share the
`Authorization` header, carry the CarWash token in `X-CarWash-Session` for these
requests and let the API accept that header as an alternate token source. Blank
site fields preserve the current Bearer behavior.

## Technical Context

**Language/Version**: Kotlin/JVM 17 for Android; C#/.NET 9 for the API
**Primary Dependencies**: Jetpack Compose, Retrofit, OkHttp, Gson; ASP.NET Core,
  EF Core SQLite
**Storage**: Hosting credentials remain in memory only. Existing encrypted
  session persistence records a non-secret flag so a session requiring
  unpersisted hosting credentials is discarded after process restart.
**Testing**: Android JUnit and MockWebServer; API handler contract test plus
  `dotnet build`
**Target Platform**: Android API 26+; existing ASP.NET Core API hosted on IIS
**Project Type**: Android application plus existing API
**Performance Goals**: No additional network round trips; attach credentials
  within the existing request pipeline.
**Constraints**: Never send Basic over HTTP, to an alternate origin, or when
  fields are blank. Do not persist or log the hosting password. Preserve
  standard Bearer authorization when hosting credentials are not supplied.
  No new runtime dependency is needed.
**Scale/Scope**: Login screen and all API clients used by the app; the API
  session authentication handler accepts one additional header.

## Constitution Check

*GATE: PASS.*

- I. Specification before functionality: PASS; requirements and acceptance
  scenarios are recorded in this feature's `spec.md`.
- II. Android native and simplicity: PASS; existing Compose/Retrofit/OkHttp
  patterns are reused; no runtime dependency is added.
- III. Verifiable quality: PASS; add focused Android request/session tests and
  an API token-header contract test; run build and lint.
- IV. Privacy and security: PASS with explicit testing-only scope. Hosting
  credentials are optional, HTTPS-only, origin-bound, memory-only, and never
  placed in URLs or logs. A restarted session that depended on them is cleared.
- V. Accessible mobile UX: PASS; all new visible labels and errors use Android
  string resources, and the login form remains scrollable on small screens.

## Project Structure

```text
specs/019-smarterasp-basic-testing/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── contracts/
│   └── api-auth.md
├── quickstart.md
└── tasks.md

CarWash.Mobile/
├── app/src/main/java/com/carwash/mobile/auth/
├── app/src/main/java/com/carwash/mobile/asignacion/AsignacionRepository.kt
├── app/src/main/java/com/carwash/mobile/ingreso/
├── app/src/main/java/com/carwash/mobile/reportes/ReporteVentasRepository.kt
├── app/src/main/res/values/strings.xml
└── app/src/test/

CarWashApi/
├── Services/SessionAuthenticationHandler.cs
└── tests/Carwash.API.Tests/
```

**Structure Decision**: Keep the UI and credential lifecycle in the existing
Android login/session modules. Centralize HTTP header adaptation for clients
that already share `buildRetrofit`, and apply it to the two repositories with
custom OkHttp clients. Extend the existing API session handler rather than
replacing Bearer authentication.

## Design Decisions

1. Basic credentials are optional, accepted only as a complete pair, and sent
   only over HTTPS to the primary origin.
2. The API session token uses `X-CarWash-Session` only when Basic credentials
   occupy `Authorization`; otherwise the existing Bearer header is unchanged.
3. Hosting credentials are transient and excluded from encrypted session
   serialization. A non-secret requirement marker forces fresh login after
   process restart.
4. No automatic fallback sends the Basic pair to an alternate server.

## Complexity Tracking

No constitution violations or new runtime abstractions are introduced. A
focused API test project is added only if needed to verify the new token-header
contract; it must not be included in API publishing.
