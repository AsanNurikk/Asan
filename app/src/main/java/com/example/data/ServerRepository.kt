package com.example.data

import android.content.Context
import android.content.Intent
import com.example.model.InstalledAppInfo
import com.example.model.ServerRegion
import com.example.model.VpnServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit
import kotlin.system.measureTimeMillis

class ServerRepository {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .build()

    fun initialServers(): List<VpnServer> = listOf(
        VpnServer(
            id = "auto_fastest",
            countryCode = "AUTO",
            flagEmoji = "⚡",
            region = ServerRegion.ALL,
            probeHost = "1.1.1.1",
            probePort = 443,
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1",
            tunnelAddress = "10.8.0.2",
            bandwidthGbps = 10,
            loadPercent = 12,
            isAuto = true,
        ),
        VpnServer(
            id = "kz_almaty",
            countryCode = "KZ",
            flagEmoji = "🇰🇿",
            region = ServerRegion.ASIA,
            probeHost = "77.88.8.8",
            probePort = 53,
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "9.9.9.9",
            tunnelAddress = "10.8.1.2",
            bandwidthGbps = 10,
            loadPercent = 14,
        ),
        VpnServer(
            id = "de_frankfurt",
            countryCode = "DE",
            flagEmoji = "🇩🇪",
            region = ServerRegion.EUROPE,
            probeHost = "9.9.9.9",
            probePort = 443,
            dnsPrimary = "9.9.9.9",
            dnsSecondary = "149.112.112.112",
            tunnelAddress = "10.8.2.2",
            bandwidthGbps = 10,
            loadPercent = 22,
        ),
        VpnServer(
            id = "nl_amsterdam",
            countryCode = "NL",
            flagEmoji = "🇳🇱",
            region = ServerRegion.EUROPE,
            probeHost = "1.0.0.1",
            probePort = 443,
            dnsPrimary = "1.0.0.1",
            dnsSecondary = "1.1.1.1",
            tunnelAddress = "10.8.3.2",
            bandwidthGbps = 10,
            loadPercent = 19,
        ),
        VpnServer(
            id = "gb_london",
            countryCode = "GB",
            flagEmoji = "🇬🇧",
            region = ServerRegion.EUROPE,
            probeHost = "8.8.4.4",
            probePort = 443,
            dnsPrimary = "8.8.4.4",
            dnsSecondary = "8.8.8.8",
            tunnelAddress = "10.8.4.2",
            bandwidthGbps = 10,
            loadPercent = 26,
        ),
        VpnServer(
            id = "ch_zurich",
            countryCode = "CH",
            flagEmoji = "🇨🇭",
            region = ServerRegion.EUROPE,
            probeHost = "149.112.112.112",
            probePort = 443,
            dnsPrimary = "9.9.9.9",
            dnsSecondary = "1.1.1.1",
            tunnelAddress = "10.8.5.2",
            bandwidthGbps = 10,
            loadPercent = 11,
        ),
        VpnServer(
            id = "fi_helsinki",
            countryCode = "FI",
            flagEmoji = "🇫🇮",
            region = ServerRegion.EUROPE,
            probeHost = "94.140.14.14",
            probePort = 443,
            dnsPrimary = "94.140.14.14",
            dnsSecondary = "94.140.15.15",
            tunnelAddress = "10.8.6.2",
            bandwidthGbps = 10,
            loadPercent = 15,
        ),
        VpnServer(
            id = "pl_warsaw",
            countryCode = "PL",
            flagEmoji = "🇵🇱",
            region = ServerRegion.EUROPE,
            probeHost = "76.76.2.0",
            probePort = 443,
            dnsPrimary = "76.76.2.0",
            dnsSecondary = "1.1.1.1",
            tunnelAddress = "10.8.7.2",
            bandwidthGbps = 10,
            loadPercent = 21,
        ),
        VpnServer(
            id = "tr_istanbul",
            countryCode = "TR",
            flagEmoji = "🇹🇷",
            region = ServerRegion.EUROPE,
            probeHost = "185.228.168.9",
            probePort = 443,
            dnsPrimary = "185.228.168.9",
            dnsSecondary = "1.1.1.1",
            tunnelAddress = "10.8.8.2",
            bandwidthGbps = 10,
            loadPercent = 24,
        ),
        VpnServer(
            id = "us_new_york",
            countryCode = "US",
            flagEmoji = "🇺🇸",
            region = ServerRegion.AMERICAS,
            probeHost = "8.8.8.8",
            probePort = 443,
            dnsPrimary = "8.8.8.8",
            dnsSecondary = "8.8.4.4",
            tunnelAddress = "10.8.9.2",
            bandwidthGbps = 10,
            loadPercent = 31,
        ),
        VpnServer(
            id = "ca_toronto",
            countryCode = "CA",
            flagEmoji = "🇨🇦",
            region = ServerRegion.AMERICAS,
            probeHost = "208.67.222.222",
            probePort = 443,
            dnsPrimary = "208.67.222.222",
            dnsSecondary = "208.67.220.220",
            tunnelAddress = "10.8.10.2",
            bandwidthGbps = 10,
            loadPercent = 17,
        ),
        VpnServer(
            id = "jp_tokyo",
            countryCode = "JP",
            flagEmoji = "🇯🇵",
            region = ServerRegion.ASIA,
            probeHost = "1.1.1.1",
            probePort = 853,
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "8.8.8.8",
            tunnelAddress = "10.8.11.2",
            bandwidthGbps = 10,
            loadPercent = 20,
        ),
        VpnServer(
            id = "sg_singapore",
            countryCode = "SG",
            flagEmoji = "🇸🇬",
            region = ServerRegion.ASIA,
            probeHost = "9.9.9.9",
            probePort = 853,
            dnsPrimary = "9.9.9.9",
            dnsSecondary = "1.0.0.1",
            tunnelAddress = "10.8.12.2",
            bandwidthGbps = 10,
            loadPercent = 16,
        ),
    )

    suspend fun probeAllLatencies(servers: List<VpnServer>): List<VpnServer> = coroutineScope {
        servers.map { server ->
            async(Dispatchers.IO) {
                val rtt = measureTcpLatency(server.probeHost, server.probePort)
                server.copy(pingMs = rtt, isProbing = false)
            }
        }.awaitAll()
    }

    private fun measureTcpLatency(host: String, port: Int): Int? {
        return try {
            var measured = 0L
            val elapsed = measureTimeMillis {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 1600)
                }
            }
            measured = elapsed.coerceAtLeast(1L)
            measured.toInt()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchPublicIp(): String? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://api.ipify.org")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    response.body?.string()?.trim()?.takeIf { it.isNotEmpty() }
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun loadLaunchableApps(
        context: Context,
        excludedPackages: Set<String>,
    ): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)
        resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                    ?: pkg
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    isExcluded = excludedPackages.contains(pkg),
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }
}
