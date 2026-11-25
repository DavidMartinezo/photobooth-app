package app.photobooth.camera

/** Qué debe mostrar la cabina según el estado del permiso de cámara. */
enum class CameraPermission {
    /** La cámara se puede usar. */
    Concedido,

    /** Nunca se ha pedido: pedirlo ya. */
    Pedir,

    /** Se negó, pero Android deja volver a pedirlo: mensaje amable + "Permitir cámara". */
    Negado,

    /** Android ya no muestra el diálogo: mensaje + "Abrir ajustes". */
    NegadoPermanente,
}

/**
 * @param askedBefore si en esta ejecución ya se lanzó la solicitud del permiso.
 * @param shouldShowRationale lo que devuelve `shouldShowRequestPermissionRationale`.
 */
fun cameraPermissionState(
    granted: Boolean,
    askedBefore: Boolean,
    shouldShowRationale: Boolean,
): CameraPermission = when {
    granted -> CameraPermission.Concedido
    !askedBefore -> CameraPermission.Pedir
    shouldShowRationale -> CameraPermission.Negado
    else -> CameraPermission.NegadoPermanente
}
