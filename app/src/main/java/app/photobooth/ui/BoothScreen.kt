package app.photobooth.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.photobooth.PhotoBoothApplication
import app.photobooth.R
import app.photobooth.booth.BoothState
import app.photobooth.booth.BoothViewModel
import app.photobooth.booth.ErrorReason
import app.photobooth.camera.CameraController
import app.photobooth.ui.theme.LocalBoothSizes

/** The booth as guests see it: one screen per step of the session. */
@Composable
fun BoothScreen() {
    val app = LocalContext.current.applicationContext as PhotoBoothApplication
    val booth: BoothViewModel<Bitmap, Bitmap> = viewModel { app.newBoothViewModel() }
    val state by booth.state.collectAsStateWithLifecycle()

    when (val current = state) {
        // One branch for the three steps over the camera, so the preview isn't restarted.
        BoothState.Home, is BoothState.Countdown, BoothState.Capturing -> CameraStage(
            state = current,
            camera = app.camera,
            onStart = booth::startSession,
            onCameraError = { booth.cameraFailed() },
        )
        is BoothState.Preview -> SheetPreview(sheet = current.sheet, onPrint = booth::print)
        BoothState.Printing -> FriendlyMessage(message = R.string.printing_pick_up)
        is BoothState.Error -> when (current.reason) {
            ErrorReason.Camera -> FriendlyMessage(
                message = R.string.camera_error_message,
                buttonText = R.string.try_again,
                onButtonClick = booth::dismissError,
            )
            ErrorReason.Sheet -> FriendlyMessage(
                message = R.string.sheet_error_message,
                buttonText = R.string.try_again,
                onButtonClick = booth::dismissError,
            )
            // No button: the booth goes back to Home on its own.
            ErrorReason.Print -> FriendlyMessage(message = R.string.print_error_message)
        }
    }
}

/** Mirrored camera preview with what goes on top: the button, the countdown or the flash. */
@Composable
private fun CameraStage(
    state: BoothState<Bitmap>,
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

/** Full white screen that fades out: the guests know the photo was taken. */
@Composable
private fun WhiteFlash() {
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(Unit) { alpha.animateTo(0f, tween(durationMillis = 600)) }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            .background(Color.White),
    )
}

/** The sheet exactly as it will be printed (not mirrored) and the "Print" button. */
@Composable
private fun SheetPreview(sheet: Bitmap, onPrint: () -> Unit) {
    val sizes = LocalBoothSizes.current
    val image = remember(sheet) { sheet.asImageBitmap() }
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
        BigButton(text = stringResource(R.string.preview_print), onClick = onPrint)
    }
}
