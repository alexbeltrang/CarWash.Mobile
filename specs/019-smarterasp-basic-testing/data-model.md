# Data Model: Temporary Hosting Basic Authentication

## Hosting Basic credentials

Represents the optional credentials for the IIS/SmarterASP HTTP Basic gate.

| Field | Type | Constraints |
|---|---|---|
| username | String | Required when the pair is enabled; trimmed before use |
| password | String | Required when the pair is enabled; not trimmed |
| primary origin | URL origin | HTTPS only; never used for a different origin |

Both username and password absent means Basic is disabled. A partial pair is
invalid and must produce no network request. This entity is held in memory only.
Its string representation must not expose either credential.

## CarWash session

The existing API-issued session, extended only with transient hosting auth data
and a non-secret restore marker.

| Field | Type | Persistence |
|---|---|---|
| access token, expiry, user, profile, base URL | Existing session fields | Existing encrypted session behavior |
| hosting Basic credentials | Optional credential pair | Transient; excluded from serialized session |
| hosting Basic required | Boolean | Persisted marker only; no secret value |

If a persisted session says hosting Basic was required but the transient
credential pair is absent after process restart, the session is discarded and
the user signs in again.
The Android session store serializes the marker but omits the transient pair.

## API request identity

- With no hosting credentials: `Authorization: Bearer <CarWash token>`.
- With hosting credentials: `Authorization: Basic <hosting credentials>` and
  `X-CarWash-Session: <CarWash token>`.
- The API validates the token from either supported form, preferring Bearer
  when the Authorization scheme is Bearer.
