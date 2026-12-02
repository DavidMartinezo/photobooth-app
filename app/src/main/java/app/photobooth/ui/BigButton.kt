package app.photobooth.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.photobooth.ui.theme.LocalBoothSizes

/**
 * Botón pensado para tocarse con el dedo y leerse a 1 metro. El texto siempre va en una
 * sola línea: si no cabe, la letra se achica hasta que quepa.
 */
@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sizes = LocalBoothSizes.current
    Button(
        onClick = onClick,
        modifier = modifier
            .widthIn(max = sizes.buttonMaxWidth)
            .fillMaxWidth()
            .heightIn(min = sizes.buttonMinHeight),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            autoSize = TextAutoSize.StepBased(
                minFontSize = sizes.buttonTextMin,
                maxFontSize = sizes.buttonTextMax,
            ),
        )
    }
}
