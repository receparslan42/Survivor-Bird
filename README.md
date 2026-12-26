# Survivor Bird (Android • Java • libGDX)

An endless, tap-to-fly arcade game built with libGDX (v1.14.2). Dodge enemies, rack up score, and see how long you can survive.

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

- Java 17
- libGDX `1.14.2`
- Android Gradle Plugin `9.5.3`, Gradle `9.9.4`
- Android `compileSdk 37`, `minSdk 24`, `targetSdk 37`

## Project Structure

```
core/            # Game logic (ApplicationAdapter, assets usage)
android/         # Android app module and launcher
assets/          # Game assets (mapped to android/assets via Gradle)
screenshots/     # Images used in README
licenses/        # License texts of third-party work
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

## Third-party code

- [`GifDecoder.java`](core/src/main/java/com/recep/survivorBird/GifDecoder.java): by Johannes Borchardt, converted to libGDX by Anton Persson, with small changes made for this project. Released under the [Apache License 2.0](licenses/Apache-2.0.txt). Original project: [animated-gifs-in-android](https://code.google.com/p/animated-gifs-in-android/).

## Third-party font

- [Roboto](https://github.com/googlefonts/roboto-classic) by The Roboto Project Authors, converted to a bitmap font in `assets/fonts/`. Older Roboto versions use the [Apache License 2.0](licenses/Apache-2.0.txt) and newer ones the [SIL Open Font License 1.1](licenses/Roboto-OFL-1.1.txt). It is not known which version this bitmap font was made from, so both texts are included.

## License

My own code in this project is licensed under the MIT License — see the [LICENSE](./LICENSE) file for details.

The MIT License covers only my own code. It does not cover the third-party code and font listed above or the images in `assets/` and `android/`, whose original source is unknown.
