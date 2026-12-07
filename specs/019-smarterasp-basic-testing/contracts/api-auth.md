# Authentication Contract

## Hosting Basic Authentication

When the optional site credential pair is complete and the primary URL uses
HTTPS, the Android client sends:

```http
Authorization: Basic <base64(username:password)>
```

The header is omitted when both fields are blank. A partial pair is rejected
before a request. Basic credentials are never sent to the alternate URL.
The same restriction applies to connection probes: only the configured primary
origin can receive the hosting credentials, and probes with credentials do not
follow redirects.

## CarWash login

```http
POST /api/Auth/login
Authorization: Basic <hosting credentials>  # only when configured
Content-Type: application/json

{"userName":"<existing encoded CarWash username>","password":"<existing encoded CarWash password>"}
```

The API response and CarWash login semantics do not change.

## Authenticated API operations

Without hosting Basic:

```http
Authorization: Bearer <CarWash access token>
```

With hosting Basic:

```http
Authorization: Basic <hosting credentials>
X-CarWash-Session: <CarWash access token>
```

The API accepts a valid token from `Authorization: Bearer` or
`X-CarWash-Session`. The custom header does not replace existing Bearer clients.
Bearer takes precedence if it is present. Logout follows the same rule.
