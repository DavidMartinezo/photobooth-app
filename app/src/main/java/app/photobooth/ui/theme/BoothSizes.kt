package app.photobooth.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tamaños de la cabina según el ancho de la pantalla: en tablet (≥ 600 dp) todo es grande
 * para leerse a 1 metro; en teléfono se reduce para que quepa.
 */
data class BoothSizes(
    val screenPadding: Dp,
    val titleText: TextUnit,
    val messageText: TextUnit,
    val buttonTextMax: TextUnit,
    val buttonTextMin: TextUnit,
    val buttonMinHeight: Dp,
    val buttonMaxWidth: Dp,
)

private val PhoneSizes = BoothSizes(
    screenPadding = 24.dp,
    titleText = 32.sp,
    messageText = 20.sp,
    buttonTextMax = 28.sp,
    buttonTextMin = 16.sp,
    buttonMinHeight = 72.dp,
    buttonMaxWidth = 420.dp,
)

private val TabletSizes = BoothSizes(
    screenPadding = 48.dp,
    titleText = 44.sp,
    messageText = 28.sp,
    buttonTextMax = 40.sp,
    buttonTextMin = 20.sp,
    buttonMinHeight = 96.dp,
    buttonMaxWidth = 560.dp,
)

val LocalBoothSizes = staticCompositionLocalOf { TabletSizes }

@Composable
fun boothSizesForScreen(): BoothSizes =
    if (LocalConfiguration.current.screenWidthDp >= 600) TabletSizes else PhoneSizes
