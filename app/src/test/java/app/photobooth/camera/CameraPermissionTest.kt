package app.photobooth.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraPermissionTest {

    @Test
    fun `cuando el permiso esta concedido la cabina puede usar la camara`() {
        assertEquals(
            CameraPermission.Concedido,
            cameraPermissionState(granted = true, askedBefore = true, shouldShowRationale = false),
        )
    }

    @Test
    fun `la primera vez que abre la app se pide el permiso`() {
        assertEquals(
            CameraPermission.Pedir,
            cameraPermissionState(granted = false, askedBefore = false, shouldShowRationale = false),
        )
    }

    @Test
    fun `si el invitado lo nego una vez se muestra el mensaje amable y se puede volver a pedir`() {
        assertEquals(
            CameraPermission.Negado,
            cameraPermissionState(granted = false, askedBefore = true, shouldShowRationale = true),
        )
    }

    @Test
    fun `si Android ya no deja volver a pedirlo el operador debe abrir los ajustes`() {
        assertEquals(
            CameraPermission.NegadoPermanente,
            cameraPermissionState(granted = false, askedBefore = true, shouldShowRationale = false),
        )
    }
}
