package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QasimRepository(private val dao: QasimDao) {

    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val services: Flow<List<ServiceEntity>> = dao.observeServices()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val wishlistIds: Flow<Set<String>> = dao.observeWishlistItems().map { list ->
        list.map { it.productId }.toSet()
    }
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val settings: Flow<ShopSettingsEntity> = dao.observeSettings().map {
        it ?: ShopSettingsEntity()
    }

    suspend fun ensureSeeded() {
        if (dao.getProductCount() == 0) {
            dao.insertProducts(SeedData.products)
        }
        if (dao.getServiceCount() == 0) {
            dao.insertServices(SeedData.services)
        }
        if (dao.getSettings() == null) {
            dao.saveSettings(ShopSettingsEntity())
        }
    }

    suspend fun resetSampleCatalog() {
        dao.insertProducts(SeedData.products)
        dao.insertServices(SeedData.services)
    }

    suspend fun addToCart(productId: String, amount: Int = 1) {
        val existing = dao.getCartItem(productId)
        val newQty = (existing?.quantity ?: 0) + amount
        if (newQty > 0) {
            dao.upsertCartItem(CartItemEntity(productId = productId, quantity = newQty))
        }
    }

    suspend fun setCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(productId)
        } else {
            dao.upsertCartItem(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun removeFromCart(productId: String) {
        dao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleWishlist(productId: String) {
        val existing = dao.getWishlistItem(productId)
        if (existing != null) {
            dao.deleteWishlistItem(productId)
        } else {
            dao.insertWishlistItem(WishlistItemEntity(productId = productId))
        }
    }

    suspend fun placeOrder(order: OrderEntity) {
        dao.insertOrder(order)
        dao.clearCart()
    }

    suspend fun addOrUpdateProduct(product: ProductEntity) {
        dao.insertProduct(product)
    }

    suspend fun deleteProduct(productId: String) {
        dao.deleteProductById(productId)
        dao.deleteCartItem(productId)
        dao.deleteWishlistItem(productId)
    }

    suspend fun updateProductPrice(product: ProductEntity, newPrice: Int, newDiscountPercent: Int) {
        val safePrice = newPrice.coerceAtLeast(1)
        val safeDiscount = newDiscountPercent.coerceIn(0, 80)
        val orig = if (safeDiscount > 0) {
            ((safePrice * 100.0) / (100 - safeDiscount)).toInt().coerceAtLeast(safePrice)
        } else {
            null
        }
        dao.updateProductPrice(product.id, safePrice, safeDiscount, orig)
    }

    suspend fun updateProductStock(productId: String, inStock: Boolean) {
        dao.updateProductStock(productId, inStock)
    }

    suspend fun updateServicePrice(serviceId: String, newPrice: Int) {
        dao.updateServicePrice(serviceId, newPrice.coerceAtLeast(0))
    }

    suspend fun saveSettings(settings: ShopSettingsEntity) {
        dao.saveSettings(settings)
    }
}
