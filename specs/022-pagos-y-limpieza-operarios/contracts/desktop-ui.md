# Contrato de interfaz: Administración de pagos y operarios

## Formas de pago

- La opción aparece bajo Sistema y solo está disponible para administradores.
- La lista muestra los registros existentes; el editor permite escoger solamente una categoría estándar faltante.
- Las categorías son Efectivo, Transferencia, Datafono y Credito. No hay acciones para renombrar, desactivar ni eliminar.
- Guardar crea la categoría seleccionada, recarga la lista desde el API y limpia el editor. Los errores se presentan al usuario y no se simula éxito.

## Operarios

- Tras guardar un operario nuevo correctamente, se consulta otra vez el catálogo, se limpia la selección y se restablecen nombre, apellido, correo, celular, estado y filas de comisiones.
- Si guardar falla, los datos ingresados y las comisiones permanecen en pantalla.
- Si el guardado fue exitoso pero falló la consulta posterior, se informa que el registro sí se guardó y que la lista no pudo actualizarse.
