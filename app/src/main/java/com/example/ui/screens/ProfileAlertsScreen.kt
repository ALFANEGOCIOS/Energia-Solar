package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCurrency
import com.example.data.HouseModel
import com.example.data.local.SolarAlertEntity
import com.example.data.local.SolarSystemEntity
import com.example.ui.SolarUiState
import com.example.ui.components.SolarAsyncImage
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.components.shareText
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.AlertCoralSoft
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft
import kotlinx.coroutines.launch

@Composable
fun ProfileAlertsScreen(
    state: SolarUiState,
    onSetCurrency: (AppCurrency) -> Unit,
    onSelectHouseModel: (HouseModel) -> Unit,
    onToggleEnergyPulse: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onUpdateRates: (cupPerUsd: Double, eurPerUsd: Double) -> Unit,
    onUpdateProfile: (name: String, tariffUsd: Double) -> Unit,
    onSelectSystem: (Long) -> Unit,
    onEditSystem: (SolarSystemEntity) -> Unit,
    onAddNewSystem: () -> Unit,
    onDeleteSystem: (SolarSystemEntity) -> Unit,
    onMarkAlertRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onDeleteAlert: (SolarAlertEntity) -> Unit,
    onExportBackup: suspend () -> String,
    onRestartWizard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nameInput by remember(state.userName) { mutableStateOf(state.userName) }
    var cupInput by remember(state.currency.cupPerUsd) { mutableStateOf(state.currency.cupPerUsd.toInt().toString()) }
    var eurInput by remember(state.currency.eurPerUsd) { mutableStateOf("%.2f".format(state.currency.eurPerUsd)) }
    var tariffInput by remember(state.tariffUsdPerKwh) { mutableStateOf("%.2f".format(state.tariffUsdPerKwh)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IceBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SolarEmeraldSoft,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Person, null, tint = SolarEmeraldDark)
                    }
                }
                Column {
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Tus datos se guardan solo en este teléfono",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarEmeraldDark
                    )
                }
            }
            StatusPill(
                text = "100% Local",
                backgroundColor = SolarEmeraldSoft,
                contentColor = SolarEmeraldDark,
                icon = Icons.Rounded.CloudOff
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance: Light / Dark mode switcher
            item {
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_theme_card"),
                    onClick = { onToggleDarkTheme(!state.isDarkTheme) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (state.isDarkTheme) BatteryBlueSoft else ConsumptionAmberSoft,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                        contentDescription = if (state.isDarkTheme) "Modo oscuro" else "Modo claro",
                                        tint = if (state.isDarkTheme) BatteryBlue else ConsumptionAmberDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = if (state.isDarkTheme) "Modo oscuro" else "Modo claro",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Toca para cambiar la apariencia de la app",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                        Switch(
                            checked = state.isDarkTheme,
                            onCheckedChange = onToggleDarkTheme,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SolarEmerald
                            ),
                            modifier = Modifier.testTag("dark_theme_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !state.isDarkTheme,
                            onClick = { onToggleDarkTheme(false) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Claro") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarEmeraldSoft,
                                selectedLabelColor = SolarEmeraldDark,
                                selectedLeadingIconColor = SolarEmeraldDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light_chip")
                        )
                        FilterChip(
                            selected = state.isDarkTheme,
                            onClick = { onToggleDarkTheme(true) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Oscuro") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SolarEmeraldSoft,
                                selectedLabelColor = SolarEmeraldDark,
                                selectedLeadingIconColor = SolarEmeraldDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_chip")
                        )
                    }
                }
            }

            // Visual Customization: 3 selectable 3D House models + animated flow toggle
            item {
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_house_customization_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Palette, null, tint = SolarEmeraldDark)
                        Text(
                            text = "Diseño de la casa solar 3D",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                    Text(
                        text = "Elige el modelo que aparece en la pantalla principal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HouseModel.entries.forEach { model ->
                            val selected = model == state.houseModel
                            Surface(
                                onClick = { onSelectHouseModel(model) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) SolarEmeraldSoft else IceBackground,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) SolarEmerald else HairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("house_option_${model.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box {
                                        SolarAsyncImage(
                                            resId = model.drawableRes,
                                            contentDescription = model.label,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(4f / 3f)
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Seleccionado",
                                                tint = SolarEmeraldDark,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = model.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) SolarEmeraldDark else InkPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Flujo de energía animado",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = InkPrimary
                            )
                            Text(
                                text = "Muestra los pulsos desde el techo hacia inversor y batería",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Switch(
                            checked = state.showEnergyPulse,
                            onCheckedChange = onToggleEnergyPulse,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SolarEmerald
                            ),
                            modifier = Modifier.testTag("energy_pulse_switch")
                        )
                    }
                }
            }

            // Alerts Center (only rendered when genuine alerts exist; no test/demo alerts)
            if (state.alerts.isNotEmpty()) {
                item {
                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = BatteryBlue)
                                Text(
                                    text = "Alertas (${state.unreadAlertCount} nuevas)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                            }
                            if (state.unreadAlertCount > 0) {
                                TextButton(onClick = onMarkAllRead) {
                                    Icon(Icons.Rounded.DoneAll, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Leer")
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.alerts.take(8).forEach { alert ->
                                val (bg, fg, icon) = when (alert.severity) {
                                    "CRITICAL" -> Triple(AlertCoralSoft, AlertCoral, Icons.Rounded.BatteryAlert)
                                    "WARNING" -> Triple(ConsumptionAmberSoft, ConsumptionAmberDark, Icons.Rounded.WarningAmber)
                                    else -> Triple(SolarEmeraldSoft, SolarEmeraldDark, Icons.Rounded.CheckCircle)
                                }
                                Surface(
                                    onClick = { onMarkAlertRead(alert.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (alert.isRead) IceBackground else bg,
                                    border = if (!alert.isRead) BorderStroke(1.dp, fg.copy(alpha = 0.35f)) else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = alert.title,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = alert.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                        IconButton(onClick = { onDeleteAlert(alert) }) {
                                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), tint = InkSecondary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Currency & Rates Card
            item {
                SolarCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Moneda y tasas de cambio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkPrimary
                    )
                    Text(
                        text = "Aplica a precios del directorio, cotizaciones y ahorro estimado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppCurrency.entries.forEach { cur ->
                            FilterChip(
                                selected = state.currency.active == cur,
                                onClick = { onSetCurrency(cur) },
                                label = { Text(cur.code) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SolarEmeraldSoft,
                                    selectedLabelColor = SolarEmeraldDark
                                ),
                                modifier = Modifier.testTag("profile_currency_${cur.code}")
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cupInput,
                            onValueChange = { cupInput = it.filter(Char::isDigit) },
                            label = { Text("CUP por 1 USD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = eurInput,
                            onValueChange = { eurInput = it },
                            label = { Text("EUR por 1 USD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onUpdateRates(
                                cupInput.toDoubleOrNull() ?: 320.0,
                                eurInput.replace(',', '.').toDoubleOrNull() ?: 0.92
                            )
                        },
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Actualizar tasas", color = InkPrimary)
                    }
                }
            }

            // My Systems List
            item {
                SolarCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.SolarPower, null, tint = SolarEmeraldDark)
                            Text(
                                text = "Mis sistemas (${state.systems.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        TextButton(onClick = onAddNewSystem) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nuevo")
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.systems.forEach { sys ->
                            Surface(
                                onClick = { onSelectSystem(sys.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sys.isActive) SolarEmeraldSoft else IceBackground,
                                border = if (sys.isActive) BorderStroke(1.dp, SolarEmerald) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${sys.name} · ${sys.province}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "${sys.inverterWatts / 1000.0} kW · ${sys.batteryType} ${sys.batteryVoltage}V · ${sys.panelCount}×${sys.panelWatts}W",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onEditSystem(sys) }) {
                                            Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), tint = InkPrimary, modifier = Modifier.size(18.dp))
                                        }
                                        if (state.systems.size > 1) {
                                            IconButton(onClick = { onDeleteSystem(sys) }) {
                                                Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), tint = AlertCoral, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Profile & Tariff + Free JSON Backup
            item {
                SolarCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Perfil y respaldo gratuito",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Tu nombre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tariffInput,
                        onValueChange = { tariffInput = it },
                        label = { Text("Tarifa eléctrica ref. (USD / kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onUpdateProfile(
                                    nameInput,
                                    tariffInput.replace(',', '.').toDoubleOrNull() ?: 0.18
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("Guardar") }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val json = onExportBackup()
                                    shareText(context, "Respaldo Energía Solar Cuba", json)
                                }
                            },
                            border = BorderStroke(1.dp, BatteryBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Backup, null, tint = BatteryBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Respaldar", color = BatteryBlue)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRestartWizard,
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("restart_onboarding_button")
                    ) {
                        Icon(Icons.Rounded.Tune, null, tint = SolarEmeraldDark, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reconfigurar asistente inicial", color = InkPrimary)
                    }
                }
            }

            if (state.quoteRequests.isNotEmpty()) {
                item {
                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Solicitudes a instaladores (${state.quoteRequests.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.height(6.dp))
                        state.quoteRequests.forEach { req ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BatteryBlueSoft.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${req.installerName} · ${req.province}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(req.summary, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
