package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.ServiceEntity
import com.example.data.ShopSettingsEntity
import com.example.ui.theme.DiscountRed
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PlayfairDisplayFontFamily

@Composable
fun OwnerAdminScreen(
    state: ShopUiState,
    onSaveSettings: (ShopSettingsEntity) -> Unit,
    onUpdateProductPrice: (ProductEntity, Int, Int) -> Unit,
    onUpdateProductStock: (ProductEntity, Boolean) -> Unit,
    onUpdateServicePrice: (ServiceEntity, Int) -> Unit,
    onResetSamplePrices: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateCategory: (ProductCategory) -> Unit,
    onNavigateServices: () -> Unit,
    onNavigateCart: () -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var codEnabled by remember(state.settings) { mutableStateOf(state.settings.cashOnDeliveryEnabled) }
    var whatsapp by remember(state.settings) { mutableStateOf(state.settings.whatsappPlaceholder) }
    var phone by remember(state.settings) { mutableStateOf(state.settings.phonePlaceholder) }
    var address by remember(state.settings) { mutableStateOf(state.settings.addressPlaceholder) }
    var mapsLabel by remember(state.settings) { mutableStateOf(state.settings.mapsLabelPlaceholder) }
    var hours by remember(state.settings) { mutableStateOf(state.settings.hoursPlaceholder) }

    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var priceFilter by remember { mutableStateOf("") }

    val filteredOwnerProducts = remember(state.products, priceFilter) {
        val q = priceFilter.trim().lowercase()
        if (q.isEmpty()) state.products else state.products.filter { it.name.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 0.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, null, tint = GoldLight, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SHOP OWNER PANEL",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldPrimary,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Manage Prices, COD & Contact Info",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "All initial prices are editable sample estimates in PKR. Update them anytime, toggle Cash on Delivery, or replace contact placeholders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // Store Settings Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Storefront, null, tint = GoldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Store Settings & Placeholders", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cash on Delivery (COD)", style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                                Text(
                                    text = if (codEnabled) "Visible & selectable at checkout" else "Hidden — WhatsApp & Pickup only",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (codEnabled) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = codEnabled,
                                onCheckedChange = {
                                    codEnabled = it
                                    onSaveSettings(state.settings.copy(cashOnDeliveryEnabled = it))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = NavyPrimary,
                                    checkedThumbColor = GoldLight
                                ),
                                modifier = Modifier.testTag("owner_cod_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        OutlinedTextField(
                            value = whatsapp,
                            onValueChange = { whatsapp = it },
                            label = { Text("WhatsApp Number (Placeholder)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number (Placeholder)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Shop Address (Placeholder)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mapsLabel,
                            onValueChange = { mapsLabel = it },
                            label = { Text("Google Maps Location Label") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = hours,
                            onValueChange = { hours = it },
                            label = { Text("Business Hours (Placeholder)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveSettings(
                                        state.settings.copy(
                                            cashOnDeliveryEnabled = codEnabled,
                                            whatsappPlaceholder = whatsapp.trim(),
                                            phonePlaceholder = phone.trim(),
                                            addressPlaceholder = address.trim(),
                                            mapsLabelPlaceholder = mapsLabel.trim(),
                                            hoursPlaceholder = hours.trim()
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("owner_save_settings_button")
                            ) {
                                Icon(Icons.Filled.Save, null, tint = GoldLight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Details", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onResetSamplePrices,
                                border = BorderStroke(1.dp, NavyPrimary)
                            ) {
                                Icon(Icons.Filled.Restore, null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = NavyPrimary)
                            }
                        }
                    }
                }

                // Service Rates Editor Header
                SectionHeader(
                    title = "Edit Service Rates",
                    subtitle = "Tap edit to update photocopy & printing rates (PKR)"
                )
            }
        }

        items(state.services.filter { !it.isCustomQuote }, key = { "svc_${it.id}" }) { service ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(service.title, style = MaterialTheme.typography.titleSmall, color = NavyPrimary)
                        Text("${formatPkr(service.pricePkr)} ${service.unitLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { editingService = service }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${service.title} rate", tint = NavyPrimary)
                    }
                }
            }
        }

        // Product Prices Editor Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Edit Product Prices (${state.products.size})",
                    subtitle = "Adjust sample PKR prices, discounts & stock status"
                )
                OutlinedTextField(
                    value = priceFilter,
                    onValueChange = { priceFilter = it },
                    label = { Text("Filter products to edit...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(filteredOwnerProducts, key = { "prd_${it.id}" }) { product ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = NavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = formatPkr(product.pricePkr),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyDeep
                            )
                            if (product.discountPercent > 0) {
                                Text(
                                    text = "-${product.discountPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DiscountRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (product.inStock) "• In Stock" else "• Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (product.inStock) EmeraldSuccess else DiscountRed
                            )
                        }
                    }
                    IconButton(onClick = { editingProduct = product }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${product.name}", tint = NavyPrimary)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            AppFooter(
                settings = state.settings,
                onNavigateHome = onNavigateHome,
                onNavigateCategory = onNavigateCategory,
                onNavigateServices = onNavigateServices,
                onNavigateCart = onNavigateCart,
                onNavigateOwner = { },
                onWhatsAppClick = {
                    ExternalActions.openWhatsAppOrder(
                        context,
                        state.settings.whatsappPlaceholder,
                        "Assalam-o-Alaikum Qasim Book Center!",
                        onFeedback
                    )
                },
                onPhoneClick = {
                    ExternalActions.openDialer(context, state.settings.phonePlaceholder, onFeedback)
                },
                onMapsClick = {
                    ExternalActions.openMaps(context, state.settings.addressPlaceholder, onFeedback)
                }
            )
        }
    }

    editingProduct?.let { product ->
        EditProductDialog(
            product = product,
            onDismiss = { editingProduct = null },
            onSave = { newPrice, newDiscount, inStock ->
                onUpdateProductPrice(product, newPrice, newDiscount)
                if (inStock != product.inStock) {
                    onUpdateProductStock(product, inStock)
                }
                editingProduct = null
            }
        )
    }

    editingService?.let { service ->
        EditServiceDialog(
            service = service,
            onDismiss = { editingService = null },
            onSave = { newPrice ->
                onUpdateServicePrice(service, newPrice)
                editingService = null
            }
        )
    }
}

@Composable
private fun EditProductDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Boolean) -> Unit
) {
    var priceText by remember(product.id) { mutableStateOf(product.pricePkr.toString()) }
    var discountText by remember(product.id) { mutableStateOf(product.discountPercent.toString()) }
    var inStock by remember(product.id) { mutableStateOf(product.inStock) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Price", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Price (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { discountText = it.filter(Char::isDigit) },
                    label = { Text("Discount % (0–80)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Available in stock", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = inStock, onCheckedChange = { inStock = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = priceText.toIntOrNull() ?: product.pricePkr
                    val d = discountText.toIntOrNull() ?: 0
                    onSave(p, d, inStock)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Save", color = GoldLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = NavyPrimary) }
        }
    )
}

@Composable
private fun EditServiceDialog(
    service: ServiceEntity,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var priceText by remember(service.id) { mutableStateOf(service.pricePkr.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Service Rate", color = NavyPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(service.title, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Rate in PKR (${service.unitLabel})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(priceText.toIntOrNull() ?: service.pricePkr) },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("Save", color = GoldLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = NavyPrimary) }
        }
    )
}
