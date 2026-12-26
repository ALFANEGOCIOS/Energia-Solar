package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CubaCatalog
import com.example.data.local.SolarSystemEntity
import com.example.domain.SolarPhysicsEngine
import com.example.ui.SolarUiState
import com.example.ui.components.SolarAsyncImage
import com.example.ui.components.SolarCard
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

@Composable
fun BatteryDetailScreen(
    state: SolarUiState,
    onBack: () -> Unit,
    onUpdateBattery: (socPercent: Int, reserveMinSoc: Int, mode: String) -> Unit,
    onEditSystem: (SolarSystemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val system = state.activeSystem ?: return
    val analysis = state.analysis

    var showModeDialog by remember { mutableStateOf(false) }
    var showReserveDialog by remember { mutableStateOf(false) }

    val backupTime = SolarPhysicsEngine.formatDurationHours(analysis?.currentAutonomyHours ?: 0.0)
    val estChargeKw = ((system.totalPanelWatts / 1000.0) * 0.65).coerceAtLeast(0.4)
    val totalCharged = state.energyLogs.take(7).sumOf { it.toBatteryKwh }
    val totalDischarged = state.energyLogs.take(7).sumOf { it.fromBatteryKwh }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
    ) {
        // Clean top app bar faithful to reference Battery screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("battery_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = InkPrimary
                    )
                }
                Column {
                    Text(
                        text = "Batería",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "${system.batteryType} · ${system.batteryVoltage} V ${system.batteryAh.toInt()} Ah",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
            IconButton(
                onClick = { onEditSystem(system) },
                modifier = Modifier.testTag("battery_edit_system_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit),
                    tint = InkPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Split hero matching reference: Metrics left + 3D LiFePO4 Tower right
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "${system.batterySocPercent}%",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (system.batterySocPercent < 20) MaterialTheme.colorScheme.error else SolarEmerald
                        )

                        Column {
                            Text(
                                text = if (system.batterySocPercent < 20) "Nivel crítico" else "Cargando",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text("Estado", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }

                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "%.1f".format(estChargeKw),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "kW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text("Potencia", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                        }

                        Column {
                            Text(
                                text = backupTime,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Respaldo estimado",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .aspectRatio(3f / 4f),
                        contentAlignment = Alignment.Center
                    ) {
                        SolarAsyncImage(
                            resId = R.drawable.img_battery_tower_1798243633243,
                            contentDescription = stringResource(R.string.cd_battery_tower),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }

            // Mode & Reserve side-by-side tonal cards (faithful to reference)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { showModeDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = SoftFieldBg,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("battery_mode_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.SettingsSuggest,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Modo",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                            Text(
                                text = system.operationMode,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }

                    Surface(
                        onClick = { showReserveDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = SoftFieldBg,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("battery_reserve_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = BatteryBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Reserva / SoC",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                            Text(
                                text = "${system.reserveMinSoc}%–100% (hoy ${system.batterySocPercent}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            // Battery Trend Card with smooth blue sparkline
            item {
                SolarCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = PureWhite,
                    borderColor = HairlineBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tendencia de batería (7 días)",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Text(
                            text = "${"%.1f".format(system.usableBatteryKwh)} kWh útiles",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SolarEmeraldDark
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = "Cargada: ${"%.1f".format(totalCharged)} kWh",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Text(
                            text = "Descargada: ${"%.1f".format(totalDischarged)} kWh",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    val socSeries = state.energyLogs.take(7).reversed().map { it.maxSoc.toFloat() }
                    BatterySparkline(
                        values = if (socSeries.size >= 2) socSeries else listOf(62f, 75f, 88f, 79f, 92f, system.batterySocPercent.toFloat()),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                    )
                }
            }

            // Technical health details + settings row
            item {
                SolarCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onEditSystem(system) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BatteryBlueSoft,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Tune, null, tint = BatteryBlue, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column {
                                Text(
                                    text = "Ajustes y mantenimiento",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "DoD ${(system.batteryDod * 100).toInt()}% · Última revisión: ${system.lastMaintenanceDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = InkSecondary
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showModeDialog) {
        AlertDialog(
            onDismissRequest = { showModeDialog = false },
            title = { Text("Modo de operación") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Selecciona cómo priorizas el uso de la batería:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    CubaCatalog.operationModes.forEach { mode ->
                        val selected = mode == system.operationMode
                        Surface(
                            onClick = {
                                onUpdateBattery(system.batterySocPercent, system.reserveMinSoc, mode)
                                showModeDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) SolarEmeraldSoft else SoftFieldBg,
                            border = if (selected) BorderStroke(1.5.dp, SolarEmerald) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = mode,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) SolarEmeraldDark else InkPrimary
                                )
                                Text(
                                    text = when (mode) {
                                        "Respaldo" -> "Prioriza mantener batería llena ante cortes eléctricos."
                                        "Autoconsumo" -> "Usa batería de noche para ahorrar al máximo."
                                        else -> "Independencia total de la red eléctrica."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showModeDialog = false }) { Text("Cerrar") }
            }
        )
    }

    if (showReserveDialog) {
        var socSlider by remember { mutableFloatStateOf(system.batterySocPercent.toFloat()) }
        var reserveSlider by remember { mutableFloatStateOf(system.reserveMinSoc.toFloat()) }
        AlertDialog(
            onDismissRequest = { showReserveDialog = false },
            title = { Text("Estado y reserva de batería") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Carga actual (SoC): ${socSlider.toInt()}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Slider(
                        value = socSlider,
                        onValueChange = { socSlider = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = SolarEmerald,
                            activeTrackColor = SolarEmerald
                        )
                    )
                    Text(
                        "Reserva mínima de protección: ${reserveSlider.toInt()}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Slider(
                        value = reserveSlider,
                        onValueChange = { reserveSlider = it },
                        valueRange = 10f..50f,
                        colors = SliderDefaults.colors(
                            thumbColor = BatteryBlue,
                            activeTrackColor = BatteryBlue
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 20, 30).forEach { preset ->
                            FilterChip(
                                selected = reserveSlider.toInt() == preset,
                                onClick = { reserveSlider = preset.toFloat() },
                                label = { Text("$preset%") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BatteryBlueSoft,
                                    selectedLabelColor = BatteryBlue
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateBattery(socSlider.toInt(), reserveSlider.toInt(), system.operationMode)
                        showReserveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReserveDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun BatterySparkline(values: List<Float>, modifier: Modifier = Modifier) {
    val guideColor = HairlineBorder
    val dotFillColor = PureWhite
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minV = 0f
        val maxV = 100f
        val stepX = size.width / (values.size - 1)
        val linePath = Path()
        val fillPath = Path()

        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - minV) / (maxV - minV)).coerceIn(0f, 1f) * (size.height - 10f) - 5f
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        // Horizontal guides
        listOf(0.25f, 0.6f, 0.95f).forEach { frac ->
            drawLine(
                color = guideColor,
                start = Offset(0f, size.height * frac),
                end = Offset(size.width, size.height * frac),
                strokeWidth = 1.5f
            )
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(BatteryBlue.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = BatteryBlue,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - minV) / (maxV - minV)).coerceIn(0f, 1f) * (size.height - 10f) - 5f
            drawCircle(color = dotFillColor, radius = 6f, center = Offset(x, y))
            drawCircle(color = BatteryBlue, radius = 4f, center = Offset(x, y))
        }
    }
}
