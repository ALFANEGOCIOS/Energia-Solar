package com.example.domain

import com.example.data.CubaCatalog
import com.example.data.local.ApplianceEntity
import com.example.data.local.SolarSystemEntity
import kotlin.math.max
import kotlin.math.roundToInt

data class ConsumptionAnalysis(
    val dailyTotalKwh: Double,
    val dayConsumptionKwh: Double,
    val nightConsumptionKwh: Double,
    val simultaneousWatts: Int,
    val peakSurgeWatts: Int,
    val inverterMaxSurgeWatts: Int,
    val nominalBatteryKwh: Double,
    val usableBatteryKwh: Double,
    val currentUsableBatteryKwh: Double,
    val fullAutonomyHours: Double,
    val currentAutonomyHours: Double,
    val nightlyCoveragePercent: Int,
    val expectedDailyGenerationKwh: Double,
    val rechargeHours: Double,
    val canRunAllSimultaneously: Boolean,
    val overloadWarning: Boolean,
    val avgNightLoadWatts: Int,
    val safeComboNames: List<String>
)

enum class CompatibilityLevel {
    VIABLE, CAUTION, OVERLOAD
}

data class ApplianceCompatibilityResult(
    val level: CompatibilityLevel,
    val headline: String,
    val details: List<String>,
    val continuousLoadPercent: Int,
    val surgeLoadWatts: Int,
    val estimatedRunHoursOnBattery: Double,
    val rechargeHoursNeeded: Double
)

data class BlackoutSimulationResult(
    val acLoadWatts: Int,
    val outageHours: Int,
    val acEnergyRequestedKwh: Double,
    val dcEnergyDrainedKwh: Double,
    val usableDcBatteryKwh: Double,
    val maxHoursUntilCutoff: Double,
    val willSurvive: Boolean,
    val finalSocPercent: Int,
    val effectiveMinSocPercent: Int
)

data class EcoContributions(
    val co2ReducedKg: Double,
    val fuelSavedLiters: Double,
    val equivalentTrees: Int
)

object SolarPhysicsEngine {

    fun formatDurationHours(hours: Double): String {
        if (!hours.isFinite() || hours <= 0.0) return "0h 00min"
        val capped = hours.coerceAtMost(99.9)
        val totalMinutes = (capped * 60).roundToInt()
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return "${h}h ${m.toString().padStart(2, '0')}min"
    }

    fun formatRechargeHours(hours: Double, socPercent: Int, panelWatts: Int): String = when {
        socPercent >= 100 -> "Completa"
        panelWatts <= 0 -> "Sin paneles"
        hours < 0.0 || !hours.isFinite() -> "Sin excedente"
        else -> formatDurationHours(hours)
    }

