package io.github.alxiw.punkapp.presentation.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import io.github.alxiw.punkapp.presentation.R
import io.github.alxiw.punkapp.presentation.common.EbcMarkerSize
import io.github.alxiw.punkapp.presentation.common.EbcMarkerSpacing
import io.github.alxiw.punkapp.presentation.common.applyBottleGlow
import io.github.alxiw.punkapp.presentation.common.ebcColorOrNull
import io.github.alxiw.punkapp.presentation.common.ebcMarkerModifier
import io.github.alxiw.punkapp.presentation.common.toCleanString
import io.github.alxiw.punkapp.presentation.common.ValueUnit
import io.github.alxiw.punkapp.presentation.theme.PunkTheme
import io.github.alxiw.punkapp.presentation.theme.ThemePreviews
import io.github.alxiw.punkapp.presentation.detail.model.AmountUiModel
import io.github.alxiw.punkapp.presentation.detail.model.BeerDetailUiModel
import io.github.alxiw.punkapp.presentation.detail.model.BeerDetailUiState
import io.github.alxiw.punkapp.presentation.detail.model.ContributedByUiModel
import io.github.alxiw.punkapp.presentation.detail.model.DurationUiModel
import io.github.alxiw.punkapp.presentation.detail.model.EMPTY_PLACEHOLDER
import io.github.alxiw.punkapp.presentation.detail.model.FermentationTempUiModel
import io.github.alxiw.punkapp.presentation.detail.model.HopUiModel
import io.github.alxiw.punkapp.presentation.detail.model.IngredientsUiModel
import io.github.alxiw.punkapp.presentation.detail.model.MaltUiModel
import io.github.alxiw.punkapp.presentation.detail.model.MashTempUiModel
import io.github.alxiw.punkapp.presentation.detail.model.MethodUiModel
import io.github.alxiw.punkapp.presentation.detail.model.TempUiModel
import io.github.alxiw.punkapp.presentation.detail.model.VolumeUiModel

