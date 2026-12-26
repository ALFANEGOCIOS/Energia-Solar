package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class SolarRepository(private val db: AppDatabase) {
    private val systemDao = db.solarSystemDao()
    private val applianceDao = db.applianceDao()
    private val energyLogDao = db.energyLogDao()
    private val marketplaceDao = db.marketplaceDao()
    private val quoteDao = db.quoteDao()
    private val alertDao = db.alertDao()

    fun observeSystems(): Flow<List<SolarSystemEntity>> = systemDao.observeAll()
    fun observeActiveSystem(): Flow<SolarSystemEntity?> = systemDao.observeActive()

    suspend fun saveSystem(system: SolarSystemEntity, makeActive: Boolean = false): Long {
        if (makeActive) systemDao.clearActive()
        val id = if (system.id == 0L) {
            systemDao.insert(system.copy(isActive = makeActive || system.isActive))
        } else {
            systemDao.update(system.copy(isActive = makeActive || system.isActive))
            system.id
        }
        if (makeActive) systemDao.setActive(id)
        return id
    }

    suspend fun selectActiveSystem(id: Long) {
        systemDao.clearActive()
        systemDao.setActive(id)
    }

    suspend fun deleteSystem(system: SolarSystemEntity) {
        systemDao.delete(system)
        val remaining = systemDao.observeAll().first()
        if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            systemDao.setActive(remaining.first().id)
        }
    }

    suspend fun applyOnboardingSetup(
        system: SolarSystemEntity,
        appliances: List<ApplianceEntity>,
        replaceExisting: Boolean
    ): Long {
        if (replaceExisting) {
            systemDao.observeAll().first().forEach { existing ->
                applianceDao.deleteBySystem(existing.id)
            }
            systemDao.deleteAll()
            alertDao.deleteAll()
        } else {
            systemDao.clearActive()
        }
        val newSystemId = systemDao.insert(system.copy(id = 0L, isActive = true))
        if (appliances.isNotEmpty()) {
            applianceDao.insertAll(appliances.map { it.copy(id = 0L, systemId = newSystemId) })
        }
        return newSystemId
    }

    fun observeAppliances(systemId: Long): Flow<List<ApplianceEntity>> =
        applianceDao.observeBySystem(systemId)

    suspend fun saveAppliance(appliance: ApplianceEntity): Long =
        if (appliance.id == 0L) applianceDao.insert(appliance)
        else { applianceDao.update(appliance); appliance.id }

    suspend fun deleteAppliance(appliance: ApplianceEntity) = applianceDao.delete(appliance)

    fun observeEnergyLogs(systemId: Long): Flow<List<EnergyLogEntity>> =
        energyLogDao.observeBySystem(systemId)

    suspend fun addEnergyLog(log: EnergyLogEntity): Long = energyLogDao.insert(log)
    suspend fun deleteEnergyLog(log: EnergyLogEntity) = energyLogDao.delete(log)

    fun observeListings(): Flow<List<MarketplaceListingEntity>> = marketplaceDao.observeAll()
    suspend fun saveListing(listing: MarketplaceListingEntity): Long =
        if (listing.id == 0L) marketplaceDao.insert(listing)
        else { marketplaceDao.update(listing); listing.id }

    suspend fun deleteListing(listing: MarketplaceListingEntity) = marketplaceDao.delete(listing)

    suspend fun replaceRemoteCatalog(listings: List<MarketplaceListingEntity>) =
        marketplaceDao.replaceRemoteCatalog(listings)

    fun observeReviews(listingId: Long): Flow<List<ReviewEntity>> = marketplaceDao.observeReviews(listingId)

    suspend fun addReview(review: ReviewEntity) {
        marketplaceDao.insertReview(review)
        val avg = marketplaceDao.averageRating(review.listingId) ?: review.rating.toDouble()
        val count = marketplaceDao.reviewCount(review.listingId)
        marketplaceDao.updateRating(review.listingId, Math.round(avg * 10.0) / 10.0, count)
    }

    fun observeQuotes(): Flow<List<SavedQuoteEntity>> = quoteDao.observeQuotes()
    suspend fun saveQuote(quote: SavedQuoteEntity): Long = quoteDao.insertQuote(quote)
    suspend fun deleteQuote(quote: SavedQuoteEntity) = quoteDao.deleteQuote(quote)

    fun observeQuoteRequests(): Flow<List<QuoteRequestEntity>> = quoteDao.observeRequests()
    suspend fun saveQuoteRequest(request: QuoteRequestEntity): Long = quoteDao.insertRequest(request)

    private val maintenanceDao = db.maintenanceDao()

    fun observeMaintenanceLogs(systemId: Long): Flow<List<MaintenanceLogEntity>> =
        maintenanceDao.observeBySystem(systemId)

    suspend fun addMaintenanceLog(log: MaintenanceLogEntity): Long = maintenanceDao.insert(log)
    suspend fun deleteMaintenanceLog(log: MaintenanceLogEntity) = maintenanceDao.delete(log)

    fun observeAlerts(systemId: Long): Flow<List<SolarAlertEntity>> = alertDao.observeBySystem(systemId)
    fun observeUnreadAlertCount(systemId: Long): Flow<Int> = alertDao.observeUnreadCount(systemId)
    suspend fun addAlert(alert: SolarAlertEntity): Long = alertDao.insert(alert)
    suspend fun markAlertRead(id: Long) = alertDao.markRead(id)
    suspend fun markAllAlertsRead() = alertDao.markAllRead()
    suspend fun deleteAlert(alert: SolarAlertEntity) = alertDao.delete(alert)

    suspend fun exportBackupText(): String {
        val systems = systemDao.observeAll().first()
        val quotes = quoteDao.observeQuotes().first()
        val root = JSONObject()
        root.put("app", "Energía Solar Cuba")
        root.put("version", 1)

        val sysArray = JSONArray()
        systems.forEach { s ->
            val obj = JSONObject()
                .put("nombre", s.name)
                .put("provincia", s.province)
                .put("inversor", "${s.inverterBrand} ${s.inverterModel} (${s.inverterWatts} W)")
                .put("bateria", "${s.batteryType} ${s.batteryVoltage}V ${s.batteryAh}Ah")
                .put("paneles", "${s.panelCount} × ${s.panelWatts} W = ${s.totalPanelWatts} W")
                .put("socActual", s.batterySocPercent)
            sysArray.put(obj)
        }
        root.put("sistemas", sysArray)

        val quoteArray = JSONArray()
        quotes.forEach { q ->
            quoteArray.put(
                JSONObject()
                    .put("titulo", q.title)
                    .put("nivel", q.tier)
                    .put("inversorW", q.recommendedInverterW)
                    .put("bateria", q.recommendedBatteryDesc)
                    .put("paneles", q.recommendedPanelsDesc)
                    .put("totalUsd", q.estimatedTotalUsd)
            )
        }
        root.put("cotizaciones", quoteArray)
        return root.toString(2)
    }
}
