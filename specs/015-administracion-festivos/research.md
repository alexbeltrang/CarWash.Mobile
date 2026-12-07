# Research: Administracion de festivos

## Decisions

- **Reutilizar la entidad local `Festivos`**. La aplicación de escritorio ya
  declara `IdFestivo`, `Fecha` y `Descripcion`, y el login crea/actualiza esa
  tabla. La liquidación de nómina lee las fechas de ella.
- **Normalizar la representación heredada de `Fecha`**. En la base activa la
  columna está declarada `bigint`, como espera el mapeo `DateTime`, pero sus 18
  valores son texto ISO `yyyy-MM-dd`. SQLite-net no convierte ese texto y
  devuelve `DateTime.MinValue`; al iniciar se convertirán los textos válidos a
  ticks con una transacción, sin cambiar el día ni el esquema.
- **Usar persistencia local existente**. `DatabaseHelper` ya permite leer,
  insertar, actualizar y eliminar entidades SQLite. No se halló un endpoint de
  festivos en el API y el formulario no requiere uno.
- **Agregar el acceso a Sistema con autorización administrativa**. Las otras
  opciones administrativas del menú se limitan a ese perfil y los formularios
  se abren modalmente.
- **Validar duplicados en el formulario**. La nómina interpreta festivos por
  fecha calendario y una fecha duplicada no añade información; impedirla evita
  registros ambiguos sin modificar la tabla.
- **Confirmar la eliminación y no alterar liquidaciones guardadas**. Los
  registros se consumen al calcular una liquidación; el mantenimiento no debe
  cambiar cálculos ya archivados.

## Alternatives Considered

- **Crear endpoints de API y sincronización**: no elegido porque los usos
  encontrados leen la tabla SQLite local y no se encontró un contrato de
  servidor para festivos.
- **Modificar esquema o agregar índice único**: no elegido; la solicitud no
  requiere cambiar el esquema. La migración corrige los valores guardados que
  no coinciden con el tipo que ya declara el campo.
- **Permitir más de un registro en la misma fecha**: no elegido porque la
  liquidación normaliza las fechas a día calendario y almacena los festivos en
  un conjunto.
