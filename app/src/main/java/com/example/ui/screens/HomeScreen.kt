package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Co2
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.SolarPower
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HouseModel
import com.example.data.local.SolarSystemEntity
import com.example.domain.SolarPhysicsEngine
import com.example.ui.SolarUiState
import com.example.ui.components.CurrencyBadgeButton
import com.example.ui.components.EmptySolarState
import com.example.ui.components.SolarAsyncImage
import com.example.ui.components.SolarCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BatteryBlue
import com.example.ui.theme.BatteryBlueSoft
import com.example.ui.theme.ConsumptionAmber
import com.example.ui.theme.ConsumptionAmberDark
import com.example.ui.theme.ConsumptionAmberSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyHeaderMid
import com.example.ui.theme.SkyHeaderTop
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

@Composable
fun HomeScreen(
    state: SolarUiState,
    onSelectSystem: (Long) -> Unit,
    onOpenBatteryDetail: () -> Unit,
    onOpenAnalysis: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenQuoter: () -> Unit,
    onOpenGuides: () -> Unit,
    onOpenAlerts: () -> Unit,
    onRefreshWeather: (String) -> Unit,
    onCycleCurrency: () -> Unit,
    onSelectHouseModel: (HouseModel) -> Unit,
    onEditSystem: (SolarSystemEntity) -> Unit,
    onAddNewSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val system = state.activeSystem
    var showSystemMenu by remember { mutableStateOf(false) }
    var showHouseMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IceBackground)
    ) {
        if (system == null) {
            EmptySolarState(
                icon = Icons.Rounded.SolarPower,
                title = "Registra tu primer sistema solar",
                subtitle = "Agrega tu inversor, batería y paneles para calcular autonomía y monitorear tu energía.",
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    onClick = onAddNewSystem,
                    shape = RoundedCornerShape(50),
                    color = SolarEmerald,
                    modifier = Modifier.testTag("empty_add_system_button")
                ) {
                    Text(
                        text = "Configurar mi sistema",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
            return@Box
        }

        val analysis = state.analysis
        val latestLog = state.energyLogs.firstOrNull()
        val totalGenKwh = state.energyLogs.sumOf { it.generatedKwh }
        val eco = remember(totalGenKwh) { SolarPhysicsEngine.ecoContributions(totalGenKwh) }
        val totalSavingsUsd = totalGenKwh * state.tariffUsdPerKwh

        val estimatedSolarNowKw = remember(system, state.weather) {
            val cloudFactor = 1.0 - ((state.weather?.cloudCoverPercent ?: 20) / 150.0)
            ((system.totalPanelWatts / 1000.0) * 0.72 * cloudFactor).coerceAtLeast(0.1)
        }
        val estimatedHomeKw = remember(analysis) {
            ((analysis?.avgNightLoadWatts ?: 350) / 1000.0).coerceAtLeast(0.15)
        }
        val batteryFlowKw = (estimatedSolarNowKw - estimatedHomeKw).let { if (it >= 0) it else 0.0 }
        val autonomyText = SolarPhysicsEngine.formatDurationHours(analysis?.currentAutonomyHours ?: 0.0)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Sky-blue luminous gradient hero header (faithful to reference)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SkyHeaderTop, SkyHeaderMid, IceBackground)
                            )
                        )
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 12.dp)
                ) {
                    // Top bar: System selector + Weather + Notifications
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showSystemMenu = true }
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                                    .testTag("system_selector_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = system.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Cambiar sistema",
                                    tint = InkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showSystemMenu,
                                onDismissRequest = { showSystemMenu = false }
                            ) {
                                state.systems.forEach { item ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${item.name} · ${item.province}",
                                                fontWeight = if (item.id == system.id) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showSystemMenu = false
                                            onSelectSystem(item.id)
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.Add, null) },
                                    text = { Text("Agregar sistema") },
                                    onClick = {
                                        showSystemMenu = false
                                        onAddNewSystem()
                                    }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = { onRefreshWeather(system.province) },
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.8f)),
                                modifier = Modifier.testTag("weather_refresh_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (state.isWeatherLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = SolarEmerald
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if ((state.weather?.cloudCoverPercent ?: 20) >= 65) {
                                                Icons.Rounded.Cloud
                                            } else Icons.Rounded.WbSunny,
                                            contentDescription = "Clima solar",
                                            tint = if ((state.weather?.cloudCoverPercent ?: 20) >= 65) BatteryBlue else ConsumptionAmber,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = "${state.weather?.temperatureC ?: 28}°C",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenAlerts,
                                modifier = Modifier.testTag("alerts_bell_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadAlertCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                                Text(state.unreadAlertCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = stringResource(R.string.cd_notifications),
                                        tint = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Status badges row: On Grid / Híbrido + Currency + Live/Offline
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                text = system.installationType,
                                backgroundColor = SolarEmerald,
                                contentColor = Color.White
                            )
                            Text(
                                text = system.province,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CurrencyBadgeButton(
                                currency = state.currency.active,
                                onClick = onCycleCurrency
                            )
                            StatusPill(
                                text = if (state.weather != null && !state.weather.isFromCache) "Clima real" else "Local",
                                backgroundColor = PureWhite.copy(alpha = 0.9f),
                                contentColor = InkPrimary,
                                leadingDot = true
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Hero visual: Solar & Battery metrics above isometric 3D house
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Solar",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "%.2f".format(estimatedSolarNowKw),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    ),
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
                            Text(
                                text = "${system.panelCount}×${system.panelWatts} W",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarEmeraldDark
                            )
                        }

                        // Clickable battery summary -> navigates to Battery Detail Screen
                        Surface(
                            onClick = onOpenBatteryDetail,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier.testTag("home_battery_hotspot")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Batería",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "Ver detalle de batería",
                                        tint = SolarEmeraldDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${"%.1f".format(batteryFlowKw)} kW",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    Text(
                                        text = "${system.batterySocPercent}%",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        ),
                                        color = if (system.batterySocPercent < 20) MaterialTheme.colorScheme.error else SolarEmeraldDark
                                    )
                                }
                                Text(
                                    text = "${system.batteryType} ${system.batteryVoltage}V",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BatteryBlue
                                )
                            }
                        }
                    }

                    // 3D Isometric House with smooth Crossfade, quick style selector, and energy flow overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenBatteryDetail)
                    ) {
                        Crossfade(
                            targetState = state.houseModel,
                            animationSpec = tween(380),
                            label = "house_model_crossfade"
                        ) { model ->
                            SolarAsyncImage(
                                resId = model.drawableRes,
                                contentDescription = "${stringResource(R.string.cd_solar_house)} (${model.label})",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Soft bottom gradient blending into IceBackground
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, IceBackground.copy(alpha = 0.72f))
                                    )
                                )
                        )

                        if (state.showEnergyPulse) {
                            EnergyFlowPulseOverlay(
                                houseModel = state.houseModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Quick 3D house style picker pill overlaid cleanly in top-left corner
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Surface(
                                onClick = { showHouseMenu = true },
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.testTag("home_house_style_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Cambiar diseño de casa 3D",
                                        tint = SolarEmeraldDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = state.houseModel.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = InkSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showHouseMenu,
                                onDismissRequest = { showHouseMenu = false }
                            ) {
                                HouseModel.entries.forEach { model ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = model.label,
                                                    fontWeight = if (model == state.houseModel) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (model == state.houseModel) SolarEmeraldDark else InkPrimary
                                                )
                                                Text(
                                                    text = model.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                        },
                                        onClick = {
                                            showHouseMenu = false
                                            onSelectHouseModel(model)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Bottom triad metrics: Home / Grid / Autonomy
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetricItem("Hogar", "%.2f".format(estimatedHomeKw), "kW", ConsumptionAmberDark)
                        HeroMetricItem(
                            "Inversor",
                            "%.1f".format(system.inverterWatts / 1000.0),
                            "kW",
                            InkPrimary
                        )
                        HeroMetricItem("Autonomía", autonomyText, "", BatteryBlue)
                    }
                }
            }

            // Quick Action Pills (Calculator / Quoter / Guides)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionPill(
                        icon = Icons.Rounded.Calculate,
                        label = "Autonomía",
                        tint = SolarEmeraldDark,
                        bg = SolarEmeraldSoft,
                        onClick = onOpenCalculator,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_calc_button")
                    )
                    QuickActionPill(
                        icon = Icons.Rounded.RequestQuote,
                        label = "Cotizador",
                        tint = BatteryBlue,
                        bg = BatteryBlueSoft,
                        onClick = onOpenQuoter,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_quoter_button")
                    )
                    QuickActionPill(
                        icon = Icons.Rounded.MenuBook,
                        label = "Guías",
                        tint = ConsumptionAmberDark,
                        bg = ConsumptionAmberSoft,
                        onClick = onOpenGuides,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_guides_button")
                    )
                }
            }

            // Social Contributions & Savings Card (faithful to reference middle card)
            item {
                Spacer(Modifier.height(8.dp))
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("contributions_card"),
                    onClick = onOpenAnalysis
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ahorro y Contribuciones",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = state.currency.format(totalSavingsUsd),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SolarEmeraldDark
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ContributionItem(
                            icon = Icons.Rounded.LocalGasStation,
                            iconTint = InkPrimary,
                            circleBg = Color(0xFFF1F5F9),
                            label = "Combustible",
                            value = "%.0f L".format(eco.fuelSavedLiters)
                        )
                        ContributionItem(
                            icon = Icons.Rounded.Co2,
                            iconTint = BatteryBlue,
                            circleBg = BatteryBlueSoft,
                            label = "CO₂ reducido",
                            value = "%.0f kg".format(eco.co2ReducedKg)
                        )
                        ContributionItem(
                            icon = Icons.Rounded.Forest,
                            iconTint = SolarEmeraldDark,
                            circleBg = SolarEmeraldSoft,
                            label = "Equiv. árboles",
                            value = "${eco.equivalentTrees.coerceAtLeast(1)} árb."
                        )
                    }
                }
            }

            // Overview Card (Production vs Home Usage + mini 7-day bar chart)
            item {
                Spacer(Modifier.height(12.dp))
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("overview_card"),
                    onClick = onOpenAnalysis
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Resumen diario",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Ver análisis completo",
                            tint = InkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "%.1f".format(latestLog?.generatedKwh ?: (analysis?.expectedDailyGenerationKwh ?: 0.0)),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "kWh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "Producción",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarEmeraldDark
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "%.1f".format(latestLog?.consumedKwh ?: (analysis?.dailyTotalKwh ?: 0.0)),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = "kWh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "Consumo hogar",
                                style = MaterialTheme.typography.labelSmall,
                                color = ConsumptionAmberDark
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    MiniDualBarChart(
                        logs = state.energyLogs.take(7).reversed(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                    )
                }
            }

            // My Solar System Specifications Card ("Tu instalación")
            item {
                Spacer(Modifier.height(12.dp))
                SolarCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("installation_summary_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tu instalación",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Row {
                            TextButton(onClick = { onEditSystem(system) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Editar")
                            }
                        }
                    }

                    SpecRow(
                        label = "Inversor",
                        value = "${system.inverterBrand} ${system.inverterModel} · ${"%.1f".format(system.inverterWatts / 1000.0)} kW"
                    )
                    SpecRow(
                        label = "Batería",
                        value = "${system.batteryType} ${system.batteryVoltage} V ${system.batteryAh.toInt()} Ah (${"%.1f".format(system.nominalBatteryKwh)} kWh)"
                    )
                    SpecRow(
                        label = "Paneles",
                        value = "${system.panelCount} × ${system.panelWatts} W"
                    )
                    SpecRow(
                        label = "Potencia solar",
                        value = "${system.totalPanelWatts} W · Eficiencia ${(system.inverterEfficiency * 100).toInt()}%"
                    )

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        onClick = onOpenBatteryDetail,
                        shape = RoundedCornerShape(12.dp),
                        color = BatteryBlueSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = BatteryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Detalle y reserva de batería",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = BatteryBlue
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = BatteryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricItem(label: String, value: String, unit: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            if (unit.isNotEmpty()) {
                Spacer(Modifier.width(2.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(26.dp),
                shape = CircleShape,
                color = bg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = InkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ContributionItem(
    icon: ImageVector,
    iconTint: Color,
    circleBg: Color,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = circleBg
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = InkPrimary
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
private fun EnergyFlowPulseOverlay(
    houseModel: HouseModel,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "energy_flow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_phase"
    )
    Canvas(modifier = modifier) {
        val (solarPos, inverterPos, batteryPos) = when (houseModel) {
            HouseModel.MODERN -> Triple(
                Offset(size.width * 0.48f, size.height * 0.36f),
                Offset(size.width * 0.62f, size.height * 0.56f),
                Offset(size.width * 0.62f, size.height * 0.67f)
            )
            HouseModel.COLONIAL -> Triple(
                Offset(size.width * 0.60f, size.height * 0.34f),
                Offset(size.width * 0.77f, size.height * 0.53f),
                Offset(size.width * 0.87f, size.height * 0.61f)
            )
            HouseModel.BUSINESS -> Triple(
                Offset(size.width * 0.66f, size.height * 0.30f),
                Offset(size.width * 0.75f, size.height * 0.50f),
                Offset(size.width * 0.87f, size.height * 0.56f)
            )
        }

        val p1 = Offset(
            x = solarPos.x + (inverterPos.x - solarPos.x) * phase,
            y = solarPos.y + (inverterPos.y - solarPos.y) * phase
        )
        drawLine(
            color = SolarEmerald.copy(alpha = 0.28f),
            start = solarPos,
            end = inverterPos,
            strokeWidth = 3f
        )
        drawCircle(
            color = SolarEmerald.copy(alpha = 0.85f),
            radius = 5.5f,
            center = p1
        )
        val p2 = Offset(
            x = inverterPos.x + (batteryPos.x - inverterPos.x) * phase,
            y = inverterPos.y + (batteryPos.y - inverterPos.y) * phase
        )
        drawLine(
            color = BatteryBlue.copy(alpha = 0.25f),
            start = inverterPos,
            end = batteryPos,
            strokeWidth = 2.5f
        )
        drawCircle(
            color = BatteryBlue.copy(alpha = 0.78f),
            radius = 4.5f,
            center = p2
        )
    }
}

@Composable
fun MiniDualBarChart(
    logs: List<com.example.data.local.EnergyLogEntity>,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Registra tu primera lectura diaria",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }
        return
    }
    val maxVal = logs.maxOf { maxOf(it.generatedKwh, it.consumedKwh) }.coerceAtLeast(1.0)
    val baselineColor = HairlineBorder
    Canvas(modifier = modifier) {
        val groupWidth = size.width / logs.size
        val barWidth = (groupWidth * 0.28f).coerceIn(6f, 20f)
        val gap = 4f
        val baseline = size.height - 4f

        // Subtle baseline
        drawLine(
            color = baselineColor,
            start = Offset(0f, baseline),
            end = Offset(size.width, baseline),
            strokeWidth = 2f
        )

        logs.forEachIndexed { index, log ->
            val centerX = index * groupWidth + groupWidth / 2f
            val genH = ((log.generatedKwh / maxVal) * (baseline - 6f)).toFloat().coerceAtLeast(4f)
            val consH = ((log.consumedKwh / maxVal) * (baseline - 6f)).toFloat().coerceAtLeast(4f)

            drawRoundRect(
                color = SolarEmerald,
                topLeft = Offset(centerX - barWidth - gap / 2f, baseline - genH),
                size = Size(barWidth, genH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = ConsumptionAmber,
                topLeft = Offset(centerX + gap / 2f, baseline - consH),
                size = Size(barWidth, consH),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}
