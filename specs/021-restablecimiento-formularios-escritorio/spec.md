# Especificacion: Restablecimiento de formularios de administracion

**Estado**: Completada
**Alcance**: Formularios WinForms de tipos de vehiculo y servicios por tipo.

## Necesidad

Al guardar un registro desde los formularios administrativos del escritorio,
el usuario necesita confirmar el resultado, ver la lista actualizada y quedar
con el editor limpio para ingresar otro registro.

## Reglas y criterios de aceptacion

1. El alcance se limita a `FrmAdministracionTiposVehiculo` y
   `FrmServiciosPorTipoVehiculo`; no modifica la aplicacion Android ni los
   contratos o reglas de negocio de la API.
2. Solo despues de que la API confirme el guardado se vuelve a consultar el
   catalogo correspondiente y se limpia el editor y la seleccion del registro.
3. En tipos de vehiculo, la lista se recarga desde la API y el campo de nombre
   queda vacio.
4. En servicios por tipo de vehiculo, se vuelven a cargar los tipos, servicios
   y tarifas desde la API; el nombre y los valores de tarifa quedan vacios,
   las opciones del editor vuelven a sus valores iniciales y no queda un
   servicio seleccionado.
5. El filtro de tipo de vehiculo se conserva despues de guardar un servicio
   para mantener el contexto de administracion.
6. Si el guardado falla, los valores ingresados se conservan. Si el guardado
   tiene exito pero falla la recarga, se informa que el registro fue guardado
   pero que la lista no pudo actualizarse.

## Fuera de alcance

- Cambios a los formularios de ingreso u otros formularios del escritorio.
- Cambios a la aplicacion Android, API, base de datos o reglas de negocio.
