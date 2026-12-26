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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.SolarPhysicsEngine
import com.example.ui.SolarUiState
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralSoft
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft
import kotlin.math.roundToInt

private enum class ThermalBand(val label: String, val stressNote: String) {
    COOL("< 25 °C", "Condición térmica óptima para la química de la batería."),
    NORMAL("25–32 °C", "Temperatura típica en Cuba; mantén ventilación alrededor del banco."),
    HOT("> 33 °C", "Calor elevado: acelera la degradación química y puede limitar la corriente del BMS.")
}

private enum class BatterySymptom(val label: String, val diagnosis: String) {
    NONE("Sin síntomas", "El banco trabaja dentro de los parámetros configurados."),
    VOLTAGE_SAG(
        "Caída rápida de voltaje",
        "Posible tasa de descarga (C-rate) demasiado alta para la capacidad del banco, bornes flojos/sulfatados o celda débil."
    ),
    NOT_100(
        "No llega al 100%",
        "Generación solar insuficiente frente al consumo diurno, voltaje de absorción/flotación mal ajustado o desbalance en BMS."
    ),
    HEAT_SWELL(
        "Calentamiento o abombamiento",
        "Riesgo alto: sobrecarga, corriente excesiva o fallo interno de celda. Reduce carga y solicita revisión técnica."
    ),
    EARLY_CUTOFF(
        "Se apaga antes del mínimo",
        "Capacidad real reducida por desgaste, celda desbalanceada en LiFePO4 o reserva del inversor configurada por voltaje muy alto."
    )
}

