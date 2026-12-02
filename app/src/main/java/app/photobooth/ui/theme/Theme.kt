package app.photobooth.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

// Los colores de la marca del negocio llegan desde el admin (ticket de Marca);
// mientras tanto se usa el esquema oscuro por defecto de Material 3.
@Composable
fun PhotoBoothTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBoothSizes provides boothSizesForScreen()) {
        MaterialTheme(colorScheme = darkColorScheme(), content = content)
    }
}
