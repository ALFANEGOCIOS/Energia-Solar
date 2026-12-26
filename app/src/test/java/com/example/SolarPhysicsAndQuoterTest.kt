package com.example

import com.example.data.local.ApplianceEntity
import com.example.data.local.SolarSystemEntity
import com.example.domain.QuoterEngine
import com.example.domain.SolarPhysicsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SolarPhysicsAndQuoterTest {

    @Test
    fun rechargeTime_isZeroWhenBatteryIsFull() {
        val system = SolarSystemEntity(
            name = "Test",
            batterySocPercent = 100,
            panelCount = 4,
            panelWatts = 550
        )
        val analysis = SolarPhysicsEngine.analyze(system, emptyList())
        assertEquals(0.0, analysis.rechargeHours, 0.0001)
    }

    @Test
    fun inverterMaxSurge_usesConfiguredMultiplier() {
        val system = SolarSystemEntity(
            name = "Test",
            inverterWatts = 3500,
            inverterSurgeMultiplier = 1.5
        )
        val analysis = SolarPhysicsEngine.analyze(system, emptyList())
        assertEquals(5250, analysis.inverterMaxSurgeWatts)
    }

    @Test
    fun blackoutSimulation_accountsForInverterEfficiencyAndLosses() {
        val system = SolarSystemEntity(
            name = "Test",
            inverterEfficiency = 0.90,
            lossFactor = 0.10,
            batteryVoltage = 48,
            batteryAh = 100.0,
            batteryDod = 0.85,
            batterySocPercent = 80,
            reserveMinSoc = 20
        )
        val sim = SolarPhysicsEngine.simulateBlackout(
            system = system,
            acLoadWatts = 500,
            outageHours = 4
        )
        // 2.0 kWh AC must drain MORE than 2.0 kWh DC because of conversion losses
        assertEquals(2.0, sim.acEnergyRequestedKwh, 0.001)
        assertTrue(sim.dcEnergyDrainedKwh > sim.acEnergyRequestedKwh)
        assertTrue(sim.willSurvive)
        assertTrue(sim.finalSocPercent < 40)
    }

    @Test
    fun quoterEngine_warnsWhenInverterExceedsMaxStandardAndAllowsOver16Panels() {
        val proposals = QuoterEngine.generateProposals(
            dailyConsumptionKwh = 45.0,
            peakLoadWatts = 12000,
            backupLoadWatts = 2500,
            backupHours = 8.0,
            province = "La Habana",
            budgetUsd = 20000.0
        )
        val recommended = proposals.first { it.tier == "Recomendada" }
        assertTrue(recommended.panelCount > 16)
        assertFalse(recommended.meetsInverterRequirement)
        assertFalse(recommended.meetsTechnicalRequirements)
        assertTrue(recommended.warnings.isNotEmpty())
    }
}
