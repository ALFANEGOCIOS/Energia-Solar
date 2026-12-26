package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppCurrency
import com.example.data.CurrencySettings
import com.example.data.HouseModel
import com.example.data.local.ApplianceEntity
import com.example.data.local.EnergyLogEntity
import com.example.data.local.MarketplaceListingEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.QuoteRequestEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SavedQuoteEntity
import com.example.data.local.SolarAlertEntity
import com.example.data.local.SolarRepository
import com.example.data.local.SolarSystemEntity
import com.example.data.remote.SolarWeatherInfo
import com.example.data.remote.SupabaseCatalogRepository
import com.example.data.remote.WeatherRepository
import com.example.domain.ConsumptionAnalysis
import com.example.domain.QuoteProposal
import com.example.domain.SolarPhysicsEngine
import com.example.ui.screens.OnboardingResult
import com.example.ui.screens.WizardGoal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SolarUiState(
    val activeSystem: SolarSystemEntity? = null,
    val systems: List<SolarSystemEntity> = emptyList(),
    val appliances: List<ApplianceEntity> = emptyList(),
    val energyLogs: List<EnergyLogEntity> = emptyList(),
    val listings: List<MarketplaceListingEntity> = emptyList(),
    val savedQuotes: List<SavedQuoteEntity> = emptyList(),
    val quoteRequests: List<QuoteRequestEntity> = emptyList(),
    val alerts: List<SolarAlertEntity> = emptyList(),
    val unreadAlertCount: Int = 0,
    val analysis: ConsumptionAnalysis? = null,
    val currency: CurrencySettings = CurrencySettings(),
    val userName: String = "Propietario Solar",
    val tariffUsdPerKwh: Double = 0.18,
    val offlineGuideIds: Set<String> = emptySet(),
    val weather: SolarWeatherInfo? = null,
    val isWeatherLoading: Boolean = false,
    val houseModel: HouseModel = HouseModel.MODERN,
    val showEnergyPulse: Boolean = true,
    val isDarkTheme: Boolean = false,
    val hasCompletedOnboarding: Boolean? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class SolarViewModel(
    private val repo: SolarRepository,
    private val prefs: PreferencesRepository,
    private val weatherRepo: WeatherRepository,
    private val supabaseCatalog: SupabaseCatalogRepository
) : ViewModel() {

    private val _weather = MutableStateFlow<SolarWeatherInfo?>(null)
    private val _isWeatherLoading = MutableStateFlow(false)
    private var lastCatalogSyncMs: Long = 0L
    private var isCatalogSyncInFlight: Boolean = false
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    private val activeSystemFlow = repo.observeActiveSystem()
    private val systemsFlow = repo.observeSystems()
    private val appliancesFlow = activeSystemFlow.flatMapLatest { sys ->
        if (sys != null) repo.observeAppliances(sys.id) else flowOf(emptyList())
    }
    private val logsFlow = activeSystemFlow.flatMapLatest { sys ->
        if (sys != null) repo.observeEnergyLogs(sys.id) else flowOf(emptyList())
    }
    private val alertsFlow = activeSystemFlow.flatMapLatest { sys ->
        repo.observeAlerts(sys?.id ?: 0L)
    }
    private val unreadAlertsFlow = activeSystemFlow.flatMapLatest { sys ->
        repo.observeUnreadAlertCount(sys?.id ?: 0L)
    }

    private data class CoreBundle(
        val active: SolarSystemEntity?,
        val systems: List<SolarSystemEntity>,
        val appliances: List<ApplianceEntity>,
        val logs: List<EnergyLogEntity>,
        val alerts: List<SolarAlertEntity>,
        val unread: Int
    )

    private val coreBundle = combine(
        combine(activeSystemFlow, systemsFlow, appliancesFlow) { a, s, ap -> Triple(a, s, ap) },
        combine(logsFlow, alertsFlow, unreadAlertsFlow) { l, al, u -> Triple(l, al, u) }
    ) { (a, s, ap), (l, al, u) ->
        CoreBundle(a, s, ap, l, al, u)
    }

    private data class MarketBundle(
        val listings: List<MarketplaceListingEntity>,
        val quotes: List<SavedQuoteEntity>,
        val requests: List<QuoteRequestEntity>
    )

    private val marketBundle = combine(
        repo.observeListings(),
        repo.observeQuotes(),
        repo.observeQuoteRequests()
    ) { listings, quotes, reqs ->
        MarketBundle(listings, quotes, reqs)
    }

    private data class PrefsBundle(
        val currency: CurrencySettings,
        val userName: String,
        val tariff: Double,
        val offlineGuides: Set<String>,
        val houseModel: HouseModel,
        val showEnergyPulse: Boolean,
        val isDarkTheme: Boolean,
        val hasCompletedOnboarding: Boolean
    )

    private val prefsBundle = combine(
        combine(prefs.currencySettings, prefs.userName, prefs.tariffUsdPerKwh) { c, n, t -> Triple(c, n, t) },
        combine(prefs.offlineGuideIds, prefs.houseModel, prefs.showEnergyPulse) { g, h, p -> Triple(g, h, p) },
        combine(prefs.isDarkTheme, prefs.hasCompletedOnboarding) { dark, onboarded -> dark to onboarded }
    ) { (cur, name, tariff), (guides, house, pulse), (dark, onboarded) ->
        PrefsBundle(cur, name, tariff, guides, house, pulse, dark, onboarded)
    }

    val uiState: StateFlow<SolarUiState> = combine(
        combine(coreBundle, marketBundle, prefsBundle) { c, m, p -> Triple(c, m, p) },
        combine(_weather, _isWeatherLoading) { w, l -> w to l }
    ) { (core, market, p), (weather, weatherLoading) ->
        val analysis = core.active?.let { sys ->
            SolarPhysicsEngine.analyze(
                system = sys,
                appliances = core.appliances,
                effectivePsh = weather?.estimatedPshToday
            )
        }
        SolarUiState(
            activeSystem = core.active,
            systems = core.systems,
            appliances = core.appliances,
            energyLogs = core.logs,
            listings = market.listings,
            savedQuotes = market.quotes,
            quoteRequests = market.requests,
            alerts = core.alerts,
            unreadAlertCount = core.unread,
            analysis = analysis,
            currency = p.currency,
            userName = p.userName,
            tariffUsdPerKwh = p.tariff,
            offlineGuideIds = p.offlineGuides,
            weather = weather,
            isWeatherLoading = weatherLoading,
            houseModel = p.houseModel,
            showEnergyPulse = p.showEnergyPulse,
            isDarkTheme = p.isDarkTheme,
            hasCompletedOnboarding = p.hasCompletedOnboarding
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SolarUiState()
    )

    private var lastFetchedProvince: String? = null

    init {
        viewModelScope.launch {
            val cached = prefs.cachedWeather.first()
            if (cached != null) {
                SolarWeatherInfo.deserialize(cached.first, cached.second)?.let {
                    _weather.value = it
                }
            }
        }
        viewModelScope.launch {
            activeSystemFlow.collect { sys ->
                if (sys != null && sys.province != lastFetchedProvince) {
                    refreshWeather(sys.province, silent = true)
                }
            }
        }
        syncCatalogAutomatically(force = true)
    }

    fun syncCatalogAutomatically(force: Boolean = false) {
        if (!supabaseCatalog.isConfigured || isCatalogSyncInFlight) return
        val now = System.currentTimeMillis()
        if (!force && (now - lastCatalogSyncMs) < 60_000L) return

        isCatalogSyncInFlight = true
        viewModelScope.launch {
            try {
                supabaseCatalog.fetchActiveListings()
                    .onSuccess { remoteItems ->
                        if (remoteItems.isNotEmpty()) {
                            repo.replaceRemoteCatalog(remoteItems)
                        }
                        lastCatalogSyncMs = System.currentTimeMillis()
                    }
            } finally {
                isCatalogSyncInFlight = false
            }
        }
    }

    fun refreshWeather(province: String, silent: Boolean = false) {
        lastFetchedProvince = province
        viewModelScope.launch {
            _isWeatherLoading.value = true
            weatherRepo.fetchForProvince(province)
                .onSuccess { info ->
                    _weather.value = info
                    prefs.saveWeatherCache(info.province, info.serialize())
                    if (info.isLowSolarWarning) {
                        val activeId = uiState.value.activeSystem?.id ?: 0L
                        val existing = uiState.value.alerts.any {
                            it.category == "WEATHER" && !it.isRead && it.message.contains(info.province)
                        }
                        if (!existing) {
                            repo.addAlert(
                                SolarAlertEntity(
                                    systemId = activeId,
                                    title = "Baja generación solar prevista",
                                    message = "En ${info.province} se reporta ${info.conditionLabel.lowercase()} (${info.cloudCoverPercent}% nubes, ~${info.estimatedPshToday} HSP). Reserva batería para la noche.",
                                    severity = "WARNING",
                                    category = "WEATHER"
                                )
                            )
                        }
                    }
                    if (!silent) _events.tryEmit("Clima solar actualizado para ${info.province}")
                }
                .onFailure {
                    if (!silent) _events.tryEmit("Sin conexión: usando datos meteorológicos guardados")
                }
            _isWeatherLoading.value = false
        }
    }

    fun setCurrency(currency: AppCurrency) {
        viewModelScope.launch { prefs.setCurrency(currency) }
    }

    fun cycleCurrency() {
        val next = when (uiState.value.currency.active) {
            AppCurrency.USD -> AppCurrency.CUP
            AppCurrency.CUP -> AppCurrency.EUR
            AppCurrency.EUR -> AppCurrency.USD
        }
        setCurrency(next)
        _events.tryEmit("Moneda cambiada a ${next.label}")
    }

    fun updateExchangeRates(cupPerUsd: Double, eurPerUsd: Double) {
        viewModelScope.launch {
            prefs.updateRates(cupPerUsd, eurPerUsd)
            _events.tryEmit("Tasas de cambio actualizadas")
        }
    }

    fun updateUserProfile(name: String, tariffUsd: Double) {
        viewModelScope.launch {
            prefs.setUserName(name)
            prefs.setTariffUsdPerKwh(tariffUsd)
            _events.tryEmit("Preferencias guardadas")
        }
    }

    fun setHouseModel(model: HouseModel) {
        viewModelScope.launch {
            prefs.setHouseModel(model)
            _events.tryEmit("Diseño de casa cambiado a «${model.label}»")
        }
    }

    fun setShowEnergyPulse(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setShowEnergyPulse(enabled)
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDarkTheme(enabled)
        }
    }

    fun completeOnboarding(result: OnboardingResult, onDone: (WizardGoal) -> Unit = {}) {
        viewModelScope.launch {
            val wasCompleted = uiState.value.hasCompletedOnboarding == true
            prefs.setUserName(result.userName)
            prefs.setCurrency(result.currency)
            prefs.setHouseModel(result.houseModel)
            val savedId = repo.applyOnboardingSetup(
                system = result.system,
                appliances = result.appliances,
                replaceExisting = !wasCompleted
            )
            evaluateSystemAlerts(result.system.copy(id = savedId))
            prefs.setOnboardingCompleted(true)
            onDone(result.goal)
        }
    }

    fun restartOnboarding() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(false)
        }
    }

    fun toggleOfflineGuide(guideId: String) {
        viewModelScope.launch {
            val wasSaved = guideId in uiState.value.offlineGuideIds
            prefs.toggleOfflineGuide(guideId)
            _events.tryEmit(
                if (wasSaved) "Guía eliminada de lectura sin conexión"
                else "Guía guardada para leer sin Internet"
            )
        }
    }

    fun saveSystem(system: SolarSystemEntity, makeActive: Boolean = true) {
        viewModelScope.launch {
            val savedId = repo.saveSystem(system, makeActive)
            evaluateSystemAlerts(system.copy(id = savedId))
            _events.tryEmit("Sistema «${system.name}» guardado")
        }
    }

    fun selectActiveSystem(id: Long) {
        viewModelScope.launch { repo.selectActiveSystem(id) }
    }

    fun deleteSystem(system: SolarSystemEntity) {
        viewModelScope.launch {
            repo.deleteSystem(system)
            _events.tryEmit("Sistema eliminado")
        }
    }

    fun updateBatterySettings(socPercent: Int, reserveMinSoc: Int, mode: String) {
        val current = uiState.value.activeSystem ?: return
        val updated = current.copy(
            batterySocPercent = socPercent.coerceIn(0, 100),
            reserveMinSoc = reserveMinSoc.coerceIn(10, 50),
            operationMode = mode
        )
        viewModelScope.launch {
            repo.saveSystem(updated, makeActive = true)
            evaluateSystemAlerts(updated)
            _events.tryEmit("Ajustes de batería actualizados")
        }
    }

    fun saveAppliance(appliance: ApplianceEntity) {
        viewModelScope.launch {
            repo.saveAppliance(appliance)
            _events.tryEmit("Equipo guardado en la calculadora")
        }
    }

    fun deleteAppliance(appliance: ApplianceEntity) {
        viewModelScope.launch { repo.deleteAppliance(appliance) }
    }

    fun toggleAppliance(appliance: ApplianceEntity) {
        viewModelScope.launch {
            repo.saveAppliance(appliance.copy(isEnabled = !appliance.isEnabled))
        }
    }

    fun addEnergyLog(generatedKwh: Double, consumedKwh: Double, minSoc: Int, maxSoc: Int, notes: String) {
        val sys = uiState.value.activeSystem ?: return
        val dateIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val toBat = (generatedKwh * 0.36).let { Math.round(it * 10.0) / 10.0 }
        val fromBat = (consumedKwh * 0.42).let { Math.round(it * 10.0) / 10.0 }
        viewModelScope.launch {
            repo.addEnergyLog(
                EnergyLogEntity(
                    systemId = sys.id,
                    dateIso = dateIso,
                    generatedKwh = generatedKwh,
                    consumedKwh = consumedKwh,
                    toBatteryKwh = toBat,
                    fromBatteryKwh = fromBat,
                    minSoc = minSoc.coerceIn(0, 100),
                    maxSoc = maxSoc.coerceIn(0, 100),
                    notes = notes
                )
            )
            // Check consumption spike vs. recent average
            val recent = uiState.value.energyLogs.take(7)
            if (recent.size >= 3) {
                val avg = recent.map { it.consumedKwh }.average()
                if (consumedKwh > avg * 1.25) {
                    repo.addAlert(
                        SolarAlertEntity(
                            systemId = sys.id,
                            title = "Consumo superior al habitual",
                            message = "Hoy registraste ${"%.1f".format(consumedKwh)} kWh frente a tu promedio de ${"%.1f".format(avg)} kWh. Revisa cargas pesadas.",
                            severity = "WARNING",
                            category = "CONSUMPTION"
                        )
                    )
                }
            }
            _events.tryEmit("Lectura diaria registrada")
        }
    }

    fun deleteEnergyLog(log: EnergyLogEntity) {
        viewModelScope.launch {
            repo.deleteEnergyLog(log)
            _events.tryEmit("Lectura eliminada")
        }
    }

    fun observeReviews(listingId: Long): Flow<List<ReviewEntity>> = repo.observeReviews(listingId)

    fun addReview(listingId: Long, authorName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repo.addReview(
                ReviewEntity(
                    listingId = listingId,
                    authorName = authorName.ifBlank { uiState.value.userName },
                    rating = rating.coerceIn(1, 5),
                    comment = comment.trim()
                )
            )
            _events.tryEmit("Valoración enviada")
        }
    }

    fun saveQuoteProposal(
        title: String,
        province: String,
        budgetUsd: Double,
        dailyKwh: Double,
        backupHours: Double,
        proposal: QuoteProposal
    ) {
        viewModelScope.launch {
            repo.saveQuote(
                SavedQuoteEntity(
                    title = title,
                    province = province,
                    tier = proposal.tier,
                    budgetUsd = budgetUsd,
                    dailyConsumptionKwh = dailyKwh,
                    backupHours = backupHours,
                    recommendedInverterW = proposal.inverterWatts,
                    recommendedBatteryDesc = proposal.batteryDesc,
                    recommendedPanelsDesc = proposal.panelsDesc,
                    protectionsDesc = proposal.protectionsDesc,
                    estimatedTotalUsd = proposal.estimatedTotalUsd
                )
            )
            _events.tryEmit("Cotización ${proposal.tier} guardada")
        }
    }

    fun deleteQuote(quote: SavedQuoteEntity) {
        viewModelScope.launch { repo.deleteQuote(quote) }
    }

    fun recordQuoteRequest(
        quoteTitle: String,
        installerName: String,
        installerWhatsapp: String,
        province: String,
        summary: String
    ) {
        viewModelScope.launch {
            repo.saveQuoteRequest(
                QuoteRequestEntity(
                    quoteTitle = quoteTitle,
                    installerName = installerName,
                    installerWhatsapp = installerWhatsapp,
                    province = province,
                    summary = summary
                )
            )
            _events.tryEmit("Solicitud registrada para $installerName")
        }
    }

    fun markAlertRead(id: Long) {
        viewModelScope.launch { repo.markAlertRead(id) }
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repo.markAllAlertsRead()
            _events.tryEmit("Todas las alertas marcadas como leídas")
        }
    }

    fun deleteAlert(alert: SolarAlertEntity) {
        viewModelScope.launch { repo.deleteAlert(alert) }
    }

    suspend fun exportBackupText(): String = repo.exportBackupText()

    private suspend fun evaluateSystemAlerts(system: SolarSystemEntity) {
        if (system.batterySocPercent < 20) {
            repo.addAlert(
                SolarAlertEntity(
                    systemId = system.id,
                    title = "Batería baja (${system.batterySocPercent}%)",
                    message = "Tu batería ${system.batteryType} está por debajo del 20%. Apaga equipos no esenciales para proteger la vida útil.",
                    severity = "CRITICAL",
                    category = "BATTERY"
                )
            )
        }
        val analysis = SolarPhysicsEngine.analyze(system, uiState.value.appliances, _weather.value?.estimatedPshToday)
        if (analysis.nightlyCoveragePercent < 85 && uiState.value.appliances.isNotEmpty()) {
            repo.addAlert(
                SolarAlertEntity(
                    systemId = system.id,
                    title = "Déficit nocturno proyectado",
                    message = "Tu sistema cubre aprox. el ${analysis.nightlyCoveragePercent}% de las cargas nocturnas registradas. Considera reducir horas o ampliar batería.",
                    severity = "WARNING",
                    category = "BATTERY"
                )
            )
        }
    }
}

class SolarViewModelFactory(
    private val container: com.example.AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SolarViewModel(
            repo = container.solarRepository,
            prefs = container.preferencesRepository,
            weatherRepo = container.weatherRepository,
            supabaseCatalog = container.supabaseCatalogRepository
        ) as T
    }
}
