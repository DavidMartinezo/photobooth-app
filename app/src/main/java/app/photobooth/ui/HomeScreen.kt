package app.photobooth.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.photobooth.R

/** Home ("Inicio"): front camera preview in the background and the big button. */
@Composable
fun HomeScreen() {
    var retryKey by rememberSaveable { mutableIntStateOf(0) }
    var cameraFailed by rememberSaveable { mutableStateOf(false) }

    if (cameraFailed) {
        FriendlyMessage(
            message = R.string.camera_error_message,
            buttonText = R.string.try_again,
            onButtonClick = {
                cameraFailed = false
                retryKey++
            },
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        CameraPreview(
            retryKey = retryKey,
            onError = { cameraFailed = true },
            modifier = Modifier.fillMaxSize(),
        )
        BigButton(
            text = stringResource(R.string.home_take_photo),
            onClick = { /* The session arrives in ticket #3. */ },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 64.dp),
        )
    }
}
