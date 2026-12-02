package app.photobooth.camera

/** What the booth should show, given the state of the camera permission. */
enum class CameraPermission {
    /** The camera can be used. */
    Granted,

    /** Never requested yet: request it now. */
    NotAskedYet,

    /** Denied, but Android allows asking again: friendly message + "Allow camera". */
    Denied,

    /** Android no longer shows the dialog: message + "Open settings". */
    PermanentlyDenied,
}

/**
 * @param askedBefore whether the permission request was already launched in this run.
 * @param shouldShowRationale what `shouldShowRequestPermissionRationale` returns.
 */
fun cameraPermissionState(
    granted: Boolean,
    askedBefore: Boolean,
    shouldShowRationale: Boolean,
): CameraPermission = when {
    granted -> CameraPermission.Granted
    !askedBefore -> CameraPermission.NotAskedYet
    shouldShowRationale -> CameraPermission.Denied
    else -> CameraPermission.PermanentlyDenied
}
