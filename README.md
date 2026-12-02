# Doodle

Doodle is a simple Android drawing app built with Kotlin and Jetpack Compose for IA08.

## Run the app

1. Clone or download this repository and open the project folder in Android Studio.
2. Install Android SDK Platform 37 through **Tools → SDK Manager** if needed, then let Gradle sync.
3. Select an Android emulator or connect a device with USB debugging enabled. The device must run Android 7.0 (API 24) or later.
4. Select the **app** run configuration and click **Run**.

## How to use it

- Tap the white canvas to place a dot or drag to draw a stroke.
- Pick Black, Blue, Red, etc., and use the slider to change the brush size. Each mark keeps the color and size selected when it began.
- Use **Clear canvas** to erase all marks.
- Use **Undo**, the bonus feature, to remove the most recent dot or stroke.

The drawing surface uses Compose Canvas and pointer input. Marks and their points are stored in Compose state lists so the canvas updates as the user draws.

## References

- [Android Developers — Graphics in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
- [Android Developers — Understand gestures](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)
- [Android Developers — State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
