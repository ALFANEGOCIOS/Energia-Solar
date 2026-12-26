package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarSystemDao {
    @Query("SELECT * FROM solar_systems ORDER BY isActive DESC, id ASC")
    fun observeAll(): Flow<List<SolarSystemEntity>>

    @Query("SELECT * FROM solar_systems WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<SolarSystemEntity?>

    @Query("SELECT COUNT(*) FROM solar_systems")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(system: SolarSystemEntity): Long

    @Update
    suspend fun update(system: SolarSystemEntity)

    @Delete
    suspend fun delete(system: SolarSystemEntity)

    @Query("UPDATE solar_systems SET isActive = 0")
    suspend fun clearActive()

    @Query("UPDATE solar_systems SET isActive = 1 WHERE id = :id")
    suspend fun setActive(id: Long)

    @Query("DELETE FROM solar_systems")
    suspend fun deleteAll()
}

@Dao
interface ApplianceDao {
    @Query("SELECT * FROM appliances WHERE systemId = :systemId ORDER BY id ASC")
    fun observeBySystem(systemId: Long): Flow<List<ApplianceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appliance: ApplianceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(appliances: List<ApplianceEntity>)

    @Update
    suspend fun update(appliance: ApplianceEntity)

    @Delete
    suspend fun delete(appliance: ApplianceEntity)

    @Query("DELETE FROM appliances WHERE systemId = :systemId")
    suspend fun deleteBySystem(systemId: Long)
}

@Dao
interface EnergyLogDao {
    @Query("SELECT * FROM energy_logs WHERE systemId = :systemId ORDER BY dateIso DESC")
    fun observeBySystem(systemId: Long): Flow<List<EnergyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: EnergyLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<EnergyLogEntity>)

    @Delete
    suspend fun delete(log: EnergyLogEntity)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_listings ORDER BY isFeatured DESC, createdAt DESC")
    fun observeAll(): Flow<List<MarketplaceListingEntity>>

    @Query("SELECT COUNT(*) FROM marketplace_listings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(listing: MarketplaceListingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<MarketplaceListingEntity>)

    @Update
    suspend fun update(listing: MarketplaceListingEntity)

    @Delete
    suspend fun delete(listing: MarketplaceListingEntity)

    @Query("DELETE FROM marketplace_listings WHERE isUserOwned = 0")
    suspend fun deleteCatalogListings()

    @androidx.room.Transaction
    suspend fun replaceRemoteCatalog(listings: List<MarketplaceListingEntity>) {
        deleteCatalogListings()
        insertAll(listings)
    }

    @Query("SELECT * FROM listing_reviews WHERE listingId = :listingId ORDER BY createdAt DESC")
    fun observeReviews(listingId: Long): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Query("SELECT AVG(rating) FROM listing_reviews WHERE listingId = :listingId")
    suspend fun averageRating(listingId: Long): Double?

    @Query("SELECT COUNT(*) FROM listing_reviews WHERE listingId = :listingId")
    suspend fun reviewCount(listingId: Long): Int

    @Query("UPDATE marketplace_listings SET rating = :rating, reviewCount = :count WHERE id = :listingId")
    suspend fun updateRating(listingId: Long, rating: Double, count: Int)
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM saved_quotes ORDER BY createdAt DESC")
    fun observeQuotes(): Flow<List<SavedQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: SavedQuoteEntity): Long

    @Delete
    suspend fun deleteQuote(quote: SavedQuoteEntity)

    @Query("SELECT * FROM quote_requests ORDER BY createdAt DESC")
    fun observeRequests(): Flow<List<QuoteRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: QuoteRequestEntity): Long
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM solar_alerts WHERE systemId = :systemId OR systemId = 0 ORDER BY createdAt DESC")
    fun observeBySystem(systemId: Long): Flow<List<SolarAlertEntity>>

    @Query("SELECT COUNT(*) FROM solar_alerts WHERE isRead = 0 AND (systemId = :systemId OR systemId = 0)")
    fun observeUnreadCount(systemId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: SolarAlertEntity): Long

    @Query("UPDATE solar_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Query("UPDATE solar_alerts SET isRead = 1")
    suspend fun markAllRead()

    @Delete
    suspend fun delete(alert: SolarAlertEntity)

    @Query("DELETE FROM solar_alerts")
    suspend fun deleteAll()

    @Query("DELETE FROM solar_alerts WHERE title IN ('Revisión de mantenimiento sugerida', 'Reserva nocturna saludable')")
    suspend fun deleteSeededTestAlerts()
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_logs WHERE systemId = :systemId ORDER BY dateIso DESC, id DESC")
    fun observeBySystem(systemId: Long): Flow<List<MaintenanceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MaintenanceLogEntity): Long

    @Delete
    suspend fun delete(log: MaintenanceLogEntity)
}
