# Survivor Bird (Android • Java • libGDX)

An endless, tap-to-fly arcade game built with libGDX (v1.14.0). Dodge enemies, rack up score, and see how long you can survive.

Powered by two Gradle modules:
- `core`: shared game logic (Java)
- `android`: Android launcher and packaging

## Gameplay

- Tap to start and to flap upward; release to fall.
- Avoid colliding with enemies; passing enemies increases your score.
- Difficulty scales over time with faster speed and more enemies.

## Screenshots

| Game Start                                                                                             | Game Over                                                                                              |
|--------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------|
|                 <img src="screenshots/game_start_screen.jpg" alt="Game Start Screen">                  |                 <img src="screenshots/game_over_screen.jpg" alt="Game Over Screen">                    |

| Gameplay                                                                                                                                                                                                        |
|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
|                                                                        <img src="screenshots/gameplay_screen.jpg" alt="Gameplay Screen">                                                                        |

## Tech Stack

- Java 17 (Android module), Java toolchain 21 for `core`
- libGDX `1.14.0`
- Android Gradle Plugin `8.13.1`
- Android `compileSdkVersion 36`, `minSdkVersion 24`, `targetSdkVersion 36`

## Project Structure

```
core/            # Game logic (ApplicationAdapter, assets usage)
android/         # Android app module and launcher
assets/          # Game assets (mapped to android/assets via Gradle)
screenshots/     # Images used in README
```

Key classes:
- `core/src/main/java/com/recep/survivorBird/SurvivorBird.java`: main game loop
- `core/src/main/java/com/recep/survivorBird/GifDecoder.java`: GIF support for animations

## Getting Started

Prerequisites:
- Android Studio (latest stable) with Android SDK installed
- ADB-enabled device or emulator (API 24+)

Open in Android Studio:
1. File → Open → select this project root.
2. Let Gradle sync finish.
3. Select the `android` run configuration and Run.

Build with Gradle (Windows PowerShell):

```powershell
# From the project root
./gradlew.bat :android:assembleDebug

# Install to a connected device/emulator
./gradlew.bat :android:installDebug

# (Optional) Start the app via custom run task (ensure installed first)
./gradlew.bat :android:run
```

Notes:
- Assets are read from the root `assets/` folder (mapped in `android/build.gradle`).
- Application ID: `com.recep.survivorBird`.

## Useful Gradle Tasks

- `:android:lint`: Android lint checks
- `:build`: build all modules
- `:clean`: clean build outputs

## License

This project is licensed under the MIT License — see the [LICENSE](./LICENSE) file for details.
