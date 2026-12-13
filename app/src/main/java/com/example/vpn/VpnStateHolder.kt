package com.example.vpn

import com.example.model.VpnStatus
import com.example.model.VpnTelemetry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object VpnStateHolder {
    private val _telemetry = MutableStateFlow(VpnTelemetry())
    val telemetry: StateFlow<VpnTelemetry> = _telemetry.asStateFlow()

    fun setConnecting(serverId: String, tunnelIp: String, activeDns: String, adShield: Boolean) {
        _telemetry.update {
            it.copy(
                status = VpnStatus.CONNECTING,
                activeServerId = serverId,
                tunnelIp = tunnelIp,
                activeDns = activeDns,
                adShieldActive = adShield,
                downloadBps = 0L,
                uploadBps = 0L,
            )
        }
    }

    fun setConnected(serverId: String, tunnelIp: String, activeDns: String, adShield: Boolean) {
        _telemetry.update {
            it.copy(
                status = VpnStatus.CONNECTED,
                activeServerId = serverId,
                connectedSinceMs = System.currentTimeMillis(),
                tunnelIp = tunnelIp,
                activeDns = activeDns,
                adShieldActive = adShield,
                totalBytes = 0L,
                dnsQueriesResolved = 0L,
            )
        }
    }

    fun updateTraffic(
        downloadBps: Long,
        uploadBps: Long,
        deltaTotalBytes: Long,
        dnsQueriesResolved: Long,
    ) {
        _telemetry.update { current ->
            if (current.status != VpnStatus.CONNECTED) current
            else current.copy(
                downloadBps = downloadBps,
                uploadBps = uploadBps,
                totalBytes = current.totalBytes + deltaTotalBytes,
                dnsQueriesResolved = dnsQueriesResolved,
            )
        }
    }

    fun setDisconnecting() {
        _telemetry.update { it.copy(status = VpnStatus.DISCONNECTING) }
    }

    fun setDisconnected() {
        _telemetry.update {
            it.copy(
                status = VpnStatus.DISCONNECTED,
                connectedSinceMs = 0L,
                downloadBps = 0L,
                uploadBps = 0L,
            )
        }
    }

    fun setPublicIpLoading(loading: Boolean) {
        _telemetry.update { it.copy(publicIpLoading = loading) }
    }

    fun setPublicIp(ip: String?) {
        _telemetry.update { it.copy(publicIp = ip, publicIpLoading = false) }
    }
}
