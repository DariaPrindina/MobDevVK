package com.example.mobdevvk.presentation.applist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mobdevvk.R
import com.example.mobdevvk.domain.AppInfo
import com.example.mobdevvk.presentation.common.ErrorContent
import com.example.mobdevvk.presentation.common.LoadingContent
import com.example.mobdevvk.presentation.common.previewApps
import com.example.mobdevvk.presentation.common.titleRes
import com.example.mobdevvk.presentation.theme.MobDevVKTheme
import kotlinx.coroutines.flow.Flow

@Composable
fun AppListScreen(
    onAppClick: (AppInfo) -> Unit,
    viewModel: AppListViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    ObserveEvents(
        events = viewModel.events,
        snackbarHostState = snackbarHostState,
    )

    AppListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onToolbarClick = viewModel::onToolbarClick,
        onRetryClick = viewModel::loadApps,
        onLoadRatingsClick = viewModel::loadRatings,
        onAppClick = onAppClick,
    )
}

@Composable
private fun ObserveEvents(
    events: Flow<AppListEvent>,
    snackbarHostState: SnackbarHostState,
) {
    val toolbarMessage = stringResource(R.string.app_list_toolbar_message)

    LaunchedEffect(Unit) {
        events.collect { event ->
            when (event) {
                is AppListEvent.ShowToolbarMessage -> {
                    snackbarHostState.showSnackbar(toolbarMessage)
                }
            }
        }
    }
}

@Composable
fun AppListContent(
    state: AppListState,
    snackbarHostState: SnackbarHostState,
    onToolbarClick: () -> Unit,
    onRetryClick: () -> Unit,
    onLoadRatingsClick: (RatingsLoadMode) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { AppListToolbar(onClick = onToolbarClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        when (state) {
            is AppListState.Loading -> {
                LoadingContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            is AppListState.Error -> {
                ErrorContent(
                    onRetryClick = onRetryClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }

            is AppListState.Content -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    RatingsControls(
                        loading = state.ratingsLoading,
                        result = state.ratingsResult,
                        onLoadClick = onLoadRatingsClick,
                    )
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.apps, key = { it.id }) { app ->
                            AppListItem(
                                app = app,
                                rating = state.ratings[app.id],
                                onClick = { onAppClick(app) },
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 88.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppListToolbar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .clickable(onClick = onClick)
            .height(64.dp)
            .padding(horizontal = 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_background),
                contentDescription = null,
            )
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = stringResource(R.string.app_name),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.app_list_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
fun AppListItem(
    app: AppInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Float? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        AppIcon(iconUrl = app.iconUrl, contentDescription = app.name)
        Spacer(Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (rating != null) {
                    Spacer(Modifier.width(8.dp))
                    Rating(rating)
                }
            }
            Text(
                text = app.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            CategoryChip(stringResource(app.category.titleRes()))
        }
    }
}

@Composable
fun AppIcon(
    iconUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    AsyncImage(
        model = iconUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size / 4))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
private fun Rating(rating: Float, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Color(0xFFFFB300),
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = stringResource(R.string.rating_format, rating),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun RatingsControls(
    loading: Boolean,
    result: RatingsResult?,
    onLoadClick: (RatingsLoadMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onLoadClick(RatingsLoadMode.SEQUENTIAL) },
                enabled = !loading,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.ratings_sequential))
            }
            OutlinedButton(
                onClick = { onLoadClick(RatingsLoadMode.PARALLEL) },
                enabled = !loading,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.ratings_parallel))
            }
        }
        when {
            loading -> Text(
                text = stringResource(R.string.ratings_loading),
                style = MaterialTheme.typography.bodyMedium,
            )

            result != null -> Text(
                text = stringResource(
                    when (result.mode) {
                        RatingsLoadMode.SEQUENTIAL -> R.string.ratings_result_sequential
                        RatingsLoadMode.PARALLEL -> R.string.ratings_result_parallel
                    },
                    result.timeMillis,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun CategoryChip(title: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = modifier,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppListScreenPreview() {
    MobDevVKTheme {
        AppListContent(
            state = AppListState.Content(
                apps = previewApps,
                ratings = previewApps.associate { it.id to 4.5f },
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onToolbarClick = {},
            onRetryClick = {},
            onLoadRatingsClick = {},
            onAppClick = {},
        )
    }
}
