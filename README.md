# SafetyApp

Aplicación móvil nativa para **Android** enfocada en la gestión y registro de inspecciones de seguridad, construida con **Kotlin**, **Jetpack Compose**, **Material 3** y **Room Database**.

## Características y Arquitectura

- **Arquitectura MVVM** (`InspectionViewModel`, `SafetyRepository`)
- **Interfaz declarativa:** Jetpack Compose con Material 3 y Navigation Compose (`InspectionScreen`)
- **Persistencia local:** Room Database (`InspectionDatabase`, `Entities`) con KSP

## Requisitos

- Android Studio (Ladybug o superior recomendado)
- JDK 17
- Android SDK `compileSdk 35` / `minSdk 26`

## Ejecución

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Sincroniza el proyecto con Gradle (`Sync Project with Gradle Files`).
3. Ejecuta la configuración `app` en un emulador o dispositivo físico Android.

También puedes compilar desde la terminal:

```bash
./gradlew assembleDebug
```
