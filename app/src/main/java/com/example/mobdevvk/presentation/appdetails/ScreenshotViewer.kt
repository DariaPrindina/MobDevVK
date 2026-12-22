package com.example.mobdevvk.presentation.appdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.SubcomposeAsyncImage
import com.example.mobdevvk.R

@Composable
internal fun ScreenshotViewer(
    urls: List<String>,
    index: Int,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        MaterialTheme(colorScheme = darkColorScheme()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .safeDrawingPadding(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.screenshot_position, index + 1, urls.size),
                        color = Color.White,
                    )
                    TextButton(onClick = onClose) {
                        Text(stringResource(R.string.screenshot_close))
                    }
                }
                SubcomposeAsyncImage(
                    model = urls[index],
                    contentDescription = stringResource(R.string.screenshot_label, index + 1),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    loading = { CircularProgressIndicator(Modifier.wrapContentSize()) },
                    error = {
                        Text(
                            text = stringResource(R.string.screenshot_error),
                            modifier = Modifier.wrapContentSize(),
                            color = Color.White,
                        )
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(onClick = { onSelect(index - 1) }, enabled = index > 0) {
                        Text(stringResource(R.string.screenshot_previous))
                    }
                    TextButton(onClick = { onSelect(index + 1) }, enabled = index < urls.lastIndex) {
                        Text(stringResource(R.string.screenshot_next))
                    }
                }
            }
        }
    }
}