    fun analyze(
        system: SolarSystemEntity,
        appliances: List<ApplianceEntity>,
        effectivePsh: Double? = null
    ): ConsumptionAnalysis {
        val active = appliances.filter { it.isEnabled && it.quantity > 0 && it.watts > 0 }
        val psh = effectivePsh ?: CubaCatalog.provinceByName(system.province).avgPsh
        val eff = system.inverterEfficiency.coerceIn(0.75, 0.98)
        val loss = system.lossFactor.coerceIn(0.05, 0.30)
        val dod = system.batteryDod.coerceIn(0.30, 0.95)
        val dischargePathFactor = eff * (1.0 - loss * 0.4)

        val dayWh = active.sumOf { it.watts * it.quantity * it.dayHours }
        val nightWh = active.sumOf { it.watts * it.quantity * it.nightHours }
        val totalAcDailyKwh = (dayWh + nightWh) / 1000.0
        val dayKwh = dayWh / 1000.0
        val nightKwh = nightWh / 1000.0

        val simultaneousW = active.sumOf { it.watts * it.quantity }
        val highestSurgeDelta = active.maxOfOrNull {
            val extra = (it.surgeMultiplier - 1.0).coerceAtLeast(0.0)
            (it.watts * extra).roundToInt()
        } ?: 0
        val peakSurgeW = simultaneousW + highestSurgeDelta
        val surgeMultiplier = system.inverterSurgeMultiplier.coerceIn(1.0, 3.5)
        val inverterMaxSurgeW = (system.inverterWatts * surgeMultiplier).roundToInt()

        val nominalKwh = (system.batteryVoltage * system.batteryAh) / 1000.0
        val effectiveMinSoc = max(system.reserveMinSoc.toDouble(), (1.0 - dod) * 100.0).coerceIn(0.0, 95.0)
        val fullUsableFraction = ((100.0 - effectiveMinSoc) / 100.0).coerceIn(0.0, 1.0)
        val currentFractionAboveLimit = ((system.batterySocPercent - effectiveMinSoc) / 100.0).coerceAtLeast(0.0)

        val usableKwh = nominalKwh * fullUsableFraction * dischargePathFactor
        val currentUsableKwh = (nominalKwh * currentFractionAboveLimit * dischargePathFactor).coerceAtLeast(0.0)

        // Weighted night load across real active night window
        val nightWindowHours = max(active.maxOfOrNull { it.nightHours } ?: 8.0, 6.0)
        val avgNightLoadW = if (nightWh > 0) (nightWh / nightWindowHours).roundToInt().coerceAtLeast(40) else 150

        val fullAutonomyH = if (avgNightLoadW > 0) (usableKwh * 1000.0) / avgNightLoadW else 0.0
        val currentAutonomyH = if (avgNightLoadW > 0) (currentUsableKwh * 1000.0) / avgNightLoadW else 0.0

        val nightlyNeedDcKwh = if (dischargePathFactor > 0) nightKwh / dischargePathFactor else nightKwh
        val usableDcKwh = nominalKwh * fullUsableFraction
        val nightlyCoverage = if (nightlyNeedDcKwh <= 0.01) 100
        else ((usableDcKwh / nightlyNeedDcKwh) * 100.0).roundToInt().coerceIn(0, 100)

        // Daily solar generation including temperature, dust, wiring, and MPPT losses
        val deratedPanelKw = (system.totalPanelWatts / 1000.0) * (1.0 - loss)
        val expectedGenKwh = (deratedPanelKw * psh).coerceAtLeast(0.0)

        // Real DC energy still missing to reach 100% SoC (no artificial 50% floor)
        val missingSocFraction = ((100 - system.batterySocPercent).coerceIn(0, 100)) / 100.0
        val chargeEfficiency = if (system.batteryType.contains("LiFePO4", ignoreCase = true)) 0.95 else 0.88
        val dcEnergyToReplenish = (nominalKwh * missingSocFraction) / chargeEfficiency

        val avgDaySolarKw = if (psh > 0) expectedGenKwh / psh else 0.0
        val avgDayLoadDcKw = (dayKwh / max(psh, 4.0)) / eff
        val netChargeKw = avgDaySolarKw - avgDayLoadDcKw

        val rechargeH = when {
            missingSocFraction <= 0.0 -> 0.0
            system.totalPanelWatts <= 0 -> -1.0
            netChargeKw <= 0.01 -> -1.0
            else -> (dcEnergyToReplenish / netChargeKw).coerceAtMost(48.0)
        }

        // Build list of appliances that safely fit together under 80% of inverter capacity
        val budgetWatts = (system.inverterWatts * 0.80).roundToInt()
        var running = 0
        val safeNames = mutableListOf<String>()
        for (a in active.sortedBy { it.watts * it.quantity }) {
            val w = a.watts * a.quantity
            if (running + w <= budgetWatts) {
                running += w
                safeNames.add(if (a.quantity > 1) "${a.quantity}× ${a.name}" else a.name)
            }
        }

        return ConsumptionAnalysis(
            dailyTotalKwh = totalAcDailyKwh,
            dayConsumptionKwh = dayKwh,
            nightConsumptionKwh = nightKwh,
            simultaneousWatts = simultaneousW,
            peakSurgeWatts = peakSurgeW,
            inverterMaxSurgeWatts = inverterMaxSurgeW,
            nominalBatteryKwh = nominalKwh,
            usableBatteryKwh = usableKwh,
            currentUsableBatteryKwh = currentUsableKwh,
            fullAutonomyHours = fullAutonomyH,
            currentAutonomyHours = currentAutonomyH,
            nightlyCoveragePercent = nightlyCoverage,
            expectedDailyGenerationKwh = expectedGenKwh,
            rechargeHours = rechargeH,
            canRunAllSimultaneously = simultaneousW <= system.inverterWatts,
            overloadWarning = simultaneousW > system.inverterWatts || peakSurgeW > inverterMaxSurgeW,
            avgNightLoadWatts = avgNightLoadW,
            safeComboNames = safeNames
        )
    }

    fun simulateBlackout(
        system: SolarSystemEntity,
        acLoadWatts: Int,
        outageHours: Int
    ): BlackoutSimulationResult {
        val safeWatts = acLoadWatts.coerceAtLeast(10)
        val safeHours = outageHours.coerceAtLeast(1)
        val eff = system.inverterEfficiency.coerceIn(0.75, 0.98)
        val loss = system.lossFactor.coerceIn(0.05, 0.30)
        val dod = system.batteryDod.coerceIn(0.30, 0.95)
        val dischargePathFactor = eff * (1.0 - loss * 0.4)

        val nominalKwh = ((system.batteryVoltage * system.batteryAh) / 1000.0).coerceAtLeast(0.1)
        val effectiveMinSoc = max(system.reserveMinSoc.toDouble(), (1.0 - dod) * 100.0).coerceIn(0.0, 95.0)
        val usableDcKwh = nominalKwh * ((system.batterySocPercent - effectiveMinSoc).coerceAtLeast(0.0) / 100.0)

        val acEnergyRequestedKwh = (safeWatts * safeHours) / 1000.0
        val dcEnergyDrainedKwh = acEnergyRequestedKwh / dischargePathFactor
        val maxHoursUntilCutoff = (usableDcKwh * dischargePathFactor * 1000.0) / safeWatts
        val willSurvive = dcEnergyDrainedKwh <= usableDcKwh

        val finalSoc = (system.batterySocPercent - (dcEnergyDrainedKwh / nominalKwh) * 100.0)
            .coerceIn(effectiveMinSoc, 100.0)
            .roundToInt()

        return BlackoutSimulationResult(
            acLoadWatts = safeWatts,
            outageHours = safeHours,
            acEnergyRequestedKwh = acEnergyRequestedKwh,
            dcEnergyDrainedKwh = dcEnergyDrainedKwh,
            usableDcBatteryKwh = usableDcKwh,
            maxHoursUntilCutoff = maxHoursUntilCutoff,
            willSurvive = willSurvive,
            finalSocPercent = finalSoc,
            effectiveMinSocPercent = effectiveMinSoc.roundToInt()
        )
    }

