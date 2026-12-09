# Data Model: Impresión local

## Print job

The existing `ImpresionesComprobante` row remains the durable source of truth.

| Field | Purpose |
|---|---|
| `SolicitudId` | Existing idempotency key and job identity. |
| `IdTurno`, `AnchoMm`, `Texto`, `CreadoEn`, `ActualizadoEn` | Existing turn reference, physical width, frozen receipt snapshot, and timestamps. |
| `Estado` | `PENDING`, `PROCESSING`, `SUBMITTED`, `FAILED`, or `UNKNOWN`. |
| `ErrorCodigo` | Stable, non-sensitive failure/review code; never raw exception text or receipt data. |
| `AgenteId` | Nullable ID of the agent that claimed the current/last attempt. |
| `SesionAgenteId` | Session that made the claim; used to identify abandoned work after restart. |
| `ClaimRequestId` | Stable request ID for idempotently replaying a claim response. |
| `ClaimedAt` | UTC time of the atomic pending-to-processing transition. |

### State transitions

```text
PENDING -> PROCESSING -> SUBMITTED
                       -> FAILED
                       -> UNKNOWN
```

- Only a pending job can be claimed, and a database-atomic compare-and-set permits one active claimant.
- `SUBMITTED`, `FAILED`, and `UNKNOWN` are terminal for automatic processing.
- On the API upgrade, legacy cloud-worker jobs still marked `SUBMITTING` become `UNKNOWN`; they are not reprinted by the local agent.
- On a new service session, jobs still `PROCESSING` under an earlier session become `UNKNOWN`; they are not made pending again.
- `UNKNOWN` is never automatically printed again. A new copy requires a new explicit request through the existing user flow.
- Revoking an agent prevents future access but does not delete or silently rewrite already queued jobs.

## Print agent

New API-owned record, one per authorized local service in the MVP.

| Field | Purpose |
|---|---|
| `Id` | Random, non-secret identifier used to look up the agent. |
| `Nombre` | Administrator-provided operator label for distinguishing the machine. |
| `TokenHash` | One-way verifier for the high-entropy secret; plaintext is never stored. |
| `CreadoEn` | UTC enrollment time. |
| `RevocadoEn` | Nullable UTC revocation time; non-null disables authentication. |
| `UltimaConexionEn` | Last successful authenticated agent operation. |
| `SesionActualId` | Current agent-run identifier; a newly registered session isolates stale claims. |

The token is returned only by the authenticated enrollment response, once. Agent requests must never log authorization headers or request/receipt bodies. The agent stores it DPAPI-protected under the configuring Windows account's local application data; the service must run as that same account.

## Local printer and service session

- Printer selection is local configuration on the Windows host, not a cloud-supplied printer name.
- The service session is a random identifier generated at process start and registered before it claims work.
- The agent does not persist receipt contents. It does not retry printer submission after a process restart or ambiguous printer/API outcome.
