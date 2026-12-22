package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItemWithProduct
import com.example.data.OrderEntity
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.QasimDatabase
import com.example.data.QasimRepository
import com.example.data.ServiceEntity
import com.example.data.ShopSettingsEntity
import com.example.data.SortOption
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab(val label: String) {
    HOME("Home"),
    SHOP("Shop"),
    SERVICES("Services"),
    CART("Cart"),
    OWNER("Shop Info")
}

data class ShopUiState(
    val products: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val services: List<ServiceEntity> = emptyList(),
    val cartItems: List<CartItemWithProduct> = emptyList(),
    val wishlistProducts: List<ProductEntity> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val orders: List<OrderEntity> = emptyList(),
    val settings: ShopSettingsEntity = ShopSettingsEntity(),
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val selectedSort: SortOption = SortOption.FEATURED,
    val onlyDiscounts: Boolean = false,
    val onlyBestSellers: Boolean = false,
    val searchQuery: String = "",
    val activeTab: AppTab = AppTab.HOME,
    val selectedProduct: ProductEntity? = null,
    val cartInitialSubTab: Int = 0, // 0 = Cart, 1 = Wishlist, 2 = Orders
    val lastConfirmedOrder: OrderEntity? = null
) {
    val cartCount: Int get() = cartItems.sumOf { it.quantity }
    val cartSubtotalPkr: Int get() = cartItems.sumOf { it.product.pricePkr * it.quantity }
    val cartDiscountSavingsPkr: Int
        get() = cartItems.sumOf { item ->
            val orig = item.product.originalPricePkr ?: item.product.pricePkr
            ((orig - item.product.pricePkr).coerceAtLeast(0)) * item.quantity
        }
    val deliveryFeePkr: Int
        get() = when {
            cartItems.isEmpty() -> 0
            cartSubtotalPkr >= settings.freeDeliveryThresholdPkr -> 0
            else -> settings.deliveryFeePkr
        }
    val cartTotalPkr: Int get() = cartSubtotalPkr + deliveryFeePkr
}

private data class FilterParams(
    val category: ProductCategory,
    val sort: SortOption,
    val onlyDiscounts: Boolean,
    val onlyBestSellers: Boolean,
    val query: String
)

private data class NavParams(
    val tab: AppTab,
    val selectedProductId: String?,
    val cartSubTab: Int,
    val confirmedOrder: OrderEntity?
)

class QasimViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = QasimRepository(QasimDatabase.getInstance(application).qasimDao())

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    private val _selectedSort = MutableStateFlow(SortOption.FEATURED)
    private val _onlyDiscounts = MutableStateFlow(false)
    private val _onlyBestSellers = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _selectedProductId = MutableStateFlow<String?>(null)
    private val _cartSubTab = MutableStateFlow(0)
    private val _confirmedOrder = MutableStateFlow<OrderEntity?>(null)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val filterParams = combine(
        _selectedCategory,
        _selectedSort,
        _onlyDiscounts,
        _onlyBestSellers,
        _searchQuery
    ) { cat, sort, disc, best, q ->
        FilterParams(cat, sort, disc, best, q)
    }

    private val navParams = combine(
        _activeTab,
        _selectedProductId,
        _cartSubTab,
        _confirmedOrder
    ) { tab, prodId, subTab, confirmed ->
        NavParams(tab, prodId, subTab, confirmed)
    }

    val uiState: StateFlow<ShopUiState> = combine(
        combine(
            repository.products,
            repository.services,
            repository.cartItems,
            repository.wishlistIds
        ) { prods, svcs, cart, wish ->
            QuadData(prods, svcs, cart, wish)
        },
        combine(
            repository.orders,
            repository.settings
        ) { orders, settings ->
            orders to settings
        },
        filterParams,
        navParams
    ) { core, ordSet, filter, nav ->
        val (products, services, rawCart, wishlistIds) = core
        val (orders, settings) = ordSet
        val prodMap = products.associateBy { it.id }

        val cartWithProducts = rawCart.mapNotNull { ci ->
            prodMap[ci.productId]?.let { prod -> CartItemWithProduct(prod, ci.quantity) }
        }
        val wishProducts = products.filter { it.id in wishlistIds }

        val q = filter.query.trim().lowercase()
        val filtered = products.filter { p ->
            val catOk = filter.category == ProductCategory.ALL || p.category == filter.category.name
            val discOk = !filter.onlyDiscounts || p.discountPercent > 0
            val bestOk = !filter.onlyBestSellers || p.isBestSeller
            val queryOk = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.subCategory.lowercase().contains(q) ||
                p.description.lowercase().contains(q) ||
                p.brandOrBoard.lowercase().contains(q)
            catOk && discOk && bestOk && queryOk
        }.let { list ->
            when (filter.sort) {
                SortOption.FEATURED -> list.sortedWith(
                    compareByDescending<ProductEntity> { it.isFeatured }
                        .thenByDescending { it.isBestSeller }
                )
                SortOption.PRICE_LOW -> list.sortedBy { it.pricePkr }
                SortOption.PRICE_HIGH -> list.sortedByDescending { it.pricePkr }
                SortOption.NAME_ASC -> list.sortedBy { it.name.lowercase() }
            }
        }

        ShopUiState(
            products = products,
            filteredProducts = filtered,
            services = services,
            cartItems = cartWithProducts,
            wishlistProducts = wishProducts,
            wishlistIds = wishlistIds,
            orders = orders,
            settings = settings,
            selectedCategory = filter.category,
            selectedSort = filter.sort,
            onlyDiscounts = filter.onlyDiscounts,
            onlyBestSellers = filter.onlyBestSellers,
            searchQuery = filter.query,
            activeTab = nav.tab,
            selectedProduct = nav.selectedProductId?.let { prodMap[it] },
            cartInitialSubTab = nav.cartSubTab,
            lastConfirmedOrder = nav.confirmedOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopUiState()
    )

    private data class QuadData(
        val products: List<ProductEntity>,
        val services: List<ServiceEntity>,
        val cart: List<com.example.data.CartItemEntity>,
        val wishlist: Set<String>
    )

    fun selectTab(tab: AppTab, cartSubTab: Int = 0) {
        _selectedProductId.value = null
        _confirmedOrder.value = null
        if (tab == AppTab.CART) {
            _cartSubTab.value = cartSubTab
        }
        _activeTab.value = tab
    }

    fun setCartSubTab(subTab: Int) {
        _cartSubTab.value = subTab
    }

    fun openCategory(category: ProductCategory, onlyDiscounts: Boolean = false, onlyBestSellers: Boolean = false) {
        _selectedCategory.value = category
        _onlyDiscounts.value = onlyDiscounts
        _onlyBestSellers.value = onlyBestSellers
        _selectedProductId.value = null
        _activeTab.value = AppTab.SHOP
    }

    fun setCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun setSort(sort: SortOption) {
        _selectedSort.value = sort
    }

    fun toggleDiscountsOnly() {
        _onlyDiscounts.value = !_onlyDiscounts.value
    }

    fun toggleBestSellersOnly() {
        _onlyBestSellers.value = !_onlyBestSellers.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitSearchFromHome(query: String) {
        _searchQuery.value = query
        _selectedCategory.value = ProductCategory.ALL
        _onlyDiscounts.value = false
        _onlyBestSellers.value = false
        _activeTab.value = AppTab.SHOP
    }

    fun clearFilters() {
        _selectedCategory.value = ProductCategory.ALL
        _onlyDiscounts.value = false
        _onlyBestSellers.value = false
        _searchQuery.value = ""
        _selectedSort.value = SortOption.FEATURED
    }

    fun openProductDetail(productId: String) {
        _selectedProductId.value = productId
    }

    fun closeProductDetail() {
        _selectedProductId.value = null
    }

    fun dismissOrderConfirmation() {
        _confirmedOrder.value = null
    }

    fun addToCart(product: ProductEntity, quantity: Int = 1) {
        viewModelScope.launch {
            if (!product.inStock) {
                _snackbarEvents.tryEmit("${product.name} is currently out of stock.")
                return@launch
            }
            repository.addToCart(product.id, quantity)
            _snackbarEvents.tryEmit("Added ${quantity}× ${product.name} to cart")
        }
    }

    fun setCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            _snackbarEvents.tryEmit("Item removed from cart")
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun toggleWishlist(product: ProductEntity) {
        viewModelScope.launch {
            val wasWishlisted = uiState.value.wishlistIds.contains(product.id)
            repository.toggleWishlist(product.id)
            _snackbarEvents.tryEmit(
                if (wasWishlisted) "Removed from wishlist" else "Saved ${product.name} to wishlist"
            )
        }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        paymentMethod: String
    ) {
        val current = uiState.value
        if (current.cartItems.isEmpty()) return

        val summary = current.cartItems.joinToString("\n") {
            "• ${it.quantity}× ${it.product.name} — ${formatPkr(it.product.pricePkr * it.quantity)}"
        }
        val order = OrderEntity(
            orderId = "QBC-${UUID.randomUUID().toString().take(6).uppercase()}",
            customerName = customerName.trim().ifEmpty { "Walk-in Customer" },
            customerPhone = customerPhone.trim().ifEmpty { "Not Provided" },
            deliveryAddress = deliveryAddress.trim().ifEmpty { "Store Pickup" },
            paymentMethod = paymentMethod,
            itemsSummary = summary,
            totalPkr = current.cartTotalPkr,
            discountSavedPkr = current.cartDiscountSavingsPkr
        )
        viewModelScope.launch {
            repository.placeOrder(order)
            _confirmedOrder.value = order
            _snackbarEvents.tryEmit("Order ${order.orderId} confirmed!")
        }
    }

    fun saveProduct(
        existingId: String?,
        name: String,
        category: ProductCategory,
        subCategory: String,
        pricePkr: Int,
        discountPercent: Int,
        unitLabel: String,
        brandOrBoard: String,
        description: String,
        drawableKey: String,
        inStock: Boolean,
        isFeatured: Boolean,
        isBestSeller: Boolean
    ) {
        val safePrice = pricePkr.coerceAtLeast(1)
        val safeDiscount = discountPercent.coerceIn(0, 80)
        val orig = if (safeDiscount > 0) {
            ((safePrice * 100.0) / (100 - safeDiscount)).toInt().coerceAtLeast(safePrice)
        } else {
            null
        }
        val product = ProductEntity(
            id = existingId ?: "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifEmpty { "New Item" },
            category = if (category == ProductCategory.ALL) ProductCategory.STATIONERY.name else category.name,
            subCategory = subCategory.trim().ifEmpty { "General" },
            pricePkr = safePrice,
            originalPricePkr = orig,
            discountPercent = safeDiscount,
            unitLabel = unitLabel.trim().ifEmpty { "Each" },
            description = description.trim().ifEmpty { "Quality educational product available at Qasim Book Center." },
            brandOrBoard = brandOrBoard.trim().ifEmpty { "Qasim Select" },
            drawableKey = drawableKey.ifBlank { "img_cat_books" },
            isFeatured = isFeatured,
            isBestSeller = isBestSeller,
            inStock = inStock
        )
        viewModelScope.launch {
            repository.addOrUpdateProduct(product)
            _snackbarEvents.tryEmit(
                if (existingId == null) "Added ${product.name}" else "Updated ${product.name}"
            )
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (_selectedProductId.value == product.id) {
                _selectedProductId.value = null
            }
            repository.deleteProduct(product.id)
            _snackbarEvents.tryEmit("Deleted ${product.name}")
        }
    }

    fun updateProductPrice(product: ProductEntity, newPrice: Int, discountPercent: Int) {
        viewModelScope.launch {
            repository.updateProductPrice(product, newPrice, discountPercent)
            _snackbarEvents.tryEmit("Updated price for ${product.name}")
        }
    }

    fun updateProductStock(product: ProductEntity, inStock: Boolean) {
        viewModelScope.launch {
            repository.updateProductStock(product.id, inStock)
            _snackbarEvents.tryEmit(
                "${product.name} marked ${if (inStock) "In Stock" else "Out of Stock"}"
            )
        }
    }

    fun updateServicePrice(service: ServiceEntity, newPrice: Int) {
        viewModelScope.launch {
            repository.updateServicePrice(service.id, newPrice)
            _snackbarEvents.tryEmit("Updated rate for ${service.title}")
        }
    }

    fun updateSettings(settings: ShopSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            _snackbarEvents.tryEmit("Shop settings saved")
        }
    }

    fun resetSamplePrices() {
        viewModelScope.launch {
            repository.resetSampleCatalog()
            _snackbarEvents.tryEmit("Sample PKR catalog prices restored")
        }
    }
}
