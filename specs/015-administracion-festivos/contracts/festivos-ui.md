# UI Contract: Administracion de festivos

## Entry point and access

- The `Sistema` menu contains `Festivos`.
- Only an administrator can see and open the entry; the form also guards its
  actions against a non-administrator.
- The form is modal and can be closed without changing an item.

## List and editor

- List columns: calendar date and description, ordered by date ascending.
- Editor fields: date and description; both are required.
- When records exist, the first row is selected after initial load and its
  values are shown in the editor. An empty list opens with a blank editor.
- `Nuevo` clears the editor and starts a create operation.
- Selecting a row loads its data for editing.
- `Guardar` inserts a new item or updates the selected item. A date assigned
  to another item is rejected; keeping the selected item's existing date is
  allowed.
- `Eliminar` asks for confirmation. Cancel preserves the item; confirm removes
  only the selected holiday.
- After successful create, update, or delete, the list is reloaded and reflects
  persisted values.
- On initial display, the list and editor receive usable widths and the bottom
  action row reserves enough space for every button. At the minimum supported
  window size, headers, dates, editor fields, and buttons remain visible
  without clipping.
- A stored date outside the date picker's supported range is shown as
  `Fecha inválida`; selecting it must not throw. The editor requires explicit
  confirmation before replacing it with a valid date, and deletion remains
  available after confirmation.

## Errors

- Invalid date/empty description and duplicate dates show validation feedback
  and do not write data.
- Read/write/delete failures show an explicit error and do not display a
  success result.
- At initial database setup, valid legacy ISO date strings are converted to
  the model's numeric `DateTime` representation in one transaction. If a date
  cannot be parsed, no partial migration is committed and login is blocked
  with an explicit database error.
