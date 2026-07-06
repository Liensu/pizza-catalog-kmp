package com.simplesmartsoft.pizza

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.simplesmartsoft.pizza.domain.Pizza
import com.simplesmartsoft.pizza.domain.PizzaSize
import com.simplesmartsoft.pizza.presentation.PizzaCatalogState
import com.simplesmartsoft.pizza.presentation.PizzaCatalogViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.painterResource
import pizza.shared.generated.resources.Res
import pizza.shared.generated.resources.banana_for_scale
import pizza.shared.generated.resources.btn_minus
import pizza.shared.generated.resources.btn_plus
import pizza.shared.generated.resources.icon_back
import pizza.shared.generated.resources.icon_heart
import pizza.shared.generated.resources.icon_zoom
import pizza.shared.generated.resources.pizza_midnight_harvest
import pizza.shared.generated.resources.pizza_pepperoni_blast
import pizza.shared.generated.resources.pizza_shrimptastic
import pizza.shared.generated.resources.pizza_splash
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
@Preview
fun App() {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = PizzaColors.Bg,
            surface = PizzaColors.Bg,
            primary = PizzaColors.Accent,
        )
    ) {
        val viewModel = remember { PizzaCatalogViewModel() }
        val state by viewModel.state.collectAsState()
        var splashFinished by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            delay(2_400)
            splashFinished = true
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PizzaColors.Bg,
        ) {
            Crossfade(
                targetState = !splashFinished || (state.isLoading && state.pizzas.isEmpty()),
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                label = "SplashToCatalog",
            ) { showSplash ->
                if (showSplash) {
                    SplashScreen()
                } else {
                    PizzaCatalogScreen(
                        state = state,
                        onRetry = viewModel::retry,
                        onPizzaSelected = viewModel::selectPizza,
                        onSizeSelected = viewModel::selectSize,
                        onIncreaseQuantity = viewModel::increaseQuantity,
                        onDecreaseQuantity = viewModel::decreaseQuantity,
                    )
                }
            }
        }
    }
}

private object PizzaColors {
    val Bg = Color.White
    val Active = Color.Black
    val TextMuted = Color.Black.copy(alpha = 0.7f)
    val Highlight = Color(0xFFF3E3DA)
    val Accent = Color(0xFF19C4EA)
}

// Figma frame width used as the reference coordinate system.
private const val FigmaFrameWidth = 375f

// Figma frame height used to scale vertical positions to the actual screen height.
private const val FigmaFrameHeight = 812f

// Figma status bar height baked into the frame's y coordinates.
private const val FigmaStatusBar = 44f

// Figma-exported artwork for each API pizza id; falls back to network image for unknown ids.
@Composable
private fun localPizzaPainter(pizzaId: String): Painter? = when (pizzaId) {
    "pepperoni-blast" -> painterResource(Res.drawable.pizza_pepperoni_blast)
    "midnight-harvest" -> painterResource(Res.drawable.pizza_midnight_harvest)
    "shrimptastic" -> painterResource(Res.drawable.pizza_shrimptastic)
    else -> null
}

@Composable
private fun SplashScreen() {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PizzaColors.Bg),
    ) {
        val scale = maxWidth.value / FigmaFrameWidth
        fun fig(v: Float): Dp = (v * scale).dp

        AssemblingPizza(
            modifier = Modifier
                .size(fig(270f))
                .offset(x = fig(52f), y = fig(271f)),
        )
    }
}

@Composable
private fun AssemblingPizza(modifier: Modifier = Modifier) {
    var assembled by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (assembled) 1f else 0f,
        animationSpec = tween(durationMillis = 2_000, easing = FastOutSlowInEasing),
        label = "PizzaAssembly",
    )

    LaunchedEffect(Unit) {
        assembled = true
    }

    val splashPainter = painterResource(Res.drawable.pizza_splash)
    Box(modifier = modifier) {
        repeat(8) { index ->
            val sliceProgress = (progress * 8f - index).coerceIn(0f, 1f)
            val angleDeg = index * 45f + 22.5f - 90f
            val radians = angleDeg * PI.toFloat() / 180f
            val distance = (1f - sliceProgress) * 220f
            val sliceShape = remember(index) { pizzaSliceShape(index) }
            Image(
                painter = splashPainter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = cos(radians) * distance
                        translationY = sin(radians) * distance
                        alpha = sliceProgress
                    }
                    .clip(sliceShape),
            )
        }
    }
}

