package app.photobooth.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner

/** Turns on the front camera (CameraX), tied to the screen's lifecycle. */
class CameraController(private val context: Context) {

    /**
     * Shows the front camera preview on [surfaceProvider].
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
        val provider = ProcessCameraProvider.awaitInstance(context)
        val preview = Preview.Builder().build().also { it.surfaceProvider = surfaceProvider }
        provider.unbindAll()
        val camera = provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview)

        val cameraState = camera.cameraInfo.cameraState
        cameraState.removeObservers(lifecycleOwner)
        cameraState.observe(lifecycleOwner) { state ->
            val error = state.error
            if (error != null && error.type == CameraState.ErrorType.CRITICAL) {
                onCriticalError(IllegalStateException("Camera error ${error.code}", error.cause))
            }
        }
    }
}
