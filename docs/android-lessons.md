# Android lessons: what each step teaches

ShelfWise for Android was built in small steps. Each step adds one idea. The code is at the root of this repo.

| # | Step | Key idea | Where in the code |
|---|---|---|---|
| 1 | Empty Views Activity, run on the tablet | An **Activity** is one screen; `setContentView` connects code and layout | `VoiceActivity.kt` |
| 2 | Add Scandit with Gradle | Libraries come from Maven Central; versions live once in the **version catalog** | `gradle/libs.versions.toml`, `app/build.gradle.kts` |
| 3 | License key | Secrets go in `local.properties` (not in Git), and Gradle injects them into `BuildConfig` | `app/build.gradle.kts` |
| 4 | Camera permission | Declare in the manifest, ask at runtime, and handle "no". `registerForActivityResult` = register now, answer later | `AndroidManifest.xml`, `MainActivity.kt` |
| 5 | DataCaptureContext and camera | Build once in `onCreate`; camera **on in `onResume`, off in `onPause`** | `MainActivity.kt` |
| 6 | BarcodeCapture and overlay | A **mode** processes frames; enable only the symbologies you need | `MainActivity.kt` |
| 7 | Handle scans | **Listeners**; scans arrive on a background thread, so the UI changes in `runOnUiThread` | `MainActivity.kt`, `Product.kt` |
| 8 | Voice screen | A second Activity; **Intents** and extras pass data between screens; system speech recogniser | `VoiceActivity.kt`, `activity_voice.xml` |
| 9 | Needs and rules | Keep logic in **plain Kotlin objects** with no Android code, so it can be **unit tested** on the JVM; `enum class` ordering picks the worst verdict | `Needs.kt`, `Rules.kt`, `app/src/test/` |

## Kotlin you met along the way

- `val` (fixed) versus `var` (changeable)
- `lateinit var x: T`: set later, never null. `var x: T? = null`: may really be null. Never both.
- `?.let { }`, `?: return` (Elvis): handle null without crashes
- `object : SomeListener { override fun ... }`: implement an interface on the spot
- `data class`, `mapOf`, `setOf`, `associateBy`
- `enum class`, `when`, `Regex`, `Pair` with `to`
- Unit tests with JUnit: `@Test`, `assertEquals`

## Debugging habits

- Logcat with `tag:ShelfWise`. Log what you expect, then compare.
- A grey import is unused. A red name is usually the **wrong import** (`java.util.jar.Manifest` instead of `android.Manifest`, or `android.hardware.Camera` instead of Scandit's `Camera`).
- If the old screen still shows after Run, the build failed or the `package` line is missing.
- "Scanning doesn't work" splits into license (check `ContextStatus`), symbology, and image quality (focus, glare, size).