private fun pizzaSliceShape(index: Int): GenericShape = GenericShape { size, _ ->
    val startAngle = index * 45f - 90f
    moveTo(size.width / 2f, size.height / 2f)
    // Slightly oversized rect so the arc covers the full image corner-to-corner.
    arcTo(
        rect = Rect(-size.width * 0.25f, -size.height * 0.25f, size.width * 1.25f, size.height * 1.25f),
        startAngleDegrees = startAngle,
        sweepAngleDegrees = 45f,
        forceMoveTo = false,
    )
    close()
}

@Composable
private fun PizzaCatalogScreen(
    state: PizzaCatalogState,
    onRetry: () -> Unit,
    onPizzaSelected: (Int) -> Unit,
    onSizeSelected: (PizzaSize) -> Unit,
    onIncreaseQuantity: () -> Unit,
    onDecreaseQuantity: () -> Unit,
) {
    val selectedPizza = state.selectedPizza
    var fullscreenPizza by remember { mutableStateOf<Pizza?>(null) }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PizzaColors.Bg)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
        ) {
            val scale = maxWidth.value / FigmaFrameWidth
            // Vertical positions are scaled against the actual content height, so the layout
            // stretches evenly on taller screens instead of leaving empty space at the bottom.
            val yScale = maxHeight.value / (FigmaFrameHeight - FigmaStatusBar)
            // Figma y coordinates include the 44pt status bar; content starts below the real one.
            fun fig(v: Float): Dp = (v * scale).dp
            fun figY(v: Float): Dp = ((v - FigmaStatusBar) * yScale).dp
            fun figSp(v: Float) = (v * scale).sp

            // Highlight ellipse 607x607 at (-116, -83): center (187.5, 220.5) with radius 303.5
            // in Figma units. It is stretched vertically by the same yScale as the content, so
            // its bottom arc keeps passing exactly through the centers of the S/M/L circles
            // (y = 508 in Figma). Drawing is not clipped, so it extends under the status bar.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val px = size.width / FigmaFrameWidth
                val py = size.height / (FigmaFrameHeight - FigmaStatusBar)
                drawOval(
                    color = PizzaColors.Highlight,
                    topLeft = Offset(
                        (187.5f - 303.5f) * px,
                        (220.5f - FigmaStatusBar - 303.5f) * py,
                    ),
                    size = Size(607f * px, 607f * py),
                )
            }

            when {
                selectedPizza != null -> {
                    // Navbar: back/heart buttons at (24, 62) and (303, 62), title centered.
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(57f)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Pizzas",
                            color = PizzaColors.TextMuted,
                            fontSize = figSp(10f),
                            lineHeight = figSp(20f),
                        )
                        Text(
                            text = selectedPizza.name,
                            color = PizzaColors.Active,
                            fontSize = figSp(24f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = figSp(-0.48f),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = fig(24f), y = figY(62f))
                    ) {
                        CircleIconButton(painterResource(Res.drawable.icon_back), fig(48f))
                    }
                    Box(
                        modifier = Modifier
                            .offset(x = fig(303f), y = figY(62f))
                    ) {
                        CircleIconButton(painterResource(Res.drawable.icon_heart), fig(48f))
                    }

                    // Carousel: selected pizza center at (187.5, 286); side pizzas' centers sit
                    // exactly on the screen edges, so half of each preview is visible.
                    PizzaCarousel(
                        pizzas = state.pizzas,
                        selectedIndex = state.selectedPizzaIndex,
                        selectedSize = state.selectedSize,
                        onPizzaSelected = onPizzaSelected,
                        onPizzaZoom = { fullscreenPizza = it },
                        rowWidth = maxWidth,
                        scale = scale,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(286f) - fig(150f))
                            .height(fig(300f)),
                    )

                    // Banana for scale: 97x63 at (139, 449), horizontally centered.
                    Image(
                        painter = painterResource(Res.drawable.banana_for_scale),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(449f))
                            .size(width = fig(97f), height = fig(63f)),
                    )

                    // Size row: 244 wide at (65, 484); M circle sits 16 lower, following the arc.
                    SizeSelector(
                        variants = selectedPizza.variants.map { it.size },
                        selectedSize = state.selectedSize,
                        onSizeSelected = onSizeSelected,
                        circleSize = fig(48f),
                        mediumDrop = fig(16f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(484f))
                            .width(fig(244f)),
                    )

                    // Description: 314 wide at (40, 569), 14/24 in Figma units.
                    Text(
                        text = selectedPizza.description,
                        color = PizzaColors.TextMuted,
                        fontSize = figSp(14f),
                        lineHeight = figSp(24f),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(569f))
                            .width(fig(314f)),
                    )

                    // Order line: 326 wide at (25, 707).
                    OrderLine(
                        quantity = state.quantity,
                        totalPrice = state.formattedTotalPrice,
                        onIncreaseQuantity = onIncreaseQuantity,
                        onDecreaseQuantity = onDecreaseQuantity,
                        scale = scale,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = figY(707f))
                            .width(fig(326f)),
                    )
                }

                state.errorMessage != null -> ErrorState(
                    message = state.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center),
                )

                else -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PizzaColors.Accent,
                )
            }
        }

        fullscreenPizza?.let { pizza ->
            FullscreenPizzaViewer(
                pizza = pizza,
                onClose = { fullscreenPizza = null },
            )
        }
    }
}

