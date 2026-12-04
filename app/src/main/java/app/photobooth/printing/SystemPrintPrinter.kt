package app.photobooth.printing

import android.app.Activity
import android.graphics.Bitmap
import androidx.print.PrintHelper
import app.photobooth.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Prints through Android's print dialog (PrintHelper). Fallback printer, and the way to test
 * the flow without a printer: choose "Save as PDF" in the dialog.
 *
 * The dialog can only open from a screen, so the activity [attach]es itself while it lives.
 */
class SystemPrintPrinter : PhotoPrinter<Bitmap> {

    private var activity: Activity? = null

    fun attach(activity: Activity) {
        this.activity = activity
    }

    fun detach(activity: Activity) {
        if (this.activity === activity) this.activity = null
    }

    /**
     * Opens the print dialog once per copy (Android doesn't let an app preset the number of
     * copies); returns when the last one closes (printed or cancelled).
     */
    override suspend fun print(sheet: Bitmap, copies: Int) {
        repeat(copies) { printOnce(sheet) }
    }

    private suspend fun printOnce(sheet: Bitmap) = withContext(Dispatchers.Main) {
        val activity = activity ?: error("No screen to show the print dialog on")
        val helper = PrintHelper(activity).apply {
            scaleMode = PrintHelper.SCALE_MODE_FILL
            orientation = PrintHelper.ORIENTATION_PORTRAIT
            colorMode = PrintHelper.COLOR_MODE_COLOR
        }
        suspendCancellableCoroutine { continuation ->
            helper.printBitmap(activity.getString(R.string.app_name), sheet) { continuation.resume(Unit) }
        }
    }
}