    fun evaluateApplianceCompatibility(
        system: SolarSystemEntity,
        baseSimultaneousWatts: Int,
        deviceName: String,
        deviceWatts: Int,
        surgeMultiplier: Double,
        hoursPerDay: Double
    ): ApplianceCompatibilityResult {
        val eff = system.inverterEfficiency.coerceIn(0.75, 0.98)
        val loss = system.lossFactor.coerceIn(0.05, 0.30)
        val dod = system.batteryDod.coerceIn(0.30, 0.95)
        val dischargePathFactor = eff * (1.0 - loss * 0.4)
        val psh = CubaCatalog.provinceByName(system.province).avgPsh

        val totalContinuous = baseSimultaneousWatts + deviceWatts
        val continuousPercent = if (system.inverterWatts > 0) {
            ((totalContinuous.toDouble() / system.inverterWatts) * 100.0).roundToInt()
        } else 999
        val surgeW = baseSimultaneousWatts + (deviceWatts * surgeMultiplier).roundToInt()
        val invSurgeMult = system.inverterSurgeMultiplier.coerceIn(1.0, 3.5)
        val inverterPeakW = (system.inverterWatts * invSurgeMult).roundToInt()

        val effectiveMinSoc = max(system.reserveMinSoc.toDouble(), (1.0 - dod) * 100.0).coerceIn(0.0, 95.0)
        val fullUsableFraction = ((100.0 - effectiveMinSoc) / 100.0).coerceIn(0.0, 1.0)
        val usableBatteryWh = system.batteryVoltage * system.batteryAh * fullUsableFraction * dischargePathFactor
        val runHoursBattery = if (deviceWatts > 0) usableBatteryWh / deviceWatts else 0.0

        val neededDailyKwh = (deviceWatts * hoursPerDay) / 1000.0 / dischargePathFactor
        val effectivePanelKw = (system.totalPanelWatts / 1000.0) * (1.0 - loss)
        val dailyGenKwh = effectivePanelKw * psh
        val rechargeHours = if (effectivePanelKw > 0.05) neededDailyKwh / effectivePanelKw else 0.0

        val details = mutableListOf<String>()
        details.add("Potencia continua estimada con tu base actual: ${totalContinuous} W (${continuousPercent}% del inversor de ${system.inverterWatts} W).")
        details.add("Pico de arranque estimado: ${surgeW} W vs. límite del inversor ${inverterPeakW} W (${"%.1f".format(invSurgeMult)}×).")
        details.add("En batería ${system.batteryType} (${system.batteryVoltage} V ${system.batteryAh.roundToInt()} Ah) duraría aprox. ${formatDurationHours(runHoursBattery)} por sí solo.")
        details.add("Para usar ${"%.1f".format(hoursPerDay)} h/día necesita ~${"%.2f".format(neededDailyKwh)} kWh DC (tus paneles producen ~${"%.2f".format(dailyGenKwh)} kWh/día).")

        val level = when {
            deviceWatts > system.inverterWatts || totalContinuous > system.inverterWatts || surgeW > inverterPeakW ->
                CompatibilityLevel.OVERLOAD
            continuousPercent >= 75 || neededDailyKwh > dailyGenKwh * 0.70 || runHoursBattery < hoursPerDay ->
                CompatibilityLevel.CAUTION
            else -> CompatibilityLevel.VIABLE
        }

        val headline = when (level) {
            CompatibilityLevel.VIABLE -> "Sí puedes conectar $deviceName"
            CompatibilityLevel.CAUTION -> "Viable con precaución: administra otras cargas"
            CompatibilityLevel.OVERLOAD -> "Riesgo de sobrecarga: no recomendado en este inversor"
        }

        return ApplianceCompatibilityResult(
            level = level,
            headline = headline,
            details = details,
            continuousLoadPercent = continuousPercent,
            surgeLoadWatts = surgeW,
            estimatedRunHoursOnBattery = runHoursBattery,
            rechargeHoursNeeded = rechargeHours
        )
    }

    fun ecoContributions(totalGeneratedKwh: Double): EcoContributions {
        val safeKwh = totalGeneratedKwh.coerceAtLeast(0.0)
        val co2Kg = safeKwh * 0.68
        val fuelLiters = safeKwh * 0.27
        val trees = (co2Kg / 21.0).roundToInt()
        return EcoContributions(
            co2ReducedKg = co2Kg,
            fuelSavedLiters = fuelLiters,
            equivalentTrees = trees
        )
    }
}
