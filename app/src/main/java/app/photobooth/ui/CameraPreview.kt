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

private const val TAG = "CameraPreview"

/**
 * Full-screen front camera preview. PreviewView mirrors it automatically, which is what
 * guests expect to see while they pose.
 *
 * Changing [retryKey] tries to turn the camera on again.
 */
@Composable
fun CameraPreview(retryKey: Int, onError: (Throwable) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnError by rememberUpdatedState(onError)
    val controller = remember(context) { CameraController(context) }
    val previewView = remember(context) {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    LaunchedEffect(retryKey, lifecycleOwner) {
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

    AndroidView(factory = { previewView }, modifier = modifier)
}
