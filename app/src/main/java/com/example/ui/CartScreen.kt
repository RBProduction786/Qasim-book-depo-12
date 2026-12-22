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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItemWithProduct
import com.example.data.OrderEntity
import com.example.data.ProductEntity
import com.example.ui.theme.DiscountRed
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessBg
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.WhatsAppGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CartScreen(
    state: ShopUiState,
    onSubTabChange: (Int) -> Unit,
    onSetQuantity: (String, Int) -> Unit,
    onRemoveFromCart: (String) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onToggleWishlist: (ProductEntity) -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onShopNow: () -> Unit,
    onOpenOwner: () -> Unit,
    onPlaceOrder: (String, String, String, String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedTab = state.cartInitialSubTab

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    val codEnabled = state.settings.cashOnDeliveryEnabled
    var paymentMethod by remember(codEnabled) {
        mutableStateOf(if (codEnabled) "Cash on Delivery" else "WhatsApp / Store Pickup")
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = NavyPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = GoldPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSubTabChange(0) },
                text = { Text("Cart (${state.cartCount})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSubTabChange(1) },
                text = { Text("Wishlist (${state.wishlistProducts.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { onSubTabChange(2) },
                text = { Text("Orders (${state.orders.size})", fontWeight = FontWeight.SemiBold) }
            )
        }

        when (selectedTab) {
            0 -> {
                if (state.cartItems.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Filled.ShoppingCart,
                        title = "Your shopping cart is empty",
                        subtitle = "Browse our 54+ school books, stationery, and paper bundles to start building your order.",
                        ctaLabel = "Browse Store",
                        onCtaClick = onShopNow
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.cartItems, key = { it.product.id }) { item ->
                            CartItemRow(
                                item = item,
                                onClick = { onProductClick(item.product) },
                                onDecrease = { onSetQuantity(item.product.id, item.quantity - 1) },
                                onIncrease = { onSetQuantity(item.product.id, item.quantity + 1) },
                                onRemove = { onRemoveFromCart(item.product.id) }
                            )
                        }

                        item {
                            SamplePriceDisclaimerBar(onEditPricesClick = onOpenOwner)
                        }

                        // Summary & Checkout
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Order Summary",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = NavyPrimary
                                    )
                                    SummaryLine("Subtotal (${state.cartCount} items)", formatPkr(state.cartSubtotalPkr))
                                    if (state.cartDiscountSavingsPkr > 0) {
                                        SummaryLine(
                                            "Discount Savings",
                                            "- ${formatPkr(state.cartDiscountSavingsPkr)}",
                                            valueColor = EmeraldSuccess
                                        )
                                    }
                                    SummaryLine(
                                        "Delivery (${if (state.deliveryFeePkr == 0) "Free over ${formatPkr(state.settings.freeDeliveryThresholdPkr)}" else "Standard"})",
                                        if (state.deliveryFeePkr == 0) "Free" else formatPkr(state.deliveryFeePkr)
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    SummaryLine(
                                        "Estimated Total",
                                        formatPkr(state.cartTotalPkr),
                                        bold = true
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    Text(
                                        text = "Payment Option",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyPrimary
                                    )

                                    if (codEnabled) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { paymentMethod = "Cash on Delivery" }
                                                .padding(vertical = 2.dp)
                                        ) {
                                            RadioButton(
                                                selected = paymentMethod == "Cash on Delivery",
                                                onClick = { paymentMethod = "Cash on Delivery" },
                                                colors = RadioButtonDefaults.colors(selectedColor = NavyPrimary)
                                            )
                                            Column {
                                                Text("Cash on Delivery (COD)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                Text("Enabled by shop owner", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                                            }
                                        }
                                    } else {
                                        Surface(
                                            color = GoldContainer,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GoldBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Filled.Info, null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Cash on Delivery is currently disabled by the shop owner. Please order via WhatsApp or Store Pickup.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = NavyDeep
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { paymentMethod = "WhatsApp / Store Pickup" }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        RadioButton(
                                            selected = paymentMethod == "WhatsApp / Store Pickup",
                                            onClick = { paymentMethod = "WhatsApp / Store Pickup" },
                                            colors = RadioButtonDefaults.colors(selectedColor = NavyPrimary)
                                        )
                                        Column {
                                            Text("Pay at Shop / WhatsApp Confirmation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text("Reserve items & confirm final prices", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    Text(
                                        text = "Customer Details",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NavyPrimary
                                    )
                                    OutlinedTextField(
                                        value = customerName,
                                        onValueChange = { customerName = it },
                                        label = { Text("Full Name") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_name_input")
                                    )
                                    OutlinedTextField(
                                        value = customerPhone,
                                        onValueChange = { customerPhone = it },
                                        label = { Text("Phone / WhatsApp Number") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_phone_input")
                                    )
                                    OutlinedTextField(
                                        value = deliveryAddress,
                                        onValueChange = { deliveryAddress = it },
                                        label = { Text("Delivery Address (or write 'Store Pickup')") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_address_input")
                                    )

                                    Button(
                                        onClick = {
                                            onPlaceOrder(customerName, customerPhone, deliveryAddress, paymentMethod)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
                                        contentPadding = PaddingValues(vertical = 14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("place_order_button")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, null, tint = GoldLight, modifier = Modifier.size(19.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Confirm Order — ${formatPkr(state.cartTotalPkr)}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val lines = state.cartItems.joinToString("\n") {
                                                "• ${it.quantity}× ${it.product.name} — ${formatPkr(it.product.pricePkr * it.quantity)}"
                                            }
                                            val msg = buildString {
                                                append("Assalam-o-Alaikum Qasim Book Center!\n")
                                                append("New Order Request:\n")
                                                append(lines)
                                                append("\n\nEstimated Total: ${formatPkr(state.cartTotalPkr)} (sample prices)")
                                                append("\nPayment: $paymentMethod")
                                                if (customerName.isNotBlank()) append("\nName: $customerName")
                                                if (customerPhone.isNotBlank()) append("\nPhone: $customerPhone")
                                                if (deliveryAddress.isNotBlank()) append("\nAddress: $deliveryAddress")
                                            }
                                            ExternalActions.openWhatsAppOrder(
                                                context = context,
                                                phonePlaceholder = state.settings.whatsappPlaceholder,
                                                message = msg,
                                                onFeedback = onFeedback
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                                        contentPadding = PaddingValues(vertical = 12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("cart_whatsapp_order_button")
                                    ) {
                                        Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Order Directly via WhatsApp", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (state.wishlistProducts.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Filled.FavoriteBorder,
                        title = "Your wishlist is empty",
                        subtitle = "Tap the heart icon on any book, pen, or paper bundle to save it for later.",
                        ctaLabel = "Explore Products",
                        onCtaClick = onShopNow
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.wishlistProducts, key = { it.id }) { product ->
                            WishlistItemRow(
                                product = product,
                                onClick = { onProductClick(product) },
                                onMoveToCart = { onAddToCart(product) },
                                onRemove = { onToggleWishlist(product) }
                            )
                        }
                    }
                }
            }

            else -> {
                if (state.orders.isEmpty()) {
                    EmptyStateBox(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No orders placed yet",
                        subtitle = "Your confirmed orders from Qasim Book Center will appear here with itemized receipts.",
                        ctaLabel = "Start Shopping",
                        onCtaClick = onShopNow
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.orders, key = { it.orderId }) { order ->
                            OrderHistoryCard(order)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemWithProduct,
    onClick: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = drawableForKey(item.product.drawableKey)),
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatPkr(item.product.pricePkr)} each",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    ) {
                        IconButton(onClick = onDecrease) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = onIncrease) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = NavyPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        text = formatPkr(item.product.pricePkr * item.quantity),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove item", tint = DiscountRed)
            }
        }
    }
}

@Composable
private fun WishlistItemRow(
    product: ProductEntity,
    onClick: () -> Unit,
    onMoveToCart: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = drawableForKey(product.drawableKey)),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary,
                    maxLines = 2
                )
                Text(
                    text = formatPkr(product.pricePkr),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onMoveToCart,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Add to Cart", style = MaterialTheme.typography.labelSmall, color = GoldLight)
                    }
                    OutlinedButton(
                        onClick = onRemove,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Remove", style = MaterialTheme.typography.labelSmall, color = DiscountRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(order: OrderEntity) {
    val dateStr = remember(order.createdAt) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(order.createdAt))
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.orderId, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                Surface(color = EmeraldSuccessBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = order.status,
                        color = EmeraldSuccess,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(order.paymentMethod, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatPkr(order.totalPkr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
            }
        }
    }
}

@Composable
fun OrderConfirmationDialog(
    order: OrderEntity,
    whatsappPlaceholder: String,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(44.dp)
            )
        },
        title = {
            Text(
                text = "Order Confirmed!",
                color = NavyPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Thank you for shopping at Qasim Book Center.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Order ID: ${order.orderId}", fontWeight = FontWeight.Bold, color = NavyPrimary, style = MaterialTheme.typography.labelLarge)
                        Text("Payment: ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall)
                        Text("Customer: ${order.customerName}", style = MaterialTheme.typography.bodySmall)
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Est. Total: ${formatPkr(order.totalPkr)}", fontWeight = FontWeight.Bold, color = NavyPrimary)
                    }
                }
                Text(
                    text = "Prices shown are editable sample estimates pending shop confirmation.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val msg = "Assalam-o-Alaikum Qasim Book Center!\nOrder ID: ${order.orderId}\nCustomer: ${order.customerName}\nPhone: ${order.customerPhone}\nAddress: ${order.deliveryAddress}\nPayment: ${order.paymentMethod}\n\n${order.itemsSummary}\n\nEstimated Total: ${formatPkr(order.totalPkr)}"
                    ExternalActions.openWhatsAppOrder(context, whatsappPlaceholder, msg, onFeedback)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
            ) {
                Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send on WhatsApp")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = NavyPrimary)
            }
        }
    )
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = NavyPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
private fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCtaClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(64.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = NavyPrimary, textAlign = TextAlign.Center)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onCtaClick,
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = GoldLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(ctaLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
