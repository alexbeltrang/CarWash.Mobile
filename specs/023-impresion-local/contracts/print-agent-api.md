# Print Agent API Contract

All endpoints are HTTPS. Responses containing a credential or receipt snapshot use `Cache-Control: no-store`. The agent credential is separate from user sessions and must never be logged.

## Administrator management

Existing API administrator session authentication and the existing administrator authorization policy apply.

### `GET /api/ImpresionAgentes`

Returns agent IDs, display names, creation/last-seen/revocation timestamps, and no credentials. This lets administrators identify the machine to revoke.

### `POST /api/ImpresionAgentes`

Request:

```json
{ "nombre": "Caja principal" }
```

Success `201 Created` (secret shown once):

```json
{
  "id": "9d913c59-cc3e-45c8-9f35-2c2b43b9ce91",
  "nombre": "Caja principal",
  "token": "<one-time high-entropy secret>",
  "creadoEn": "2026-12-09T12:00:00Z"
}
```

The API persists only a token verifier. The response is not replayable; callers must store the token securely before closing it.

### `DELETE /api/ImpresionAgentes/{id}`

Revokes the agent. Return `204 No Content` when revoked. Revocation blocks subsequent agent operations and does not delete queued jobs.

## Agent authentication

Agent-only routes use a dedicated credential scheme, for example:

```http
Authorization: Bearer <agent-token>
```

The API checks the token verifier and revocation state on every request. This identity grants access only to the session, claim, and result operations below; it does not satisfy a user-session or administrator policy.

## Start/reconcile a service session

### `POST /api/print-agent/session`

```json
{ "sessionId": "8b13eff7-c559-4c0f-b292-58c2d0b93a85" }
```

Returns `204 No Content`. Repeating the same session ID is idempotent. Registering a new session marks that agent's older `PROCESSING` jobs `UNKNOWN` before accepting new claims.

## Claim one job

### `POST /api/print-agent/jobs/claim`

```json
{
  "sessionId": "8b13eff7-c559-4c0f-b292-58c2d0b93a85",
  "claimRequestId": "a9d11c19-25ca-4bfc-a0ab-0b847f9302fb"
}
```

No work: `204 No Content`.

Claimed/replayed work: `200 OK`.

```json
{
  "solicitudId": "a567b945-b381-5d11-a718-9fa251466d6a",
  "claimRequestId": "a9d11c19-25ca-4bfc-a0ab-0b847f9302fb",
  "sessionId": "8b13eff7-c559-4c0f-b292-58c2d0b93a85",
  "estado": "PROCESSING",
  "anchoMm": 60,
  "snapshot": "<existing frozen receipt payload>"
}
```

Repeating a claim with the same agent/session/request ID returns the same job and current state. The API atomically changes only one `PENDING` job to `PROCESSING`. The agent prints only a first response still in `PROCESSING`; a replay with a terminal state must not be submitted to the spooler.

## Report a result

### `POST /api/print-agent/jobs/{solicitudId}/result`

```json
{
  "sessionId": "8b13eff7-c559-4c0f-b292-58c2d0b93a85",
  "claimRequestId": "a9d11c19-25ca-4bfc-a0ab-0b847f9302fb",
  "estado": "SUBMITTED",
  "errorCodigo": null
}
```

Allowed result states are `SUBMITTED`, `FAILED`, and `UNKNOWN`. The matching claimed job can transition only once; repeating an identical report returns `200 OK` with the current public job status. `SUBMITTED` means accepted by the local spooler, not confirmed physical output. Invalid ownership/session/claim returns a non-success response without returning the receipt snapshot.

## Failure semantics

- `401` or `403`: invalid/revoked machine credential; stop polling and surface an operator-visible configuration error.
- Temporary connectivity or `5xx`: back off; do not retry an ambiguous spooler submission.
- `UNKNOWN`: terminal for automatic printing; a staff member must review before asking for another copy.
- No response body or error detail may include token material or receipt content.
