# Research: Temporary Hosting Basic Authentication

## Decisions

### Separate the IIS Basic credential from the CarWash session token

- **Decision**: Send the hosting username/password using HTTP Basic in
  `Authorization`. When that mode is active, send the API-issued session token
  in `X-CarWash-Session`; retain `Authorization: Bearer` when Basic mode is off.
- **Rationale**: IIS Basic Authentication and the API's session handler both
  require the single `Authorization` header. The API handler currently accepts
  only Bearer, so a client-only change would pass the host challenge but fail
  protected API calls.
- **Alternatives considered**: Put credentials in the URL or replace the API
  token with Basic. URL credentials are rejected by server URL validation and
  leak through logs/history; replacing the CarWash token would remove the
  existing user/session authorization.

### Keep hosting credentials transient

- **Decision**: Keep the optional pair in the active app process/session only.
  Do not serialize it with the encrypted `SessionStore`. Persist a non-secret
  marker so a restored session that depended on the missing pair requires a
  fresh login.
- **Rationale**: The repository constitution forbids persistence of account
  credentials. The Basic pair is a shared hosting credential and must not be
  written to preferences or logs.
- **Alternatives considered**: Persisting the pair encrypted would still retain
  a shared hosting secret on the device and is unnecessary for temporary tests.

### Bind Basic credentials to the primary HTTPS origin

- **Decision**: Attach Basic only to requests whose origin matches the primary
  server URL, and never to the configured backup URL. Reject Basic credentials
  when the primary URL is HTTP.
- **Rationale**: This avoids disclosing the hosting credential to a fallback
  service or transmitting it without TLS.
- **Alternatives considered**: Reusing the pair for all configured URLs risks
  sending it to a different operator-controlled server.

## Repository Evidence

- The Android app's `ApiAuthRepository` performs `POST api/Auth/login` and
  existing repositories send session tokens as Bearer.
- `SessionAuthenticationHandler.TryReadToken` in the API accepts only the
  Bearer scheme.
- The shared Retrofit builder and two custom OkHttp clients cover all current
  mobile API calls.
- No API test project existed before this feature; a narrow handler contract
  test is appropriate for the new header.
