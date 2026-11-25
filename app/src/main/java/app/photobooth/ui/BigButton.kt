package app.photobooth.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Botón pensado para tocarse con el dedo y leerse a 1 metro. */
@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        contentPadding = PaddingValues(horizontal = 56.dp, vertical = 24.dp),
    ) {
        Text(text, fontSize = 40.sp)
    }
}
