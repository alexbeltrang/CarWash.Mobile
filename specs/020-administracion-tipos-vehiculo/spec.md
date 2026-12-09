# Especificacion: Administracion de tipos de vehiculo

**Estado**: En implementacion
**Alcance**: Formulario WinForms, API central y acceso desde Sistema.

## Necesidad

Un administrador necesita consultar y mantener los tipos de vehiculo usados
por el ingreso, los servicios y el historial de turnos desde el escritorio.

## Reglas y criterios de aceptacion

1. Solo un administrador autenticado puede consultar o modificar el catalogo
   administrativo.
2. Desde Sistema se abre un formulario siguiendo el patron de administracion
   de usuarios, con lista, editor, botones de nuevo, actualizar, guardar y
   cerrar.
3. La lista muestra todos los tipos, incluidos los inactivos, con nombre y
   estado; presenta primero los activos y ordena alfabeticamente cada grupo.
4. El administrador puede crear un tipo y cambiar el nombre de uno existente.
   El nombre se recorta, es obligatorio y admite hasta 50 caracteres.
5. El administrador puede desactivar un tipo y reactivarlo posteriormente.
   Desactivar usa `IsDelete`; no elimina fisicamente filas ni referencias a
   turnos o tarifas.
6. La API central es la fuente de verdad; no se modifica una copia local
   SQLite del escritorio.
7. El catalogo movil y los endpoints existentes conservan sus contratos.
   La aplicacion movil ya filtra los tipos con `isDelete=true`.
8. Los fallos de validacion, autorizacion, red o persistencia se informan y
   nunca se muestran como guardados.

## Fuera de alcance

- Borrado fisico de tipos de vehiculo.
- Modificar servicios, tarifas, turnos o el catalogo de perfiles.
- Cambiar reglas de autenticacion o la seleccion de base de datos.
