package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CubaCatalog
import com.example.data.local.MarketplaceListingEntity
import com.example.data.local.ReviewEntity
import com.example.ui.SolarUiState
import com.example.ui.components.CurrencyBadgeButton
import com.example.ui.components.EmptySolarState
import com.example.ui.components.RemoteProductImage
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.ConsumptionAmber
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    state: SolarUiState,
    observeReviews: (Long) -> Flow<List<ReviewEntity>>,
    onAddReview: (listingId: Long, author: String, rating: Int, comment: String) -> Unit,
    onCycleCurrency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var selectedProvince by remember { mutableStateOf("Todas") }
    var provinceMenuExpanded by remember { mutableStateOf(false) }
    var selectedListing by remember { mutableStateOf<MarketplaceListingEntity?>(null) }

    val filtered = remember(state.listings, searchQuery, selectedCategory, selectedProvince) {
        state.listings.filter { item ->
            val matchCat = selectedCategory == "Todos" || item.category == selectedCategory
            val matchProv = selectedProvince == "Todas" || item.province == selectedProvince
            val matchQ = searchQuery.isBlank() ||
                item.title.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true) ||
                item.municipality.contains(searchQuery, ignoreCase = true) ||
                item.sellerName.contains(searchQuery, ignoreCase = true)
            matchCat && matchProv && matchQ
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Directorio Solar",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Equipos, instaladores y servicios en Cuba",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                CurrencyBadgeButton(
                    currency = state.currency.active,
                    onClick = onCycleCurrency
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar paneles, inversores, municipio...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = InkSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = SoftFieldBg,
                        focusedContainerColor = SoftFieldBg,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = SolarEmerald
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("directory_search_input")
                )

                // Province filter dropdown
                ExposedDropdownMenuBox(
                    expanded = provinceMenuExpanded,
                    onExpandedChange = { provinceMenuExpanded = it }
                ) {
                    OutlinedTextField(
                        value = if (selectedProvince == "Todas") "Todas las provincias" else selectedProvince,
                        onValueChange = {},
                        readOnly = true,
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.LocationOn,
                                null,
                                tint = BatteryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(provinceMenuExpanded) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = PureWhite,
                            focusedContainerColor = PureWhite,
                            unfocusedBorderColor = HairlineBorder,
                            focusedBorderColor = BatteryBlue
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = provinceMenuExpanded,
                        onDismissRequest = { provinceMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todas las provincias") },
                            onClick = {
                                selectedProvince = "Todas"
                                provinceMenuExpanded = false
                            }
                        )
                        CubaCatalog.provinces.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.name) },
                                onClick = {
                                    selectedProvince = p.name
                                    provinceMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CubaCatalog.listingCategories) { cat ->
                        val selected = cat == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarEmeraldSoft,
                                selectedLabelColor = SolarEmeraldDark
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                EmptySolarState(
                    icon = Icons.Rounded.Storefront,
                    title = "Sin resultados",
                    subtitle = "Prueba con otra categoría, provincia o palabra clave.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        SolarCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("listing_card_${item.id}"),
                            contentPadding = PaddingValues(0.dp),
                            onClick = { selectedListing = item }
                        ) {
                            // Product image header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                    .background(SoftFieldBg)
                            ) {
                                RemoteProductImage(
                                    imageUrl = item.imageUrl,
                                    fallbackResId = fallbackDrawableForCategory(item.category),
                                    contentDescription = item.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (item.isFeatured) {
                                        StatusPill(
                                            text = "Destacado",
                                            backgroundColor = ConsumptionAmberSoft.copy(alpha = 0.95f),
                                            contentColor = ConsumptionAmber
                                        )
                                    }
                                    StatusPill(
                                        text = item.category,
                                        backgroundColor = PureWhite.copy(alpha = 0.92f),
                                        contentColor = InkPrimary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            null,
                                            tint = ConsumptionAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "${item.rating} (${item.reviewCount})",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = state.currency.format(item.priceUsd),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = SolarEmeraldDark
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (item.isVerified) {
                                                Icon(
                                                    Icons.Rounded.Verified,
                                                    null,
                                                    tint = BatteryBlue,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            Text(
                                                text = "${item.sellerName} · ${item.province}, ${item.municipality}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        openWhatsApp(
                                            context,
                                            item.whatsappPhone,
                                            "Hola ${item.sellerName}, vi «${item.title}» en Energía Solar Cuba (${state.currency.format(item.priceUsd)}). ¿Está disponible?"
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Contactar por WhatsApp")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedListing?.let { listing ->
        ListingDetailDialog(
            listing = listing,
            priceFormatted = state.currency.format(listing.priceUsd),
            observeReviews = observeReviews,
            onDismiss = { selectedListing = null },
            onWhatsApp = {
                openWhatsApp(
                    context,
                    listing.whatsappPhone,
                    "Hola ${listing.sellerName}, me interesa «${listing.title}» visto en Energía Solar Cuba."
                )
            },
            onAddReview = { author, rating, comment ->
                onAddReview(listing.id, author, rating, comment)
            }
        )
    }
}

@DrawableRes
private fun fallbackDrawableForCategory(category: String): Int = when (category) {
    "Baterías LiFePO4" -> R.drawable.img_battery_tower_1798243633243
    "Baterías AGM" -> R.drawable.img_guide_battery_1798243633623
    "Paneles solares", "Mantenimiento" -> R.drawable.img_guide_panels_1798243632747
    "Inversores", "Reguladores MPPT", "Cables y protecciones" -> R.drawable.img_solar_house_business_1798244444890
    else -> R.drawable.img_solar_house_hero_1798243632394
}

@Composable
private fun ListingDetailDialog(
    listing: MarketplaceListingEntity,
    priceFormatted: String,
    observeReviews: (Long) -> Flow<List<ReviewEntity>>,
    onDismiss: () -> Unit,
    onWhatsApp: () -> Unit,
    onAddReview: (author: String, rating: Int, comment: String) -> Unit
) {
    val reviews by remember(listing.id) { observeReviews(listing.id) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var myRating by remember { mutableIntStateOf(5) }
    var myComment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(listing.title) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RemoteProductImage(
                    imageUrl = listing.imageUrl,
                    fallbackResId = fallbackDrawableForCategory(listing.category),
                    contentDescription = listing.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    priceFormatted,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = SolarEmeraldDark
                )
                Text(
                    "${listing.sellerName} · ${listing.sellerType} · ${listing.province}, ${listing.municipality}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = InkPrimary)

                Button(
                    onClick = onWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Contactar por WhatsApp")
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    "Valoraciones (${reviews.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                reviews.forEach { rev ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SoftFieldBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    rev.authorName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    "${rev.rating} ★",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ConsumptionAmber
                                )
                            }
                            if (rev.comment.isNotBlank()) {
                                Text(
                                    rev.comment,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }

                Text("Dejar tu valoración", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { myRating = star }) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = "$star estrellas",
                                tint = if (star <= myRating) ConsumptionAmber else HairlineBorder
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = myComment,
                    onValueChange = { myComment = it },
                    label = { Text("Comentario breve") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        if (myComment.isNotBlank()) {
                            onAddReview("", myRating, myComment)
                            myComment = ""
                        }
                    }
                ) {
                    Text("Enviar valoración")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}
