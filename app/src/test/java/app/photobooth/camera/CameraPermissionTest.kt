package app.photobooth.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraPermissionTest {

    @Test
    fun `when the permission is granted the booth can use the camera`() {
        assertEquals(
            CameraPermission.Granted,
            cameraPermissionState(granted = true, askedBefore = true, shouldShowRationale = false),
        )
    }

    @Test
    fun `on first launch the permission is requested`() {
        assertEquals(
            CameraPermission.NotAskedYet,
            cameraPermissionState(granted = false, askedBefore = false, shouldShowRationale = false),
        )
    }

    @Test
    fun `after one denial a friendly message offers to ask again`() {
        assertEquals(
            CameraPermission.Denied,
            cameraPermissionState(granted = false, askedBefore = true, shouldShowRationale = true),
        )
    }

    @Test
    fun `when Android no longer shows the dialog the operator must open settings`() {
        assertEquals(
            CameraPermission.PermanentlyDenied,
            cameraPermissionState(granted = false, askedBefore = true, shouldShowRationale = false),
        )
    }
}
