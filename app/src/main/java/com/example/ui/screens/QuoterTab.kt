package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CubaCatalog
import com.example.data.local.SavedQuoteEntity
import com.example.domain.QuoteProposal
import com.example.domain.QuoterEngine
import com.example.ui.SolarUiState
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralSoft
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuoterTab(
    state: SolarUiState,
    onSaveQuote: (title: String, province: String, budgetUsd: Double, dailyKwh: Double, backupHours: Double, proposal: QuoteProposal) -> Unit,
    onDeleteQuote: (SavedQuoteEntity) -> Unit,
    onRecordQuoteRequest: (title: String, installer: String, whatsapp: String, province: String, summary: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dailyKwhText by remember { mutableStateOf("%.1f".format(state.analysis?.dailyTotalKwh?.coerceAtLeast(3.5) ?: 7.5)) }
    var peakWattsText by remember { mutableStateOf((state.analysis?.simultaneousWatts?.coerceAtLeast(1000) ?: 2200).toString()) }
    var backupWattsText by remember { mutableStateOf((state.analysis?.avgNightLoadWatts?.coerceAtLeast(250) ?: 500).toString()) }
    var backupHours by remember { mutableFloatStateOf(8f) }
    var budgetUsdText by remember { mutableStateOf("3500") }
    var province by remember { mutableStateOf(state.activeSystem?.province ?: "La Habana") }
    var provExpanded by remember { mutableStateOf(false) }

    val dailyKwh = dailyKwhText.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 120.0) ?: 7.5
    val peakW = peakWattsText.toIntOrNull()?.coerceIn(300, 30000) ?: 2200
    val backupLoadW = backupWattsText.toIntOrNull()?.coerceIn(100, 15000) ?: 500
    val budgetUsd = budgetUsdText.replace(',', '.').toDoubleOrNull()?.coerceIn(300.0, 100000.0) ?: 3500.0

    val proposals = remember(dailyKwh, peakW, backupLoadW, backupHours, province, budgetUsd) {
        QuoterEngine.generateProposals(
            dailyConsumptionKwh = dailyKwh,
            peakLoadWatts = peakW,
            backupLoadWatts = backupLoadW,
            backupHours = backupHours.toDouble(),
            province = province,
            budgetUsd = budgetUsd
        )
    }

    val verifiedInstaller = remember(state.listings, province) {
        state.listings.firstOrNull { it.sellerType == "Instalador" && it.province == province }
            ?: state.listings.firstOrNull { it.sellerType == "Instalador" }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SolarCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.RequestQuote, null, tint = BatteryBlue)
                    Text(
                        text = "Cotizador de instalaciones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Genera 3 propuestas orientativas según tu consumo, respaldo deseado y presupuesto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyKwhText,
                        onValueChange = { dailyKwhText = it },
                        label = { Text("Consumo kWh/día") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = peakWattsText,
                        onValueChange = { peakWattsText = it.filter(Char::isDigit) },
                        label = { Text("Pico simultáneo W") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = backupWattsText,
                        onValueChange = { backupWattsText = it.filter(Char::isDigit) },
                        label = { Text("Carga en apagón (W)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = budgetUsdText,
                        onValueChange = { budgetUsdText = it },
                        label = { Text("Presupuesto (USD)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = provExpanded,
                    onExpandedChange = { provExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Provincia") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(provExpanded) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = provExpanded, onDismissRequest = { provExpanded = false }) {
                        CubaCatalog.provinces.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.name) },
                                onClick = { province = p.name; provExpanded = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Respaldo deseado en batería: ${backupHours.toInt()} horas",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkPrimary
                )
                Slider(
                    value = backupHours,
                    onValueChange = { backupHours = it },
                    valueRange = 3f..20f,
                    colors = SliderDefaults.colors(
                        thumbColor = SolarEmerald,
                        activeTrackColor = SolarEmerald
                    )
                )
            }
        }

        items(proposals, key = { it.tier }) { prop ->
            val border = if (prop.tier == "Recomendada") SolarEmerald else com.example.ui.theme.HairlineBorder
            SolarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quote_card_${prop.tier}"),
                borderColor = border
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Propuesta ${prop.tier}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (prop.tier == "Recomendada") SolarEmeraldDark else InkPrimary
                        )
                        Text(prop.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                    }
                    StatusPill(
                        text = when {
                            !prop.meetsTechnicalRequirements -> "Capacidad insuficiente"
                            prop.withinBudget -> "En presupuesto"
                            else -> "Sobre presupuesto"
                        },
                        backgroundColor = when {
                            !prop.meetsTechnicalRequirements -> AlertCoralSoft
                            prop.withinBudget -> SolarEmeraldSoft
                            else -> ConsumptionAmberSoft
                        },
                        contentColor = when {
                            !prop.meetsTechnicalRequirements -> AlertCoral
                            prop.withinBudget -> SolarEmeraldDark
                            else -> ConsumptionAmberDark
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = state.currency.format(prop.estimatedTotalUsd, decimals = 0),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                Text(
                    text = "Inversor: ${"%.1f".format(prop.inverterWatts / 1000.0)} kW onda pura\n" +
                        "Batería: ${prop.batteryDesc}\n" +
                        "Paneles: ${prop.panelsDesc}\n" +
                        "Gen. estimada: ${"%.1f".format(prop.estimatedDailyGenKwh)} kWh/día · Respaldo ~${"%.1f".format(prop.estimatedBackupHours)} h (a ${backupLoadW} W)\n" +
                        "Protecciones: ${prop.protectionsDesc}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                if (prop.warnings.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (prop.meetsTechnicalRequirements) ConsumptionAmberSoft else AlertCoralSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (prop.meetsTechnicalRequirements) ConsumptionAmberDark else AlertCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = prop.warnings.joinToString("\n"),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (prop.meetsTechnicalRequirements) ConsumptionAmberDark else AlertCoral
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSaveQuote(
                                "Sistema ${prop.inverterWatts / 1000.0} kW ($province)",
                                province,
                                budgetUsd,
                                dailyKwh,
                                backupHours.toDouble(),
                                prop
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Guardar")
                    }
                    if (verifiedInstaller != null) {
                        Button(
                            onClick = {
                                val summary = "Propuesta ${prop.tier} en $province: inversor ${prop.inverterWatts} W, ${prop.batteryDesc}, ${prop.panelsDesc}. Presupuesto ref.: ${state.currency.format(prop.estimatedTotalUsd, 0)}."
                                onRecordQuoteRequest(
                                    "Cotización ${prop.tier}",
                                    verifiedInstaller.sellerName,
                                    verifiedInstaller.whatsappPhone,
                                    province,
                                    summary
                                )
                                openWhatsApp(
                                    context,
                                    verifiedInstaller.whatsappPhone,
                                    "Hola ${verifiedInstaller.sellerName}, te envío esta cotización de Energía Solar Cuba: $summary ¿Podrías confirmar disponibilidad y costo de instalación?"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BatteryBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Chat, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Instalador")
                        }
                    }
                }
            }
        }

        if (state.savedQuotes.isNotEmpty()) {
            item {
                Text(
                    text = "Cotizaciones guardadas (${state.savedQuotes.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
            }
            items(state.savedQuotes, key = { it.id }) { q ->
                SolarCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BatteryBlueSoft.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${q.title} · ${q.tier}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${q.recommendedBatteryDesc} · ${q.recommendedPanelsDesc}", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                            Text(state.currency.format(q.estimatedTotalUsd, 0), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = SolarEmeraldDark)
                        }
                        IconButton(onClick = { onDeleteQuote(q) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = InkSecondary)
                        }
                    }
                }
            }
        }
    }
}
