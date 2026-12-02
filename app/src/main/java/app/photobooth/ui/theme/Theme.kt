package app.photobooth.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

// The business brand colors will come from the admin (Brand ticket);
// until then, Material 3's default dark scheme is used.
@Composable
fun PhotoBoothTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBoothSizes provides boothSizesForScreen()) {
        MaterialTheme(colorScheme = darkColorScheme(), content = content)
    }
}
