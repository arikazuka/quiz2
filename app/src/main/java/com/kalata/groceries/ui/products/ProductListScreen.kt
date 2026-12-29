package com.kalata.groceries.ui.products

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.kalata.groceries.R
import com.kalata.groceries.data.model.Product
import com.kalata.groceries.ui.components.ErrorState
import com.kalata.groceries.ui.components.LoadingState
import com.kalata.groceries.ui.components.ObserveEvents
import com.kalata.groceries.ui.components.formatPrice
import com.kalata.groceries.ui.theme.KalataTheme
import com.kalata.groceries.ui.theme.categoryTint

@Composable
fun ProductListScreen(viewModel: ProductListViewModel, onProductClick: (String) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            is ProductListEvent.AddedToBasket ->
                snackbar.showSnackbar(resources.getString(R.string.added_one, event.productName))
        }
    }

    ProductListContent(
        state = state,
        snackbar = snackbar,
        onProductClick = onProductClick,
        onAddToBasket = viewModel::onAddToBasket,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onRetry = viewModel::load,
    )
}

@Composable
private fun ProductListContent(
    state: ProductListUiState,
    snackbar: SnackbarHostState,
    onProductClick: (String) -> Unit,
    onAddToBasket: (Product) -> Unit,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { insets ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(insets),
        ) {
            Header(state.basketCount)
            when {
                state.isLoading -> LoadingState()
                state.error != null -> ErrorState(state.error, onRetry)
                else -> {
                    SearchField(state.query, onQueryChange)
                    CategoryRow(state.categories, state.selectedCategory, onCategorySelect)
                    // A new filter starts at the top; coming back from details keeps the position.
                    val gridState = rememberSaveable(
                        state.selectedCategory,
                        state.query,
                        saver = LazyGridState.Saver,
                    ) { LazyGridState() }
                    ProductGrid(state.visibleProducts, gridState, onProductClick, onAddToBasket)
                }
            }
        }
    }
}

@Composable
private fun Header(basketCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.list_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.list_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val label = pluralStringResource(R.plurals.basket_count, basketCount, basketCount)
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.clearAndSetSemantics { contentDescription = label },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_basket), contentDescription = null, Modifier.size(20.dp))
                Text(basketCount.toString(), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear),
                    )
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun CategoryRow(
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(listOf(null) + categories) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = {
                    Text(
                        category ?: stringResource(R.string.category_all),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.inverseSurface,
                    selectedLabelColor = MaterialTheme.colorScheme.inverseOnSurface,
                ),
            )
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    gridState: LazyGridState,
    onProductClick: (String) -> Unit,
    onAddToBasket: (Product) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.fillMaxSize(),
        state = gridState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.list_empty),
                    modifier = Modifier.padding(vertical = 48.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onClick = { onProductClick(product.id) },
                onAdd = { onAddToBasket(product) },
            )
        }
    }
}

@Composable
private fun ProductCard(product: Product, onClick: () -> Unit, onAdd: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.25f)
                .background(categoryTint(product.category)),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(92.dp),
                error = painterResource(R.drawable.ic_picture_missing),
            )
        }
        Column(Modifier.padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 10.dp)) {
            Text(
                product.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                product.unit,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatPrice(product.price),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                )
                FilledIconButton(onClick = onAdd) {
                    Icon(
                        painterResource(R.drawable.ic_plus),
                        contentDescription = stringResource(R.string.add_product, product.name),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductListPreview() {
    val products = listOf(
        Product("1", "Ripe Bananas", "6 pcs", 2.4, "Fruit", ""),
        Product("2", "Whole Milk", "1 l", 1.7, "Dairy & bakery", ""),
    )
    KalataTheme {
        ProductListContent(
            state = ProductListUiState(isLoading = false, products = products, basketCount = 3),
            snackbar = remember { SnackbarHostState() },
            onProductClick = {},
            onAddToBasket = {},
            onQueryChange = {},
            onCategorySelect = {},
            onRetry = {},
        )
    }
}
