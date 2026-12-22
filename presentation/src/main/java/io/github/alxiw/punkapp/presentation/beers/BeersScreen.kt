package io.github.alxiw.punkapp.presentation.beers

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import io.github.alxiw.punkapp.presentation.R
import io.github.alxiw.punkapp.presentation.beers.model.BeerItemUiModel
import io.github.alxiw.punkapp.presentation.common.EbcMarkerSize
import io.github.alxiw.punkapp.presentation.common.EbcMarkerSpacing
import io.github.alxiw.punkapp.presentation.common.PUNKAPI_LABEL
import io.github.alxiw.punkapp.presentation.common.PUNKAPI_URL
import io.github.alxiw.punkapp.presentation.common.PUNKAPP_REPO_URL
import io.github.alxiw.punkapp.presentation.common.applyBottleGlow
import io.github.alxiw.punkapp.presentation.common.ebcColorOrNull
import io.github.alxiw.punkapp.presentation.common.ebcMarkerModifier
import io.github.alxiw.punkapp.presentation.common.rememberPunkLinkStyles
import io.github.alxiw.punkapp.presentation.common.toCleanString
import io.github.alxiw.punkapp.presentation.theme.PunkTheme
import io.github.alxiw.punkapp.presentation.theme.ThemePreviews
import kotlinx.coroutines.flow.first
import java.time.Year

private val AbvColumnWidth = 50.dp
private val IbuColumnWidth = 58.dp
private val EbcColumnWidth = 58.dp
private val StatIconSize = 16.dp

