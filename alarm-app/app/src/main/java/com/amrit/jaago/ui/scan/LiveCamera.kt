package com.amrit.jaago.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.amrit.jaago.vision.middleSquare
import com.google.mlkit.common.MlKit
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/** Stands in for the camera in pictures and tests, where there is none. */
val LocalPretendCamera = staticCompositionLocalOf<(@Composable (Modifier) -> Unit)?> { null }

/** May we use the camera, and a way to ask. */
@Stable
class CameraLeave(granted: Boolean) {
    var granted by mutableStateOf(granted)
        internal set
    internal var ask: () -> Unit = {}

    fun request() {
        asking = true
        ask()
    }

    companion object {
        /**
         * Android's own question may be on top. The ringing screen reads this, so it
         * does not jump in front of the question before somebody could answer it.
         */
        @Volatile
        var asking = false
    }
}

@Composable
fun rememberCameraLeave(): CameraLeave {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val pretend = LocalPretendCamera.current
    fun allowed() = pretend != null ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    val leave = remember { CameraLeave(allowed()) }
    // It may have been switched on in the phone's settings meanwhile.
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { leave.granted = allowed() } }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { leave.granted = it }
    leave.ask = { runCatching { launcher.launch(Manifest.permission.CAMERA) } }
    return leave
}

/** The flashlight next to the camera. */
@Stable
class Torch {
    internal var camera: Camera? = null
    var exists by mutableStateOf(false)
        internal set
    var on by mutableStateOf(false)
        private set

    fun toggle() {
        on = !on
        runCatching { camera?.cameraControl?.enableTorch(on) }
    }
}

/** Looks at the camera's pictures, one after the other, on a thread of its own. */
interface Eye {
    /** Colour pictures, or the camera's own format, which the code reader likes best. */
    val colour: Boolean

    /** Has to close the [frame] when it has seen enough of it. */
    fun look(frame: ImageProxy)

    fun close()
}

/** The back camera on the whole of [modifier], with somebody looking at what it sees. */
@Composable
fun LiveCamera(torch: Torch, modifier: Modifier = Modifier, onFailure: () -> Unit, eye: (Context) -> Eye) {
    val pretend = LocalPretendCamera.current
    if (pretend != null) {
        LaunchedEffect(Unit) { torch.exists = true }
        pretend(modifier)
        return
    }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val failed by rememberUpdatedState(onFailure)
    val view = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // Fades and slides together with the rest of the screen.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    // When the last picture came. A camera that sends nothing is as good as a closed one.
    val last = remember { AtomicLong() }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            last.set(SystemClock.elapsedRealtime())
            while (SystemClock.elapsedRealtime() - last.get() < SILENT_MS) delay(1000)
            Log.w(TAG, "No pictures from the camera")
            failed()
        }
    }

    DisposableEffect(owner) {
        val worker = Executors.newSingleThreadExecutor()
        var release: () -> Unit = {}
        var looking: Eye? = null
        var gone = false
        val waiting = ProcessCameraProvider.getInstance(context)
        waiting.addListener({
            if (gone) return@addListener
            try {
                val e = eye(context)
                looking = e
                // What is looked at has to be what is shown, so both pictures have the same shape.
                fun shape() = ResolutionSelector.Builder().setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                val sharp = ResolutionStrategy(
                    if (e.colour) Size(1280, 960) else Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
                val preview = Preview.Builder().setResolutionSelector(shape().build()).build()
                    .also { it.setSurfaceProvider(view.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(shape().setResolutionStrategy(sharp).build())
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .apply { if (e.colour) setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888) }
                    .build()
                analysis.setAnalyzer(worker) { frame ->
                    last.set(SystemClock.elapsedRealtime())
                    e.look(frame)
                    last.set(SystemClock.elapsedRealtime())
                }
                val p = waiting.get()
                release = { p.unbind(preview, analysis) }
                p.unbindAll()
                torch.camera = p.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis).also {
                    torch.exists = it.cameraInfo.hasFlashUnit()
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Could not open the camera", t)
                failed()
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            gone = true
            torch.camera = null
            // Not everything: two missions with the camera overlap for a moment, and by now it belongs to the next.
            runCatching { release() }
            // After the picture that is being looked at, not under its feet.
            worker.execute { runCatching { looking?.close() } }
            worker.shutdown()
        }
    }
    AndroidView(factory = { view }, modifier = modifier)
}

/** Reads every barcode and QR code. [found] can fire many times a second. Everything happens on the phone. */
internal fun codeEye(context: Context, found: (value: String, format: String) -> Unit): Eye = CodeEye(scanner(context), found)

private class CodeEye(private val scanner: BarcodeScanner, private val found: (String, String) -> Unit) : Eye {
    override val colour = false

    override fun look(frame: ImageProxy) {
        val image = frame.image ?: return frame.close()
        scanner.process(InputImage.fromMediaImage(image, frame.imageInfo.rotationDegrees))
            .addOnSuccessListener { codes ->
                codes.firstOrNull { !it.rawValue.isNullOrBlank() }?.let { found(it.rawValue.orEmpty(), formatName(it.format)) }
            }
            .addOnFailureListener { Log.w(TAG, "Scan failed", it) }
            .addOnCompleteListener { frame.close() }
    }

    override fun close() = scanner.close()
}

/** Gives the middle square of every picture, upright, to [seen], on the camera's own thread. */
internal class SquareEye(private val gone: () -> Unit = {}, private val seen: (Bitmap) -> Unit) : Eye {
    override val colour = true

    override fun look(frame: ImageProxy) {
        try {
            seen(middleSquare(frame.toBitmap(), frame.imageInfo.rotationDegrees))
        } catch (t: Throwable) {
            Log.w(TAG, "Could not look at the picture", t)
        } finally {
            frame.close()
        }
    }

    override fun close() = gone()
}

private fun scanner(context: Context): BarcodeScanner {
    val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build()
    return try {
        BarcodeScanning.getClient(options)
    } catch (e: IllegalStateException) {
        // The process was started before the phone was first unlocked, so the
        // library has not set itself up yet.
        MlKit.initialize(context.applicationContext)
        BarcodeScanning.getClient(options)
    }
}

private fun formatName(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR code"
    Barcode.FORMAT_EAN_13 -> "EAN 13"
    Barcode.FORMAT_EAN_8 -> "EAN 8"
    Barcode.FORMAT_UPC_A -> "UPC A"
    Barcode.FORMAT_UPC_E -> "UPC E"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "Aztec"
    else -> "Barcode"
}

private const val TAG = "AriseCamera"

/** No camera takes this long to open. */
private const val SILENT_MS = 12_000
