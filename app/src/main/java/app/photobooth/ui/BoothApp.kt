package app.photobooth.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.photobooth.R
import app.photobooth.camera.CameraPermission
import app.photobooth.camera.cameraPermissionState

/** Raíz de la cabina: primero el permiso de cámara, luego Inicio. */
@Composable
fun BoothApp(shouldShowCameraRationale: () -> Boolean) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    // Se guarda como estado para que un segundo "No permitir" sí cambie la pantalla
    // (de "Permitir cámara" a "Abrir ajustes").
    var rationale by remember { mutableStateOf(shouldShowCameraRationale()) }

    // Al volver de los ajustes de Android el permiso pudo haber cambiado.
    LifecycleResumeEffect(Unit) {
        granted = context.hasCameraPermission()
        rationale = shouldShowCameraRationale()
        onPauseOrDispose { }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        askedBefore = true
        granted = it
        rationale = shouldShowCameraRationale()
    }

    val state = cameraPermissionState(granted, askedBefore, rationale)

    LaunchedEffect(state) {
        if (state == CameraPermission.Pedir) launcher.launch(Manifest.permission.CAMERA)
    }

    when (state) {
        CameraPermission.Concedido -> InicioScreen()
        CameraPermission.Pedir -> Unit // El diálogo de Android está encima.
        CameraPermission.Negado -> FriendlyMessage(
            title = R.string.permiso_camara_titulo,
            message = R.string.permiso_camara_mensaje,
            buttonText = R.string.permiso_camara_permitir,
            onButtonClick = { launcher.launch(Manifest.permission.CAMERA) },
        )
        CameraPermission.NegadoPermanente -> FriendlyMessage(
            title = R.string.permiso_camara_titulo,
            message = R.string.permiso_camara_mensaje_ajustes,
            buttonText = R.string.permiso_camara_abrir_ajustes,
            onButtonClick = { context.openAppSettings() },
        )
    }
}

private fun Context.hasCameraPermission() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
    )
}
