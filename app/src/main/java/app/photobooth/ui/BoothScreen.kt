package app.photobooth.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.photobooth.boothApp
import app.photobooth.R
import app.photobooth.booth.BoothState
import app.photobooth.booth.BoothViewModel
import app.photobooth.booth.ErrorReason
import app.photobooth.camera.CameraController
import app.photobooth.ui.theme.LocalBoothSizes

/** The booth as guests see it: one screen per step of the session. */
@Composable
fun BoothScreen() {
    val app = LocalContext.current.boothApp
    val booth: BoothViewModel<Bitmap, Bitmap> = viewModel { app.newBoothViewModel() }
    val state by booth.state.collectAsStateWithLifecycle()

    val current = state
    // One call site for all the steps over the camera, so the preview isn't restarted.
    if (current.showsCamera) {
        CameraStage(
            state = current,
            camera = app.camera,
            onStart = booth::startSession,
            onCameraError = { booth.cameraFailed() },
        )
        return
    }
    when (current) {
        is BoothState.Preview -> SheetPreview(preview = current, onRetake = booth::retake, onPrint = booth::print)
        BoothState.Printing -> FriendlyMessage(message = R.string.printing_pick_up)
        is BoothState.Error -> ErrorMessage(current.reason, onTryAgain = booth::dismissError)
        else -> Unit
    }
}

@Composable
private fun ErrorMessage(reason: ErrorReason, onTryAgain: () -> Unit) {
    when (reason) {
        ErrorReason.Camera -> FriendlyMessage(R.string.camera_error_message, MessageButton(R.string.try_again, onTryAgain))
        ErrorReason.Sheet -> FriendlyMessage(R.string.sheet_error_message, MessageButton(R.string.try_again, onTryAgain))
        // No button: the booth goes back to Home on its own.
        ErrorReason.Print -> FriendlyMessage(message = R.string.print_error_message)
    }
}

/** Mirrored camera preview with what goes on top: the button, the countdown or the flash. */
@Composable
private fun CameraStage(
    state: BoothState<Bitmap, Bitmap>,
    camera: CameraController,
    onStart: () -> Unit,
    onCameraError: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        CameraPreview(controller = camera, onError = { onCameraError() }, modifier = Modifier.fillMaxSize())
        when (state) {
            BoothState.Home -> StartButton(onStart)
            is BoothState.Countdown -> CountdownNumber(state.secondsLeft)
            BoothState.Capturing -> WhiteFlash()
            else -> Unit
        }
    }
}

@Composable
private fun BoxScope.StartButton(onStart: () -> Unit) {
    BigButton(
        text = stringResource(R.string.home_take_photo),
        onClick = onStart,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 64.dp),
    )
}

@Composable
private fun BoxScope.CountdownNumber(secondsLeft: Int) {
    Text(
        text = secondsLeft.toString(),
        modifier = Modifier.align(Alignment.Center),
        color = Color.White,
        fontSize = LocalBoothSizes.current.countdownText,
        style = TextStyle(shadow = Shadow(color = Color.Black, blurRadius = 24f)),
    )
}

/**
 * Full white screen for as long as the photo is being taken: the guests know the photo is
 * happening, and the white screen lights their faces like a real flash.
 */
@Composable
private fun WhiteFlash() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White),
    )
}

/**
 * The sheet exactly as it will be printed (not mirrored), the seconds until it prints itself,
 * "Retake" while the guest still has it, and "Print".
 */
@Composable
private fun SheetPreview(preview: BoothState.Preview<Bitmap, Bitmap>, onRetake: () -> Unit, onPrint: () -> Unit) {
    val sizes = LocalBoothSizes.current
    val image = remember(preview.sheet) { preview.sheet.asImageBitmap() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(sizes.screenPadding),
        verticalArrangement = Arrangement.spacedBy(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            bitmap = image,
            contentDescription = stringResource(R.string.preview_sheet_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.preview_prints_itself_in, preview.secondsUntilPrint),
            fontSize = sizes.messageText,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            if (preview.canRetake) {
                BigButton(
                    text = stringResource(R.string.preview_retake),
                    onClick = onRetake,
                    modifier = Modifier.weight(1f),
                )
            }
            BigButton(
                text = stringResource(R.string.preview_print),
                onClick = onPrint,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
