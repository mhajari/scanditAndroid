package com.mohsen.shelfwise

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.scandit.datacapture.barcode.capture.BarcodeCapture
import com.scandit.datacapture.barcode.capture.BarcodeCaptureListener
import com.scandit.datacapture.barcode.capture.BarcodeCaptureSession
import com.scandit.datacapture.barcode.capture.BarcodeCaptureSettings
import com.scandit.datacapture.barcode.data.Symbology
import com.scandit.datacapture.barcode.ui.overlay.BarcodeCaptureOverlay
import com.scandit.datacapture.core.capture.DataCaptureContext
import com.scandit.datacapture.core.capture.DataCaptureContextListener
import com.scandit.datacapture.core.common.ContextStatus
import com.scandit.datacapture.core.data.FrameData
import com.scandit.datacapture.core.source.Camera
import com.scandit.datacapture.core.source.FrameSourceState
import com.scandit.datacapture.core.ui.DataCaptureView
import com.scandit.datacapture.core.ui.viewfinder.RectangularViewfinder
import com.scandit.datacapture.core.ui.viewfinder.RectangularViewfinderStyle

/**
 * Scanner screen. Same structure as Scandit's BarcodeCaptureSimpleSample:
 * build everything once in onCreate, switch the camera on in onResume and off in onPause.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NEEDS = "needs"
        private const val TAG = "ShelfWise"
    }

    private lateinit var dataCaptureContext: DataCaptureContext
    private lateinit var barcodeCapture: BarcodeCapture
    private var camera: Camera? = null
    private var needs = Needs()

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Log.d(TAG, "Camera permission granted: $granted")
            if (granted) startCamera()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Turn the spoken text into rules once; every scan is checked against them.
        needs = NeedsParser.parse(intent.getStringExtra(EXTRA_NEEDS) ?: "")
        Log.d(TAG, "Shopper needs: $needs")

        // 1. The context: holds the license and connects camera, mode and view.
        dataCaptureContext = DataCaptureContext.forLicenseKey(BuildConfig.SCANDIT_LICENSE_KEY)
        dataCaptureContext.addListener(object : DataCaptureContextListener {
            override fun onStatusChanged(dataCaptureContext: DataCaptureContext, contextStatus: ContextStatus) {
                Log.d(TAG, "Scandit status: valid=${contextStatus.isValid} message=${contextStatus.message}")
            }
        })

        // 2. The camera: feeds frames into the context. Off until onResume.
        camera = Camera.getDefaultCamera(BarcodeCapture.createRecommendedCameraSettings())
        camera?.let { dataCaptureContext.setFrameSource(it) }

        // 3. The mode: only grocery symbologies, because every extra one costs processing time.
        val settings = BarcodeCaptureSettings()
        settings.enableSymbologies(setOf(Symbology.EAN13_UPCA, Symbology.EAN8, Symbology.UPCE))
        barcodeCapture = BarcodeCapture.forDataCaptureContext(dataCaptureContext, settings)
        barcodeCapture.addListener(object : BarcodeCaptureListener {
            // Called on a background thread for each recognised barcode.
            override fun onBarcodeScanned(
                barcodeCapture: BarcodeCapture,
                session: BarcodeCaptureSession,
                frameData: FrameData,
            ) {
                val barcode = session.newlyRecognizedBarcode ?: return
                Log.d(TAG, "Scanned: ${barcode.data} (${barcode.symbology})")
                barcodeCapture.isEnabled = false // pause while the result is shown
                val product = ProductCatalog.find(barcode.data)
                val verdict = Rules.evaluate(product, needs)
                Log.d(TAG, "Verdict for ${barcode.data}: $verdict")
                runOnUiThread { showResult(barcode.data, product, verdict) } // UI changes only on the main thread
            }
        })

        // 4. The view: camera preview with highlights and a viewfinder.
        val dataCaptureView = DataCaptureView.newInstance(this, dataCaptureContext)
        setContentView(dataCaptureView)
        val overlay = BarcodeCaptureOverlay.newInstance(barcodeCapture, dataCaptureView)
        overlay.viewfinder = RectangularViewfinder(RectangularViewfinderStyle.ROUNDED)
    }

    override fun onResume() {
        super.onResume()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onPause() {
        // Stop scanning first: the camera turns off asynchronously and may still deliver frames.
        barcodeCapture.isEnabled = false
        camera?.switchToDesiredState(FrameSourceState.OFF)
        super.onPause()
    }

    override fun onDestroy() {
        dataCaptureContext.removeCurrentMode()
        super.onDestroy()
    }

    private fun startCamera() {
        barcodeCapture.isEnabled = true
        camera?.switchToDesiredState(FrameSourceState.ON)
    }

    private fun showResult(code: String?, product: Product?, verdict: Verdict) {
        val header = product?.let { "${it.brand}\n${it.name}" } ?: "Barcode $code"
        val reasons = verdict.reasons.joinToString("\n") { "• $it" }
        val footer = if (needs.isEmpty) "" else "\n\n${needs.summary()}"
        AlertDialog.Builder(this)
            .setTitle(verdict.status.label)
            .setMessage("$header\n\n$reasons$footer")
            .setCancelable(false)
            .setPositiveButton("Scan next") { _, _ -> barcodeCapture.isEnabled = true }
            .show()
    }
}
