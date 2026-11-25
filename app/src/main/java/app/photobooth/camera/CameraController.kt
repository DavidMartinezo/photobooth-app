package app.photobooth.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.lifecycle.LifecycleOwner

/** Enciende la cámara frontal (CameraX) ligada al ciclo de vida de la pantalla. */
class CameraController(private val context: Context) {

    /**
     * Muestra la vista previa de la cámara frontal en [surfaceProvider].
     * Lanza una excepción si la cámara no se puede abrir; quien llama muestra un mensaje amable.
     */
    suspend fun startPreview(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        val provider = ProcessCameraProvider.awaitInstance(context)
        val preview = Preview.Builder().build().also { it.surfaceProvider = surfaceProvider }
        provider.unbindAll()
        provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview)
    }
}
