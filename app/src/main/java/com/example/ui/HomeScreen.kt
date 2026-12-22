package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomerReview
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.SeedData
import com.example.data.ServiceEntity
import com.example.data.ShopFeature
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WhatsAppGreen

@Composable
fun HomeScreen(
    state: ShopUiState,
    isWideScreen: Boolean,
    onShopNow: () -> Unit,
    onExploreCategory: (ProductCategory) -> Unit,
    onOpenOffers: () -> Unit,
    onOpenBestSellers: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenOwner: () -> Unit,
    onOpenCart: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var homeSearch by remember { mutableStateOf("") }

    val specialOffers = remember(state.products) {
        state.products.filter { it.discountPercent > 0 }.take(10)
    }
    val featured = remember(state.products) {
        state.products.filter { it.isFeatured }.take(6)
    }
    val bestSellers = remember(state.products) {
        state.products.filter { it.isBestSeller }.take(10)
    }
    val previewServices = remember(state.services) {
        state.services.take(5)
    }

    val openWhatsAppGeneral: () -> Unit = {
        ExternalActions.openWhatsAppOrder(
            context = context,
            phonePlaceholder = state.settings.whatsappPlaceholder,
            message = "Assalam-o-Alaikum Qasim Book Center! I would like to inquire about books, stationery, or printing services.",
            onFeedback = onFeedback
        )
    }
    val openPhone: () -> Unit = {
        ExternalActions.openDialer(context, state.settings.phonePlaceholder, onFeedback)
    }
    val openMaps: () -> Unit = {
        ExternalActions.openMaps(context, state.settings.addressPlaceholder, onFeedback)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 0.dp)
    ) {
        // 1. HERO SECTION
        item {
            HeroBanner(
                productCount = state.products.size,
                isWideScreen = isWideScreen,
                onShopNow = onShopNow,
                onExploreCategories = { onExploreCategory(ProductCategory.ALL) }
            )
        }

        // 2. SEARCH + SAMPLE PRICE DISCLAIMER
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = homeSearch,
                    onValueChange = { homeSearch = it },
                    placeholder = {
                        Text(
                            "Search Physics, Class 9, pens, registers...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search catalog",
                            tint = NavyPrimary
                        )
                    },
                    trailingIcon = {
                        Button(
                            onClick = { onSearchSubmit(homeSearch) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Text("Go", style = MaterialTheme.typography.labelMedium, color = GoldLight)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(homeSearch) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                SamplePriceDisclaimerBar(onEditPricesClick = onOpenOwner)
            }
        }

        // 3. EXPLORE CATEGORIES
        item {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                SectionHeader(
                    title = "Explore Categories",
                    subtitle = "${state.products.size} products & ${state.services.size} print services",
                    actionLabel = "All Items",
                    onActionClick = onShopNow,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CategoryVisualCard(
                            title = "School Books",
                            subtitle = "Classes 1–10 (20+)",
                            drawableKey = "img_cat_books",
                            onClick = { onExploreCategory(ProductCategory.SCHOOL_BOOKS) }
                        )
                    }
                    item {
                        CategoryVisualCard(
                            title = "Stationery",
                            subtitle = "Pens, Geometry & Art",
                            drawableKey = "img_cat_stationery",
                            onClick = { onExploreCategory(ProductCategory.STATIONERY) }
                        )
                    }
                    item {
                        CategoryVisualCard(
                            title = "Notebooks & Paper",
                            subtitle = "Registers & A4 Reams",
                            drawableKey = "img_cat_notebooks",
                            onClick = { onExploreCategory(ProductCategory.NOTEBOOKS) }
                        )
                    }
                    item {
                        CategoryVisualCard(
                            title = "Print & Copy",
                            subtitle = "10 Studio Services",
                            drawableKey = "prod_svc_color_print",
                            onClick = onOpenServices
                        )
                    }
                }
            }
        }

        // 4. SPECIAL OFFERS & DISCOUNTS
        item {
            Column(modifier = Modifier.padding(top = 28.dp)) {
                Surface(
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(GoldPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalOffer,
                                        contentDescription = null,
                                        tint = GoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Special Offers & Discounts",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Bundle deals on Class Sets, Geometry & A4 Paper",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Surface(
                                color = GoldPrimary,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .clickable(onClick = onOpenOffers)
                                    .padding(start = 8.dp)
                            ) {
                                Text(
                                    text = "View All",
                                    color = NavyDeep,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(specialOffers, key = { it.id }) { product ->
                                ProductCard(
                                    product = product,
                                    isWishlisted = product.id in state.wishlistIds,
                                    onProductClick = { onProductClick(product) },
                                    onAddToCart = { onAddToCart(product) },
                                    onToggleWishlist = { onToggleWishlist(product) },
                                    modifier = Modifier.width(184.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. FEATURED PRODUCTS GRID
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 26.dp)
            ) {
                SectionHeader(
                    title = "Featured Products",
                    subtitle = "Hand-picked academic essentials for every grade",
                    actionLabel = "Shop All",
                    onActionClick = onShopNow
                )
                Spacer(modifier = Modifier.height(14.dp))
                val cols = if (isWideScreen) 3 else 2
                featured.chunked(cols).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { product ->
                            ProductCard(
                                product = product,
                                isWishlisted = product.id in state.wishlistIds,
                                onProductClick = { onProductClick(product) },
                                onAddToCart = { onAddToCart(product) },
                                onToggleWishlist = { onToggleWishlist(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 6. BEST-SELLING PRODUCTS
        item {
            Column(modifier = Modifier.padding(bottom = 26.dp)) {
                SectionHeader(
                    title = "Best-Selling Products",
                    subtitle = "Most loved by students, parents & teachers",
                    actionLabel = "See More",
                    onActionClick = onOpenBestSellers,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bestSellers, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isWishlisted = product.id in state.wishlistIds,
                            onProductClick = { onProductClick(product) },
                            onAddToCart = { onAddToCart(product) },
                            onToggleWishlist = { onToggleWishlist(product) },
                            modifier = Modifier.width(184.dp)
                        )
                    }
                }
            }
        }

        // 7. SERVICES PREVIEW
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = 24.dp)
            ) {
                SectionHeader(
                    title = "Photocopy & Printing",
                    subtitle = "10 quick academic services at sample PKR rates",
                    actionLabel = "All 10",
                    onActionClick = onOpenServices,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(previewServices, key = { it.id }) { service ->
                        ServiceMiniCard(
                            service = service,
                            onClick = onOpenServices
                        )
                    }
                }
            }
        }

        // 8. WHY CHOOSE QASIM BOOK CENTER?
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 26.dp)
            ) {
                SectionHeader(
                    title = "Why Choose Qasim Book Center?",
                    subtitle = "Trusted quality & complete school convenience"
                )
                Spacer(modifier = Modifier.height(14.dp))
                val cols = if (isWideScreen) 4 else 2
                SeedData.whyChooseUs.chunked(cols).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { feat ->
                            WhyChooseCard(feat, modifier = Modifier.weight(1f))
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 9. ABOUT US
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                AboutUsCard(onOpenServices = onOpenServices, onShopNow = onShopNow)
            }
        }

        // 10. CUSTOMER REVIEWS
        item {
            Column(modifier = Modifier.padding(top = 28.dp)) {
                SectionHeader(
                    title = "Customer Reviews",
                    subtitle = "Feedback from families, students & educators",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SeedData.reviews, key = { it.id }) { review ->
                        ReviewCard(review)
                    }
                }
            }
        }

        // 11. CONTACT & LOCATION SECTION
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 28.dp)
            ) {
                SectionHeader(
                    title = "Contact & Location",
                    subtitle = "Placeholder details editable anytime in Owner Mode"
                )
                Spacer(modifier = Modifier.height(14.dp))
                ContactLocationCard(
                    state = state,
                    onWhatsAppClick = openWhatsAppGeneral,
                    onPhoneClick = openPhone,
                    onMapsClick = openMaps,
                    onEditClick = onOpenOwner
                )
            }
        }

        // 12. FOOTER
        item {
            AppFooter(
                settings = state.settings,
                onNavigateHome = { /* already home */ },
                onNavigateCategory = onExploreCategory,
                onNavigateServices = onOpenServices,
                onNavigateCart = onOpenCart,
                onNavigateOwner = onOpenOwner,
                onWhatsAppClick = openWhatsAppGeneral,
                onPhoneClick = openPhone,
                onMapsClick = openMaps
            )
        }
    }
}

