package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ServerRepository
import com.example.data.UserPreferencesRepository
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.InstalledAppInfo
import com.example.model.ServerRegion
import com.example.model.VpnServer
import com.example.model.VpnStatus
import com.example.model.VpnTelemetry
import com.example.vpn.AsanVpnService
import com.example.vpn.VpnStateHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsanUiState(
    val language: AppLanguage = AppLanguage.RU,
    val selectedServerId: String = "auto_fastest",
    val servers: List<VpnServer> = emptyList(),
    val isRefreshingPings: Boolean = false,
    val selectedRegion: ServerRegion = ServerRegion.ALL,
    val searchQuery: String = "",
    val adShieldEnabled: Boolean = false,
    val autoConnectOnLaunch: Boolean = false,
    val excludedPackages: Set<String> = emptySet(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val appsLoading: Boolean = false,
    val appSearchQuery: String = "",
    val telemetry: VpnTelemetry = VpnTelemetry(),
    val elapsedSeconds: Long = 0L,
    val statusBannerMessage: String? = null,
) {
    val selectedServer: VpnServer?
        get() = servers.firstOrNull { it.id == selectedServerId } ?: servers.firstOrNull()

    val filteredServers: List<VpnServer>
        get() = servers.filter { server ->
            val matchesRegion = selectedRegion == ServerRegion.ALL ||
                server.isAuto ||
                server.region == selectedRegion
            matchesRegion
        }
}

class AsanVpnViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val serverRepo = ServerRepository()

    private val _servers = MutableStateFlow(serverRepo.initialServers())
    private val _isRefreshingPings = MutableStateFlow(false)
    private val _selectedRegion = MutableStateFlow(ServerRegion.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _appsLoading = MutableStateFlow(false)
    private val _appSearchQuery = MutableStateFlow("")
    private val _elapsedSeconds = MutableStateFlow(0L)
    private val _bannerMessage = MutableStateFlow<String?>(null)

    private val basePrefsFlow = combine(
        prefsRepo.language,
        prefsRepo.selectedServerId,
        prefsRepo.adShieldEnabled,
        prefsRepo.autoConnectOnLaunch,
        prefsRepo.excludedPackages,
    ) { lang, serverId, adShield, autoConnect, excluded ->
        PrefsSnapshot(lang, serverId, adShield, autoConnect, excluded)
    }

    private val serverUiFlow = combine(
        _servers,
        _isRefreshingPings,
        _selectedRegion,
        _searchQuery,
    ) { servers, refreshing, region, query ->
        ServerUiSnapshot(servers, refreshing, region, query)
    }

    private val appsUiFlow = combine(
        _installedApps,
        _appsLoading,
        _appSearchQuery,
    ) { apps, loading, query ->
        AppsUiSnapshot(apps, loading, query)
    }

    val uiState: StateFlow<AsanUiState> = combine(
        basePrefsFlow,
        serverUiFlow,
        appsUiFlow,
        VpnStateHolder.telemetry,
        _elapsedSeconds,
        _bannerMessage,
    ) { flows ->
        val prefs = flows[0] as PrefsSnapshot
        val srv = flows[1] as ServerUiSnapshot
        val apps = flows[2] as AppsUiSnapshot
        val telemetry = flows[3] as VpnTelemetry
        val elapsed = flows[4] as Long
        val banner = flows[5] as String?

        AsanUiState(
            language = prefs.language,
            selectedServerId = prefs.selectedServerId,
            servers = srv.servers,
            isRefreshingPings = srv.refreshing,
            selectedRegion = srv.region,
            searchQuery = srv.query,
            adShieldEnabled = prefs.adShield,
            autoConnectOnLaunch = prefs.autoConnect,
            excludedPackages = prefs.excluded,
            installedApps = apps.apps.map { it.copy(isExcluded = prefs.excluded.contains(it.packageName)) },
            appsLoading = apps.loading,
            appSearchQuery = apps.query,
            telemetry = telemetry,
            elapsedSeconds = elapsed,
            statusBannerMessage = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = AsanUiState(servers = serverRepo.initialServers()),
    )

    init {
        refreshPings()
        refreshPublicIp()
        observeSessionTimer()
    }

    private fun observeSessionTimer() {
        viewModelScope.launch {
            while (true) {
                val telemetry = VpnStateHolder.telemetry.value
                if (telemetry.status == VpnStatus.CONNECTED && telemetry.connectedSinceMs > 0L) {
                    _elapsedSeconds.value =
                        ((System.currentTimeMillis() - telemetry.connectedSinceMs) / 1000L).coerceAtLeast(0L)
                } else {
                    _elapsedSeconds.value = 0L
                }
                delay(1000L)
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun cycleLanguage() {
        val current = uiState.value.language
        val next = when (current) {
            AppLanguage.RU -> AppLanguage.KK
            AppLanguage.KK -> AppLanguage.EN
            AppLanguage.EN -> AppLanguage.RU
        }
        setLanguage(next)
    }

    fun setRegionFilter(region: ServerRegion) {
        _selectedRegion.value = region
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setAppSearchQuery(query: String) {
        _appSearchQuery.value = query
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun showPermissionDeniedBanner() {
        val strings = stringsFor(uiState.value.language)
        _bannerMessage.value = strings.vpnPermissionDenied
    }

    fun refreshPings() {
        if (_isRefreshingPings.value) return
        viewModelScope.launch {
            _isRefreshingPings.value = true
            _servers.update { list -> list.map { it.copy(isProbing = true) } }
            val probed = serverRepo.probeAllLatencies(_servers.value)
            val bestNonAuto = probed.filter { !it.isAuto && it.pingMs != null }.minByOrNull { it.pingMs!! }
            _servers.value = probed.map { server ->
                if (server.isAuto) {
                    server.copy(pingMs = bestNonAuto?.pingMs, isProbing = false)
                } else {
                    server
                }
            }
            _isRefreshingPings.value = false
        }
    }

    fun refreshPublicIp() {
        viewModelScope.launch {
            VpnStateHolder.setPublicIpLoading(true)
            val ip = serverRepo.fetchPublicIp()
            VpnStateHolder.setPublicIp(ip)
        }
    }

    fun selectServer(context: Context, serverId: String) {
        viewModelScope.launch {
            prefsRepo.setSelectedServerId(serverId)
            val status = VpnStateHolder.telemetry.value.status
            if (status == VpnStatus.CONNECTED || status == VpnStatus.CONNECTING) {
                val prepareIntent = VpnService.prepare(context)
                if (prepareIntent == null) {
                    startTunnelService(context, serverId)
                }
            }
        }
    }

    fun toggleAdShield(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdShieldEnabled(enabled)
            val status = VpnStateHolder.telemetry.value.status
            if (status == VpnStatus.CONNECTED) {
                val prepareIntent = VpnService.prepare(context)
                if (prepareIntent == null) {
                    startTunnelService(context, uiState.value.selectedServerId)
                }
            }
        }
    }

    fun setAutoConnect(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoConnectOnLaunch(enabled)
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _appsLoading.value = true
            val excluded = prefsRepo.excludedPackages.first()
            _installedApps.value = serverRepo.loadLaunchableApps(getApplication(), excluded)
            _appsLoading.value = false
        }
    }

    fun toggleExcludedApp(context: Context, packageName: String) {
        viewModelScope.launch {
            prefsRepo.toggleExcludedPackage(packageName)
            val status = VpnStateHolder.telemetry.value.status
            if (status == VpnStatus.CONNECTED) {
                val prepareIntent = VpnService.prepare(context)
                if (prepareIntent == null) {
                    startTunnelService(context, uiState.value.selectedServerId)
                }
            }
        }
    }

    fun prepareVpnIntent(context: Context): Intent? = VpnService.prepare(context)

    fun startTunnel(context: Context) {
        viewModelScope.launch {
            startTunnelService(context, uiState.value.selectedServerId)
            delay(800L)
            refreshPublicIp()
        }
    }

    fun stopTunnel(context: Context) {
        val intent = Intent(context, AsanVpnService::class.java).apply {
            action = AsanVpnService.ACTION_DISCONNECT
        }
        context.startService(intent)
        viewModelScope.launch {
            delay(500L)
            refreshPublicIp()
        }
    }

    private fun startTunnelService(context: Context, requestedServerId: String) {
        val state = uiState.value
        val resolvedServer = resolveConcreteServer(state.servers, requestedServerId)
        val adShield = state.adShieldEnabled
        val primaryDns = if (adShield) "94.140.14.14" else resolvedServer.dnsPrimary
        val secondaryDns = if (adShield) "94.140.15.15" else resolvedServer.dnsSecondary

        val strings = stringsFor(state.language)
        val (country, city) = strings.serverLocation(resolvedServer.id)
        val label = if (city.isNotEmpty()) "$city, $country" else country

        val intent = Intent(context, AsanVpnService::class.java).apply {
            action = AsanVpnService.ACTION_CONNECT
            putExtra(AsanVpnService.EXTRA_SERVER_ID, requestedServerId)
            putExtra(AsanVpnService.EXTRA_SERVER_LABEL, label)
            putExtra(AsanVpnService.EXTRA_DNS_PRIMARY, primaryDns)
            putExtra(AsanVpnService.EXTRA_DNS_SECONDARY, secondaryDns)
            putExtra(AsanVpnService.EXTRA_TUNNEL_IP, resolvedServer.tunnelAddress)
            putExtra(AsanVpnService.EXTRA_AD_SHIELD, adShield)
            putStringArrayListExtra(
                AsanVpnService.EXTRA_EXCLUDED_PACKAGES,
                ArrayList(state.excludedPackages),
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    private fun resolveConcreteServer(servers: List<VpnServer>, requestedId: String): VpnServer {
        val selected = servers.firstOrNull { it.id == requestedId } ?: servers.first()
        if (!selected.isAuto) return selected
        return servers
            .filter { !it.isAuto }
            .minByOrNull { it.pingMs ?: Int.MAX_VALUE }
            ?: servers.first { !it.isAuto }
    }

    private data class PrefsSnapshot(
        val language: AppLanguage,
        val selectedServerId: String,
        val adShield: Boolean,
        val autoConnect: Boolean,
        val excluded: Set<String>,
    )

    private data class ServerUiSnapshot(
        val servers: List<VpnServer>,
        val refreshing: Boolean,
        val region: ServerRegion,
        val query: String,
    )

    private data class AppsUiSnapshot(
        val apps: List<InstalledAppInfo>,
        val loading: Boolean,
        val query: String,
    )
}
