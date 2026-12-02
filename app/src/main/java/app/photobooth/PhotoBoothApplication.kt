package app.photobooth

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import app.photobooth.booth.BoothViewModel
import app.photobooth.booth.SystemBoothClock
import app.photobooth.camera.CameraController
import app.photobooth.composer.PhotoComposer
import app.photobooth.printing.SystemPrintPrinter
import app.photobooth.storage.PhotoRepository

/** Holds the app's single instances (camera, printer…) and wires them together. */
class PhotoBoothApplication : Application() {

    val camera by lazy { CameraController(this) }
    val printer by lazy { SystemPrintPrinter() }

    fun newBoothViewModel(): BoothViewModel<Bitmap, Bitmap> = BoothViewModel(
        camera = camera,
        composer = PhotoComposer(),
        storage = PhotoRepository(this),
        printer = printer,
        clock = SystemBoothClock,
    )
}

/** The app's single instances, from any screen or activity. */
val Context.boothApp: PhotoBoothApplication
    get() = applicationContext as PhotoBoothApplication
