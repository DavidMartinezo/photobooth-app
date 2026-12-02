package app.photobooth.composer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Real pixel drawing (NATIVE graphics). On SDK 36 Robolectric 4.16 silently draws nothing
// on Windows, so these tests pin SDK 34; drawing a Bitmap works the same on both.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PhotoComposerTest {

    private val composer = PhotoComposer()

    /** A photo made of equal-thickness color bands, side by side or stacked. */
    private fun bands(width: Int, height: Int, sideBySide: Boolean, vararg sizesAndColors: Pair<Int, Int>): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        var start = 0f
        for ((size, color) in sizesAndColors) {
            val paint = Paint().apply { this.color = color }
            if (sideBySide) canvas.drawRect(start, 0f, start + size, height.toFloat(), paint)
            else canvas.drawRect(0f, start, width.toFloat(), start + size, paint)
            start += size
        }
        return bitmap
    }

    private fun Bitmap.colorAt(x: Int, y: Int) = getPixel(x, y) or 0xFF000000.toInt()

    /** Checks the four corners and the center: a sheet filled edge to edge with [color]. */
    private fun assertFilledWith(color: Int, sheet: Bitmap) {
        for ((x, y) in listOf(10 to 10, 1190 to 10, 600 to 900, 10 to 1790, 1190 to 1790)) {
            assertEquals("pixel ($x, $y)", color, sheet.colorAt(x, y))
        }
    }

    @Test
    fun `a wide photo fills the whole 4x6 sheet, cropping its sides`() = runTest {
        // Only the green middle fits a 2:3 crop of a 600x300 photo (x 200..400).
        val photo = bands(600, 300, sideBySide = true, 150 to Color.BLUE, 300 to Color.GREEN, 150 to Color.RED)

        val sheet = composer.compose(photo)

        assertEquals(1200, sheet.width)
        assertEquals(1800, sheet.height)
        assertFilledWith(Color.GREEN, sheet)
    }

    @Test
    fun `the sheet is not mirrored - what was on the left of the photo stays on the left`() = runTest {
        // A 2:3 crop of a 300x300 photo keeps x 50..250: blue on the left, red on the right.
        val photo = bands(300, 300, sideBySide = true, 100 to Color.BLUE, 100 to Color.GREEN, 100 to Color.RED)

        val sheet = composer.compose(photo)

        assertEquals(Color.BLUE, sheet.colorAt(20, 900))
        assertEquals(Color.GREEN, sheet.colorAt(600, 900))
        assertEquals(Color.RED, sheet.colorAt(1180, 900))
    }

    @Test
    fun `a tall photo fills the whole sheet, cropping its top and bottom`() = runTest {
        // Only the green middle fits a 2:3 crop of a 300x900 photo (y 225..675).
        val photo = bands(300, 900, sideBySide = false, 225 to Color.BLUE, 450 to Color.GREEN, 225 to Color.RED)

        val sheet = composer.compose(photo)

        assertFilledWith(Color.GREEN, sheet)
    }
}
