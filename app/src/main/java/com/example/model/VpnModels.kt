package com.example.model

enum class AppLanguage(val code: String, val shortLabel: String, val nativeName: String) {
    EN("en", "EN", "English"),
    KK("kk", "ҚАЗ", "Қазақша"),
    RU("ru", "РУС", "Русский");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RU
    }
}

enum class ServerRegion {
    ALL,
    EUROPE,
    ASIA,
    AMERICAS,
}

enum class VpnStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
}

data class VpnServer(
    val id: String,
    val countryCode: String,
    val flagEmoji: String,
    val region: ServerRegion,
    val probeHost: String,
    val probePort: Int,
    val dnsPrimary: String,
    val dnsSecondary: String,
    val tunnelAddress: String,
    val bandwidthGbps: Int,
    val pingMs: Int? = null,
    val isProbing: Boolean = false,
    val loadPercent: Int = 18,
    val isAuto: Boolean = false,
)

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isExcluded: Boolean,
)

data class VpnTelemetry(
    val status: VpnStatus = VpnStatus.DISCONNECTED,
    val activeServerId: String? = null,
    val connectedSinceMs: Long = 0L,
    val downloadBps: Long = 0L,
    val uploadBps: Long = 0L,
    val totalBytes: Long = 0L,
    val dnsQueriesResolved: Long = 0L,
    val tunnelIp: String = "10.8.0.2",
    val activeDns: String = "1.1.1.1",
    val adShieldActive: Boolean = false,
    val publicIp: String? = null,
    val publicIpLoading: Boolean = false,
)