@Composable
fun SimulatorToolsTab(
    state: SolarUiState,
    modifier: Modifier = Modifier
) {
    val analysis = state.analysis
    val system = state.activeSystem

    var outageHours by remember { mutableFloatStateOf(8f) }
    var customLoadWattsText by remember(analysis?.avgNightLoadWatts) {
        mutableStateOf((analysis?.avgNightLoadWatts ?: 250).toString())
    }
    var selectedScenario by remember { mutableStateOf("Nocturno") }
    var selectedThermal by remember { mutableStateOf(ThermalBand.NORMAL) }
    var selectedSymptom by remember { mutableStateOf(BatterySymptom.NONE) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Blackout Simulator (AC -> DC real losses)
        item {
            SolarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blackout_simulator_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Nightlight, null, tint = BatteryBlue)
                    Text(
                        text = "Simulador de Apagones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }
                Text(
                    text = "Calcula duración real considerando eficiencia del inversor, pérdidas DC/AC y tu reserva mínima.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Spacer(Modifier.height(10.dp))

                if (system == null || analysis == null) {
                    Text(
                        "Configura un sistema activo para simular.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                } else {
                    val essentialW = (analysis.avgNightLoadWatts * 0.65).roundToInt().coerceAtLeast(100)
                    val nightW = analysis.avgNightLoadWatts.coerceAtLeast(120)
                    val fullW = analysis.simultaneousWatts.coerceAtLeast(250)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val scenarios = listOf(
                            "Esencial (${essentialW}W)" to essentialW,
                            "Nocturno (${nightW}W)" to nightW,
                            "Todo activo (${fullW}W)" to fullW
                        )
                        items(scenarios) { (label, watts) ->
                            FilterChip(
                                selected = selectedScenario == label.substringBefore(" ("),
                                onClick = {
                                    selectedScenario = label.substringBefore(" (")
                                    customLoadWattsText = watts.toString()
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BatteryBlueSoft,
                                    selectedLabelColor = BatteryBlue
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customLoadWattsText,
                        onValueChange = {
                            customLoadWattsText = it.filter(Char::isDigit)
                            selectedScenario = "Manual"
                        },
                        label = { Text("Carga AC promedio en el apagón (W)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))
                    val acWatts = customLoadWattsText.toIntOrNull()?.coerceIn(20, 20000) ?: nightW
                    val sim = SolarPhysicsEngine.simulateBlackout(
                        system = system,
                        acLoadWatts = acWatts,
                        outageHours = outageHours.roundToInt()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Apagón de ${sim.outageHours} h (${sim.acLoadWatts} W AC)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (sim.willSurvive) "Cubre el apagón" else "Corte en ${SolarPhysicsEngine.formatDurationHours(sim.maxHoursUntilCutoff)}",
                            backgroundColor = if (sim.willSurvive) SolarEmeraldSoft else AlertCoralSoft,
                            contentColor = if (sim.willSurvive) SolarEmeraldDark else AlertCoral,
                            icon = if (sim.willSurvive) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber
                        )
                    }

                    Slider(
                        value = outageHours,
                        onValueChange = { outageHours = it },
                        valueRange = 2f..24f,
                        steps = 21,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sim.willSurvive) BatteryBlueSoft else AlertCoralSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (sim.willSurvive) {
                                    "Tu batería ${system.batteryType} finalizaría cerca del ${sim.finalSocPercent}% de carga (reserva mínima ${sim.effectiveMinSocPercent}%)."
                                } else {
                                    "La batería alcanzará la reserva límite (${sim.effectiveMinSocPercent}%) tras ${SolarPhysicsEngine.formatDurationHours(sim.maxHoursUntilCutoff)} antes de completar las ${sim.outageHours} h."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (sim.willSurvive) BatteryBlue else AlertCoral
                            )
                            Text(
                                text = "Consumo AC: ${"%.2f".format(sim.acEnergyRequestedKwh)} kWh · Extracción real DC (con eficiencia ${(system.inverterEfficiency * 100).toInt()}% y pérdidas): ${"%.2f".format(sim.dcEnergyDrainedKwh)} kWh vs. ${"%.2f".format(sim.usableDcBatteryKwh)} kWh DC disponibles.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Condition-aware Battery Doctor
        item {
            SolarCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battery_doctor_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Healing, null, tint = SolarEmeraldDark)
                    Text(
                        text = "Diagnóstico de Batería",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                }
                Text(
                    text = "Evaluación según tu corriente de descarga (C-rate), DoD configurado, temperatura y síntomas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
                Spacer(Modifier.height(10.dp))

                if (system != null) {
                    val nominalWh = (system.batteryVoltage * system.batteryAh).coerceAtLeast(100.0)
                    val maxCRate = system.inverterWatts / nominalWh
                    val isLithium = system.batteryType.contains("LiFePO4", ignoreCase = true)
                    val highCRateLimit = if (isLithium) 1.0 else 0.45
                    val cRateHigh = maxCRate > highCRateLimit

                    val configuredDodPct = (system.batteryDod * 100).roundToInt()
                    val recommendedDod = if (isLithium) "80% – 85% (según fabricante)" else "45% – 50% máx."

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DiagnosticRow("Banco actual", "${system.batteryType} · ${system.batteryVoltage} V ${system.batteryAh.roundToInt()} Ah")
                        DiagnosticRow("DoD configurado / sugerido", "$configuredDodPct% / $recommendedDod")
                        DiagnosticRow(
                            "Estrés máx. de corriente",
                            "${"%.2f".format(maxCRate)}C (${if (cRateHigh) "Alto para esta química" else "Dentro de rango"})",
                            valueColor = if (cRateHigh) AlertCoral else SolarEmeraldDark
                        )
                        DiagnosticRow("Inversor y protocolo", "${system.inverterBrand} (${system.inverterProtocol})", valueColor = BatteryBlue)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Thermostat, null, tint = ConsumptionAmberDark, modifier = Modifier.size(16.dp))
                        Text("Temperatura ambiente del banco:", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThermalBand.entries.forEach { band ->
                            FilterChip(
                                selected = selectedThermal == band,
                                onClick = { selectedThermal = band },
                                label = { Text(band.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("¿Notas algún síntoma?", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BatterySymptom.entries) { symptom ->
                            FilterChip(
                                selected = selectedSymptom == symptom,
                                onClick = { selectedSymptom = symptom },
                                label = { Text(symptom.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (symptom == BatterySymptom.NONE) SolarEmeraldSoft else ConsumptionAmberSoft,
                                    selectedLabelColor = if (symptom == BatterySymptom.NONE) SolarEmeraldDark else ConsumptionAmberDark
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                        color = SoftFieldBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Conclusión técnica:",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                            Text(
                                text = "• Temperatura: ${selectedThermal.stressNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Text(
                                text = "• Síntoma: ${selectedSymptom.diagnosis}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selectedSymptom == BatterySymptom.HEAT_SWELL) AlertCoral else InkSecondary
                            )
                            Text(
                                text = "• Nota sobre vida útil: los ciclos reales no son un valor universal; varían según la calidad de celda del fabricante, temperatura de operación, profundidad de descarga (DoD) y corriente de carga/descarga.",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = InkPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
