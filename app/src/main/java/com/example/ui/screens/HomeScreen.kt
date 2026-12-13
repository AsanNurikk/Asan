package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.model.VpnStatus
import com.example.ui.AsanUiState
import com.example.ui.components.AsanPowerCore
import com.example.ui.components.AsanWordmark
import com.example.ui.components.LanguageQuickPill
import com.example.ui.components.formatSpeedBps
import com.example.ui.components.formatTotalBytes
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DimAsh
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSteel

@Composable
fun HomeScreen(
    uiState: AsanUiState,
    onToggleConnection: () -> Unit,
    onOpenServers: () -> Unit,
    onCycleLanguage: () -> Unit,
    onRefreshIp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val telemetry = uiState.telemetry
    val isConnected = telemetry.status == VpnStatus.CONNECTED
    val isConnecting = telemetry.status == VpnStatus.CONNECTING || telemetry.status == VpnStatus.DISCONNECTING

    val selectedServer = uiState.selectedServer
    val (countryName, cityName) = selectedServer?.let { strings.serverLocation(it.id) }
        ?: (strings.fastestAutoName to strings.fastestAutoDesc)

    val statusText = when (telemetry.status) {
        VpnStatus.DISCONNECTED -> strings.statusDisconnected
        VpnStatus.CONNECTING -> strings.statusConnecting
        VpnStatus.CONNECTED -> strings.statusConnected
        VpnStatus.DISCONNECTING -> strings.statusDisconnecting
    }

    val statusColor by animateColorAsState(
        targetValue = when (telemetry.status) {
            VpnStatus.CONNECTED -> CrimsonBright
            VpnStatus.CONNECTING, VpnStatus.DISCONNECTING -> CrimsonPrimary
            VpnStatus.DISCONNECTED -> MutedSlate
        },
        label = "status_color",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isConnected) Color(0xFF140507) else ObsidianBlack,
                        ObsidianBlack,
                    ),
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AsanWordmark()
            LanguageQuickPill(
                currentLanguage = uiState.language,
                onClick = onCycleLanguage,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Subtle Free + Unlimited Badge Strip
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(CarbonCard)
                .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.freeBadge,
                style = MaterialTheme.typography.labelSmall,
                color = CrimsonBright,
            )
            Box(
                modifier = Modifier
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(DimAsh),
            )
            Text(
                text = strings.unlimitedTrafficBadge,
                style = MaterialTheme.typography.labelSmall,
                color = SoftSteel,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Status Line
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = if (isConnected) PureWhite else SoftSteel,
                letterSpacing = 2.sp,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isConnected) strings.connectionProtectedDesc else strings.connectionUnprotectedDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Hero Power Core
        AsanPowerCore(
            status = telemetry.status,
            elapsedSeconds = uiState.elapsedSeconds,
            actionLabel = if (isConnected || isConnecting) strings.tapToDisconnect else strings.tapToConnect,
            onToggle = onToggleConnection,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Active Server Selector Card
        Surface(
            onClick = onOpenServers,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selected_server_card"),
            shape = RoundedCornerShape(16.dp),
            color = CarbonCard,
            border = BorderStroke(1.dp, if (isConnected) CrimsonBorder else HairlineBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianBlack)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = selectedServer?.flagEmoji ?: "⚡",
                        fontSize = 20.sp,
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.selectedLocationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (cityName.isNotEmpty() && selectedServer?.isAuto == false) {
                            "$countryName • $cityName"
                        } else {
                            countryName
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val pingText = selectedServer?.pingMs?.let { "$it ${strings.msUnit}" } ?: "-- ${strings.msUnit}"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isConnected) CrimsonContainer else ObsidianBlack)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = pingText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selectedServer?.pingMs != null) CrimsonBright else MutedSlate,
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = strings.changeServerAction,
                    tint = SoftSteel,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2x2 Minimalist Telemetry Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TelemetryTile(
                icon = Icons.Rounded.ArrowDownward,
                label = strings.downloadLabel,
                value = if (isConnected) formatSpeedBps(telemetry.downloadBps) else "0.0 KB/s",
                accentActive = isConnected && telemetry.downloadBps > 0L,
                modifier = Modifier.weight(1f),
            )
            TelemetryTile(
                icon = Icons.Rounded.ArrowUpward,
                label = strings.uploadLabel,
                value = if (isConnected) formatSpeedBps(telemetry.uploadBps) else "0.0 KB/s",
                accentActive = isConnected && telemetry.uploadBps > 0L,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TelemetryTile(
                icon = Icons.Rounded.AllInclusive,
                label = strings.trafficUsedLabel,
                value = if (isConnected) {
                    "${formatTotalBytes(telemetry.totalBytes)} / ∞"
                } else {
                    strings.unlimitedLabel
                },
                accentActive = isConnected,
                modifier = Modifier.weight(1f),
            )
            TelemetryTile(
                icon = if (telemetry.adShieldActive) Icons.Rounded.Shield else Icons.Rounded.Dns,
                label = strings.dnsResolvedLabel,
                value = if (isConnected) {
                    "${telemetry.dnsQueriesResolved} • ${telemetry.activeDns}"
                } else {
                    telemetry.tunnelIp
                },
                accentActive = isConnected && telemetry.dnsQueriesResolved > 0L,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Public IP Minimal Strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = CarbonCard,
            border = BorderStroke(1.dp, HairlineBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = strings.publicIpLabel,
                        tint = if (isConnected) CrimsonBright else MutedSlate,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = strings.publicIpLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate,
                        )
                        Text(
                            text = when {
                                telemetry.publicIpLoading -> strings.ipRefreshing
                                telemetry.publicIp != null -> telemetry.publicIp
                                else -> strings.ipUnavailable
                            },
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            color = SoftSteel,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRefreshIp)
                        .padding(8.dp)
                        .testTag("refresh_ip_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.refreshPings,
                        tint = SoftSteel,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TelemetryTile(
    icon: ImageVector,
    label: String,
    value: String,
    accentActive: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, if (accentActive) CrimsonBorder else HairlineBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (accentActive) CrimsonBright else MutedSlate,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (accentActive) PureWhite else SoftSteel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
