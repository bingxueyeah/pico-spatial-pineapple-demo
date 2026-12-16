# Pineapple

A small native PICO Spatial application: an original golden 3D pineapple with a
green leaf crown and a floating label reading **pineapple**.

The application uses a Shared Space volumetric window. PICO's system controls
move and resize the complete fruit and label. The scene is built once from
batched native meshes; it requires no downloaded models, web renderer, camera
permissions or network connection at runtime.

## Build

Requirements: JDK 17, Android SDK platform 35, and internet access to Google's,
Maven Central's and PICO's public Maven repositories.

```sh
./gradlew assembleDebug
./gradlew assembleRelease
```

Set `ANDROID_HOME` to the installed Android SDK directory. The Gradle wrapper
downloads Gradle 8.13. The project uses AGP 8.13.2, Kotlin 2.1.20 and PICO
Spatial SDK 6.3.4. The application ID is `com.pico.demo.pineapple`.

A clean checkout builds an unsigned release APK for platform packaging.
Optional local signing configuration in `.signing/signing.properties` is
ignored by Git. No private signing key or credentials are included.

## Run

Install the APK on a compatible PICO OS 6 headset or PICO Spatial emulator:

```sh
pico-cli app install app/build/outputs/apk/debug/app-debug.apk
pico-cli app launch com.pico.demo.pineapple
```

`HomeVolume.kt` owns the label and measured scene fitting. `PineappleScene.kt`
owns the rind, fruit eyes, curved leaves and resource cleanup.

The `vibelab.yaml` file contains the publishing metadata. Root `assets/` contains
local publishing screenshots and video and is excluded from Git. A signed
release APK is distributed through GitHub Releases for the VibeLab US draft.
