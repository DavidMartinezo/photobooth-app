package app.photobooth.ui

import android.util.Log
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.photobooth.camera.CameraController
import kotlinx.coroutines.CancellationException

/**
 * Vista previa de la cámara frontal a pantalla completa. PreviewView la espeja sola
 * (como un espejo), que es lo que el invitado espera ver mientras posa.
 *
 * Cambiar [attempt] vuelve a intentar encender la cámara.
 */
@Composable
fun CameraPreview(attempt: Int, onError: (Throwable) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnError by rememberUpdatedState(onError)
    val controller = remember(context) { CameraController(context) }
    val previewView = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    LaunchedEffect(attempt, lifecycleOwner) {
        try {
            controller.startPreview(lifecycleOwner, previewView.surfaceProvider) { error ->
                Log.e("CameraPreview", "La cámara falló", error)
                currentOnError(error)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("CameraPreview", "No se pudo encender la cámara", e)
            currentOnError(e)
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
