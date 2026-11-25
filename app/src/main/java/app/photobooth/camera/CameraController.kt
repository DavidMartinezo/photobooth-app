package app.photobooth.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner

/** Enciende la cámara frontal (CameraX) ligada al ciclo de vida de la pantalla. */
class CameraController(private val context: Context) {

    /**
     * Muestra la vista previa de la cámara frontal en [surfaceProvider].
     *
     * Lanza una excepción si la cámara no se puede abrir. Si la cámara falla después
     * (por ejemplo, se desconecta), avisa con [onCriticalError]. Los errores que CameraX
     * recupera solo (cámara ocupada por otra app un momento) no se reportan.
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
                onCriticalError(IllegalStateException("Error de cámara ${error.code}", error.cause))
            }
        }
    }
}
