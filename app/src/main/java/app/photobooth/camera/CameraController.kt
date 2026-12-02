package app.photobooth.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * The front camera (CameraX): live preview tied to the screen's lifecycle, plus full
 * resolution photos. One per app, so the screen and the session share the same camera.
 */
class CameraController(context: Context) : PhotoCamera<Bitmap> {

    private val context = context.applicationContext

    private val imageCapture = ImageCapture.Builder()
        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
        .setResolutionSelector(
            ResolutionSelector.Builder()
                .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                .build(),
        )
        .build()

    private var provider: ProcessCameraProvider? = null

    /** Turns the camera off while the screen doesn't show it (sheet preview, messages). */
    fun stop() {
        provider?.unbindAll()
    }

    /**
     * Shows the front camera preview on [surfaceProvider] and gets ready to take photos.
     *
     * Throws if the camera can't be opened. If the camera fails later (e.g. it disconnects),
     * reports it through [onCriticalError]. Errors CameraX recovers from on its own (camera
     * briefly in use by another app) are not reported.
     */
    suspend fun startPreview(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        onCriticalError: (Throwable) -> Unit,
    ) {
        val provider = ProcessCameraProvider.awaitInstance(context).also { this.provider = it }
        val preview = Preview.Builder().build().also { it.surfaceProvider = surfaceProvider }
        provider.unbindAll()
        val camera = provider.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_FRONT_CAMERA,
            preview,
            imageCapture,
        )

        val cameraState = camera.cameraInfo.cameraState
        cameraState.removeObservers(lifecycleOwner)
        cameraState.observe(lifecycleOwner) { state ->
            val error = state.error
            if (error != null && error.type == CameraState.ErrorType.CRITICAL) {
                onCriticalError(IllegalStateException("Camera error ${error.code}", error.cause))
            }
        }
    }

    /**
     * Takes a full resolution photo, upright. In-memory captures come straight from the
     * sensor, so unlike the preview they are NOT mirrored, which is what the sheet needs.
     */
    override suspend fun takePhoto(): Bitmap {
        val image = suspendCancellableCoroutine { continuation ->
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        continuation.resume(image) { _, captured, _ -> captured.close() }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        continuation.resumeWithException(exception)
                    }
                },
            )
        }
        return withContext(Dispatchers.Default) {
            image.use { it.toBitmap().rotated(it.imageInfo.rotationDegrees) }
        }
    }

    private fun Bitmap.rotated(degrees: Int): Bitmap {
        if (degrees == 0) return this
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        // Free the unrotated copy right away: two full resolution photos don't fit for long.
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true).also { recycle() }
    }
}
