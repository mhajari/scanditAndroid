# scanditAndroid: ShelfWise for Android

Native Android version of ShelfWise, built on the **Scandit Android SDK 8.7.2** (Barcode Capture).
The shopper says what they need first, then scans products. Roadmap: issue #1. It's the native counterpart of the ShelfWise web demo on the Scandit Web SDK.

## Run it

1. Clone the repo, then in Android Studio use **File > Open** and pick the repo folder.
2. Create `local.properties` in the repo folder if Studio didn't, and add your Scandit key on one line:
   ```
   scandit.licenseKey=YOUR_KEY
   ```
   The key must cover the Android app id `com.mohsen.shelfwise`. `local.properties` is ignored by Git, so the key never reaches GitHub.
3. Plug in the tablet (USB debugging on) and press **Run**.

Check Logcat with the filter `tag:ShelfWise`. You should see `Scandit status: valid=true`.

## How it works

| Screen | File | What it does |
|---|---|---|
| Voice (start) | `VoiceActivity.kt`, `res/layout/activity_voice.xml` | Android speech recogniser (`RecognizerIntent`), text box as a fallback, passes the text to the scanner in an Intent extra |
| Scanner | `MainActivity.kt` | Scandit scanning, see below |
| Data | `Product.kt` | The test-shelf products with allergens, traces, labels and price (hand-made mock data) |
| Needs | `Needs.kt` | `NeedsParser` turns "gluten free, under 3 euros" into rules and reads them back ("I heard: no gluten, under 3 €.") |
| Rules | `Rules.kt` | Decides ✅ Fits, ⚠️ Check, ❌ Avoid or ❔ No data per product, with one reason per rule |

Scanner structure (same as Scandit's `BarcodeCaptureSimpleSample`):

- `DataCaptureContext`: holds the license and connects everything.
- `Camera`: the frame source. Turned **on in `onResume`** and **off in `onPause`**.
- `BarcodeCapture`: the scanning mode. Only EAN-13/UPC-A, EAN-8 and UPC-E are enabled, because every extra symbology costs processing time.
- `DataCaptureView` plus `BarcodeCaptureOverlay`: camera preview, highlights and viewfinder.
- `BarcodeCaptureListener.onBarcodeScanned` runs on a **background thread**. The app pauses scanning and uses `runOnUiThread` to show the popup.

## Verdicts

| Verdict | When |
|---|---|
| ✅ Fits | Every rule is satisfied by the data |
| ⚠️ Check the pack | "May contain traces", not labelled vegan, or no price yet. Missing data is never treated as safe. |
| ❌ Avoid | Contains an allergen to avoid, or is over the budget |
| ❔ No data | Barcode isn't in the product list |

The overall verdict is the worst single rule. The rules are plain Kotlin with no AI, so the allergy decision is always predictable and testable.

Try "gluten free, under 3 euros" on the test shelf: Rice Crackers = Fits, Corn Tortilla Chips = Check (traces), Wheat Crispbread = Avoid, Gluten-free Muesli = Avoid (4.95 €), Mystery Snack Bar = No data.

## Tests and CI

```
./gradlew testDebugUnitTest   # JVM unit tests
./gradlew assembleDebug       # build the APK
```

GitHub Actions (`.github/workflows/android.yml`) runs both on every pull request and on `main`, and uploads the debug APK (download it from the run's **Artifacts**).

## Learning notes

This app was built lesson by lesson. See [`docs/android-lessons.md`](docs/android-lessons.md) for what each step teaches, and [`docs/git-workflow.md`](docs/git-workflow.md) for how changes go from issue to merged pull request.
