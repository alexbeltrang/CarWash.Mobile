# Implementation Plan: Correo opcional en ingreso móvil

**Branch**: `013-correo-opcional-ingreso` | **Date**: 2026-11-28 | **Spec**: [spec.md](./spec.md)

**Input**: Hacer opcional el correo al registrar un vehículo; notificar por email solo si se suministra una dirección válida.

## Summary

El formulario móvil permitirá un ingreso válido sin correo y omitirá el llamado de notificación por email en ese caso. Si hay una dirección válida, se conservará el flujo de notificación existente después de completar el registro; no se agrega endpoint ni almacenamiento.

## Technical Context

**Language/Version**: Kotlin, JDK 17  
**Primary Dependencies**: Jetpack Compose, AndroidX ViewModel/coroutines, Retrofit  
**Storage**: No new persistence; registration remains in the existing API  
**Testing**: JVM unit tests, Compose instrumented tests, Gradle assemble and lint  
**Target Platform**: Android API 26+  
**Project Type**: Native Android application  
**Performance Goals**: Email notification remains asynchronous and does not delay the saved registration state  
**Constraints**: Reuse the current registration and notification routes; no new API, business rules, or customer data storage  
**Scale/Scope**: Vehicle-entry email validation, request handling, notification condition, and focused tests

## Constitution Check

- **I. Specification before functionality**: PASS. Spec 013 and the affected vehicle-entry requirements are updated before implementation.
- **II. Android native and simplicity**: PASS. Reuse the existing Compose form and ViewModel.
- **III. Verifiable quality**: PASS when targeted unit tests, build, lint, and available instrumented tests have been run.
- **IV. Privacy and security**: PASS. Do not persist the new contact data or log request bodies; use existing configured API calls only.
- **V. Accessible mobile experience**: PASS. Remove the required marker while retaining email keyboard and inline validation for non-empty invalid values.
- **Platform restrictions**: PASS. No endpoint, authentication, payment, or backend change is introduced.

## Project Structure

### Documentation

```text
specs/013-correo-opcional-ingreso/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/api.md
└── tasks.md
```

### Source Code

```text
app/src/main/java/com/carwash/mobile/ingreso/
├── IngresoModels.kt
├── IngresoRepository.kt
├── IngresoScreen.kt
└── IngresoViewModel.kt

app/src/main/res/values/strings.xml
app/src/test/java/com/carwash/mobile/ingreso/
├── IngresoRepositoryTest.kt
└── IngresoViewModelTest.kt
app/src/androidTest/java/com/carwash/mobile/MainActivityTest.kt
```

**Structure Decision**: Ajustar las reglas de validación y orquestación existentes en el módulo de ingreso, el texto visible y las pruebas actuales. El registro y el email siguen usando las interfaces ya definidas.

## Complexity Tracking

No hay violaciones de la constitución ni nuevas dependencias.