private const val HERO_BOTTLE_GLOW_ALPHA_SCALE = 0.65f
private const val GITHUB_BASE_URL = "https://github.com/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeerDetailScreen(
    viewModel: BeerDetailViewModel = hiltViewModel(),
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    FavoriteAction(
                        isFavorite = (uiState as? BeerDetailUiState.Success)?.model?.isFavorite,
                        onFavoriteClick = viewModel::onFavoriteClick
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is BeerDetailUiState.Loading -> {
                    BeersDetailLoading(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is BeerDetailUiState.Success -> {
                    BeerDetailContent(
                        beer = state.model,
                        animatedVisibilityScope = animatedVisibilityScope,
                        sharedTransitionScope = sharedTransitionScope,
                        paddingValues = paddingValues
                    )
                }
                is BeerDetailUiState.Error -> {
                    BeerDetailError(
                        message = state.exception.message,
                        onRetry = { viewModel.retry() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun BeersDetailLoading(
    modifier: Modifier = Modifier
) {
    CircularProgressIndicator(modifier = modifier)
}

@Composable
private fun BeerDetailError(
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message ?: "Unknown error",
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
private fun FavoriteAction(
    isFavorite: Boolean?,
    onFavoriteClick: () -> Unit
) {
    isFavorite ?: return
    IconButton(
        onClick = onFavoriteClick,
        modifier = Modifier
            .padding(end = 8.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = CircleShape
            )
    ) {
        Icon(
            painter = if (isFavorite) {
                painterResource(id = R.drawable.ic_heart_filled)
            } else {
                painterResource(id = R.drawable.ic_heart_outline)
            },
            contentDescription = stringResource(R.string.like),
            tint = if (isFavorite) PunkTheme.colors.favorite else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun BeerDetailContent(
    beer: BeerDetailUiModel,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    paddingValues: PaddingValues
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        BeerHeroSection(
            beer = beer,
            animatedVisibilityScope = animatedVisibilityScope,
            sharedTransitionScope =  sharedTransitionScope,
            paddingValues = paddingValues
        )

        Column(modifier = Modifier.padding(16.dp)) {
            // title
            Text(
                text = beer.name,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .beerSharedElement(
                        key = "name-${beer.id}",
                        scope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
            )

            // tagline
            Text(
                text = beer.tagline,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .beerSharedElement(
                        key = "tagline-${beer.id}",
                        scope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
            )

            // description
            DetailSection(stringResource(R.string.header_description)) {
                Text(
                    text = beer.description,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
                )
            }

            // food pairing
            DetailSection(stringResource(R.string.header_food_pairing)) {
                beer.foodPairing.forEach { food ->
                    Text(
                        text = "• $food",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
                    )
                }
            }

            // basics
            DetailSection(stringResource(R.string.header_basics)) {
                LabelValueRow(stringResource(R.string.volume), beer.volume.toVolumeText())
                LabelValueRow(stringResource(R.string.boil_volume), beer.boilVolume.toVolumeText())
                LabelValueRow(stringResource(R.string.target_fg), beer.targetFg.orPlaceholder())
                LabelValueRow(stringResource(R.string.target_og), beer.targetOg.orPlaceholder())
                LabelValueRow(stringResource(R.string.ph), beer.ph.orPlaceholder())
                LabelValueRow(stringResource(R.string.attenuation_level), beer.attenuationLevel.formatPercentageOrPlaceholder())
            }

            BeerMethodSection(beer.method)

            BeerIngredientsSection(beer.ingredients)

            // tips
            DetailSection(stringResource(R.string.header_brewers_tips)) {
                Text(
                    text = beer.brewersTips,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp, end = 8.dp)
                )
            }
        }

        BeerContributedByFooter(
            contributedBy = beer.contributedBy,
            bottomPadding = paddingValues.calculateBottomPadding()
        )
    }
}

@Composable
private fun BeerContributedByFooter(
    contributedBy: ContributedByUiModel,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
) {
    if (contributedBy.name.isBlank() && contributedBy.alias.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(bottomPadding))
        return
    }

    val label = stringResource(R.string.contributed_by)
    val linkColor = PunkTheme.colors.link
    val linkStyle = remember(linkColor) {
        TextLinkStyles(
            style = SpanStyle(
                color = linkColor,
                textDecoration = TextDecoration.Underline,
                fontWeight = FontWeight.Medium,
            )
        )
    }

    val text = remember(label, contributedBy, linkStyle) {
        buildAnnotatedString {
            append(label)
            if (contributedBy.name.isNotBlank()) {
                append(' ')
                append(contributedBy.name)
            }
            contributedBy.alias?.takeIf { it.isNotBlank() }?.let { rawAlias ->
                val handle = rawAlias.removePrefix("@")
                if (handle.isNotEmpty()) {
                    append(' ')
                    withLink(
                        LinkAnnotation.Url(
                            url = "$GITHUB_BASE_URL$handle",
                            styles = linkStyle,
                        )
                    ) {
                        append("@$handle")
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(PunkTheme.colors.heroBackground)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 16.dp + bottomPadding
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
private fun Modifier.beerSharedElement(
    key: String,
    scope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
): Modifier = with(scope) {
    sharedElement(
        sharedContentState = rememberSharedContentState(key = key),
        animatedVisibilityScope = animatedVisibilityScope
    )
}

@Composable
private fun BeerHeroSection(
    beer: BeerDetailUiModel,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    paddingValues: PaddingValues
) {
    val ebcColor = remember(beer.ebc) { ebcColorOrNull(beer.ebc) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .background(PunkTheme.colors.heroBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = paddingValues.calculateTopPadding()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(beer.imageUrl)
                    .placeholder(R.drawable.placeholder_bottle)
                    .crossfade(true)
                    .precision(Precision.EXACT)
                    .applyBottleGlow(
                        PunkTheme.colors.bottleGlow?.let {
                            it.copy(alpha = it.alpha * HERO_BOTTLE_GLOW_ALPHA_SCALE)
                        }
                    )
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(width = 160.dp, height = 360.dp)
                    .padding(top = 16.dp)
                    .beerSharedElement(
                        key = "image-${beer.id}",
                        scope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                contentScale = ContentScale.Fit
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp, start = 4.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "#${beer.id}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .beerSharedElement(
                            key = "id-${beer.id}",
                            scope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                )

                Column(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .beerSharedElement(
                            key = "date-${beer.id}",
                            scope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                ) {
                    Text(
                        text = stringResource(R.string.first_brewed),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = beer.firstBrewed,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                        .beerSharedElement(
                            key = "stats-${beer.id}",
                            scope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                ) {
                    StatItem(
                        title = stringResource(R.string.abv),
                        value = "${beer.abv.toCleanString()}%"
                    )
                    StatItem(
                        title = stringResource(R.string.ibu),
                        value = beer.ibu.orPlaceholder()
                    )
                    StatItem(
                        title = stringResource(R.string.ebc),
                        value = beer.ebc.orPlaceholder(),
                        markerColor = ebcColor
                    )
                }
            }
        }
    }
}

internal fun Double?.orPlaceholder(): String {
    if (this == null) return EMPTY_PLACEHOLDER

    return this.toCleanString()
}

internal fun Double?.formatPercentageOrPlaceholder(): String {
    return this?.let { "${it.toCleanString()}%" } ?: EMPTY_PLACEHOLDER
}

@Composable
private fun BeerMethodSection(method: MethodUiModel) {
    DetailSection(stringResource(R.string.header_method)) {
        method.mashTemp.forEachIndexed { index, mash ->
            val text = if (mash.duration.value == null) {
                "${mash.temp.value?.toCleanString()}" + ValueUnit.convertToDisplayName(mash.temp.unit)
            } else {
                "${mash.temp.value?.toCleanString()}${ValueUnit.convertToDisplayName(mash.temp.unit)} (${mash.duration.value} ${ValueUnit.convertToDisplayName(mash.duration.unit)})"
            }
            val label = if (index == 0) stringResource(R.string.mash) else ""
            LabelValueRow(label, text, 0.5f, 1.5f)
        }
        method.fermentation.temp.let {
            LabelValueRow(stringResource(R.string.fermentation), "${it.value?.toCleanString()}" + ValueUnit.convertToDisplayName(it.unit))
        }
        if (method.twist.isNotEmpty()) {
            method.twist.forEachIndexed { index, twist ->
                val label = if (index == 0) stringResource(R.string.twist) else ""
                LabelValueRow(label, twist, 0.5f, 2f)
            }
        }
    }
}

@Composable
private fun BeerIngredientsSection(ingredients: IngredientsUiModel) {
    val isMaltNotEmpty = ingredients.malt.isNotEmpty()
    val isHopsNotEmpty = ingredients.hops.isNotEmpty()
    val isYeastNotEmpty = !ingredients.yeast.isNullOrBlank()

    if (isMaltNotEmpty || isHopsNotEmpty || isYeastNotEmpty) {
        DetailSection(stringResource(R.string.header_ingredients)) {
            if (isMaltNotEmpty) {
                IngredientSubSection(stringResource(R.string.malt)) {
                    ingredients.malt.forEach { malt ->
                        val value = malt.amount.value.toCleanString() + ValueUnit.convertToDisplayName(malt.amount.unit)
                        LabelValueRow(malt.name, value, 1f, 0.7f)
                    }
                }
            }

            if (isHopsNotEmpty) {
                IngredientSubSection(stringResource(R.string.hops)) {
                    ingredients.hops.forEach { hop ->
                        val label = if (hop.attribute.isNullOrEmpty()) {
                            "${hop.name} (${hop.add})"
                        } else {
                            "${hop.name} (${hop.add}, ${hop.attribute})"
                        }
                        val value = hop.amount.value.toCleanString() + ValueUnit.convertToDisplayName(hop.amount.unit)
                        LabelValueRow(label, value, 1.5f, 0.5f)
                    }
                }
            }

            if (isYeastNotEmpty) {
                IngredientSubSection(stringResource(R.string.yeast)) {
                    LabelValueRow(ingredients.yeast, null)
                }
            }
        }
    }
}

@Composable
private fun StatItem(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    markerColor: Color? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EbcMarkerSpacing)
        ) {
            if (markerColor != null) {
                Box(
                    modifier = Modifier
                        .size(EbcMarkerSize)
                        .ebcMarkerModifier(markerColor)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun IngredientSubSection(
    title: String,
    content: @Composable () -> Unit
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp, start = 8.dp)
    )
    content()
}

@Composable
private fun LabelValueRow(
    label: String,
    value: String?,
    labelWeight: Float = 1f,
    valueWeight: Float = 1f
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(labelWeight)
        )
        value?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(valueWeight)
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BeerDetailErrorPreview() {
    PunkTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BeerDetailError(
                message = "Something went wrong",
                onRetry = {}
            )
        }
    }
}

@ThemePreviews
@Composable
private fun BeerDetailContentPreview() {
    val sampleBeer = BeerDetailUiModel(
        id = 1,
        name = "Lost Lager",
        tagline = "Dry-Hopped Pilsner.",
        firstBrewed = "DECEMBER 2018",
        description = "A pilsner that combines the light, crisp and clean lager profile provided by Weihenstephan's house yeast, with the vibrant citrus and stonefruit aromas associated with new German hop Saphir. This lager is easy-going but has subtle depths; toast, hints of spice and a zesty lime marmalade character.",
        imageUrl = "https://punkapi.dev/api/v3/images/366.png",
        abv = 4.5,
        ibu = 37.0,
        ebc = 5.0,
        srm = 8.5,
        targetOg = 1056.0,
        targetFg = 1010.0,
        ph = 4.4,
        attenuationLevel = 82.1,
        volume = VolumeUiModel(
            value = 20,
            unit = "L"
        ),
        boilVolume = VolumeUiModel(
            value = 25,
            unit = "L"
        ),
        method = MethodUiModel(
            mashTemp = listOf(MashTempUiModel(TempUiModel(65.0, "celsius"), DurationUiModel(75, "minutes"))),
            fermentation = FermentationTempUiModel(TempUiModel(19.0, "celsius")),
            twist = emptyList()
        ),
        ingredients = IngredientsUiModel(
            malt = listOf(MaltUiModel("Extra Pale", AmountUiModel(5.3, "kg"))),
            hops = listOf(HopUiModel("Citra", AmountUiModel(12.5, "g"), "start", "bitter")),
            yeast = "Wyeast 1056"
        ),
        foodPairing = listOf("Spicy thai curry", "Grilled steak", "Cheesecake"),
        brewersTips = "While the boil is vigorous, ensure you keep a close eye on the temperature.",
        contributedBy = ContributedByUiModel(name = "Alexander Ivanovsky", alias = "alxiw")
    )

    SharedTransitionLayout {
        AnimatedVisibility(visible = true) {
            PunkTheme(dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    BeerDetailContent(
                        beer = sampleBeer,
                        animatedVisibilityScope = this@AnimatedVisibility,
                        sharedTransitionScope = this@SharedTransitionLayout,
                        paddingValues = PaddingValues.Zero
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun BeerContributedByFooterPreview() {
    PunkTheme(dynamicColor = false) {
        BeerContributedByFooter(
            contributedBy = ContributedByUiModel(name = "Alexander Ivanovsky", alias = "alxiw"),
            bottomPadding = 24.dp
        )
    }
}
