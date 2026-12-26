package com.example.domain

import com.example.data.CubaCatalog
import kotlin.math.ceil

data class QuoterPricingConfig(
    val lithiumPerKwhUsd: Double = 290.0,
    val agmPerKwhUsd: Double = 175.0,
    val panel550wUsd: Double = 215.0,
    val baseProtectionsUsd: Double = 180.0,
    val installPerPanelUsd: Double = 45.0
)

data class QuoteProposal(
    val tier: String,
    val subtitle: String,
    val inverterWatts: Int,
    val requiredInverterWatts: Int,
    val batteryType: String,
    val batteryVoltage: Int,
    val batteryAh: Int,
    val batteryDesc: String,
    val panelCount: Int,
    val panelWatts: Int,
    val panelsDesc: String,
    val protectionsDesc: String,
    val estimatedTotalUsd: Double,
    val withinBudget: Boolean,
    val meetsInverterRequirement: Boolean,
    val meetsGenerationRequirement: Boolean,
    val warnings: List<String>,
    val estimatedDailyGenKwh: Double,
    val estimatedBackupHours: Double
) {
    val meetsTechnicalRequirements: Boolean
        get() = meetsInverterRequirement && meetsGenerationRequirement
}

object QuoterEngine {
    private val standardInverters = listOf(1500, 3000, 3500, 5000, 6000, 8000, 10000)

    fun generateProposals(
        dailyConsumptionKwh: Double,
        peakLoadWatts: Int,
        backupLoadWatts: Int,
        backupHours: Double,
        province: String,
        budgetUsd: Double,
        pricing: QuoterPricingConfig = QuoterPricingConfig()
    ): List<QuoteProposal> {
        val psh = CubaCatalog.provinceByName(province).avgPsh
        val eff = 0.92
        val loss = 0.14
        val dischargePathFactor = eff * (1.0 - loss * 0.4)
        val safeBackupLoadW = backupLoadWatts.coerceAtLeast(150).toDouble()

        fun buildTier(
            tier: String,
            subtitle: String,
            sizeFactor: Double,
            useLithium: Boolean
        ): QuoteProposal {
            val requiredInvW = ceil(peakLoadWatts * 1.25 * sizeFactor).toInt().coerceAtLeast(1500)
            val inverterW = standardInverters.firstOrNull { it >= requiredInvW } ?: standardInverters.last()
            val meetsInverter = inverterW >= requiredInvW

            val voltage = when {
                inverterW <= 1500 -> 12
                inverterW <= 3000 -> 24
                else -> 48
            }

            val dod = if (useLithium) 0.85 else 0.50
            val requiredBatteryWh = ((safeBackupLoadW * backupHours * sizeFactor) / (dod * dischargePathFactor))
                .coerceAtLeast(1200.0)
            val rawAh = requiredBatteryWh / voltage
            val ahStep = if (useLithium) 100 else 150
            val batteryAh = (ceil(rawAh / ahStep) * ahStep).toInt().coerceAtLeast(100)
            val batteryType = if (useLithium) "LiFePO4" else "AGM"
            val nominalKwh = (voltage * batteryAh) / 1000.0

            val panelW = 550
            val requiredDcKwh = (dailyConsumptionKwh / eff) * sizeFactor
            val kwhPerPanel = (panelW / 1000.0) * psh * (1.0 - loss)
            val panelCount = ceil(requiredDcKwh / kwhPerPanel)
                .toInt()
                .coerceIn(2, 64)

            val inverterCost = when {
                inverterW <= 1500 -> 340.0
                inverterW <= 3000 -> 520.0
                inverterW <= 3500 -> 620.0
                inverterW <= 5000 -> 820.0
                inverterW <= 6000 -> 980.0
                inverterW <= 8000 -> 1180.0
                else -> 1350.0
            }
            val batteryCost = if (useLithium) nominalKwh * pricing.lithiumPerKwhUsd else nominalKwh * pricing.agmPerKwhUsd
            val panelsCost = panelCount * pricing.panel550wUsd
            val protectionsAndInstall = pricing.baseProtectionsUsd + panelCount * pricing.installPerPanelUsd
            val totalUsd = inverterCost + batteryCost + panelsCost + protectionsAndInstall

            val dailyGen = panelCount * kwhPerPanel
            val estBackup = (nominalKwh * 1000.0 * dod * dischargePathFactor) / safeBackupLoadW
            val meetsGeneration = dailyGen >= (dailyConsumptionKwh / eff) * 0.95

            val warnings = mutableListOf<String>()
            if (!meetsInverter) {
                warnings.add(
                    "Demanda pico ($requiredInvW W con margen) supera el inversor estándar máximo de 10 kW; requiere inversores en paralelo o equipo de mayor potencia."
                )
            }
            if (!meetsGeneration) {
                warnings.add(
                    "La generación estimada (${"%.1f".format(dailyGen)} kWh/día) puede no cubrir el consumo diario total (${"%.1f".format(dailyConsumptionKwh)} kWh AC + pérdidas)."
                )
            }
            if (panelCount > 16) {
                warnings.add(
                    "Arreglo de $panelCount paneles requiere múltiples strings / reguladores MPPT y tablero de protecciones ampliado."
                )
            }

            return QuoteProposal(
                tier = tier,
                subtitle = subtitle,
                inverterWatts = inverterW,
                requiredInverterWatts = requiredInvW,
                batteryType = batteryType,
                batteryVoltage = voltage,
                batteryAh = batteryAh,
                batteryDesc = "$batteryType $voltage V $batteryAh Ah (${"%.1f".format(nominalKwh)} kWh)",
                panelCount = panelCount,
                panelWatts = panelW,
                panelsDesc = "$panelCount × $panelW W (${panelCount * panelW} W total)",
                protectionsDesc = "Caja DC/AC IP65, breaker térmico, supresor SPD, cable solar 6 mm² y aterrizaje",
                estimatedTotalUsd = totalUsd,
                withinBudget = totalUsd <= budgetUsd * 1.05,
                meetsInverterRequirement = meetsInverter,
                meetsGenerationRequirement = meetsGeneration,
                warnings = warnings,
                estimatedDailyGenKwh = dailyGen,
                estimatedBackupHours = estBackup
            )
        }

        return listOf(
            buildTier("Básica", "Respaldo económico para cargas esenciales", 0.85, useLithium = false),
            buildTier("Recomendada", "Balance ideal vida útil y autonomía en LiFePO4", 1.0, useLithium = true),
            buildTier("Óptima", "Holgura para crecimiento futuro y días nublados", 1.30, useLithium = true)
        )
    }
}
