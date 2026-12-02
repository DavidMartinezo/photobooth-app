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

/** App root: camera permission first, then the Home screen. */
@Composable
fun PhotoBoothApp(shouldShowCameraRationale: () -> Boolean) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }
    // Kept as state so a second "Don't allow" actually changes the screen
    // (from "Allow camera" to "Open settings").
    var rationale by remember { mutableStateOf(shouldShowCameraRationale()) }

    // The permission may have changed while the operator was in Android settings.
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
        if (state == CameraPermission.NotAskedYet) launcher.launch(Manifest.permission.CAMERA)
    }

    when (state) {
        CameraPermission.Granted -> HomeScreen()
        CameraPermission.NotAskedYet -> Unit // Android's permission dialog is on top.
        CameraPermission.Denied -> FriendlyMessage(
            title = R.string.camera_permission_title,
            message = R.string.camera_permission_message,
            buttonText = R.string.camera_permission_allow,
            onButtonClick = { launcher.launch(Manifest.permission.CAMERA) },
        )
        CameraPermission.PermanentlyDenied -> FriendlyMessage(
            title = R.string.camera_permission_title,
            message = R.string.camera_permission_message_settings,
            buttonText = R.string.camera_permission_open_settings,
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
