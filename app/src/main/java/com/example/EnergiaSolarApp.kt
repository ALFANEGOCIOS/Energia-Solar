package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.SeedData
import com.example.data.local.SolarRepository
import com.example.data.remote.SupabaseCatalogRepository
import com.example.data.remote.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: AppDatabase = AppDatabase.getInstance(application)
    val solarRepository: SolarRepository = SolarRepository(database)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(application)
    val weatherRepository: WeatherRepository = WeatherRepository()
    val supabaseCatalogRepository: SupabaseCatalogRepository = SupabaseCatalogRepository()
}

class EnergiaSolarApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            SeedData.populateIfEmpty(container.database)
        }
    }
}
