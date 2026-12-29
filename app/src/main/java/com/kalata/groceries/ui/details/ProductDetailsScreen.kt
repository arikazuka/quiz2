package com.kalata.groceries.ui.details

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.kalata.groceries.R
import com.kalata.groceries.data.model.Nutrition
import com.kalata.groceries.data.model.Product
import com.kalata.groceries.data.model.ProductDetails
import com.kalata.groceries.ui.components.ErrorState
import com.kalata.groceries.ui.components.LoadingState
import com.kalata.groceries.ui.components.ObserveEvents
import com.kalata.groceries.ui.components.formatAmount
import com.kalata.groceries.ui.components.formatPrice
import com.kalata.groceries.ui.theme.KalataTheme
import com.kalata.groceries.ui.theme.categoryTint

@Composable
fun ProductDetailsScreen(viewModel: ProductDetailsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val resources = LocalResources.current

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is ProductDetailsEvent.AddedToBasket -> snackbar.showSnackbar(
                resources.getString(R.string.added_many, event.quantity, event.productName),
            )
        }
    }

    ProductDetailsContent(
        state = state,
        snackbar = snackbar,
        onBack = onBack,
        onShare = { shareProduct(context, it) },
        onToggleFavorite = viewModel::onToggleFavorite,
        onDecrease = viewModel::onDecrease,
        onIncrease = viewModel::onIncrease,
        onAddToBasket = viewModel::onAddToBasket,
        onRetry = viewModel::load,
    )
}

private fun shareProduct(context: Context, product: Product) {
    val text = context.getString(R.string.share_text, product.name, product.unit, formatPrice(product.price))
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}

@Composable
private fun ProductDetailsContent(
    state: ProductDetailsUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onShare: (Product) -> Unit,
    onToggleFavorite: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onAddToBasket: () -> Unit,
    onRetry: () -> Unit,
) {
    val details = state.details
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { if (details != null) BasketBar(state.totalPrice, onAddToBasket) },
    ) { insets ->
        // The picture runs under the status bar, so only the bottom inset is applied here.
        Box(
            Modifier
                .fillMaxSize()
                .padding(bottom = insets.calculateBottomPadding()),
        ) {
            when {
                details != null -> Column(Modifier.verticalScroll(rememberScrollState())) {
                    ProductPicture(details.product)
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        TitleRow(details, state.isFavorite, onToggleFavorite)
                        PriceRow(state, details.product.price, onDecrease, onIncrease)
                        HorizontalDivider()
                        Description(details.description)
                        NutritionTable(details.nutrition)
                    }
                }
                state.error != null -> ErrorState(state.error, onRetry)
                else -> LoadingState()
            }
            TopActions(onBack, onShare = details?.let { { onShare(it.product) } })
        }
    }
}

@Composable
private fun TopActions(onBack: () -> Unit, onShare: (() -> Unit)?) {
    val colors = IconButtonDefaults.filledIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        FilledIconButton(onClick = onBack, colors = colors) {
            Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back))
        }
        if (onShare != null) {
            FilledIconButton(onClick = onShare, colors = colors) {
                Icon(painterResource(R.drawable.ic_share), contentDescription = stringResource(R.string.share))
            }
        }
    }
}

@Composable
private fun ProductPicture(product: Product) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomEnd = 96.dp))
            .background(categoryTint(product.category))
            .statusBarsPadding()
            .height(300.dp),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier.size(210.dp),
            error = painterResource(R.drawable.ic_picture_missing),
        )
    }
}

@Composable
private fun TitleRow(details: ProductDetails, isFavorite: Boolean, onToggleFavorite: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(details.product.name, style = MaterialTheme.typography.headlineSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    details.product.unit,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(formatAmount(details.rating), style = MaterialTheme.typography.labelMedium)
            }
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                painterResource(if (isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart),
                contentDescription = stringResource(
                    if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
                ),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PriceRow(
    state: ProductDetailsUiState,
    unitPrice: Double,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            formatPrice(unitPrice),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineMedium,
        )
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease, enabled = state.canDecrease) {
                    Icon(
                        painterResource(R.drawable.ic_minus),
                        contentDescription = stringResource(R.string.quantity_decrease),
                    )
                }
                Text(
                    state.quantity.toString(),
                    modifier = Modifier.widthIn(min = 28.dp),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                )
                IconButton(onClick = onIncrease, enabled = state.canIncrease) {
                    Icon(
                        painterResource(R.drawable.ic_plus),
                        contentDescription = stringResource(R.string.quantity_increase),
                    )
                }
            }
        }
    }
}

@Composable
private fun Description(text: String) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.details_about),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Icon(
                painterResource(R.drawable.ic_chevron_down),
                contentDescription = stringResource(
                    if (expanded) R.string.details_collapse else R.string.details_expand,
                ),
                modifier = Modifier.rotate(rotation),
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NutritionTable(nutrition: Nutrition) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.details_nutrition, nutrition.servingSize),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NutritionCell(nutrition.calories.toString(), stringResource(R.string.nutrition_calories))
            NutritionCell(grams(nutrition.proteinGrams), stringResource(R.string.nutrition_protein))
            NutritionCell(grams(nutrition.carbsGrams), stringResource(R.string.nutrition_carbs))
            NutritionCell(grams(nutrition.fatGrams), stringResource(R.string.nutrition_fat))
        }
    }
}

@Composable
private fun grams(value: Double) = stringResource(R.string.grams, formatAmount(value))

@Composable
private fun RowScope.NutritionCell(value: String, label: String) {
    Surface(
        modifier = Modifier.weight(1f),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge)
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BasketBar(total: Double, onAddToBasket: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.total),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(formatPrice(total), style = MaterialTheme.typography.titleLarge)
            }
            Button(onClick = onAddToBasket, modifier = Modifier.height(54.dp)) {
                Text(
                    stringResource(R.string.add_to_basket),
                    modifier = Modifier.padding(horizontal = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailsPreview() {
    val details = ProductDetails(
        product = Product("1", "Ripe Bananas", "6 pcs", 2.4, "Fruit", ""),
        rating = 4.8,
        description = "Sweet, soft and easy to peel.",
        nutrition = Nutrition("100 g", 89, 1.1, 23.0, 0.3),
    )
    KalataTheme {
        ProductDetailsContent(
            state = ProductDetailsUiState(isLoading = false, details = details, quantity = 2),
            snackbar = remember { SnackbarHostState() },
            onBack = {},
            onShare = {},
            onToggleFavorite = {},
            onDecrease = {},
            onIncrease = {},
            onAddToBasket = {},
            onRetry = {},
        )
    }
}