@Composable
private fun FullscreenPizzaViewer(
    pizza: Pizza,
    onClose: () -> Unit,
) {
    // The source photo is a round pizza on a white background, so plain Crop still
    // shows white at the edges. Start zoomed in past the crust: the visible area is
    // pure pizza texture edge-to-edge, like the reference design.
    val minScale = 2.2f
    var scale by remember(pizza.id) { mutableStateOf(minScale) }
    var offset by remember(pizza.id) { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    fun clampOffset(value: Offset, currentScale: Float): Offset {
        // Keep the pan inside the scaled image so its edges (and the white
        // background around the round pizza) never slide into view.
        val maxX = (currentScale - 1f) * viewportSize.width / 2f
        val maxY = (currentScale - 1f) * viewportSize.height / 2f
        return Offset(value.x.coerceIn(-maxX, maxX), value.y.coerceIn(-maxY, maxY))
    }
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(minScale, 6f)
        offset = clampOffset(offset + panChange, scale)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { viewportSize = it }
            .zIndex(10f)
            .background(PizzaColors.Bg)
            .pointerInput(pizza.id) {
                detectTapGestures(
                    onTap = { onClose() },
                    onDoubleTap = {
                        scale = minScale
                        offset = Offset.Zero
                    },
                )
            }
            .transformable(transformableState),
        contentAlignment = Alignment.Center,
    ) {
        // The high-res photo fills the whole screen edge-to-edge, like the zoomed view
        // in the design; pinch to zoom further, tap to go back to the catalog.
        val fullscreenModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            }
        val localPainter = localPizzaPainter(pizza.id)
        if (localPainter != null) {
            Image(
                painter = localPainter,
                contentDescription = pizza.name,
                contentScale = ContentScale.Crop,
                modifier = fullscreenModifier,
            )
        } else {
            AsyncImage(
                model = pizza.imageUrl,
                contentDescription = pizza.name,
                contentScale = ContentScale.Crop,
                modifier = fullscreenModifier,
            )
        }
    }
}

@Composable
private fun CircleIconButton(icon: Painter, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.15f))
            .clip(CircleShape)
            .background(PizzaColors.Bg),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(size / 2),
        )
    }
}

