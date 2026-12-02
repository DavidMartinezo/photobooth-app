package app.photobooth.ui

import android.util.Log
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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

private const val TAG = "CameraPreview"

/**
 * Full-screen front camera preview. PreviewView mirrors it automatically, which is what
 * guests expect to see while they pose. The camera is turned on each time this enters the
 * screen and off when it leaves, so coming back (e.g. after an error message) retries.
 */
@Composable
fun CameraPreview(controller: CameraController, onError: (Throwable) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnError by rememberUpdatedState(onError)
    val previewView = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    LaunchedEffect(controller, lifecycleOwner) {
        try {
            controller.startPreview(lifecycleOwner, previewView.surfaceProvider) { error ->
                Log.e(TAG, "Camera failed", error)
                currentOnError(error)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Could not turn on the camera", e)
            currentOnError(e)
        }
    }

    DisposableEffect(controller) {
        onDispose { controller.stop() }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
