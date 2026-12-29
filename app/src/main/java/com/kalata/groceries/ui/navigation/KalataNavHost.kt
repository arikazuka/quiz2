package com.kalata.groceries.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kalata.groceries.di.AppContainer
import com.kalata.groceries.ui.details.ProductDetailsScreen
import com.kalata.groceries.ui.details.ProductDetailsViewModel
import com.kalata.groceries.ui.products.ProductListScreen
import com.kalata.groceries.ui.products.ProductListViewModel

@Composable
fun KalataNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = ProductListRoute,
        modifier = modifier,
    ) {
        composable<ProductListRoute> {
            val viewModel = viewModel<ProductListViewModel>(
                factory = viewModelFactory {
                    initializer {
                        ProductListViewModel(container.productRepository, container.basketRepository)
                    }
                },
            )
            ProductListScreen(
                viewModel = viewModel,
                onProductClick = { id ->
                    navController.navigate(ProductDetailsRoute(id)) { launchSingleTop = true }
                },
            )
        }

        composable<ProductDetailsRoute> { entry ->
            val productId = entry.toRoute<ProductDetailsRoute>().productId
            val viewModel = viewModel<ProductDetailsViewModel>(
                factory = viewModelFactory {
                    initializer {
                        ProductDetailsViewModel(
                            productId = productId,
                            productRepository = container.productRepository,
                            basketRepository = container.basketRepository,
                        )
                    }
                },
            )
            ProductDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack(ProductListRoute, inclusive = false) },
            )
        }
    }
}