@Composable
private fun PizzaCarousel(
    pizzas: List<Pizza>,
    selectedIndex: Int,
    selectedSize: PizzaSize,
    onPizzaSelected: (Int) -> Unit,
    onPizzaZoom: (Pizza) -> Unit,
    rowWidth: Dp,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    // Adjacent item centers must be 187.5 Figma-units apart -> item width = half the screen.
    val itemWidth = rowWidth / 2
    val sidePadding = rowWidth / 4
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    // Programmatic selection (tap on a side pizza): scroll to it, but never fight
    // an in-progress user drag.
    LaunchedEffect(selectedIndex) {
        if (!listState.isScrollInProgress && closestCenterItemIndex(listState) != selectedIndex) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    // Continuously mirror the centered item into the selection, so the title/price
    // update mid-scroll and no stop event can be missed. currentSelectedIndex is read
    // through rememberUpdatedState because this effect never restarts on selection change.
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    LaunchedEffect(listState, pizzas.size) {
        snapshotFlow { closestCenterItemIndex(listState) }
            .map { it.coerceIn(0, (pizzas.size - 1).coerceAtLeast(0)) }
            .distinctUntilChanged()
            .collect { index ->
                if (index != currentSelectedIndex) onPizzaSelected(index)
            }
    }

    LazyRow(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(horizontal = sidePadding),
        modifier = modifier.width(rowWidth),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(pizzas, key = { _, pizza -> pizza.id }) { index, pizza ->
            val isSelected = index == selectedIndex
            // The centered pizza size still animates when the user switches S/M/L.
            val centerSize by animateFloatAsState(
                targetValue = selectedSize.toFigmaPizzaSize(),
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                label = "PizzaSize",
            )
            // 1 when the item is exactly in the center of the viewport, 0 when it is one
            // slot away; drives the continuous shrink/grow while scrolling.
            val centerFraction by remember(listState, index) {
                derivedStateOf {
                    val layoutInfo = listState.layoutInfo
                    val viewportCenter =
                        (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                    if (item == null || item.size == 0) {
                        0f
                    } else {
                        val distance = abs(item.offset + item.size / 2 - viewportCenter)
                        (1f - distance.toFloat() / item.size).coerceIn(0f, 1f)
                    }
                }
            }
            val sideSize = 80f
            val pizzaSize = ((sideSize + (centerSize - sideSize) * centerFraction) * scale).dp
            Box(
                modifier = Modifier
                    .width(itemWidth)
                    .height(fig300(scale))
                    .zIndex(centerFraction)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (isSelected) onPizzaZoom(pizza) else onPizzaSelected(index)
                    },
                contentAlignment = Alignment.Center,
            ) {
                PizzaImage(
                    pizza = pizza,
                    size = pizzaSize,
                    zoomEnabled = isSelected,
                    zoomHintSize = (88f * scale).dp,
                    onTap = { if (isSelected) onPizzaZoom(pizza) else onPizzaSelected(index) },
                )
            }
        }
    }
}

private fun fig300(scale: Float): Dp = (300f * scale).dp

private fun closestCenterItemIndex(listState: LazyListState): Int {
    val layoutInfo = listState.layoutInfo
    val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
    return layoutInfo.visibleItemsInfo
        .minByOrNull { item -> abs(item.offset + item.size / 2 - viewportCenter) }
        ?.index
        ?: listState.firstVisibleItemIndex
}

@Composable
private fun PizzaImage(
    pizza: Pizza,
    size: Dp,
    zoomEnabled: Boolean,
    zoomHintSize: Dp,
    onTap: () -> Unit,
) {
    var scale by remember(pizza.id) { mutableStateOf(1f) }
    var offset by remember(pizza.id) { mutableStateOf(Offset.Zero) }
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        if (zoomEnabled) {
            val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
            scale = nextScale
            offset = if (nextScale == 1f) Offset.Zero else offset + panChange
        }
    }

    // Figma: the source image is scaled to ~1.28x of the circular frame and clipped by it,
    // which crops out the white background of the PNG.
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .requiredSize(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            }
            .clip(CircleShape)
            .then(
                if (zoomEnabled) {
                    Modifier
                        .pointerInput(pizza.id) {
                            detectTapGestures(
                                onTap = { onTap() },
                                onDoubleTap = {
                                    scale = 1f
                                    offset = Offset.Zero
                                },
                            )
                        }
                        // While not zoomed in, don't consume one-finger pans so that
                        // horizontal swipes started on the pizza scroll the carousel.
                        .transformable(
                            state = transformableState,
                            canPan = { scale > 1f },
                        )
                } else {
                    Modifier
                }
            ),
    ) {
        val localPainter = localPizzaPainter(pizza.id)
        if (localPainter != null) {
            Image(
                painter = localPainter,
                contentDescription = pizza.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.requiredSize(size * 1.28f),
            )
        } else {
            AsyncImage(
                model = pizza.imageUrl,
                contentDescription = pizza.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.requiredSize(size * 1.28f),
            )
        }
    }
    if (zoomEnabled && scale == 1f) {
        Image(
            painter = painterResource(Res.drawable.icon_zoom),
            contentDescription = null,
            modifier = Modifier.size(zoomHintSize),
        )
    }
}

