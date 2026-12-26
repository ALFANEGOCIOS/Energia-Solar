package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CubaCatalog
import com.example.data.local.SolarSystemEntity
import com.example.ui.theme.SolarEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemEditorDialog(
    initial: SolarSystemEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarSystemEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "Mi Casa") }
    var province by remember { mutableStateOf(initial?.province ?: "La Habana") }
    var installationType by remember { mutableStateOf(initial?.installationType ?: "Híbrido") }
    var inverterBrand by remember { mutableStateOf(initial?.inverterBrand ?: "Growatt") }
    var inverterModel by remember { mutableStateOf(initial?.inverterModel ?: "SPF 3500 ES") }
    var inverterWatts by remember { mutableStateOf((initial?.inverterWatts ?: 3500).toString()) }
    var inverterSurgeMultiplier by remember { mutableStateOf("%.1f".format(initial?.inverterSurgeMultiplier ?: 2.0)) }
    var inverterProtocol by remember { mutableStateOf(initial?.inverterProtocol ?: "Manual") }
    var batteryType by remember { mutableStateOf(initial?.batteryType ?: "LiFePO4") }
    var batteryVoltage by remember { mutableStateOf(initial?.batteryVoltage ?: 48) }
    var batteryAh by remember { mutableStateOf((initial?.batteryAh?.toInt() ?: 100).toString()) }
    var socPercent by remember { mutableStateOf((initial?.batterySocPercent ?: 80).toString()) }
    var panelCount by remember { mutableStateOf((initial?.panelCount ?: 4).toString()) }
    var panelWatts by remember { mutableStateOf((initial?.panelWatts ?: 550).toString()) }
    var maintenanceDate by remember { mutableStateOf(initial?.lastMaintenanceDate ?: "2026-12-01") }
    var provinceExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo sistema solar" else "Editar instalación") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la instalación") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = provinceExpanded,
                    onExpandedChange = { provinceExpanded = it }
                ) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Provincia") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(provinceExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = provinceExpanded,
                        onDismissRequest = { provinceExpanded = false }
                    ) {
                        CubaCatalog.provinces.forEach { prov ->
                            DropdownMenuItem(
                                text = { Text("${prov.name} (${prov.avgPsh} HSP)") },
                                onClick = {
                                    province = prov.name
                                    provinceExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Tipo de instalación", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CubaCatalog.installationTypes.forEach { t ->
                        FilterChip(
                            selected = installationType == t,
                            onClick = { installationType = t },
                            label = { Text(t) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inverterBrand,
                        onValueChange = { inverterBrand = it },
                        label = { Text("Marca inv.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = inverterModel,
                        onValueChange = { inverterModel = it },
                        label = { Text("Modelo") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inverterWatts,
                        onValueChange = { inverterWatts = it.filter(Char::isDigit) },
                        label = { Text("Potencia inv. (W)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = inverterSurgeMultiplier,
                        onValueChange = { inverterSurgeMultiplier = it },
                        label = { Text("Pico arranque (×)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Protocolo / conexión del inversor", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val protocols = listOf("Manual", "Wi-Fi Cloud", "RS485 / Modbus", "Bluetooth")
                    items(protocols) { proto ->
                        FilterChip(
                            selected = inverterProtocol == proto,
                            onClick = { inverterProtocol = proto },
                            label = { Text(proto) }
                        )
                    }
                }

                Text("Tipo de batería", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CubaCatalog.batteryTypes.take(3).forEach { b ->
                        FilterChip(
                            selected = batteryType == b,
                            onClick = { batteryType = b },
                            label = { Text(b) }
                        )
                    }
                }

                Text("Voltaje del banco", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CubaCatalog.inverterVoltages.forEach { v ->
                        FilterChip(
                            selected = batteryVoltage == v,
                            onClick = { batteryVoltage = v },
                            label = { Text("$v V") }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = batteryAh,
                        onValueChange = { batteryAh = it.filter(Char::isDigit) },
                        label = { Text("Capacidad (Ah)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = socPercent,
                        onValueChange = { socPercent = it.filter(Char::isDigit) },
                        label = { Text("Carga (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = panelCount,
                        onValueChange = { panelCount = it.filter(Char::isDigit) },
                        label = { Text("Nº paneles") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = panelWatts,
                        onValueChange = { panelWatts = it.filter(Char::isDigit) },
                        label = { Text("W por panel") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = maintenanceDate,
                    onValueChange = { maintenanceDate = it },
                    label = { Text("Último mantenimiento (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: SolarSystemEntity(name = name)).copy(
                        name = name.trim().ifEmpty { "Mi Sistema" },
                        province = province,
                        municipality = CubaCatalog.provinceByName(province).municipalities.firstOrNull() ?: province,
                        installationType = installationType,
                        inverterBrand = inverterBrand.trim().ifEmpty { "Genérico" },
                        inverterModel = inverterModel.trim(),
                        inverterWatts = inverterWatts.toIntOrNull()?.coerceIn(300, 30000) ?: 3500,
                        inverterSurgeMultiplier = inverterSurgeMultiplier.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 3.5) ?: 2.0,
                        inverterProtocol = inverterProtocol,
                        batteryType = batteryType,
                        batteryVoltage = batteryVoltage,
                        batteryAh = batteryAh.toDoubleOrNull()?.coerceIn(10.0, 2000.0) ?: 100.0,
                        batteryDod = CubaCatalog.defaultDodForBattery(batteryType),
                        batterySocPercent = socPercent.toIntOrNull()?.coerceIn(0, 100) ?: 80,
                        panelCount = panelCount.toIntOrNull()?.coerceIn(0, 60) ?: 4,
                        panelWatts = panelWatts.toIntOrNull()?.coerceIn(50, 800) ?: 550,
                        lastMaintenanceDate = maintenanceDate.trim().ifEmpty { "2026-12-01" }
                    )
                    onSave(entity)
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
