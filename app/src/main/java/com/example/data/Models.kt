package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProductCategory(val displayName: String, val shortName: String) {
    ALL("All Products", "All"),
    SCHOOL_BOOKS("School Books (Classes 1–10)", "School Books"),
    STATIONERY("Stationery Products", "Stationery"),
    NOTEBOOKS("Notebooks & Paper", "Notebooks & Paper")
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    NAME_ASC("Name: A to Z")
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // ProductCategory name
    val subCategory: String,
    val pricePkr: Int,
    val originalPricePkr: Int? = null,
    val discountPercent: Int = 0,
    val unitLabel: String = "Each",
    val description: String,
    val brandOrBoard: String,
    val drawableKey: String,
    val isFeatured: Boolean = false,
    val isBestSeller: Boolean = false,
    val inStock: Boolean = true,
    val rating: Float = 4.7f,
    val reviewCount: Int = 18
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val pricePkr: Int,
    val unitLabel: String, // e.g., "per page", "per book", "per sheet", "custom quote"
    val description: String,
    val turnaround: String,
    val drawableKey: String,
    val isCustomQuote: Boolean = false
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val itemsSummary: String,
    val totalPkr: Int,
    val discountSavedPkr: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "Pending Confirmation"
)

@Entity(tableName = "shop_settings")
data class ShopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val cashOnDeliveryEnabled: Boolean = true,
    val whatsappPlaceholder: String = "+92 300 0000000",
    val phonePlaceholder: String = "+92 300 0000000",
    val addressPlaceholder: String = "Shop #12, Education Plaza, Main Bazar Road (Placeholder — Update in Owner Mode)",
    val mapsLabelPlaceholder: String = "Google Maps Location Placeholder (Tap Owner Mode to update)",
    val hoursPlaceholder: String = "Mon – Sat: 9:00 AM – 9:00 PM | Sun: 11:00 AM – 6:00 PM (Placeholder)",
    val deliveryFeePkr: Int = 150,
    val freeDeliveryThresholdPkr: Int = 3000
)

data class CustomerReview(
    val id: String,
    val reviewerName: String,
    val role: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)

data class ShopFeature(
    val title: String,
    val subtitle: String,
    val iconKey: String
)

data class CartItemWithProduct(
    val product: ProductEntity,
    val quantity: Int
)
