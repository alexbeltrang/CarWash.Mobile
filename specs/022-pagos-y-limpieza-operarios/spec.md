# Feature Specification: Administración de pagos y limpieza de operarios

**Feature Branch**: `022-pagos-y-limpieza-operarios`

**Created**: 2026-12-09

**Status**: Completed

**Input**: User request to create desktop payment-method administration based on the vehicle-type administration form and clear all operator form fields after saving a new operator.

## User Scenarios & Testing

### User Story 1 - Administrar categorías de pago fijas (Priority: P1)

An administrator needs to review the registered payment categories and add a standard category that is missing, without changing categories already used by the business.

**Why this priority**: Payment categories are needed for consistent collection and accounting; the administration workflow must not alter historical payment references.

**Independent Test**: Sign in as an administrator, view the four standard categories, add a missing category, and verify that the list refreshes. Verify that an existing category cannot be renamed, removed, disabled, or added a second time.

**Acceptance Scenarios**:

1. **Given** an administrator opens payment administration, **When** the catalog loads, **Then** the current payment methods are shown and the form offers only missing standard categories for creation.
2. **Given** a standard category is missing, **When** the administrator saves it, **Then** it is stored with its fixed standard name and the catalog refreshes.
3. **Given** all standard categories already exist, **When** the administrator opens the form, **Then** no additional category can be created.
4. **Given** an existing category is selected, **When** the administrator uses the form, **Then** no rename, removal, or deactivation action is available.

### User Story 2 - Limpiar el formulario tras guardar un operario (Priority: P2)

An administrator creating an operator needs the form to be ready for the next entry after a successful save, while keeping entered values available if saving fails.

**Why this priority**: A clean form prevents accidental reuse of the previous operator's personal and commission data.

**Independent Test**: Create an operator with contact details and commission rows, save successfully, and verify the refreshed catalog and an empty editor; simulate a save failure and verify the entered values remain.

**Acceptance Scenarios**:

1. **Given** a new operator has been entered, **When** saving succeeds, **Then** the operator catalog refreshes, the selection is cleared, and all text, status, and commission fields return to their initial state.
2. **Given** a new operator has been entered, **When** saving fails, **Then** the entered values remain visible and the error is reported.
3. **Given** saving succeeds but refreshing the catalog fails, **When** the form reports the result, **Then** it distinguishes the successful save from the failed refresh.

### Edge Cases

- Existing payment records may use recognized legacy spellings for a standard category; these count as that category when determining whether creation is allowed.
- Unknown payment names may be displayed as existing data but cannot be created through this form.
- If all standard categories are already present, the creation action remains unavailable rather than allowing duplicates.
- If the operator save succeeds but catalog refresh fails, the form must not report that saving failed or silently indicate that refresh succeeded.
- If the operator save itself fails, no editor values or commission rows are cleared.

## Requirements

### Functional Requirements

- **FR-001**: The system MUST provide an administrator-only payment administration entry under the desktop application's Sistema menu.
- **FR-002**: The payment administration view MUST show the registered payment methods and their identifiers.
- **FR-003**: The system MUST restrict new payment methods to the fixed categories Efectivo, Transferencia, Datafono, and Credito.
- **FR-004**: The system MUST allow adding a standard category only when no existing record represents that category.
- **FR-005**: The system MUST preserve existing payment methods and MUST NOT provide rename, removal, or deactivation actions in this workflow.
- **FR-006**: The system MUST reject unsupported and duplicate payment categories and preserve the existing payment catalog behavior for other clients.
- **FR-007**: After successfully saving a payment category, the desktop form MUST refresh its catalog and clear its editor.
- **FR-008**: After successfully saving a new operator, the desktop form MUST refresh the operator catalog, clear its selection, and reset every editor field, including commission rows.
- **FR-009**: If saving an operator fails, the system MUST retain the entered values and report the failure.
- **FR-010**: If an operator save succeeds but refreshing the catalog fails, the system MUST report both outcomes accurately.

### Key Entities

- **Payment method**: A persisted identifier and fixed category name used by collection and accounting records.
- **Operator**: A person record with contact details, active status, and commission values by weekday.

## Success Criteria

### Measurable Outcomes

- **SC-001**: The administration workflow accepts exactly the four fixed payment categories and cannot create a second record for a category already represented in the catalog.
- **SC-002**: A successful payment-category save is reflected in the refreshed list and leaves the payment editor empty.
- **SC-003**: Every successful new-operator save leaves no previous operator selected and no personal, status, or commission values in the editor.
- **SC-004**: Every failed operator save preserves all entered values and displays an error; a failed refresh after a successful save is reported separately.

## Assumptions

- The existing administrator authentication and authorization rules are reused.
- The fixed payment categories remain Efectivo, Transferencia, Datafono, and Credito; aliases already present in stored data are considered when preventing duplicate categories.
- This request applies to the desktop application and its existing API only; the Android application is out of scope.
- Existing payment history and catalog clients must continue to function without changes to their current read behavior.