// Slot reserved for a 48dp IconButton plus its 8dp outer padding
private val AppBarButtonSlot = 56.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeersScreen(
    viewModel: BeersViewModel = hiltViewModel(),
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onBeerClick: (Int) -> Unit,
) {
    val beers = viewModel.beersFlow.collectAsLazyPagingItems()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFavoriteFilterActive by viewModel.isFavoriteOnly.collectAsState()
    val advancedFilters by viewModel.advancedFilters.collectAsState()

    var isSearchActive by rememberSaveable { mutableStateOf(viewModel.initialQuery.isNotEmpty()) }
    // The focus is a part of the screen state that has to survive an activity recreation: a
    // configuration change (rotation) rebuilds the window without any focus, so the field has
    // to take it back and show the keyboard again.
    // A focus loss is deliberately not treated as a dismissal: on a configuration change it
    // happens before the state is saved, and the search is dismissed explicitly (back press or
    // the close button), which resets this flag.
    var isSearchFocused by rememberSaveable { mutableStateOf(false) }
    // Whether the keyboard was visible when the screen was paused. A configuration change hides
    // the keyboard, so the value is sampled on pause: otherwise an open keyboard would look like
    // a dismissed one and would not be restored. If the user hid the keyboard before the
    // rotation, it stays hidden.
    var wasImeVisibleByPause by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(viewModel.initialQuery))
    }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val windowInfo = LocalWindowInfo.current
    var shouldRequestFocus by remember { mutableStateOf(false) }
    var previewBeerId by rememberSaveable { mutableStateOf<Int?>(null) }
    var isFiltersDialogVisible by rememberSaveable { mutableStateOf(false) }

    val dismissSearch = {
        isSearchActive = false
        isSearchFocused = false
        searchQuery = TextFieldValue("")
        viewModel.accept("")
    }

    // A back press unwinds the applied state one layer at a time, from the most transient to the
    // most persistent one: the search, then the filters, then the favorites-only mode. When none
    // of them is active the handler is disabled and the default behavior is kept (closing the
    // screen). The keyboard is dismissed by the system before the handler is called, so an open
    // keyboard still takes the first back press.
    BackHandler(
        enabled = isSearchActive || advancedFilters.isActive || isFavoriteFilterActive
    ) {
        when {
            isSearchActive -> dismissSearch()
            advancedFilters.isActive -> viewModel.onAdvancedFiltersReset()
            isFavoriteFilterActive -> viewModel.onFavoriteFilterReset()
        }
    }

    LaunchedEffect(searchQuery) {
        viewModel.accept(searchQuery.text)
    }

    LaunchedEffect(shouldRequestFocus) {
        if (shouldRequestFocus) {
            focusRequester.requestFocus()
            keyboardController?.show()
            shouldRequestFocus = false
        }
    }

    // Restores the focus and the keyboard after the activity was recreated (e.g. rotation).
    LaunchedEffect(Unit) {
        if (!isSearchFocused) return@LaunchedEffect
        // A recreated window is not focused yet, and focusing the field before that is a no-op.
        snapshotFlow { windowInfo.isWindowFocused }.first { it }
        // Let the recreated hierarchy be placed before asking for the focus.
        withFrameNanos { }
        focusRequester.requestFocus()
        if (wasImeVisibleByPause) {
            keyboardController?.show()
        } else {
            // The field was left focused but the keyboard was hidden: keep it hidden.
            keyboardController?.hide()
        }
    }

    ImeVisibilityOnPauseObserver { isImeVisible -> wasImeVisibleByPause = isImeVisible }

    if (isFiltersDialogVisible) {
        AdvancedFiltersDialog(
            filters = advancedFilters,
            onDismissRequest = { isFiltersDialogVisible = false },
            onApply = { filters ->
                viewModel.onAdvancedFiltersApply(filters)
                isFiltersDialogVisible = false
            }
        )
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        AppBarToggleButton(
                            imageVector = Icons.Outlined.Favorite,
                            contentDescription = stringResource(R.string.favorites),
                            isActive = isFavoriteFilterActive,
                            onClick = viewModel::onFavoriteFilterToggle,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    actions = {
                        AnimatedVisibility(
                            visible = !isSearchActive,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(
                                onClick = {
                                    isSearchActive = true
                                    shouldRequestFocus = true
                                },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(imageVector = Icons.Default.Search, contentDescription = stringResource(R.string.search))
                            }
                        }
                        AppBarToggleButton(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = stringResource(R.string.filters),
                            isActive = advancedFilters.isActive,
                            onClick = { isFiltersDialogVisible = true },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent
                    )
                )

                AnimatedVisibility(
                    visible = isSearchActive,
                    enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                    exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut(),
                    // Leave the Favorites (start) and Filters (end) buttons visible and clickable
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = AppBarButtonSlot, end = AppBarButtonSlot)
                ) {
                    BeersSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onFocusChange = { isFocused ->
                            if (isFocused) isSearchFocused = true
                        },
                        onCloseClick = dismissSearch,
                        focusRequester = focusRequester
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            // use beers.loadState.mediator?.refresh with higher priority when use remote mediator
            when (val refreshState = beers.loadState.refresh) {
                is LoadState.Loading -> BeersLoading(modifier = Modifier.align(Alignment.Center))
                is LoadState.Error -> BeersError(
                    message = refreshState.error.localizedMessage ?: "Unknown error",
                    onRetry = { beers.retry() },
                    modifier = Modifier.align(Alignment.Center)
                )
                is LoadState.NotLoading -> if (beers.isEmptyForUser(isFavoriteFilterActive, favoriteIds)) {
                    BeersEmpty(modifier = Modifier.align(Alignment.Center))
                } else {
                    BeersList(
                        beers = beers,
                        favoriteIds = favoriteIds,
                        favoriteOnly = isFavoriteFilterActive,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedTransitionScope = sharedTransitionScope,
                        contentPadding = paddingValues,
                        onBeerClick = onBeerClick,
                        onBeerLongClick = { previewBeerId = it },
                        onFavoriteClick = viewModel::onFavoriteClick
                    )
                }
            }

            BeerPreviewHost(
                beers = beers,
                previewBeerId = previewBeerId,
                onDismiss = { previewBeerId = null }
            )
        }
    }
}

/**
 * In favorites-only mode un-favorited items are hidden by [BeersList] but Paging still counts them,
 * so "empty" has to be decided by what the user can actually see.
 */
private fun LazyPagingItems<BeerItemUiModel>.isEmptyForUser(
    favoriteOnly: Boolean,
    favoriteIds: Set<Int>
): Boolean = if (favoriteOnly) {
    itemSnapshotList.items.none { it.id in favoriteIds }
} else {
    itemCount == 0
}

/**
 * Samples the software keyboard visibility at the moment the screen is paused and reports it to
 * [onValue]. A configuration change hides the keyboard after the pause, so sampling it any later
 * would make a keyboard that was open at the moment of the rotation look like a dismissed one.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImeVisibilityOnPauseObserver(onValue: (Boolean) -> Unit) {
    val isImeVisible = WindowInsets.isImeVisible
    val latestIsImeVisible by rememberUpdatedState(isImeVisible)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                onValue(latestIsImeVisible)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/** Round AppBar button that is tinted with the theme's primary color while [isActive]. */
@Composable
private fun AppBarToggleButton(
    imageVector: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.background(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = CircleShape
        )
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (isActive) MaterialTheme.colorScheme.primary else LocalContentColor.current
        )
    }
}

