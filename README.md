# Mosaic

A personal Android tracker for games, movies and series, books and recipes, with custom tabs, folders, export and import.

## Stack
Kotlin · Jetpack Compose (Material 3) · Room · Navigation Compose · KSP
Package: `com.Lumiam.mosaic` · minSdk 24 · targetSdk 37

## Build
1. Open the project in Android Studio and let Gradle sync.
2. Run the `app` configuration on an emulator or device.
3. From the command line: `./gradlew assembleDebug` (JDK 17+ required by Gradle).

`local.properties` (SDK path) is per-machine and not committed.

## Layout
```
app/src/main/java/com/Lumiam/mosaic/
  data/     Room entities, DAOs, repositories
  domain/   models and use cases
  di/       AppContainer (manual dependency injection)
  ui/       screens, navigation, theme
```
