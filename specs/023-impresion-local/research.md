# Research: Impresión local con API en la nube

## Windows Worker Service

- **Decision**: Host the local agent as a .NET Worker Service and register it with `AddWindowsService`; keep printer execution in a Windows-specific component.
- **Rationale**: Microsoft documents Worker Services as the standard background-service model and provides Windows Service integration without an inbound listener. The service runs under a Windows service identity, so printer visibility must be verified for that identity.
- **Alternatives considered**: Run the agent as an interactive desktop app (requires a signed-in user and is less resilient); expose a local print endpoint (adds an unnecessary inbound attack surface).
- **Sources**: [Create a Windows Service using BackgroundService](https://learn.microsoft.com/en-us/dotnet/core/extensions/windows-service), [Worker Services in .NET](https://learn.microsoft.com/en-us/dotnet/core/extensions/workers), [Service user accounts](https://learn.microsoft.com/en-us/windows/win32/services/service-user-accounts).

## Polling and retry policy

- **Decision**: Poll from the local network using `HttpClient` over HTTPS, with bounded backoff on connectivity errors. Make claim/report requests idempotent at the API boundary and do not automatically retry spooler submission.
- **Rationale**: The local agent initiates all connections, which matches the outbound-only requirement. HTTP retry middleware alone is unsafe for operations that can cause a second physical print; API idempotency and the terminal `UNKNOWN` state are required.
- **Alternatives considered**: Cloud-to-local callbacks (requires inbound reachability); blindly retry all HTTP/print operations (risks duplicate paper).
- **Sources**: [HTTP resilience in .NET](https://learn.microsoft.com/en-us/dotnet/core/resilience/http-resilience). Retry behavior for a particular request must be explicitly configured; unsafe methods must not be retried unless server-side idempotency is guaranteed.

## Agent authorization and secret storage

- **Decision**: Issue a high-entropy machine token through an administrator-only API operation; store only a verifier in the API, check revocation on every agent request, and keep the token out of logs. Protect the local token with DPAPI `CurrentUser` under that Windows account's local application data.
- **Rationale**: The agent must not impersonate a person or access unrelated API routes. Per-request revocation avoids waiting for a long-lived session/token expiry. `CurrentUser` protection binds decryption to the account that configured the agent, so setup and the running service must use the same Windows identity; that identity must also be allowed to use the printer.
- **Alternatives considered**: Reuse an administrator session (too broad and personal); store plaintext in appsettings (exposes a reusable credential); introduce OAuth client-credentials infrastructure (unnecessary for this single-agent MVP).
- **Sources**: [Policy-based authorization in ASP.NET Core](https://learn.microsoft.com/en-us/aspnet/core/security/authorization/policies), [Data protection](https://learn.microsoft.com/en-us/dotnet/standard/security/how-to-use-data-protection), [Service user accounts](https://learn.microsoft.com/en-us/windows/win32/services/service-user-accounts).

## Printing and delivery semantics

- **Decision**: Use the Windows spooler from the local service identity and report only whether the spooler accepted the document. Treat a lost/ambiguous result as `UNKNOWN` and require staff review before another request.
- **Rationale**: Spooler acceptance cannot prove that paper physically emerged. At-most-once automatic submission is safer than automatic recovery that might duplicate a receipt. A Windows Service runs outside an interactive desktop; the configured printer must be accessible to its service identity.
- **Alternatives considered**: Claim physical delivery based on a successful print API return (not observable); auto-reprint on timeout or agent restart (can create duplicates).
- **Source**: The platform behavior and delivery boundary are constraints of the feature spec; Windows Service hosting guidance is documented in [Microsoft's Windows Service tutorial](https://learn.microsoft.com/en-us/dotnet/core/extensions/windows-service).

## Resolved constraints

- Existing API and test projects target .NET 9 and use EF Core SQLite/xUnit.
- The existing API stores a frozen receipt payload in `ImpresionesComprobante`; the Android client already requests printing through the cloud API.
- Keep cloud deployment, enrollment of the production agent, and real-printer installation out of this implementation change; provide a local validation guide instead.