@Composable
internal fun BeersSearchBar(
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    onCloseClick: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    onFocusChange: (Boolean) -> Unit = {}
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CircleShape,
        modifier = modifier
            .windowInsetsPadding(TopAppBarDefaults.windowInsets)
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(vertical = 8.dp)
            .height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(8.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onFocusChanged { onFocusChange(it.isFocused) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    if (query.text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                    innerTextField()
                }
            )
            IconButton(onClick = onCloseClick) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun BeersLoading(modifier: Modifier = Modifier) {
    CircularProgressIndicator(modifier = modifier)
}

@Composable
internal fun BeersEmpty(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.empty),
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
internal fun BeersError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text(
                text = stringResource(R.string.retry),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun BeersList(
    beers: LazyPagingItems<BeerItemUiModel>,
    favoriteIds: Set<Int>,
    favoriteOnly: Boolean,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    contentPadding: PaddingValues,
    onBeerClick: (Int) -> Unit,
    onBeerLongClick: (Int) -> Unit,
    onFavoriteClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding
    ) {
        item { HorizontalDivider() }
        items(
            count = beers.itemCount,
            key = beers.itemKey { it.id },
            contentType = beers.itemContentType { "beer" }
        ) { index ->
            beers[index]?.let { beer ->
                val isFavorite = favoriteIds.contains(beer.id)
                // In favorites-only mode, items un-favorited from the list are hidden right away
                if (!favoriteOnly || isFavorite) {
                    BeerItem(
                        beer = beer,
                        isFavorite = isFavorite,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedTransitionScope = sharedTransitionScope,
                        onFavoriteClick = { onFavoriteClick(beer.id) },
                        onClick = { onBeerClick(beer.id) },
                        onLongClick = { onBeerLongClick(beer.id) }
                    )
                    HorizontalDivider()
                }
            }
        }

        when (val appendState = beers.loadState.append) {
            is LoadState.Loading -> item { LoadingItem() }
            is LoadState.Error -> item { ErrorItem(appendState.error) { beers.retry() } }
            is LoadState.NotLoading -> if (appendState.endOfPaginationReached) {
                item(key = "about_footer", contentType = "about_footer") {
                    BeersAboutFooter()
                }
            }
        }
    }
}

@Composable
internal fun BeerItem(
    beer: BeerItemUiModel,
    isFavorite: Boolean,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val ebcColor = remember(beer.ebc) { ebcColorOrNull(beer.ebc) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .combinedClickable(
                onLongClickLabel = stringResource(R.string.preview),
                onLongClick = onLongClick,
                onClickLabel = stringResource(R.string.recipe),
                onClick = onClick
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(beer.imageUrl)
                .placeholder(R.drawable.placeholder_bottle)
                .crossfade(true)
                .precision(Precision.EXACT)
                .applyBottleGlow(PunkTheme.colors.bottleGlow)
                .build(),
            contentDescription = null,
            modifier = Modifier
                .size(width = 50.dp, height = 75.dp)
                .sharedElementIfNotPreview(
                    sharedTransitionScope = sharedTransitionScope,
                    key = "image-${beer.id}",
                    animatedVisibilityScope = animatedVisibilityScope
                ),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = beer.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .sharedElementIfNotPreview(
                        sharedTransitionScope = sharedTransitionScope,
                        key = "name-${beer.id}",
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
            )
            Text(
                text = beer.tagline,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .sharedElementIfNotPreview(
                        sharedTransitionScope = sharedTransitionScope,
                        key = "tagline-${beer.id}",
                        animatedVisibilityScope = animatedVisibilityScope
                    )
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.sharedElementIfNotPreview(
                        sharedTransitionScope = sharedTransitionScope,
                        key = "stats-${beer.id}",
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${beer.abv.toCleanString()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(AbvColumnWidth)
                    )

                    Row(
                        modifier = Modifier.width(IbuColumnWidth),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        beer.ibu?.let { ibu ->
                            Icon(
                                painter = painterResource(R.drawable.ic_beer_ibu),
                                contentDescription = stringResource(R.string.ibu),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(StatIconSize)
                            )
                            Text(
                                text = ibu.toCleanString(),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.width(EbcColumnWidth),
                        horizontalArrangement = Arrangement.spacedBy(EbcMarkerSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        beer.ebc?.let { ebc ->
                            Box(
                                modifier = Modifier
                                    .size(EbcMarkerSize)
                                    .ebcMarkerModifier(ebcColor)
                            )
                            Text(
                                text = ebc.toCleanString(),
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Text(
                    text = beer.firstBrewed,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .sharedElementIfNotPreview(
                            sharedTransitionScope = sharedTransitionScope,
                            key = "date-${beer.id}",
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .padding(start = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = if (isFavorite) painterResource(id = R.drawable.ic_heart_filled) else painterResource(id = R.drawable.ic_heart_outline),
                    contentDescription = null,
                    tint = if (isFavorite) PunkTheme.colors.favorite else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "#${beer.id}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.sharedElementIfNotPreview(
                    sharedTransitionScope = sharedTransitionScope,
                    key = "id-${beer.id}",
                    animatedVisibilityScope = animatedVisibilityScope
                )
            )
        }
    }
}

@Composable
internal fun LoadingItem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
internal fun ErrorItem(
    error: Throwable,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = error.localizedMessage ?: "Unknown error",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(
                onClick = onClick,
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = stringResource(R.string.retry),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
internal fun BeersAboutFooter(
    modifier: Modifier = Modifier,
    versionName: String = rememberAppVersionName(),
    year: Int = remember { Year.now().value },
) {
    val appName = stringResource(R.string.about_app_name)
    val poweredBy = stringResource(R.string.about_powered_by)
    val linkStyles = rememberPunkLinkStyles()

    val titleLine = remember(appName, versionName, year, linkStyles) {
        buildAnnotatedString {
            withLink(LinkAnnotation.Url(url = PUNKAPP_REPO_URL, styles = linkStyles)) {
                append(appName)
            }
            if (versionName.isNotBlank()) {
                append(" v$versionName")
            }
            append(" · $year")
        }
    }
    val apiLine = remember(poweredBy, linkStyles) {
        buildAnnotatedString {
            append(poweredBy)
            append(' ')
            withLink(LinkAnnotation.Url(url = PUNKAPI_URL, styles = linkStyles)) {
                append(PUNKAPI_LABEL)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = titleLine,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Text(
            text = apiLine,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun rememberAppVersionName(): String {
    val context = LocalContext.current
    val isInspectionMode = LocalInspectionMode.current
    return remember(context, isInspectionMode) {
        if (isInspectionMode) {
            "1.0"
        } else {
            runCatching {
                val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.getPackageInfo(
                        context.packageName,
                        PackageManager.PackageInfoFlags.of(0)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(context.packageName, 0)
                }
                packageInfo.versionName
            }.getOrNull().orEmpty()
        }
    }
}

@Composable
internal fun Modifier.sharedElementIfNotPreview(
    sharedTransitionScope: SharedTransitionScope,
    key: Any,
    animatedVisibilityScope: AnimatedVisibilityScope
): Modifier {
    val isPreview = LocalInspectionMode.current
    return if (isPreview) this
    else with(sharedTransitionScope) {
        this@sharedElementIfNotPreview.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedVisibilityScope
        )
    }
}

@ThemePreviews
@Composable
private fun BeersLoadingPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BeersLoading()
        }
    }
}

@ThemePreviews
@Composable
private fun BeersEmptyPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BeersEmpty()
        }
    }
}

@ThemePreviews
@Composable
private fun BeersErrorPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BeersError(
                message = "Something went wrong",
                onRetry = {}
            )
        }
    }
}

@ThemePreviews
@Composable
private fun LoadingItemPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            LoadingItem()
        }
    }
}

@ThemePreviews
@Composable
private fun ErrorItemPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ErrorItem(
                error = Exception("Something went wrong"),
                onClick = {}
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BeerItemPreview() {
    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            PunkTheme(dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    BeerItem(
                        beer = BeerItemUiModel(
                            id = 366,
                            name = "Lost Lager",
                            tagline = "Dry-Hopped Pilsner.",
                            imageUrl = "https://punkapi.dev/api/v3/images/001.png",
                            abv = 10.96,
                            ibu = 1157.0,
                            ebc = 800.0,
                            firstBrewed = "DEC 2018",
                            description = "A pilsner that combines the light, crisp and clean lager profile provided by Weihenstephan's house yeast, with the vibrant citrus and stonefruit aromas associated with new German hop Saphir.",
                            foodPairing = listOf("Spicy thai curry", "Grilled steak", "Cheesecake"),
                            isFavorite = true
                        ),
                        isFavorite = true,
                        animatedVisibilityScope = this@AnimatedVisibility,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        onFavoriteClick = {},
                        onClick = {},
                        onLongClick = {}
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun BeersSearchBarPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BeersSearchBar(
                query = TextFieldValue("My name is"),
                onQueryChange = {},
                onCloseClick = {},
                focusRequester = remember { FocusRequester() }
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BeersAboutFooterPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider()
                BeersAboutFooter(versionName = "1.0", year = 2026)
            }
        }
    }
}
