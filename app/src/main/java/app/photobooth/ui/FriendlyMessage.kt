package app.photobooth.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Mensaje amable a pantalla completa con un solo botón grande. */
@Composable
fun FriendlyMessage(
    @StringRes message: Int,
    @StringRes buttonText: Int,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes title: Int? = null,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(48.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (title != null) {
                Text(stringResource(title), fontSize = 44.sp, lineHeight = 52.sp, textAlign = TextAlign.Center)
            }
            Text(stringResource(message), fontSize = 28.sp, lineHeight = 36.sp, textAlign = TextAlign.Center)
            BigButton(text = stringResource(buttonText), onClick = onButtonClick)
        }
    }
}
