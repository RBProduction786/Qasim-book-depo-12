package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ServiceEntity
import com.example.data.ShopSettingsEntity
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ServicesScreen(
    services: List<ServiceEntity>,
    settings: ShopSettingsEntity,
    onOpenOwner: () -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Print, null, tint = GoldLight, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PRINT & COPY STUDIO",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldPrimary,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Photocopy, Printing & Binding Services",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Send your PDF or Word assignments on WhatsApp and pick up neatly printed, laminated, or spiral-bound copies.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        item {
            SamplePriceDisclaimerBar(onEditPricesClick = onOpenOwner)
        }

        itemsIndexed(services, key = { _, s -> s.id }) { index, service ->
            ServiceDetailCard(
                index = index + 1,
                service = service,
                onRequestWhatsApp = { count ->
                    val estimate = if (service.isCustomQuote) {
                        "Custom quote requested"
                    } else {
                        "Estimated: $count × ${formatPkr(service.pricePkr)} = ${formatPkr(service.pricePkr * count)} (sample rate)"
                    }
                    ExternalActions.openWhatsAppOrder(
                        context = context,
                        phonePlaceholder = settings.whatsappPlaceholder,
                        message = "Assalam-o-Alaikum Qasim Book Center!\nI need service: ${service.title}.\n$estimate\nPlease confirm availability.",
                        onFeedback = onFeedback
                    )
                }
            )
        }
    }
}

@Composable
private fun ServiceDetailCard(
    index: Int,
    service: ServiceEntity,
    onRequestWhatsApp: (Int) -> Unit
) {
    var quantity by remember { mutableIntStateOf(if (service.unitLabel == "per page") 10 else 1) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
            ) {
                Image(
                    painter = painterResource(id = drawableForKey(service.drawableKey)),
                    contentDescription = service.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = NavyPrimary.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = String.format("%02d", index),
                        color = GoldLight,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = GoldContainer,
                    border = BorderStroke(1.dp, GoldPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (service.isCustomQuote) "Custom Quote" else "${formatPkr(service.pricePkr)} ${service.unitLabel}",
                        color = NavyDeep,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = NavyPrimary
                )
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Turnaround: ${service.turnaround}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NavyPrimary
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                if (!service.isCustomQuote) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Quick Estimator",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Est. ${formatPkr(service.pricePkr * quantity)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        ) {
                            IconButton(onClick = { if (quantity > 1) quantity = (quantity - if (service.unitLabel == "per page") 5 else 1).coerceAtLeast(1) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = NavyPrimary)
                            }
                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = { quantity += if (service.unitLabel == "per page") 5 else 1 }) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = NavyPrimary)
                            }
                        }
                    }
                }

                Button(
                    onClick = { onRequestWhatsApp(quantity) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_whatsapp_${service.id}")
                ) {
                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (service.isCustomQuote) "Request Bulk Quote on WhatsApp" else "Book / Send Files on WhatsApp",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