@Composable
private fun HeroBanner(
    productCount: Int,
    isWideScreen: Boolean,
    onShopNow: () -> Unit,
    onExploreCategories: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isWideScreen) 380.dp else 430.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_bookstore),
            contentDescription = "Inside Qasim Book Center bookstore",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to NavyDeep.copy(alpha = 0.55f),
                        0.45f to NavyPrimary.copy(alpha = 0.72f),
                        1.0f to NavyDeep.copy(alpha = 0.94f)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Surface(
                color = GoldPrimary.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(999.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = GoldLight,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$productCount+ Educational Products • Pakistan",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldLight
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Everything You Need for Your Education",
                style = if (isWideScreen) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium,
                fontSize = if (isWideScreen) 38.sp else 30.sp,
                lineHeight = if (isWideScreen) 44.sp else 36.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(3.dp)
                    .background(GoldPrimary, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Books, Stationery, School Supplies & Photocopy Services – All Under One Roof.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onShopNow,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = NavyDeep
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
                    modifier = Modifier.testTag("hero_shop_now_button")
                ) {
                    Text(
                        text = "Shop Now",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                OutlinedButton(
                    onClick = onExploreCategories,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                    modifier = Modifier.testTag("hero_explore_categories_button")
                ) {
                    Text(
                        text = "Explore Categories",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryVisualCard(
    title: String,
    subtitle: String,
    drawableKey: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(168.dp)
            .height(148.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = drawableForKey(drawableKey)),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.2f to Color.Transparent,
                            1.0f to NavyDeep.copy(alpha = 0.9f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLight
                )
            }
        }
    }
}

@Composable
private fun ServiceMiniCard(
    service: ServiceEntity,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(188.dp)
            .clickable(onClick = onClick)
    ) {
        Column {
            Image(
                painter = painterResource(id = drawableForKey(service.drawableKey)),
                contentDescription = service.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (service.isCustomQuote) "Custom Quote" else "${formatPkr(service.pricePkr)} / ${service.unitLabel.removePrefix("per ")}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = service.turnaround,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WhyChooseCard(feature: ShopFeature, modifier: Modifier = Modifier) {
    val icon = when (feature.iconKey) {
        "books" -> Icons.AutoMirrored.Filled.MenuBook
        "stationery" -> Icons.Filled.Edit
        "print" -> Icons.Filled.Print
        else -> Icons.Rounded.Chat
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleSmall,
                color = NavyPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feature.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AboutUsCard(onOpenServices: () -> Unit, onShopNow: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "ABOUT US",
                style = MaterialTheme.typography.labelMedium,
                color = GoldPrimary,
                letterSpacing = 1.4.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "A Dependable Home for Learning & Academic Supplies",
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Qasim Book Center brings together school textbooks for Classes 1–10, everyday classroom stationery, quality registers, drawing materials, and fast photocopy, printing, binding, and lamination services under one roof. Whether you are a parent preparing for the new academic session, a student gearing up for Matric board exams, or a teacher printing class handouts, our focus is honest service, neatly organized shelves, and quick WhatsApp support.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
                lineHeight = 21.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onShopNow,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = NavyDeep)
                ) {
                    Text("Browse Store", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenServices,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldLight)
                ) {
                    Text("Print Services")
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: CustomerReview) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.width(268.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RatingStars(review.rating)
                Icon(
                    imageVector = Icons.Filled.FormatQuote,
                    contentDescription = null,
                    tint = GoldBorder,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "\"${review.comment}\"",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = review.reviewerName.first().toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = review.reviewerName,
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyPrimary
                    )
                    Text(
                        text = "${review.role} • ${review.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactLocationCard(
    state: ShopUiState,
    onWhatsAppClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onMapsClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Qasim Book Center",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = NavyPrimary
                )
                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Edit Details", style = MaterialTheme.typography.labelSmall, color = NavyPrimary)
                }
            }

            ContactInfoRow(Icons.Filled.Phone, "Phone (Placeholder)", state.settings.phonePlaceholder, onPhoneClick)
            ContactInfoRow(Icons.Filled.LocationOn, "Shop Address (Placeholder)", state.settings.addressPlaceholder, onMapsClick)
            ContactInfoRow(Icons.Filled.Schedule, "Business Hours (Placeholder)", state.settings.hoursPlaceholder, null)

            // Google Maps Placeholder Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavySurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clickable(onClick = onMapsClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Map, null, tint = GoldLight, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(
                                text = "Open in Google Maps",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = state.settings.mapsLabelPlaceholder,
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldLight.copy(alpha = 0.85f),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onWhatsAppClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("contact_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPhoneClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NavyPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Phone, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Shop", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ContactInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
