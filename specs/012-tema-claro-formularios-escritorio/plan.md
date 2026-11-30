# Implementation Plan: Tema claro para formularios de escritorio

**Branch**: `012-tema-claro-formularios-escritorio` | **Date**: 2026-11-28 | **Spec**: [spec.md](./spec.md)

## Summary

Aplicar un tema claro transversal a las ventanas WinForms existentes del
repositorio hermano `CarWash`, con fondo general gris muy claro, superficies
blancas y texto oscuro. Mantener el color de botones y estados semánticos,
actualizar encabezados azules de tablas y aplicar el tema a controles agregados
durante la ejecución. No se modifican reglas de negocio ni la aplicación móvil.

## Technical Context

**Language/Version**: C#, WinForms, .NET Framework 4.8.1, x64
**Primary Dependencies**: WinForms y System.Drawing existentes; sin paquetes nuevos
**Storage**: Sin cambios
**Testing**: Compilación x64 del proyecto WinForms y verificación del tema común y de colores semánticos; pruebas existentes de enrutamiento
**Target Platform**: Aplicación de escritorio Windows
**Project Type**: Aplicación WinForms existente en el repositorio hermano `CarWash`
**Constraints**: No alterar campos, resultados, permisos, navegación, acciones financieras ni colores semánticos; trabajar sin revertir cambios previos del usuario
**Scope**: Formularios de `CarWash\Presentacion`, controles anidados y superficies integradas; sin cambio móvil o de API

## Constitution Check

- **I. Especificación antes de funcionalidad**: PASS. Esta especificación y su checklist preceden al cambio.
- **II. Simplicidad**: PASS. Se reutiliza un tema común, sin incorporar dependencias.
- **III. Calidad verificable**: PASS condicionado a ejecutar la compilación y pruebas de escritorio antes de cerrar la tarea.
- **IV. Privacidad y seguridad**: PASS. No se agregan permisos, datos ni llamadas externas.
- **V. Experiencia móvil accesible**: No aplica a esta interfaz de escritorio; se conserva legibilidad de texto y controles.

## Design

Una clase base compartida para las ventanas aplica los colores de superficie
cuando se construye el árbol visual, al cargar la ventana y cuando se agregan
controles. Recolorea solo superficies azules decorativas, texto claro dependiente de
esas superficies y encabezados azules de tablas. Los controles transparentes
de texto también reciben un color legible, mientras los botones con fondo
semántico conservan sus colores. Los campos y las tablas sin contorno visible
reciben un borde neutro. Todos los formularios
existentes se conectan al mismo mecanismo; no se reescriben sus diseños ni
flujos de eventos.

## Files

```text
CarWash/
├── Presentacion/FormularioConTema.cs
├── Presentacion/**/Frm*.cs
├── CarWash.csproj
└── TestSupport/FormTheme.Tests/
    ├── FormTheme.Tests.csproj
    ├── Program.cs
    └── BuildResources.targets

CarWash.Mobile/specs/012-tema-claro-formularios-escritorio/
├── spec.md
├── plan.md
├── contracts/ui.md
├── tasks.md
└── checklists/requirements.md
```
