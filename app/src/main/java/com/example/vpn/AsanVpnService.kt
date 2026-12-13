package com.example.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.TrafficStats
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicLong

class AsanVpnService : VpnService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var vpnInterface: ParcelFileDescriptor? = null
    private var tunnelJob: Job? = null
    private var telemetryJob: Job? = null
    private val dnsQueriesCounter = AtomicLong(0L)
    private val writeLock = Any()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_CONNECT
        if (action == ACTION_DISCONNECT) {
            stopVpnTunnel()
            return START_NOT_STICKY
        }

        val serverId = intent?.getStringExtra(EXTRA_SERVER_ID) ?: "kz_almaty"
        val serverLabel = intent?.getStringExtra(EXTRA_SERVER_LABEL) ?: "Almaty, KZ"
        val dnsPrimary = intent?.getStringExtra(EXTRA_DNS_PRIMARY) ?: "1.1.1.1"
        val dnsSecondary = intent?.getStringExtra(EXTRA_DNS_SECONDARY) ?: "1.0.0.1"
        val tunnelAddress = intent?.getStringExtra(EXTRA_TUNNEL_IP) ?: "10.8.0.2"
        val adShield = intent?.getBooleanExtra(EXTRA_AD_SHIELD, false) ?: false
        val excludedPackages = intent?.getStringArrayListExtra(EXTRA_EXCLUDED_PACKAGES).orEmpty()

        ensureNotificationChannel()
        val connectingNotification = buildNotification(
            text = getString(R.string.vpn_notification_connecting, serverLabel),
        )
        startForegroundCompat(connectingNotification)

        VpnStateHolder.setConnecting(
            serverId = serverId,
            tunnelIp = tunnelAddress,
            activeDns = dnsPrimary,
            adShield = adShield,
        )

        startTunnel(
            serverId = serverId,
            serverLabel = serverLabel,
            dnsPrimary = dnsPrimary,
            dnsSecondary = dnsSecondary,
            tunnelAddress = tunnelAddress,
            adShield = adShield,
            excludedPackages = excludedPackages,
        )
        return START_STICKY
    }

    private fun startTunnel(
        serverId: String,
        serverLabel: String,
        dnsPrimary: String,
        dnsSecondary: String,
        tunnelAddress: String,
        adShield: Boolean,
        excludedPackages: List<String>,
    ) {
        cleanupTunnelOnly()
        dnsQueriesCounter.set(0L)

        try {
            val builder = Builder()
                .setSession("ASAN VPN • $serverLabel")
                .setMtu(1500)
                .addAddress(tunnelAddress, 24)
                .addDnsServer(dnsPrimary)
                .addDnsServer(dnsSecondary)
                .addRoute(dnsPrimary, 32)
                .addRoute(dnsSecondary, 32)
                .addRoute("10.8.0.0", 24)
                .allowBypass()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                builder.setMetered(false)
            }

            // Never route ASAN VPN's own diagnostic/telemetry sockets back through TUN
            try {
                builder.addDisallowedApplication(packageName)
            } catch (_: PackageManager.NameNotFoundException) {
            }

            for (pkg in excludedPackages) {
                if (pkg != packageName) {
                    try {
                        builder.addDisallowedApplication(pkg)
                    } catch (_: PackageManager.NameNotFoundException) {
                    }
                }
            }

            val fd = builder.establish()
            if (fd == null) {
                VpnStateHolder.setDisconnected()
                stopSelf()
                return
            }

            vpnInterface = fd
            VpnStateHolder.setConnected(
                serverId = serverId,
                tunnelIp = tunnelAddress,
                activeDns = dnsPrimary,
                adShield = adShield,
            )

            val connectedNotification = buildNotification(
                text = getString(R.string.vpn_notification_connected, serverLabel),
            )
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.notify(NOTIFICATION_ID, connectedNotification)

            startPacketLoop(fd, dnsPrimary)
            startTelemetryLoop()
        } catch (_: Exception) {
            stopVpnTunnel()
        }
    }

    private fun startPacketLoop(fd: ParcelFileDescriptor, upstreamDns: String) {
        tunnelJob = serviceScope.launch {
            val input = FileInputStream(fd.fileDescriptor)
            val output = FileOutputStream(fd.fileDescriptor)
            val buffer = ByteBuffer.allocate(32767)
            val upstreamAddress = InetAddress.getByName(upstreamDns)

            while (isActive) {
                val length = try {
                    input.read(buffer.array())
                } catch (_: Exception) {
                    break
                }
                if (length < 0) break
                if (length == 0) {
                    delay(10)
                    continue
                }

                val packetBytes = buffer.array().copyOf(length)
                val parsed = PacketParser.parseUdpDnsQuery(packetBytes, length)
                if (parsed != null) {
                    launch {
                        forwardDnsQuery(parsed, upstreamAddress, output)
                    }
                }
            }
        }
    }

    private fun forwardDnsQuery(
        query: PacketParser.UdpDnsPacket,
        upstreamAddress: InetAddress,
        output: FileOutputStream,
    ) {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket()
            protect(socket)
            socket.soTimeout = 3500

            val outPacket = DatagramPacket(
                query.dnsPayload,
                query.dnsPayload.size,
                upstreamAddress,
                53,
            )
            socket.send(outPacket)

            val replyBuf = ByteArray(4096)
            val inPacket = DatagramPacket(replyBuf, replyBuf.size)
            socket.receive(inPacket)

            val responsePayload = inPacket.data.copyOf(inPacket.length)
            val responseIpPacket = PacketParser.buildUdpDnsResponse(query, responsePayload)

            synchronized(writeLock) {
                output.write(responseIpPacket)
                output.flush()
            }
            dnsQueriesCounter.incrementAndGet()
        } catch (_: Exception) {
            // Upstream DNS timeout or closed TUN
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun startTelemetryLoop() {
        telemetryJob = serviceScope.launch {
            var lastRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            var lastTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            while (isActive) {
                delay(1000L)
                val currentRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
                val currentTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
                val deltaRx = (currentRx - lastRx).coerceAtLeast(0L)
                val deltaTx = (currentTx - lastTx).coerceAtLeast(0L)
                lastRx = currentRx
                lastTx = currentTx

                VpnStateHolder.updateTraffic(
                    downloadBps = deltaRx * 8L,
                    uploadBps = deltaTx * 8L,
                    deltaTotalBytes = deltaRx + deltaTx,
                    dnsQueriesResolved = dnsQueriesCounter.get(),
                )
            }
        }
    }

    private fun stopVpnTunnel() {
        VpnStateHolder.setDisconnecting()
        cleanupTunnelOnly()
        VpnStateHolder.setDisconnected()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cleanupTunnelOnly() {
        tunnelJob?.cancel()
        tunnelJob = null
        telemetryJob?.cancel()
        telemetryJob = null
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }
        vpnInterface = null
    }

    override fun onRevoke() {
        super.onRevoke()
        stopVpnTunnel()
    }

    override fun onDestroy() {
        super.onDestroy()
        cleanupTunnelOnly()
        VpnStateHolder.setDisconnected()
        serviceScope.cancel()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.vpn_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.vpn_notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val disconnectIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AsanVpnService::class.java).apply { action = ACTION_DISCONNECT },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vpn_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setColor(0xFFE50914.toInt())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .addAction(
                0,
                getString(R.string.vpn_notification_disconnect),
                disconnectIntent,
            )
            .build()
    }

    companion object {
        const val ACTION_CONNECT = "com.example.vpn.ACTION_CONNECT"
        const val ACTION_DISCONNECT = "com.example.vpn.ACTION_DISCONNECT"

        const val EXTRA_SERVER_ID = "extra_server_id"
        const val EXTRA_SERVER_LABEL = "extra_server_label"
        const val EXTRA_DNS_PRIMARY = "extra_dns_primary"
        const val EXTRA_DNS_SECONDARY = "extra_dns_secondary"
        const val EXTRA_TUNNEL_IP = "extra_tunnel_ip"
        const val EXTRA_AD_SHIELD = "extra_ad_shield"
        const val EXTRA_EXCLUDED_PACKAGES = "extra_excluded_packages"

        private const val CHANNEL_ID = "asan_vpn_tunnel"
        private const val NOTIFICATION_ID = 4109
    }
}
