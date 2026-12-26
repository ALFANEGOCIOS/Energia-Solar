package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCurrency
import com.example.data.CubaCatalog
import com.example.data.HouseModel
import com.example.data.local.ApplianceEntity
import com.example.data.local.SolarSystemEntity
import com.example.domain.QuoterEngine
import com.example.ui.components.SolarAsyncImage
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmberDark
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
import kotlin.math.roundToInt

enum class WizardGoal(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    HAS_FULL_SYSTEM(
        title = "Ya tengo un sistema solar",
        subtitle = "Tengo inversor, baterías y paneles solares",
        icon = Icons.Rounded.SolarPower
    ),
    INVERTER_BATTERY_ONLY(
        title = "Solo inversor y baterías",
        subtitle = "Respaldo para apagones, sin paneles todavía",
        icon = Icons.Rounded.BatteryChargingFull
    ),
    WANTS_TO_BUY(
        title = "Quiero comprar o cotizar",
        subtitle = "Busco calcular qué equipo necesito según mi presupuesto",
        icon = Icons.Rounded.ShoppingCart
    )
}

data class OnboardingResult(
    val userName: String,
    val currency: AppCurrency,
    val houseModel: HouseModel,
    val goal: WizardGoal,
    val system: SolarSystemEntity,
    val appliances: List<ApplianceEntity>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingWizardScreen(
    initialName: String,
    initialCurrency: AppCurrency,
    initialHouseModel: HouseModel,
    onComplete: (OnboardingResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    // Step 0: Profile & Goal
    var userName by remember {
        mutableStateOf(if (initialName == "Propietario Solar") "" else initialName)
    }
    var province by remember { mutableStateOf("La Habana") }
    var municipality by remember { mutableStateOf("Playa") }
    var provExpanded by remember { mutableStateOf(false) }
    var muniExpanded by remember { mutableStateOf(false) }
    var currency by remember { mutableStateOf(initialCurrency) }
    var goal by remember { mutableStateOf(WizardGoal.HAS_FULL_SYSTEM) }

    // Step 1: System OR Purchase Target
    var systemName by remember { mutableStateOf("Mi Casa") }
    var installationType by remember { mutableStateOf("Híbrido") }
    var inverterBrand by remember { mutableStateOf("Growatt") }
    var inverterModel by remember { mutableStateOf("SPF 3500 ES") }
    var inverterWattsText by remember { mutableStateOf("3500") }
    var inverterSurgeText by remember { mutableStateOf("2.0") }
    var inverterProtocol by remember { mutableStateOf("Manual") }
    var batteryType by remember { mutableStateOf("LiFePO4") }
    var batteryVoltage by remember { mutableIntStateOf(48) }
    var batteryAhText by remember { mutableStateOf("100") }
    var batterySoc by remember { mutableFloatStateOf(80f) }
    var panelCountText by remember { mutableStateOf("4") }
    var panelWattsText by remember { mutableStateOf("550") }

    // Purchase planner fields (when goal == WANTS_TO_BUY)
    var budgetUsdText by remember { mutableStateOf("3500") }
    var desiredBackupHours by remember { mutableFloatStateOf(8f) }

    // Step 2: Appliances
    val selectedQuantities = remember {
        mutableStateMapOf(
            "Refrigerador" to 1,
            "Ventilador" to 2,
            "Bombillos LED" to 6,
            "Televisor LED" to 1,
            "Router WiFi" to 1
        )
    }

    // Step 3: House design
    var houseModel by remember { mutableStateOf(initialHouseModel) }

    if (step > 0) {
        BackHandler { step-- }
    }

    // Derived appliance entities for preview and saving
    val configuredAppliances = remember(selectedQuantities.toMap()) {
        CubaCatalog.appliancePresets.mapNotNull { preset ->
            val qty = selectedQuantities[preset.name] ?: 0
            if (qty <= 0) null
            else ApplianceEntity(
                systemId = 0L,
                name = preset.name,
                watts = preset.watts,
                surgeMultiplier = preset.surgeMultiplier,
                quantity = qty,
                dayHours = preset.dayHours,
                nightHours = preset.nightHours,
                iconKey = preset.iconKey,
                isEnabled = true
            )
        }
    }

    val totalSimWatts = configuredAppliances.sumOf { it.watts * it.quantity }.coerceAtLeast(150)
    val totalDailyKwh = configuredAppliances.sumOf {
        (it.watts * it.quantity * (it.dayHours + it.nightHours)) / 1000.0
    }.coerceAtLeast(2.5)
    val avgNightW = configuredAppliances.sumOf {
        (it.watts * it.quantity * it.nightHours)
    }.let { wh -> if (wh > 0) (wh / 8.0).roundToInt().coerceAtLeast(150) else 350 }

    val provinceObj = remember(province) { CubaCatalog.provinceByName(province) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = IceBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(
                color = PureWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("wizard_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Atrás", color = InkPrimary)
                        }
                    }

                    Button(
                        onClick = {
                            if (step < totalSteps - 1) {
                                step++
                            } else {
                                val finalName = userName.trim().ifEmpty { "Propietario Solar" }
                                val builtSystem = buildWizardSystem(
                                    goal = goal,
                                    systemName = systemName,
                                    province = province,
                                    municipality = municipality,
                                    installationType = installationType,
                                    inverterBrand = inverterBrand,
                                    inverterModel = inverterModel,
                                    inverterWattsText = inverterWattsText,
                                    inverterSurgeText = inverterSurgeText,
                                    inverterProtocol = inverterProtocol,
                                    batteryType = batteryType,
                                    batteryVoltage = batteryVoltage,
                                    batteryAhText = batteryAhText,
                                    batterySoc = batterySoc.roundToInt(),
                                    panelCountText = panelCountText,
                                    panelWattsText = panelWattsText,
                                    dailyKwh = totalDailyKwh,
                                    peakWatts = totalSimWatts,
                                    backupLoadWatts = avgNightW,
                                    desiredBackupHours = desiredBackupHours.toDouble(),
                                    budgetUsd = budgetUsdText.replace(',', '.').toDoubleOrNull() ?: 3500.0
                                )
                                onComplete(
                                    OnboardingResult(
                                        userName = finalName,
                                        currency = currency,
                                        houseModel = houseModel,
                                        goal = goal,
                                        system = builtSystem,
                                        appliances = configuredAppliances
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(if (step == totalSteps - 1) "wizard_finish_button" else "wizard_next_button")
                    ) {
                        Text(
                            text = if (step == totalSteps - 1) "Finalizar y entrar" else "Siguiente",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (step < totalSteps - 1) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Wizard progress header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SolarEmeraldSoft,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.WbSunny, null, tint = SolarEmeraldDark, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(
                            text = "Configuración inicial",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = InkPrimary
                        )
                    }
                    StatusPill(
                        text = "Paso ${step + 1} de $totalSteps",
                        backgroundColor = BatteryBlueSoft,
                        contentColor = BatteryBlue
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (step + 1) / totalSteps.toFloat() },
                    color = SolarEmerald,
                    trackColor = SoftFieldBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                AnimatedContent(targetState = step, label = "wizard_step") { currentStep ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                item {
                                    SolarCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(16f / 9f)
                                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                        ) {
                                            SolarAsyncImage(
                                                resId = R.drawable.img_solar_house_hero_1798243632394,
                                                contentDescription = "Energía Solar Cuba",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = "¡Bienvenido a Energía Solar!",
                                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Cuéntanos brevemente sobre ti y tu instalación para ajustar la app exactamente a tus equipos o a lo que deseas comprar.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                }

                                item {
                                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Tus datos",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = userName,
                                            onValueChange = { userName = it },
                                            label = { Text("¿Cómo te llamas?") },
                                            placeholder = { Text("Ej. Carlos, Dariel, Casa Playa...") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("wizard_name_input")
                                        )
                                        Spacer(Modifier.height(8.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ExposedDropdownMenuBox(
                                                expanded = provExpanded,
                                                onExpandedChange = { provExpanded = it },
                                                modifier = Modifier.weight(1f)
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
                                                ExposedDropdownMenu(
                                                    expanded = provExpanded,
                                                    onDismissRequest = { provExpanded = false }
                                                ) {
                                                    CubaCatalog.provinces.forEach { p ->
                                                        DropdownMenuItem(
                                                            text = { Text(p.name) },
                                                            onClick = {
                                                                province = p.name
                                                                municipality = p.municipalities.first()
                                                                provExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            ExposedDropdownMenuBox(
                                                expanded = muniExpanded,
                                                onExpandedChange = { muniExpanded = it },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                OutlinedTextField(
                                                    value = municipality,
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Municipio") },
                                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(muniExpanded) },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                )
                                                ExposedDropdownMenu(
                                                    expanded = muniExpanded,
                                                    onDismissRequest = { muniExpanded = false }
                                                ) {
                                                    provinceObj.municipalities.forEach { m ->
                                                        DropdownMenuItem(
                                                            text = { Text(m) },
                                                            onClick = {
                                                                municipality = m
                                                                muniExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        Text("Moneda principal", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            AppCurrency.entries.forEach { cur ->
                                                FilterChip(
                                                    selected = currency == cur,
                                                    onClick = { currency = cur },
                                                    label = { Text(cur.code) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = SolarEmeraldSoft,
                                                        selectedLabelColor = SolarEmeraldDark
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }

                                item {
                                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "¿Cuál es tu situación actual?",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            WizardGoal.entries.forEach { itemGoal ->
                                                val selected = goal == itemGoal
                                                Surface(
                                                    onClick = {
                                                        goal = itemGoal
                                                        if (itemGoal == WizardGoal.INVERTER_BATTERY_ONLY) {
                                                            panelCountText = "0"
                                                            installationType = "Respaldo"
                                                        } else if (itemGoal == WizardGoal.HAS_FULL_SYSTEM && (panelCountText.toIntOrNull() ?: 0) == 0) {
                                                            panelCountText = "4"
                                                            installationType = "Híbrido"
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (selected) SolarEmeraldSoft else IceBackground,
                                                    border = BorderStroke(
                                                        width = if (selected) 2.dp else 1.dp,
                                                        color = if (selected) SolarEmerald else HairlineBorder
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("wizard_goal_${itemGoal.name.lowercase()}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = itemGoal.icon,
                                                            contentDescription = null,
                                                            tint = if (selected) SolarEmeraldDark else BatteryBlue,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = itemGoal.title,
                                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                                color = InkPrimary
                                                            )
                                                            Text(
                                                                text = itemGoal.subtitle,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = InkSecondary
                                                            )
                                                        }
                                                        if (selected) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = "Seleccionado",
                                                                tint = SolarEmeraldDark
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            1 -> {
                                if (goal == WizardGoal.WANTS_TO_BUY) {
                                    item {
                                        SolarCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "¿Qué sistema quieres comprar?",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Calcularemos un sistema base ideal para ti y podrás ver opciones en el Cotizador y Directorio.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            OutlinedTextField(
                                                value = systemName,
                                                onValueChange = { systemName = it },
                                                label = { Text("Nombre del proyecto (ej. Mi Casa, Negocio)") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = budgetUsdText,
                                                onValueChange = { budgetUsdText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                                                label = { Text("Presupuesto aproximado (USD)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                text = "Respaldo deseado en apagones: ${desiredBackupHours.roundToInt()} horas",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = InkPrimary
                                            )
                                            Slider(
                                                value = desiredBackupHours,
                                                onValueChange = { desiredBackupHours = it },
                                                valueRange = 3f..20f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = SolarEmerald,
                                                    activeTrackColor = SolarEmerald
                                                )
                                            )
                                        }
                                    }
                                } else {
                                    item {
                                        SolarCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "Datos de tu inversor",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = systemName,
                                                onValueChange = { systemName = it },
                                                label = { Text("Nombre de la instalación") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))

                                            if (goal == WizardGoal.HAS_FULL_SYSTEM) {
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
                                                Spacer(Modifier.height(6.dp))
                                            }

                                            Text("Marca del inversor", style = MaterialTheme.typography.labelMedium)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                val brands = listOf("Growatt", "MUST", "Deye", "Voltronic", "Victron", "Otra")
                                                items(brands) { b ->
                                                    FilterChip(
                                                        selected = inverterBrand == b,
                                                        onClick = { inverterBrand = b },
                                                        label = { Text(b) }
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = inverterModel,
                                                onValueChange = { inverterModel = it },
                                                label = { Text("Modelo (opcional)") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = inverterWattsText,
                                                    onValueChange = { inverterWattsText = it.filter(Char::isDigit) },
                                                    label = { Text("Potencia (W)") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedTextField(
                                                    value = inverterSurgeText,
                                                    onValueChange = { inverterSurgeText = it },
                                                    label = { Text("Pico arranque (×)") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text("Conexión / monitoreo", style = MaterialTheme.typography.labelMedium)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                val protocols = listOf("Manual", "Wi-Fi Cloud", "RS485 / Modbus", "Bluetooth")
                                                items(protocols) { p ->
                                                    FilterChip(
                                                        selected = inverterProtocol == p,
                                                        onClick = { inverterProtocol = p },
                                                        label = { Text(p) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    item {
                                        SolarCard(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = "Tu batería y paneles",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = InkPrimary
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text("Tipo de batería", style = MaterialTheme.typography.labelMedium)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(CubaCatalog.batteryTypes) { b ->
                                                    FilterChip(
                                                        selected = batteryType == b,
                                                        onClick = { batteryType = b },
                                                        label = { Text(b) }
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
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
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = batteryAhText,
                                                onValueChange = { batteryAhText = it.filter(Char::isDigit) },
                                                label = { Text("Capacidad de batería (Ah)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = "Carga actual aproximada: ${batterySoc.roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = InkPrimary
                                            )
                                            Slider(
                                                value = batterySoc,
                                                onValueChange = { batterySoc = it },
                                                valueRange = 10f..100f
                                            )

                                            if (goal == WizardGoal.HAS_FULL_SYSTEM) {
                                                Spacer(Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedTextField(
                                                        value = panelCountText,
                                                        onValueChange = { panelCountText = it.filter(Char::isDigit) },
                                                        label = { Text("Nº de paneles") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    OutlinedTextField(
                                                        value = panelWattsText,
                                                        onValueChange = { panelWattsText = it.filter(Char::isDigit) },
                                                        label = { Text("W por panel") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                item {
                                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Equipos que conectas",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Ajusta la cantidad de tus equipos principales para calcular consumo real y autonomía.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SolarEmeraldSoft,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Consumo estimado: ${"%.1f".format(totalDailyKwh)} kWh/día · Carga simultánea: $totalSimWatts W",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = SolarEmeraldDark,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }

                                items(CubaCatalog.appliancePresets, key = { it.name }) { preset ->
                                    val qty = selectedQuantities[preset.name] ?: 0
                                    SolarCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        borderColor = if (qty > 0) SolarEmerald else HairlineBorder,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = preset.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = InkPrimary
                                                )
                                                Text(
                                                    text = "${preset.watts} W · ${preset.dayHours.toInt()}h día / ${preset.nightHours.toInt()}h noche",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = InkSecondary
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        if (qty > 0) selectedQuantities[preset.name] = qty - 1
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Remove,
                                                        contentDescription = "Quitar ${preset.name}",
                                                        tint = InkSecondary
                                                    )
                                                }
                                                Text(
                                                    text = qty.toString(),
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = if (qty > 0) SolarEmeraldDark else InkSecondary
                                                )
                                                IconButton(
                                                    onClick = {
                                                        selectedQuantities[preset.name] = (qty + 1).coerceAtMost(20)
                                                    }
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Add,
                                                        contentDescription = "Añadir ${preset.name}",
                                                        tint = SolarEmeraldDark
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            3 -> {
                                item {
                                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Elige tu casa solar 3D",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Puedes cambiar este diseño cuando quieras desde Inicio o Perfil.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            HouseModel.entries.forEach { model ->
                                                val selected = model == houseModel
                                                Surface(
                                                    onClick = { houseModel = model },
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (selected) SolarEmeraldSoft else IceBackground,
                                                    border = BorderStroke(
                                                        if (selected) 2.dp else 1.dp,
                                                        if (selected) SolarEmerald else HairlineBorder
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        SolarAsyncImage(
                                                            resId = model.drawableRes,
                                                            contentDescription = model.label,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .aspectRatio(4f / 3f)
                                                                .clip(RoundedCornerShape(10.dp)),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        Spacer(Modifier.height(6.dp))
                                                        Text(
                                                            text = model.label,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = if (selected) SolarEmeraldDark else InkPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    SolarCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Resumen de tu configuración",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = InkPrimary
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        val finalSystem = buildWizardSystem(
                                            goal = goal,
                                            systemName = systemName,
                                            province = province,
                                            municipality = municipality,
                                            installationType = installationType,
                                            inverterBrand = inverterBrand,
                                            inverterModel = inverterModel,
                                            inverterWattsText = inverterWattsText,
                                            inverterSurgeText = inverterSurgeText,
                                            inverterProtocol = inverterProtocol,
                                            batteryType = batteryType,
                                            batteryVoltage = batteryVoltage,
                                            batteryAhText = batteryAhText,
                                            batterySoc = batterySoc.roundToInt(),
                                            panelCountText = panelCountText,
                                            panelWattsText = panelWattsText,
                                            dailyKwh = totalDailyKwh,
                                            peakWatts = totalSimWatts,
                                            backupLoadWatts = avgNightW,
                                            desiredBackupHours = desiredBackupHours.toDouble(),
                                            budgetUsd = budgetUsdText.replace(',', '.').toDoubleOrNull() ?: 3500.0
                                        )
                                        val summaryLines = listOf(
                                            "Usuario" to userName.trim().ifEmpty { "Propietario Solar" },
                                            "Ubicación" to "$municipality, $province (${currency.code})",
                                            "Objetivo" to goal.title,
                                            "Inversor" to "${finalSystem.inverterBrand} ${finalSystem.inverterWatts / 1000.0} kW (${"%.1f".format(finalSystem.inverterSurgeMultiplier)}× pico)",
                                            "Batería" to "${finalSystem.batteryType} ${finalSystem.batteryVoltage} V ${finalSystem.batteryAh.roundToInt()} Ah",
                                            "Paneles" to if (finalSystem.panelCount > 0) "${finalSystem.panelCount} × ${finalSystem.panelWatts} W" else "Sin paneles",
                                            "Equipos" to "${configuredAppliances.sumOf { it.quantity }} unidades (${"%.1f".format(totalDailyKwh)} kWh/día)"
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            summaryLines.forEach { (k, v) ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(k, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                                    Text(v, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = InkPrimary)
                                                }
                                            }
                                        }
                                        if (goal == WizardGoal.WANTS_TO_BUY) {
                                            Spacer(Modifier.height(10.dp))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = ConsumptionAmberSoft,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Preparamos este sistema sugerido como punto de partida y abriremos el Cotizador para que compares tus 3 opciones.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ConsumptionAmberDark,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildWizardSystem(
    goal: WizardGoal,
    systemName: String,
    province: String,
    municipality: String,
    installationType: String,
    inverterBrand: String,
    inverterModel: String,
    inverterWattsText: String,
    inverterSurgeText: String,
    inverterProtocol: String,
    batteryType: String,
    batteryVoltage: Int,
    batteryAhText: String,
    batterySoc: Int,
    panelCountText: String,
    panelWattsText: String,
    dailyKwh: Double,
    peakWatts: Int,
    backupLoadWatts: Int,
    desiredBackupHours: Double,
    budgetUsd: Double
): SolarSystemEntity {
    val cleanName = systemName.trim().ifEmpty { "Mi Sistema" }
    if (goal == WizardGoal.WANTS_TO_BUY) {
        val recommended = QuoterEngine.generateProposals(
            dailyConsumptionKwh = dailyKwh,
            peakLoadWatts = peakWatts,
            backupLoadWatts = backupLoadWatts,
            backupHours = desiredBackupHours,
            province = province,
            budgetUsd = budgetUsd
        ).firstOrNull { it.tier == "Recomendada" }

        return SolarSystemEntity(
            name = "$cleanName (Proyecto)",
            province = province,
            municipality = municipality,
            installationType = "Híbrido",
            inverterBrand = "Propuesta",
            inverterModel = "Recomendada",
            inverterWatts = recommended?.inverterWatts ?: 3500,
            batteryType = recommended?.batteryType ?: "LiFePO4",
            batteryVoltage = recommended?.batteryVoltage ?: 48,
            batteryAh = (recommended?.batteryAh ?: 100).toDouble(),
            batteryDod = CubaCatalog.defaultDodForBattery(recommended?.batteryType ?: "LiFePO4"),
            batterySocPercent = 100,
            panelCount = recommended?.panelCount ?: 4,
            panelWatts = recommended?.panelWatts ?: 550,
            inverterProtocol = "Manual",
            inverterSurgeMultiplier = 2.0,
            isActive = true
        )
    }

    val safePanels = if (goal == WizardGoal.INVERTER_BATTERY_ONLY) {
        0
    } else {
        panelCountText.toIntOrNull()?.coerceIn(0, 64) ?: 4
    }
    return SolarSystemEntity(
        name = cleanName,
        province = province,
        municipality = municipality,
        installationType = if (goal == WizardGoal.INVERTER_BATTERY_ONLY) "Respaldo" else installationType,
        inverterBrand = inverterBrand.trim().ifEmpty { "Genérico" },
        inverterModel = inverterModel.trim(),
        inverterWatts = inverterWattsText.toIntOrNull()?.coerceIn(300, 30000) ?: 3500,
        inverterSurgeMultiplier = inverterSurgeText.replace(',', '.').toDoubleOrNull()?.coerceIn(1.0, 3.5) ?: 2.0,
        inverterProtocol = inverterProtocol,
        batteryType = batteryType,
        batteryVoltage = batteryVoltage,
        batteryAh = batteryAhText.toDoubleOrNull()?.coerceIn(10.0, 2000.0) ?: 100.0,
        batteryDod = CubaCatalog.defaultDodForBattery(batteryType),
        batterySocPercent = batterySoc.coerceIn(0, 100),
        panelCount = safePanels,
        panelWatts = panelWattsText.toIntOrNull()?.coerceIn(50, 800) ?: 550,
        isActive = true
    )
}