@Composable
private fun SizeSelector(
    variants: List<PizzaSize>,
    selectedSize: PizzaSize,
    onSizeSelected: (PizzaSize) -> Unit,
    circleSize: Dp,
    mediumDrop: Dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        PizzaSize.entries.forEach { size ->
            val enabled = size in variants
            val selected = size == selectedSize
            Box(
                modifier = Modifier
                    .offset(y = if (size == PizzaSize.M) mediumDrop else 0.dp)
                    .size(circleSize)
                    .shadow(
                        elevation = if (selected) 0.dp else 8.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.15f),
                        spotColor = Color.Black.copy(alpha = 0.15f),
                    )
                    .clip(CircleShape)
                    .background(if (selected) PizzaColors.Active else PizzaColors.Bg)
                    .clickable(enabled = enabled) { onSizeSelected(size) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = size.name,
                    color = if (selected) PizzaColors.Bg else PizzaColors.Active.copy(alpha = if (enabled) 1f else 0.25f),
                    fontSize = (18f * circleSize.value / 48f).sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.36f * circleSize.value / 48f).sp,
                )
            }
        }
    }
}

@Composable
private fun OrderLine(
    quantity: Int,
    totalPrice: String,
    onIncreaseQuantity: () -> Unit,
    onDecreaseQuantity: () -> Unit,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    fun fig(v: Float): Dp = (v * scale).dp

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        QuantitySelector(
            quantity = quantity,
            onIncreaseQuantity = onIncreaseQuantity,
            onDecreaseQuantity = onDecreaseQuantity,
            width = fig(143f),
            height = fig(48f),
        )
        Text(
            text = totalPrice,
            color = PizzaColors.Active,
            fontSize = (24f * scale).sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.width(fig(100f)),
        )
        Box(
            modifier = Modifier
                .width(fig(83f))
                .height(fig(48f))
                .clip(RoundedCornerShape(36.dp))
                .background(PizzaColors.Accent)
                .clickable {},
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add",
                color = PizzaColors.Bg,
                fontSize = (24f * scale).sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun QuantitySelector(
    quantity: Int,
    onIncreaseQuantity: () -> Unit,
    onDecreaseQuantity: () -> Unit,
    width: Dp,
    height: Dp,
) {
    Row(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(36.dp))
            .background(PizzaColors.Highlight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        QuantityButton(painterResource(Res.drawable.btn_minus), height, onDecreaseQuantity)
        Text(
            text = quantity.toString(),
            color = PizzaColors.Active,
            fontSize = (24f * height.value / 48f).sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .height(height)
                .wrapContentHeight(Alignment.CenterVertically),
        )
        QuantityButton(painterResource(Res.drawable.btn_plus), height, onIncreaseQuantity)
    }
}

@Composable
private fun QuantityButton(
    icon: Painter,
    size: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(32.dp)
            .widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            color = PizzaColors.Active,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(36.dp))
                .background(PizzaColors.Accent)
                .clickable(onClick = onRetry)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Retry",
                color = PizzaColors.Bg,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// Figma pizza diameters per size state: S=196, M=244, L=274.
private fun PizzaSize.toFigmaPizzaSize(): Float =
    when (this) {
        PizzaSize.S -> 196f
        PizzaSize.M -> 244f
        PizzaSize.L -> 274f
    }
