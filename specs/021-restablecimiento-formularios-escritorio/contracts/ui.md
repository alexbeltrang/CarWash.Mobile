# Contrato de interfaz: formularios de administracion del escritorio

## Guardado confirmado

| Formulario | Datos a refrescar | Estado del editor |
|---|---|---|
| Tipos de vehiculo | Consultar nuevamente el catalogo desde la API | Deseleccionar la fila y vaciar el nombre |
| Servicios por tipo | Consultar nuevamente tipos, servicios y tarifas desde la API | Deseleccionar servicio; vaciar nombre y tarifas; restaurar estado activo y tarifa no aplicada; conservar el filtro de tipo |

El mensaje de exito se presenta despues de confirmar el guardado. Si la
recarga falla, la interfaz indica que el guardado fue exitoso pero requiere
actualizar la lista.

## Guardado fallido

La interfaz presenta el error y conserva los valores del editor para permitir
su correccion o reintento.
