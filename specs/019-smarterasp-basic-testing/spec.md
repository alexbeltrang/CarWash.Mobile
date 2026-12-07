# Feature Specification: Temporary Hosting Basic Authentication

**Feature Branch**: `019-smarterasp-basic-testing`

**Created**: 2026-12-06

**Status**: Deferred pending hosting provider confirmation

**Input**: User description: "hagamoslo por ahora para pruebas pero que me pida el usuario y password para este sitio pero si no lo pongo no lo envie"

**Implementation note**: The temporary app and API changes were reverted at the
user's request while waiting for SmarterASP to confirm Anonymous Authentication
for `/api`. This specification is retained as a proposal; the current app does
not send hosting credentials.

## User Scenarios & Testing

### User Story 1 - Connect to a site protected by hosting credentials (Priority: P1)

During testing, an operator can provide optional site-level credentials separately
from their CarWash account credentials so the mobile app can reach a hosted API
behind HTTP Basic Authentication.

**Why this priority**: Without passing the host challenge, the existing CarWash
login request never reaches the API.

**Independent Test**: Sign in against a Basic-protected test API with both site
credentials and verify the host challenge is passed before the CarWash login.

**Acceptance Scenarios**:

1. **Given** both optional site credential fields are blank, **When** the app
   sends requests, **Then** it sends no HTTP Basic credentials and preserves
   the existing API authentication behavior.
2. **Given** both site credentials are provided for an HTTPS primary server,
   **When** the app connects, **Then** it sends HTTP Basic credentials only to
   that server and keeps CarWash login credentials separate.
3. **Given** only one site credential is provided, **When** the user submits
   the login form, **Then** the app reports the incomplete pair and sends no
   request.

### User Story 2 - Continue using authenticated API operations (Priority: P1)

After the host accepts Basic Authentication and the user signs into CarWash,
the app can continue calling API operations that require the CarWash session.

**Why this priority**: Passing the hosting challenge alone must not break the
API's existing session authorization.

**Independent Test**: Sign in through the Basic-protected test API, then call a
protected endpoint and verify both host access and the CarWash session are
accepted.

**Acceptance Scenarios**:

1. **Given** a site Basic credential pair and a valid CarWash session, **When**
   the app calls a protected operation, **Then** the site credentials and
   CarWash session token reach their respective authentication layers.
2. **Given** no site credentials, **When** the app calls API operations, **Then**
   existing Bearer-token requests remain unchanged.

## Edge Cases

- Site credentials are never sent to an alternate server URL.
- Site credentials are rejected for non-HTTPS URLs.
- A saved session that depended on transient site credentials is not restored
  after process restart; the user must enter credentials again.
- Incorrect or rejected site credentials produce a connection/authentication
  failure without exposing the password in messages or logs.

## Requirements

### Functional Requirements

- **FR-001**: The login screen MUST provide optional site-level username and
  password fields distinct from the CarWash account fields.
- **FR-002**: The app MUST omit HTTP Basic Authentication when both site fields
  are empty; it MUST reject a partially completed pair without sending a request.
- **FR-003**: When provided, site credentials MUST be sent only over HTTPS and
  only to the configured primary server origin.
- **FR-004**: The app MUST keep CarWash account credentials and site credentials
  separate; the existing CarWash login and session flow MUST continue to work.
- **FR-005**: When Basic Authentication occupies the HTTP Authorization header,
  the API MUST accept its CarWash session token through a separate header while
  preserving support for existing Bearer authorization.
- **FR-006**: Site credentials MUST NOT be written to persistent storage, logs,
  URLs, or error messages. If a restored session requires them, the app MUST
  require a fresh sign-in.
- **FR-007**: Connection probes and API repositories MUST send site credentials
  only when the request origin matches the configured primary server.

## Key Entities

- **Site credentials**: An optional username/password pair used only to pass
  the hosting server's Basic Authentication challenge.
- **CarWash session**: The API-issued token used to authorize CarWash operations
  after the user signs into the application.

## Success Criteria

### Measurable Outcomes

- **SC-001**: A test user can complete sign-in and a protected API operation
  against a Basic-protected HTTPS test site when both credential pairs are valid.
- **SC-002**: With site credential fields blank, no Basic Authorization header is
  emitted and existing API login behavior remains unchanged.
- **SC-003**: No site password is present in persisted session data, logs,
  displayed errors, or request URLs.
- **SC-004**: Requests to an alternate server never contain the primary site's
  Basic credentials.

## Assumptions

- The hosting Basic Authentication is temporary and intended only for testing.
- The hosted API continues to use its existing CarWash login and session token.
- The site Basic credentials are held only in memory and must be re-entered
  after the app process is restarted.
- The operator supplies a valid HTTPS server URL and a valid pair of site
  credentials when the host requires Basic Authentication.
