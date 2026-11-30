# UI Contract: Tema claro para formularios de escritorio

## Scope

- Se aplica a todas las ventanas de escritorio existentes y a los controles que contienen, incluidos formularios integrados y cuadros de operación.
- No cambia la aplicación Android, el comportamiento de controles, la navegación ni los contratos de API.

## Palette and behavior

| Element | Visual contract |
|---|---|
| Background of each form | Very light neutral background |
| Decorative panel/card surface | White or light neutral; replace large saturated-blue backgrounds |
| White or light text on formerly blue surfaces | Dark, readable text, including labels, checkboxes, and transparent controls |
| Input fields on formerly blue surfaces | Light background with readable text |
| Text fields and tables on light surfaces | Visible neutral outline distinguishing them from the background |
| Table column headers | Light header surface with dark text |
| Buttons and status indicators | Preserve existing semantic colors and interaction behavior |
| Dynamically added controls | Receive the same palette rules as controls present at form initialization |

## Acceptance

- Every existing desktop form presents a light main background.
- No large decorative dark-blue panel remains.
- Save/cancel buttons, payment selection, validation, warning, success, and error colors remain distinct.
- Text and input fields stay legible after recoloring.
- Borderless text fields and tables receive a visible outline.
- Light text on a surface that becomes light is darkened; semantic button text remains unchanged when the button keeps its colored background.
- No business or API contract changes are introduced.
