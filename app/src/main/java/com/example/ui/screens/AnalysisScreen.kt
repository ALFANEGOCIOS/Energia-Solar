package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.EnergyLogEntity
import com.example.ui.SolarUiState
import com.example.ui.components.CurrencyBadgeButton
import com.example.ui.components.SolarCard
import com.example.ui.components.shareText
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.ConsumptionAmber
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark

@Composable
fun AnalysisScreen(
    state: SolarUiState,
    onAddLog: (genKwh: Double, consKwh: Double, minSoc: Int, maxSoc: Int, notes: String) -> Unit,
    onDeleteLog: (EnergyLogEntity) -> Unit,
    onCycleCurrency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val periods = listOf("Día", "Semana", "Mes", "Total")
    var selectedPeriod by remember { mutableIntStateOf(1) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredLogs = remember(state.energyLogs, selectedPeriod) {
        when (selectedPeriod) {
            0 -> state.energyLogs.take(1)
            1 -> state.energyLogs.take(7)
            2 -> state.energyLogs.take(30)
            else -> state.energyLogs
        }
    }

    val totalConsumed = filteredLogs.sumOf { it.consumedKwh }
    val totalGenerated = filteredLogs.sumOf { it.generatedKwh }
    val totalFromBattery = filteredLogs.sumOf { it.fromBatteryKwh }
    val totalToBattery = filteredLogs.sumOf { it.toBatteryKwh }
    val directToHome = (totalGenerated - totalToBattery).coerceAtLeast(0.0)
    val directConsumed = (totalConsumed - totalFromBattery).coerceAtLeast(0.0)
    val savingsUsd = totalGenerated * state.tariffUsdPerKwh
    val coveragePct = if (totalConsumed > 0.05) ((totalGenerated / totalConsumed) * 100.0).toInt().coerceAtMost(100) else 100

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        // Header matching reference Analysis screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Análisis",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CurrencyBadgeButton(
                    currency = state.currency.active,
                    onClick = onCycleCurrency
                )
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("add_energy_log_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Registrar lectura diaria",
                        tint = SolarEmeraldDark
                    )
                }
            }
        }

        // Segmented period pill bar (Día / Semana / Mes / Total)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(50),
            color = SoftFieldBg
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                periods.forEachIndexed { idx, label ->
                    val selected = idx == selectedPeriod
                    Surface(
                        onClick = { selectedPeriod = idx },
                        shape = RoundedCornerShape(50),
                        color = if (selected) PureWhite else Color.Transparent,
                        shadowElevation = if (selected) 1.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("period_tab_$label")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) InkPrimary else InkSecondary
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chart + Legend
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnalysisBarChart(
                        logs = filteredLogs.reversed(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(ConsumptionAmber, "Consumo")
                        Spacer(Modifier.width(18.dp))
                        LegendDot(BatteryBlue, "Batería")
                        Spacer(Modifier.width(18.dp))
                        LegendDot(SolarEmerald, "Solar")
                    }
                }
            }

            // Stacked horizontal breakdown: Consumo & Generado (faithful to reference Import/Export bars)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    StackedFlowBar(
                        title = "Consumo:",
                        totalValue = "%.2f kWh".format(totalConsumed),
                        leftLabel = "Solar directo",
                        leftValue = "%.2f kWh".format(directConsumed),
                        leftColor = ConsumptionAmber,
                        rightLabel = "Desde batería",
                        rightValue = "%.2f kWh".format(totalFromBattery),
                        rightColor = BatteryBlue,
                        leftFraction = if (totalConsumed > 0.01) (directConsumed / totalConsumed).toFloat() else 0.5f
                    )

                    StackedFlowBar(
                        title = "Generado:",
                        totalValue = "%.2f kWh".format(totalGenerated),
                        leftLabel = "Hacia hogar",
                        leftValue = "%.2f kWh".format(directToHome),
                        leftColor = SolarEmerald,
                        rightLabel = "Hacia batería",
                        rightValue = "%.2f kWh".format(totalToBattery),
                        rightColor = BatteryBlue,
                        leftFraction = if (totalGenerated > 0.01) (directToHome / totalGenerated).toFloat() else 0.6f
                    )
                }
            }

            // Insight Summary Card (faithful to reference soft gray summary card with highlighted currency)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SoftFieldBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("En el periodo seleccionado tu sistema generó ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SolarEmeraldDark)) {
                                append("%.1f kWh".format(totalGenerated))
                            }
                            append(", cubriendo el ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = InkPrimary)) {
                                append("$coveragePct%")
                            }
                            append(" de tu demanda, con un ahorro estimado de ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = ConsumptionAmberDark)) {
                                append(state.currency.format(savingsUsd))
                            }
                            append(" (tarifa referencial local).")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Action Buttons: Register & Export
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analysis_register_button")
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Registrar día")
                    }
                    OutlinedButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("Energía Solar Cuba — Resumen (${periods[selectedPeriod]})")
                                appendLine("Sistema: ${state.activeSystem?.name ?: "-"}")
                                appendLine("Generado: ${"%.2f".format(totalGenerated)} kWh")
                                appendLine("Consumo: ${"%.2f".format(totalConsumed)} kWh")
                                appendLine("Cobertura: $coveragePct%")
                                appendLine("Ahorro estimado: ${state.currency.format(savingsUsd)}")
                            }
                            shareText(context, "Resumen Solar", summary)
                        },
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analysis_export_button")
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp), tint = InkPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text("Exportar", color = InkPrimary)
                    }
                }
            }

            // History header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Historial de lecturas (${filteredLogs.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = InkPrimary
                    )
                }
            }

            items(filteredLogs, key = { it.id }) { log ->
                SolarCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = IceBackground.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.dateIso,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Gen: ${"%.1f".format(log.generatedKwh)} kWh  ·  Cons: ${"%.1f".format(log.consumedKwh)} kWh  ·  SoC ${log.minSoc}%–${log.maxSoc}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            if (log.notes.isNotBlank()) {
                                Text(
                                    text = log.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SolarEmeraldDark
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteLog(log) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete),
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEnergyLogDialog(
            onDismiss = { showAddDialog = false },
            onSave = { gen, cons, minS, maxS, notes ->
                onAddLog(gen, cons, minS, maxS, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
    }
}

@Composable
private fun StackedFlowBar(
    title: String,
    totalValue: String,
    leftLabel: String,
    leftValue: String,
    leftColor: Color,
    rightLabel: String,
    rightValue: String,
    rightColor: Color,
    leftFraction: Float
) {
    val safeFrac = leftFraction.coerceIn(0.08f, 0.92f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
            Text(
                text = totalValue,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = InkPrimary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier
                    .weight(safeFrac)
                    .fillMaxSize()
                    .background(leftColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f - safeFrac)
                    .fillMaxSize()
                    .background(rightColor)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(leftLabel, style = MaterialTheme.typography.labelSmall, color = leftColor)
                Text(leftValue, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(rightLabel, style = MaterialTheme.typography.labelSmall, color = rightColor)
                Text(rightValue, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
            }
        }
    }
}

@Composable
private fun AnalysisBarChart(
    logs: List<EnergyLogEntity>,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("Sin lecturas en este periodo", style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
        }
        return
    }
    val maxVal = logs.maxOf { maxOf(it.generatedKwh, it.consumedKwh, it.toBatteryKwh) }.coerceAtLeast(1.0)
    val guideColor = HairlineBorder
    Canvas(modifier = modifier) {
        val baseline = size.height - 14f
        val topPad = 12f
        val usableH = (baseline - topPad).coerceAtLeast(10f)

        listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { f ->
            val y = baseline - usableH * f
            drawLine(
                color = guideColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5f
            )
        }

        val slotW = size.width / logs.size.coerceAtLeast(1)
        val barW = (slotW * 0.22f).coerceIn(5f, 18f)
        val gap = 3f

        logs.forEachIndexed { i, log ->
            val cx = i * slotW + slotW / 2f
            val hGen = ((log.generatedKwh / maxVal) * usableH).toFloat().coerceAtLeast(4f)
            val hBat = ((log.toBatteryKwh / maxVal) * usableH).toFloat().coerceAtLeast(4f)
            val hCons = ((log.consumedKwh / maxVal) * usableH).toFloat().coerceAtLeast(4f)

            drawRoundRect(
                color = SolarEmerald,
                topLeft = Offset(cx - barW * 1.5f - gap, baseline - hGen),
                size = Size(barW, hGen),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = BatteryBlue,
                topLeft = Offset(cx - barW * 0.5f, baseline - hBat),
                size = Size(barW, hBat),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = ConsumptionAmber,
                topLeft = Offset(cx + barW * 0.5f + gap, baseline - hCons),
                size = Size(barW, hCons),
                cornerRadius = CornerRadius(5f, 5f)
            )
        }
    }
}

@Composable
private fun AddEnergyLogDialog(
    onDismiss: () -> Unit,
    onSave: (gen: Double, cons: Double, minSoc: Int, maxSoc: Int, notes: String) -> Unit
) {
    var genText by remember { mutableStateOf("9.5") }
    var consText by remember { mutableStateOf("6.8") }
    var minSoc by remember { mutableStateOf("35") }
    var maxSoc by remember { mutableStateOf("96") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar lectura diaria") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = genText,
                    onValueChange = { genText = it },
                    label = { Text("Energía generada (kWh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = consText,
                    onValueChange = { consText = it },
                    label = { Text("Energía consumida (kWh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minSoc,
                        onValueChange = { minSoc = it.filter(Char::isDigit) },
                        label = { Text("SoC mín %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSoc,
                        onValueChange = { maxSoc = it.filter(Char::isDigit) },
                        label = { Text("SoC máx %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Nota opcional (ej. día nublado)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val g = genText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val c = consText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    onSave(
                        g.coerceAtLeast(0.0),
                        c.coerceAtLeast(0.0),
                        minSoc.toIntOrNull() ?: 30,
                        maxSoc.toIntOrNull() ?: 95,
                        notes.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
