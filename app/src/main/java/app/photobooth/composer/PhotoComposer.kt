package app.photobooth.composer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Composes the printed sheet: 4x6" portrait at 300 dpi. No frame yet. */
class PhotoComposer : SheetComposer<Bitmap, Bitmap> {

    override suspend fun compose(photo: Bitmap): Bitmap = withContext(Dispatchers.Default) {
        val sheet = Bitmap.createBitmap(SHEET_WIDTH, SHEET_HEIGHT, Bitmap.Config.ARGB_8888)
        val target = Rect(0, 0, SHEET_WIDTH, SHEET_HEIGHT)
        Canvas(sheet).drawBitmap(photo, centerCrop(photo.width, photo.height, target), target, Paint(Paint.FILTER_BITMAP_FLAG))
        sheet
    }

    /** The largest centered part of a [width]x[height] photo with the same proportions as [target]. */
    private fun centerCrop(width: Int, height: Int, target: Rect): Rect {
        val targetRatio = target.width().toFloat() / target.height()
        return if (width.toFloat() / height > targetRatio) {
            val cropWidth = (height * targetRatio).toInt()
            val left = (width - cropWidth) / 2
            Rect(left, 0, left + cropWidth, height)
        } else {
            val cropHeight = (width / targetRatio).toInt()
            val top = (height - cropHeight) / 2
            Rect(0, top, width, top + cropHeight)
        }
    }

    companion object {
        /** 4x6" at 300 dpi, portrait. */
        const val SHEET_WIDTH = 1200
        const val SHEET_HEIGHT = 1800
    }
}
