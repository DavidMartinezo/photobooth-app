package app.photobooth.camera

/** Takes original photos. Implemented by [CameraController] with CameraX. */
fun interface PhotoCamera<OriginalPhoto> {
    /** Takes one original photo, NOT mirrored. Throws if the camera fails. */
    suspend fun takePhoto(): OriginalPhoto
}
