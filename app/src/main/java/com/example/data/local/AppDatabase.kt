package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
    entities = [
        SolarSystemEntity::class,
        ApplianceEntity::class,
        EnergyLogEntity::class,
        MarketplaceListingEntity::class,
        ReviewEntity::class,
        SavedQuoteEntity::class,
        QuoteRequestEntity::class,
        SolarAlertEntity::class,
        MaintenanceLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun solarSystemDao(): SolarSystemDao
    abstract fun applianceDao(): ApplianceDao
    abstract fun energyLogDao(): EnergyLogDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun quoteDao(): QuoteDao
    abstract fun alertDao(): AlertDao
    abstract fun maintenanceDao(): MaintenanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "energia_solar_cuba.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    suspend fun populateIfEmpty(db: AppDatabase) = withContext(Dispatchers.IO) {
        db.alertDao().deleteSeededTestAlerts()
        if (db.solarSystemDao().count() == 0) {
            // Fresh install setup handled by OnboardingWizard; keep fallback only if bypassed
            val systemId = db.solarSystemDao().insert(
                SolarSystemEntity(
                    name = "Mi Casa",
                    province = "La Habana",
                    municipality = "Playa",
                    installationType = "Híbrido",
                    inverterBrand = "Growatt",
                    inverterModel = "SPF 3500 ES",
                    inverterWatts = 3500,
                    inverterEfficiency = 0.92,
                    batteryType = "LiFePO4",
                    batteryVoltage = 48,
                    batteryAh = 100.0,
                    batteryDod = 0.85,
                    batterySocPercent = 83,
                    reserveMinSoc = 20,
                    operationMode = "Respaldo",
                    panelCount = 4,
                    panelWatts = 550,
                    lossFactor = 0.12,
                    lastMaintenanceDate = "2026-11-02",
                    isActive = true
                )
            )

            db.applianceDao().insertAll(
                listOf(
                    ApplianceEntity(systemId = systemId, name = "Refrigerador", watts = 150, surgeMultiplier = 3.0, quantity = 1, dayHours = 6.0, nightHours = 6.0, iconKey = "fridge"),
                    ApplianceEntity(systemId = systemId, name = "Televisor LED", watts = 60, surgeMultiplier = 1.0, quantity = 1, dayHours = 2.0, nightHours = 3.0, iconKey = "tv"),
                    ApplianceEntity(systemId = systemId, name = "Ventilador", watts = 50, surgeMultiplier = 1.5, quantity = 2, dayHours = 3.0, nightHours = 7.0, iconKey = "fan"),
                    ApplianceEntity(systemId = systemId, name = "Bombillos LED", watts = 10, surgeMultiplier = 1.0, quantity = 6, dayHours = 0.5, nightHours = 5.0, iconKey = "bulb"),
                    ApplianceEntity(systemId = systemId, name = "Laptop", watts = 65, surgeMultiplier = 1.0, quantity = 1, dayHours = 4.0, nightHours = 2.0, iconKey = "laptop"),
                    ApplianceEntity(systemId = systemId, name = "Router WiFi", watts = 12, surgeMultiplier = 1.0, quantity = 1, dayHours = 12.0, nightHours = 12.0, iconKey = "router")
                )
            )

            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val pattern = listOf(
                Triple(9.8, 7.1, 3.6),
                Triple(10.4, 7.4, 3.9),
                Triple(8.2, 6.8, 2.7),
                Triple(9.5, 7.6, 3.1),
                Triple(6.9, 6.5, 2.1),
                Triple(10.8, 7.9, 4.0),
                Triple(10.1, 7.2, 3.7),
                Triple(9.3, 6.9, 3.4),
                Triple(7.8, 7.5, 2.3),
                Triple(10.5, 7.3, 3.9),
                Triple(9.9, 7.0, 3.5),
                Triple(8.7, 6.4, 3.0),
                Triple(10.2, 7.8, 3.8),
                Triple(9.6, 6.9, 3.5)
            )
            val logs = pattern.mapIndexed { idx, (gen, cons, toBat) ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -idx)
                EnergyLogEntity(
                    systemId = systemId,
                    dateIso = fmt.format(cal.time),
                    generatedKwh = gen,
                    consumedKwh = cons,
                    toBatteryKwh = toBat,
                    fromBatteryKwh = (cons * 0.42).let { Math.round(it * 10.0) / 10.0 },
                    minSoc = if (idx % 4 == 0) 28 else 42,
                    maxSoc = if (gen > 9.5) 100 else 91
                )
            }
            db.energyLogDao().insertAll(logs)
        }

        if (db.marketplaceDao().count() == 0) {
            val listings = listOf(
                MarketplaceListingEntity(
                    title = "Kit Solar Híbrido 3.5 kW + LiFePO4 48V 100Ah",
                    category = "Kits completos",
                    priceUsd = 3450.0,
                    province = "La Habana",
                    municipality = "Playa",
                    description = "Incluye inversor híbrido 3.5 kW onda pura, batería LiFePO4 4.8 kWh con BMS, 4 paneles monocristalinos 550 W, protecciones DC/AC y cables solares.",
                    sellerName = "SolCaribe Energía",
                    whatsappPhone = "+5352001122",
                    sellerType = "Tienda",
                    rating = 4.9,
                    reviewCount = 12,
                    isFeatured = true,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Batería Litio LiFePO4 48V 100Ah (5.12 kWh)",
                    category = "Baterías LiFePO4",
                    priceUsd = 1480.0,
                    province = "La Habana",
                    municipality = "Plaza de la Revolución",
                    description = "Ciclo de vida superior a 6000 ciclos al 80% DoD, formato rack o pared, comunicación CAN/RS485 y garantía escrita de 2 años.",
                    sellerName = "Energía Moderna CU",
                    whatsappPhone = "+5353112244",
                    sellerType = "Tienda",
                    rating = 4.8,
                    reviewCount = 8,
                    isFeatured = true,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Instalación Residencial Certificada y Puesta en Marcha",
                    category = "Instalación",
                    priceUsd = 380.0,
                    province = "Santiago de Cuba",
                    municipality = "Santiago de Cuba",
                    description = "Montaje estructural para azotea o techo de zinc, cableado solar calibre adecuado, protecciones térmicas, aterrizaje físico y configuración de inversor.",
                    sellerName = "Ing. Carlos Méndez",
                    whatsappPhone = "+5354223355",
                    sellerType = "Instalador",
                    rating = 5.0,
                    reviewCount = 19,
                    isFeatured = true,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Inversor Híbrido 5 kW 48V MPPT 100A",
                    category = "Inversores",
                    priceUsd = 790.0,
                    province = "Villa Clara",
                    municipality = "Santa Clara",
                    description = "Onda senoidal pura, compatible con litio y AGM, ideal para refrigerador, ventiladores y aire acondicionado inverter de 12.000 BTU.",
                    sellerName = "ElectroSolar Centro",
                    whatsappPhone = "+5355334466",
                    sellerType = "Tienda",
                    rating = 4.7,
                    reviewCount = 6,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Panel Monocristalino 550W Half-Cell Tier 1",
                    category = "Paneles solares",
                    priceUsd = 215.0,
                    province = "Matanzas",
                    municipality = "Cárdenas",
                    description = "Alta eficiencia en climas cálidos, marco de aluminio anodizado resistente a salinidad y conectores MC4 originales.",
                    sellerName = "SolarVaradero",
                    whatsappPhone = "+5356445577",
                    sellerType = "Tienda",
                    rating = 4.8,
                    reviewCount = 10,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Batería AGM Ciclo Profundo 12V 200Ah",
                    category = "Baterías AGM",
                    priceUsd = 420.0,
                    province = "Camagüey",
                    municipality = "Camagüey",
                    description = "Sellada libre de mantenimiento, ideal para respaldos básicos de iluminación, ventilación y refrigerador.",
                    sellerName = "TecnoHogar Camagüey",
                    whatsappPhone = "+5357556688",
                    sellerType = "Tienda",
                    rating = 4.4,
                    reviewCount = 5
                ),
                MarketplaceListingEntity(
                    title = "Regulador Solar MPPT 60A 12/24/48V",
                    category = "Reguladores MPPT",
                    priceUsd = 165.0,
                    province = "Holguín",
                    municipality = "Holguín",
                    description = "Seguimiento rápido de máxima potencia, pantalla LCD retroiluminada y protecciones contra sobrecarga y cortocircuito.",
                    sellerName = "Luis Herrera",
                    whatsappPhone = "+5358667799",
                    sellerType = "Particular",
                    rating = 4.6,
                    reviewCount = 3
                ),
                MarketplaceListingEntity(
                    title = "Servicio de Diagnóstico y Mantenimiento Preventivo",
                    category = "Mantenimiento",
                    priceUsd = 45.0,
                    province = "La Habana",
                    municipality = "Boyeros",
                    description = "Revisión de voltajes por string, apriete de bornes, prueba de baterías, limpieza técnica de paneles y verificación de protecciones DC/AC.",
                    sellerName = "Técnicos SolarHabana",
                    whatsappPhone = "+5359778800",
                    sellerType = "Instalador",
                    rating = 4.9,
                    reviewCount = 14,
                    isVerified = true
                ),
                MarketplaceListingEntity(
                    title = "Kit Protecciones DC/AC + Cable Solar 6 mm² (20m)",
                    category = "Cables y protecciones",
                    priceUsd = 135.0,
                    province = "Cienfuegos",
                    municipality = "Cienfuegos",
                    description = "Incluye caja IP65, breaker DC 2P, descargador de sobretensión SPD, fusibles portafusibles y cable fotovoltaico UV.",
                    sellerName = "PerlaSolar",
                    whatsappPhone = "+5352889911",
                    sellerType = "Tienda",
                    rating = 4.7,
                    reviewCount = 4,
                    isVerified = true
                )
            )
            val ids = listings.map { db.marketplaceDao().insert(it) }
            if (ids.isNotEmpty()) {
                db.marketplaceDao().insertReview(
                    ReviewEntity(
                        listingId = ids[0],
                        authorName = "Yosvani R.",
                        rating = 5,
                        comment = "Excelente respuesta ante los apagones, el equipo llegó completo y muy bien protegido."
                    )
                )
                db.marketplaceDao().insertReview(
                    ReviewEntity(
                        listingId = ids[2],
                        authorName = "Marianela D.",
                        rating = 5,
                        comment = "Instalación muy limpia y profesional. Explicaron cómo cuidar la batería."
                    )
                )
            }
        }
    }
}
