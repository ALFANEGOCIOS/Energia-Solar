package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "solar_systems")
data class SolarSystemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val province: String = "La Habana",
    val municipality: String = "Playa",
    val installationType: String = "Híbrido",
    val inverterBrand: String = "Growatt",
    val inverterModel: String = "SPF 3500 ES",
    val inverterWatts: Int = 3500,
    val inverterEfficiency: Double = 0.92,
    val batteryType: String = "LiFePO4",
    val batteryVoltage: Int = 48,
    val batteryAh: Double = 100.0,
    val batteryDod: Double = 0.85,
    val batterySocPercent: Int = 83,
    val reserveMinSoc: Int = 20,
    val operationMode: String = "Respaldo",
    val panelCount: Int = 4,
    val panelWatts: Int = 550,
    val lossFactor: Double = 0.12,
    val lastMaintenanceDate: String = "2026-10-15",
    val inverterProtocol: String = "Manual",
    val inverterSurgeMultiplier: Double = 2.0,
    val isActive: Boolean = false
) {
    val totalPanelWatts: Int get() = panelCount * panelWatts
    val nominalBatteryKwh: Double get() = (batteryVoltage * batteryAh) / 1000.0
    val usableBatteryKwh: Double get() = nominalBatteryKwh * batteryDod
}

@Entity(tableName = "maintenance_logs")
data class MaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systemId: Long,
    val dateIso: String,
    val title: String,
    val category: String, // 'Limpieza paneles', 'Revisión bornes', 'Sustitución batería', 'Incidencia'
    val costUsd: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "appliances")
data class ApplianceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systemId: Long,
    val name: String,
    val watts: Int,
    val surgeMultiplier: Double = 1.0,
    val quantity: Int = 1,
    val dayHours: Double = 2.0,
    val nightHours: Double = 2.0,
    val iconKey: String = "bulb",
    val isEnabled: Boolean = true
)

@Entity(tableName = "energy_logs")
data class EnergyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systemId: Long,
    val dateIso: String,
    val generatedKwh: Double,
    val consumedKwh: Double,
    val toBatteryKwh: Double,
    val fromBatteryKwh: Double,
    val minSoc: Int = 35,
    val maxSoc: Int = 98,
    val notes: String = ""
)

@Entity(tableName = "marketplace_listings")
data class MarketplaceListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val priceUsd: Double,
    val province: String,
    val municipality: String,
    val description: String,
    val sellerName: String,
    val whatsappPhone: String,
    val sellerType: String,
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val isFeatured: Boolean = false,
    val isVerified: Boolean = false,
    val isUserOwned: Boolean = false,
    val remoteId: String? = null,
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "listing_reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listingId: Long,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val province: String,
    val tier: String,
    val budgetUsd: Double,
    val dailyConsumptionKwh: Double,
    val backupHours: Double,
    val recommendedInverterW: Int,
    val recommendedBatteryDesc: String,
    val recommendedPanelsDesc: String,
    val protectionsDesc: String,
    val estimatedTotalUsd: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quote_requests")
data class QuoteRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quoteTitle: String,
    val installerName: String,
    val installerWhatsapp: String,
    val province: String,
    val summary: String,
    val status: String = "Enviada por WhatsApp",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solar_alerts")
data class SolarAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systemId: Long,
    val title: String,
    val message: String,
    val severity: String, // INFO, WARNING, CRITICAL
    val category: String, // BATTERY, CONSUMPTION, WEATHER, MAINTENANCE
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
