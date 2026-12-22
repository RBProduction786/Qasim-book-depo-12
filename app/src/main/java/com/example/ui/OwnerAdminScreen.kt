package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    onSaveProduct: (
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
    ) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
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

    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var editingService by remember { mutableStateOf<ServiceEntity?>(null) }
    var priceFilter by remember { mutableStateOf("") }

    val filteredOwnerProducts = remember(state.products, priceFilter) {
        val q = priceFilter.trim().lowercase()
        if (q.isEmpty()) state.products else state.products.filter {
            it.name.lowercase().contains(q) || it.subCategory.lowercase().contains(q)
        }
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
                                text = "ADMIN PANEL • OWNER MODE",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldPrimary,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add, Edit & Delete Products, Prices & Photos",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Manage all ${state.products.size} products, upload gallery photos via Android Photo Picker, update PKR rates, or toggle Cash on Delivery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = NavyDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_add_product_button")
                        ) {
                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add New Product", fontWeight = FontWeight.Bold)
                        }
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

        // Product Manager Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "Products (${state.products.size})",
                        subtitle = "Edit photos/prices or delete items",
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Add, null, tint = GoldLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedTextField(
                    value = priceFilter,
                    onValueChange = { priceFilter = it },
                    label = { Text("Search products to edit or delete...") },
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
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductPhoto(
                        drawableKey = product.drawableKey,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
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
                    IconButton(
                        onClick = { editingProduct = product },
                        modifier = Modifier.testTag("admin_edit_${product.id}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${product.name}", tint = NavyPrimary)
                    }
                    IconButton(
                        onClick = { deletingProduct = product },
                        modifier = Modifier.testTag("admin_delete_${product.id}")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete ${product.name}", tint = DiscountRed)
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

    if (showAddDialog) {
        ProductEditorDialog(
            existing = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, cat, sub, price, disc, unit, brand, desc, photoKey, inStock, feat, best ->
                onSaveProduct(null, name, cat, sub, price, disc, unit, brand, desc, photoKey, inStock, feat, best)
                showAddDialog = false
            },
            onFeedback = onFeedback
        )
    }

    editingProduct?.let { product ->
        ProductEditorDialog(
            existing = product,
            onDismiss = { editingProduct = null },
            onSave = { name, cat, sub, price, disc, unit, brand, desc, photoKey, inStock, feat, best ->
                onSaveProduct(product.id, name, cat, sub, price, disc, unit, brand, desc, photoKey, inStock, feat, best)
                editingProduct = null
            },
            onFeedback = onFeedback
        )
    }

    deletingProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { deletingProduct = null },
            title = { Text("Delete Product?", color = DiscountRed, fontWeight = FontWeight.Bold) },
            text = {
                Text("Remove \"${product.name}\" from the Qasim Book Center catalog? This will also remove it from any active cart or wishlist.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(product)
                        deletingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscountRed)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProduct = null }) {
                    Text("Cancel", color = NavyPrimary)
                }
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
private fun ProductEditorDialog(
    existing: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current

    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var category by remember(existing?.id) {
        mutableStateOf(
            ProductCategory.entries.find { it.name == existing?.category && it != ProductCategory.ALL }
                ?: ProductCategory.STATIONERY
        )
    }
    var subCategory by remember(existing?.id) { mutableStateOf(existing?.subCategory ?: "General") }
    var priceText by remember(existing?.id) { mutableStateOf((existing?.pricePkr ?: 150).toString()) }
    var discountText by remember(existing?.id) { mutableStateOf((existing?.discountPercent ?: 0).toString()) }
    var unitLabel by remember(existing?.id) { mutableStateOf(existing?.unitLabel ?: "Each") }
    var brandOrBoard by remember(existing?.id) { mutableStateOf(existing?.brandOrBoard ?: "Qasim Select") }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var photoKey by remember(existing?.id) { mutableStateOf(existing?.drawableKey ?: "img_cat_books") }
    var inStock by remember(existing?.id) { mutableStateOf(existing?.inStock ?: true) }
    var isFeatured by remember(existing?.id) { mutableStateOf(existing?.isFeatured ?: false) }
    var isBestSeller by remember(existing?.id) { mutableStateOf(existing?.isBestSeller ?: false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedKey = savePickedPhotoToInternalStorage(context, uri)
            if (savedKey != null) {
                photoKey = savedKey
                onFeedback("Photo selected! Tap Save to apply.")
            } else {
                onFeedback("Could not read selected image.")
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existing == null) "Add New Product" else "Edit Product",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyPrimary
                )

                // Photo preview & picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    ProductPhoto(
                        drawableKey = photoKey,
                        contentDescription = "Selected product photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pick_photo_button")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, null, tint = GoldLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Photo from Gallery")
                }

                Text(
                    text = "Or choose a built-in studio photo:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presetPhotoChoices) { (key, label) ->
                        val selected = photoKey == key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { photoKey = key }
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) GoldPrimary else Color.Transparent)
                                    .padding(if (selected) 2.5.dp else 0.dp)
                            ) {
                                ProductPhoto(
                                    drawableKey = key,
                                    contentDescription = label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_product_name_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        ProductCategory.SCHOOL_BOOKS,
                        ProductCategory.STATIONERY,
                        ProductCategory.NOTEBOOKS
                    ).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.shortName, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = GoldLight
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("Price (PKR) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_product_price_input")
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter(Char::isDigit) },
                        label = { Text("Discount %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subCategory,
                        onValueChange = { subCategory = it },
                        label = { Text("Sub-Category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = brandOrBoard,
                    onValueChange = { brandOrBoard = it },
                    label = { Text("Brand / Board Edition") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                ToggleRow("In Stock", inStock) { inStock = it }
                ToggleRow("Featured on Homepage", isFeatured) { isFeatured = it }
                ToggleRow("Best Seller Badge", isBestSeller) { isBestSeller = it }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = NavyPrimary)
                    }
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                onFeedback("Please enter a product name.")
                                return@Button
                            }
                            val p = priceText.toIntOrNull()?.coerceAtLeast(1) ?: 100
                            val d = discountText.toIntOrNull()?.coerceIn(0, 80) ?: 0
                            onSave(name, category, subCategory, p, d, unitLabel, brandOrBoard, description, photoKey, inStock, isFeatured, isBestSeller)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = NavyDeep),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_save_product_button")
                    ) {
                        Text(if (existing == null) "Add Product" else "Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = NavyPrimary,
                checkedThumbColor = GoldLight
            )
        )
    }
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
