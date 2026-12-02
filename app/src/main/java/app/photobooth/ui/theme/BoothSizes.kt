package app.photobooth.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Booth sizes by screen width: on a tablet (>= 600 dp) everything is large so it can be
 * read from 1 meter away; on a phone it shrinks so it fits.
 */
data class BoothSizes(
    val screenPadding: Dp,
    val titleText: TextUnit,
    val messageText: TextUnit,
    val buttonTextMax: TextUnit,
    val buttonTextMin: TextUnit,
    val buttonMinHeight: Dp,
    val buttonMaxWidth: Dp,
    val countdownText: TextUnit,
)

private val PhoneSizes = BoothSizes(
    screenPadding = 24.dp,
    titleText = 32.sp,
    messageText = 20.sp,
    buttonTextMax = 28.sp,
    buttonTextMin = 16.sp,
    buttonMinHeight = 72.dp,
    buttonMaxWidth = 420.dp,
    countdownText = 180.sp,
)

private val TabletSizes = BoothSizes(
    screenPadding = 48.dp,
    titleText = 44.sp,
    messageText = 28.sp,
    buttonTextMax = 40.sp,
    buttonTextMin = 20.sp,
    buttonMinHeight = 96.dp,
    buttonMaxWidth = 560.dp,
    countdownText = 300.sp,
)

val LocalBoothSizes = staticCompositionLocalOf { TabletSizes }

@Composable
fun boothSizesForScreen(): BoothSizes =
    if (LocalConfiguration.current.screenWidthDp >= 600) TabletSizes else PhoneSizes
