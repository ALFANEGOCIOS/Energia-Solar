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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CubaCatalog
import com.example.data.local.ApplianceEntity
import com.example.domain.CompatibilityLevel
import com.example.domain.SolarPhysicsEngine
import com.example.ui.SolarUiState
import com.example.ui.components.SolarCard
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralSoft
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

@Composable
fun CalculatorTab(
    state: SolarUiState,
    onSaveAppliance: (ApplianceEntity) -> Unit,
    onToggleAppliance: (ApplianceEntity) -> Unit,
    onDeleteAppliance: (ApplianceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val system = state.activeSystem
    val analysis = state.analysis
    var showAddDialog by remember { mutableStateOf(false) }

    // Interactive "¿Puedo conectar...?" evaluator state
    var checkName by remember { mutableStateOf("Aire Split 12.000 BTU") }
    var checkWatts by remember { mutableStateOf("1100") }
    var checkSurge by remember { mutableStateOf("2.6") }
    var checkHours by remember { mutableFloatStateOf(4f) }

    val compatibility = remember(system, analysis, checkName, checkWatts, checkSurge, checkHours) {
        if (system == null) null
        else SolarPhysicsEngine.evaluateApplianceCompatibility(
            system = system,
            baseSimultaneousWatts = analysis?.simultaneousWatts ?: 0,
            deviceName = checkName.ifBlank { "Equipo" },
            deviceWatts = checkWatts.toIntOrNull()?.coerceAtLeast(1) ?: 1100,
            surgeMultiplier = checkSurge.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 6.0) ?: 1.0,
            hoursPerDay = checkHours.toDouble()
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real Physics Summary Grid
        if (system != null && analysis != null) {
            item {
                SolarCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Resultado eléctrico real",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Incluye eficiencia ${(system.inverterEfficiency * 100).toInt()}% · DoD ${(system.batteryDod * 100).toInt()}% (${system.batteryType}) · pérdidas ${(system.lossFactor * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CalcStatBox(
                            label = "Consumo diario",
                            value = "%.2f kWh".format(analysis.dailyTotalKwh),
                            sub = "Noche: ${"%.2f".format(analysis.nightConsumptionKwh)} kWh",
                            bg = ConsumptionAmberSoft,
                            accent = ConsumptionAmberDark,
                            modifier = Modifier.weight(1f)
                        )
                        CalcStatBox(
                            label = "Autonomía hoy",
                            value = SolarPhysicsEngine.formatDurationHours(analysis.currentAutonomyHours),
                            sub = "Al 100%: ${SolarPhysicsEngine.formatDurationHours(analysis.fullAutonomyHours)}",
                            bg = BatteryBlueSoft,
                            accent = BatteryBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CalcStatBox(
                            label = "Carga simultánea",
                            value = "${analysis.simultaneousWatts} W",
                            sub = "Pico arranque: ${analysis.peakSurgeWatts} W",
                            bg = if (analysis.overloadWarning) AlertCoralSoft else SoftFieldBg,
                            accent = if (analysis.overloadWarning) AlertCoral else InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        CalcStatBox(
                            label = "Recarga solar",
                            value = SolarPhysicsEngine.formatRechargeHours(
                                hours = analysis.rechargeHours,
                                socPercent = system.batterySocPercent,
                                panelWatts = system.totalPanelWatts
                            ),
                            sub = "Gen. est: ${"%.1f".format(analysis.expectedDailyGenerationKwh)} kWh",
                            bg = SolarEmeraldSoft,
                            accent = SolarEmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (analysis.safeComboNames.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Simultáneos seguros (≤80% inversor): ${analysis.safeComboNames.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SolarEmeraldDark
                        )
                    }
                }
            }

            // "¿Puedo conectar un aire acondicionado de 12.000 BTU?" Card
            item {
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ac_compatibility_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AcUnit, null, tint = BatteryBlue, modifier = Modifier.size(20.dp))
                        Text(
                            text = "¿Puedo conectar este equipo?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val quickTests = listOf(
                            Triple("Aire Split 12.000 BTU", 1100, 2.6),
                            Triple("Bomba 0.5 HP", 550, 3.5),
                            Triple("Olla arrocera", 700, 1.0),
                            Triple("Microondas", 1000, 1.3)
                        )
                        items(quickTests) { (n, w, s) ->
                            FilterChip(
                                selected = checkName == n,
                                onClick = {
                                    checkName = n
                                    checkWatts = w.toString()
                                    checkSurge = s.toString()
                                },
                                label = { Text(n) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = checkWatts,
                            onValueChange = { checkWatts = it.filter(Char::isDigit) },
                            label = { Text("Watts (W)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = checkSurge,
                            onValueChange = { checkSurge = it },
                            label = { Text("Arranque (×)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Uso previsto: ${"%.1f".format(checkHours)} h/día",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                    Slider(
                        value = checkHours,
                        onValueChange = { checkHours = it },
                        valueRange = 0.5f..12f,
                        colors = SliderDefaults.colors(
                            thumbColor = BatteryBlue,
                            activeTrackColor = BatteryBlue
                        )
                    )

                    compatibility?.let { res ->
                        val (bg, fg, icon) = when (res.level) {
                            CompatibilityLevel.VIABLE -> Triple(SolarEmeraldSoft, SolarEmeraldDark, Icons.Rounded.CheckCircle)
                            CompatibilityLevel.CAUTION -> Triple(ConsumptionAmberSoft, ConsumptionAmberDark, Icons.Rounded.WarningAmber)
                            CompatibilityLevel.OVERLOAD -> Triple(AlertCoralSoft, AlertCoral, Icons.Rounded.ErrorOutline)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = res.headline,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = fg
                                    )
                                }
                                res.details.forEach { d ->
                                    Text(
                                        text = "• $d",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Appliances list header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equipos conectados (${state.appliances.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = InkPrimary
                )
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("add_appliance_button")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar")
                }
            }
        }

        items(state.appliances, key = { it.id }) { app ->
            SolarCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = app.isEnabled,
                        onCheckedChange = { onToggleAppliance(app) },
                        colors = CheckboxDefaults.colors(checkedColor = SolarEmerald)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${app.quantity}× ${app.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = InkPrimary
                        )
                        val dailyWh = (app.watts * app.quantity * (app.dayHours + app.nightHours)).toInt()
                        Text(
                            text = "${app.watts} W · Día ${"%.1f".format(app.dayHours)}h · Noche ${"%.1f".format(app.nightHours)}h · ${dailyWh} Wh/día",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    IconButton(onClick = { onDeleteAppliance(app) }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && system != null) {
        AddApplianceDialog(
            systemId = system.id,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveAppliance(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CalcStatBox(
    label: String,
    value: String,
    sub: String,
    bg: androidx.compose.ui.graphics.Color,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(sub, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        }
    }
}

@Composable
private fun AddApplianceDialog(
    systemId: Long,
    onDismiss: () -> Unit,
    onSave: (ApplianceEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var watts by remember { mutableStateOf("60") }
    var qty by remember { mutableStateOf("1") }
    var dayH by remember { mutableStateOf("2") }
    var nightH by remember { mutableStateOf("3") }
    var surge by remember { mutableStateOf("1.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar equipo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CubaCatalog.appliancePresets) { p ->
                        FilterChip(
                            selected = name == p.name,
                            onClick = {
                                name = p.name
                                watts = p.watts.toString()
                                dayH = p.dayHours.toString()
                                nightH = p.nightHours.toString()
                                surge = p.surgeMultiplier.toString()
                            },
                            label = { Text(p.name) }
                        )
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del equipo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = watts, onValueChange = { watts = it.filter(Char::isDigit) }, label = { Text("Watts (W)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter(Char::isDigit) }, label = { Text("Cantidad") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dayH, onValueChange = { dayH = it }, label = { Text("Horas día") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = nightH, onValueChange = { nightH = it }, label = { Text("Horas noche") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = surge, onValueChange = { surge = it }, label = { Text("Multiplicador de arranque (ej. 3.0 motor)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = watts.toIntOrNull()?.coerceAtLeast(1) ?: 60
                    onSave(
                        ApplianceEntity(
                            systemId = systemId,
                            name = name.trim().ifEmpty { "Equipo personalizado" },
                            watts = w,
                            quantity = qty.toIntOrNull()?.coerceIn(1, 30) ?: 1,
                            dayHours = dayH.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 2.0,
                            nightHours = nightH.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 2.0,
                            surgeMultiplier = surge.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 6.0) ?: 1.0
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald)
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
