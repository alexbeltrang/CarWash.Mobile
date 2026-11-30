# Quickstart: Correo opcional en ingreso móvil

## Prerrequisitos

- JDK 17 y Android SDK configurados para el proyecto.
- Para pruebas instrumentadas: emulador o dispositivo Android conectado.
- No usar la API/base de producción para crear registros de prueba.

## Validación automatizada

Desde la raíz del repositorio:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Escenarios de aceptación

1. Dejar correo vacío, completar los otros datos requeridos y guardar: el registro se confirma; el repositorio no recibe llamada de notificación por email y no aparece un estado de email.
2. Ingresar solo espacios y guardar: se comporta como vacío y no se solicita notificación.
3. Ingresar un correo válido y guardar: tras confirmarse registro y servicios, el cliente solicita la notificación por el endpoint existente.
4. Ingresar un correo inválido: aparece el error de correo y no empieza la secuencia de escrituras.
