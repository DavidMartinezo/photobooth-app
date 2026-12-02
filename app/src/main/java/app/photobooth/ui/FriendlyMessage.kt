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
import app.photobooth.ui.theme.LocalBoothSizes

/** The big button under a [FriendlyMessage]. */
data class MessageButton(@StringRes val text: Int, val onClick: () -> Unit)

/** Full-screen friendly message, with a single big [button] when one is given. */
@Composable
fun FriendlyMessage(
    @StringRes message: Int,
    button: MessageButton? = null,
    modifier: Modifier = Modifier,
    @StringRes title: Int? = null,
) {
    val sizes = LocalBoothSizes.current
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(sizes.screenPadding),
            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (title != null) {
                Text(
                    text = stringResource(title),
                    fontSize = sizes.titleText,
                    lineHeight = sizes.titleText * 1.2f,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = stringResource(message),
                fontSize = sizes.messageText,
                lineHeight = sizes.messageText * 1.3f,
                textAlign = TextAlign.Center,
            )
            if (button != null) {
                BigButton(text = stringResource(button.text), onClick = button.onClick)
            }
        }
    }
}
