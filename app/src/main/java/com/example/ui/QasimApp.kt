package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ProductCategory
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import kotlinx.coroutines.launch

@Composable
fun QasimApp(viewModel: QasimViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showFeedback: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle back navigation gracefully when inside secondary tabs
    BackHandler(enabled = state.selectedProduct == null && state.activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val navItems = remember {
        listOf(
            NavDest(AppTab.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavDest(AppTab.SHOP, "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront),
            NavDest(AppTab.SERVICES, "Services", Icons.Filled.Print, Icons.Outlined.Print),
            NavDest(AppTab.CART, "Cart", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
            NavDest(AppTab.OWNER, "Owner", Icons.Filled.Tune, Icons.Outlined.Tune)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = NavyPrimary,
                        contentColor = GoldLight
                    )
                }
            },
            topBar = {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    QasimBrandHeader(
                        cartCount = state.cartCount,
                        onLogoClick = { viewModel.selectTab(AppTab.HOME) },
                        onOwnerClick = { viewModel.selectTab(AppTab.OWNER) },
                        onCartClick = { viewModel.selectTab(AppTab.CART, cartSubTab = 0) }
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = Color.White,
                        contentColor = NavyPrimary,
                        tonalElevation = 6.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { dest ->
                            val selected = state.selectedProduct == null && state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    NavIconWithBadge(
                                        tab = dest.tab,
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        cartCount = state.cartCount
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = Color.White,
                        contentColor = NavyPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        navItems.forEach { dest ->
                            val selected = state.selectedProduct == null && state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    NavIconWithBadge(
                                        tab = dest.tab,
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = dest.label,
                                        cartCount = state.cartCount
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = GoldContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val selectedProd = state.selectedProduct
                    if (selectedProd != null) {
                        ProductDetailScreen(
                            product = selectedProd,
                            allProducts = state.products,
                            wishlistIds = state.wishlistIds,
                            settings = state.settings,
                            onBack = { viewModel.closeProductDetail() },
                            onAddToCart = { p, qty -> viewModel.addToCart(p, qty) },
                            onToggleWishlist = { viewModel.toggleWishlist(it) },
                            onSelectRelated = { viewModel.openProductDetail(it.id) },
                            onOpenOwner = { viewModel.selectTab(AppTab.OWNER) },
                            onFeedback = showFeedback
                        )
                    } else {
                        when (state.activeTab) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                isWideScreen = isWideScreen,
                                onShopNow = { viewModel.openCategory(ProductCategory.ALL) },
                                onExploreCategory = { viewModel.openCategory(it) },
                                onOpenOffers = { viewModel.openCategory(ProductCategory.ALL, onlyDiscounts = true) },
                                onOpenBestSellers = { viewModel.openCategory(ProductCategory.ALL, onlyBestSellers = true) },
                                onOpenServices = { viewModel.selectTab(AppTab.SERVICES) },
                                onOpenOwner = { viewModel.selectTab(AppTab.OWNER) },
                                onOpenCart = { viewModel.selectTab(AppTab.CART, cartSubTab = 0) },
                                onSearchSubmit = { viewModel.submitSearchFromHome(it) },
                                onProductClick = { viewModel.openProductDetail(it.id) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onToggleWishlist = { viewModel.toggleWishlist(it) },
                                onFeedback = showFeedback
                            )
                            AppTab.SHOP -> CatalogScreen(
                                state = state,
                                isWideScreen = isWideScreen,
                                onSearchChange = { viewModel.updateSearchQuery(it) },
                                onCategorySelect = { viewModel.setCategory(it) },
                                onSortSelect = { viewModel.setSort(it) },
                                onToggleDiscounts = { viewModel.toggleDiscountsOnly() },
                                onToggleBestSellers = { viewModel.toggleBestSellersOnly() },
                                onClearFilters = { viewModel.clearFilters() },
                                onOpenOwner = { viewModel.selectTab(AppTab.OWNER) },
                                onProductClick = { viewModel.openProductDetail(it.id) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onToggleWishlist = { viewModel.toggleWishlist(it) }
                            )
                            AppTab.SERVICES -> ServicesScreen(
                                services = state.services,
                                settings = state.settings,
                                onOpenOwner = { viewModel.selectTab(AppTab.OWNER) },
                                onFeedback = showFeedback
                            )
                            AppTab.CART -> CartScreen(
                                state = state,
                                onSubTabChange = { viewModel.setCartSubTab(it) },
                                onSetQuantity = { id, qty -> viewModel.setCartQuantity(id, qty) },
                                onRemoveFromCart = { viewModel.removeFromCart(it) },
                                onAddToCart = { viewModel.addToCart(it) },
                                onToggleWishlist = { viewModel.toggleWishlist(it) },
                                onProductClick = { viewModel.openProductDetail(it.id) },
                                onShopNow = { viewModel.openCategory(ProductCategory.ALL) },
                                onOpenOwner = { viewModel.selectTab(AppTab.OWNER) },
                                onPlaceOrder = { n, p, a, m -> viewModel.placeOrder(n, p, a, m) },
                                onFeedback = showFeedback
                            )
                            AppTab.OWNER -> OwnerAdminScreen(
                                state = state,
                                onSaveSettings = { viewModel.updateSettings(it) },
                                onSaveProduct = { id, name, cat, sub, price, disc, unit, brand, desc, photo, stock, feat, best ->
                                    viewModel.saveProduct(id, name, cat, sub, price, disc, unit, brand, desc, photo, stock, feat, best)
                                },
                                onDeleteProduct = { viewModel.deleteProduct(it) },
                                onUpdateServicePrice = { s, pr -> viewModel.updateServicePrice(s, pr) },
                                onResetSamplePrices = { viewModel.resetSamplePrices() },
                                onNavigateHome = { viewModel.selectTab(AppTab.HOME) },
                                onNavigateCategory = { viewModel.openCategory(it) },
                                onNavigateServices = { viewModel.selectTab(AppTab.SERVICES) },
                                onNavigateCart = { viewModel.selectTab(AppTab.CART, cartSubTab = 0) },
                                onFeedback = showFeedback
                            )
                        }
                    }
                }
            }
        }

        state.lastConfirmedOrder?.let { confirmed ->
            OrderConfirmationDialog(
                order = confirmed,
                whatsappPlaceholder = state.settings.whatsappPlaceholder,
                onDismiss = { viewModel.dismissOrderConfirmation() },
                onFeedback = showFeedback
            )
        }
    }
}

private data class NavDest(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun NavIconWithBadge(
    tab: AppTab,
    icon: ImageVector,
    label: String,
    cartCount: Int
) {
    if (tab == AppTab.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = GoldPrimary,
                    contentColor = NavyDeep
                ) {
                    Text(if (cartCount > 99) "99+" else "$cartCount")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
