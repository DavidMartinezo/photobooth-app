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

/** Inicio: vista previa de la cámara frontal de fondo y el botón grande. */
@Composable
fun InicioScreen() {
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    var cameraFailed by rememberSaveable { mutableStateOf(false) }

    if (cameraFailed) {
        FriendlyMessage(
            message = R.string.camara_error_mensaje,
            buttonText = R.string.volver_a_intentar,
            onButtonClick = {
                cameraFailed = false
                attempt++
            },
        )
        return
    }

    Box(Modifier.fillMaxSize()) {
        CameraPreview(
            attempt = attempt,
            onError = { cameraFailed = true },
            modifier = Modifier.fillMaxSize(),
        )
        BigButton(
            text = stringResource(R.string.inicio_tomate_la_foto),
            onClick = { /* La sesión llega en el ticket #3. */ },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 64.dp),
        )
    }
}
