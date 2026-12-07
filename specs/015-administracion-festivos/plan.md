# Implementation Plan: Administracion de festivos

**Branch**: `[015-administracion-festivos]` | **Date**: 2026-12-06 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/015-administracion-festivos/spec.md`

## Summary

Agregar un formulario administrativo de festivos al sistema de escritorio
CarWash existente y abrirlo desde Sistema > Festivos. El formulario mantiene
fecha y descripción usando la entidad y tabla locales que ya consulta la
liquidación de nómina; no se agregan reglas de nómina ni endpoints.

## Technical Context

**Language/Version**: C# con .NET Framework 4.8.1; `LangVersion` latest
**Primary Dependencies**: Windows Forms, SQLite-net ya referenciado
**Storage**: SQLite local compartido mediante `DatabaseHelper`
**Testing**: Compilación del proyecto de escritorio; pruebas focalizadas si el
repositorio contiene infraestructura apta para este formulario
**Target Platform**: Windows desktop
**Project Type**: Formulario WinForms en el repositorio hermano `CarWash`
**Performance Goals**: Listar cientos de festivos locales con respuesta inmediata
**Constraints**: Reutilizar `Festivos(Fecha, Descripcion)` y la autorización
administrativa existente; no cambiar el esquema ni liquidaciones archivadas
**Scale/Scope**: Un formulario modal, una entrada de menú y validación de
creación/edición/eliminación

## Constitution Check

- **I. Especificación antes de funcionalidad**: PASS. `spec.md`, contrato,
  modelo, quickstart y tareas se mantienen con el cambio.
- **II. Android nativo y simplicidad**: PASS. La solicitud apunta al menú del
  producto de escritorio `CarWash`, fuera del código Android; no se añaden
  capas ni dependencias.
- **III. Calidad verificable**: PASS. Se compilará el proyecto de escritorio y
  se comprobará el diff. Se documentará cualquier limitación de pruebas.
- **IV. Privacidad y seguridad**: PASS. El formulario no añade permisos,
  credenciales, datos de clientes ni logging de información sensible.
- **V. Experiencia móvil accesible**: N/A. No se modifica la aplicación Android.

No hay violaciones que requieran justificación.

## Phase 0 - Research

Decisiones técnicas verificadas en la implementación existente:

- La entidad `CarWash.Entidades.Festivos` contiene `IdFestivo`, `Fecha` y
  `Descripcion`; el login ya crea/actualiza su tabla local.
- La liquidación de nómina consulta `Festivos.Fecha` en el rango elegido y usa
  el día calendario para marcar los servicios festivos.
- `DatabaseHelper` provee lectura, inserción, actualización y eliminación de
  entidades SQLite; no se encontró un endpoint de festivos en el API.
- El menú `Sistema` ya tiene entradas administrativas con ocultación por rol y
  los formularios existentes abren con `ShowDialog`.
- Se conserva el acceso local de datos y se comprueba duplicidad por fecha
  antes de insertar o actualizar. No se cambia el esquema; se necesita una
  migración de datos para normalizar fechas ISO textuales a ticks DateTime.
- La fecha y descripción obligatorias, confirmación para eliminar y acceso
  exclusivo de administrador son decisiones de UX requeridas por la
  especificación; no alteran reglas de pago.
- La base activa tiene 18 filas en `Festivos`: el campo se declara `bigint`,
  pero los valores observados son textos ISO `yyyy-MM-dd`. Todos son fechas
  válidas de 2026; ese tipo inconsistente es la causa de que SQLite-net las
  exponga como `DateTime.MinValue`.

## Phase 1 - Design

### Data and UI contract

La entidad se mantiene sin cambios. En el primer inicio de sesión, una
migración transaccional convierte los valores ISO de texto a ticks de
`DateTime`, preservando el día; valida todas las fechas antes de escribir para
evitar conversiones parciales. El formulario presenta una lista ordenada
por fecha y un editor para fecha/descripción. Nuevo limpia el editor; guardar
inserta o actualiza el elemento seleccionado; eliminar solicita confirmación.
Al guardar se rechaza una fecha ocupada por otro registro, pero el registro
seleccionado puede conservar su fecha. Las fechas históricas fuera del rango
del selector se identifican como inválidas sin detener el formulario; se pueden
eliminar o reemplazar solo tras confirmar explícitamente una fecha válida. El
listado y las acciones deben quedar visibles al tamaño mínimo soportado. Tras
cada operación exitosa se recarga la lista. Los fallos de lectura o persistencia
se comunican con un mensaje de error explícito y no se reportan como éxito.

### Source layout

```text
D:\WorkGitHub\CarWash\
├── Entidades\Festivos.cs                         # existente, sin cambios de modelo
├── Presentacion\Administracion\FrmAdministracionFestivos.cs
├── Presentacion\Principal\FrmPrincipal.cs        # click/permiso de menú
└── Presentacion\Principal\FrmPrincipal.Designer.cs # entrada bajo Sistema
```

### Artifacts

- [research.md](research.md): decisiones e investigación del modelo y UI existentes.
- [data-model.md](data-model.md): entidad y validaciones.
- [contracts/festivos-ui.md](contracts/festivos-ui.md): contrato visible del
  mantenimiento.
- [quickstart.md](quickstart.md): pasos de prueba manual y compilación.

## Constitution Check - Post Design

PASS. El diseño mantiene la especificación, reutiliza el modelo y persistencia
existentes, limita el acceso a administradores y no agrega endpoints ni reglas
de liquidación. No se modifica Android.

## Complexity Tracking

No aplica; no se añaden capas, dependencias, tablas ni proyectos.
