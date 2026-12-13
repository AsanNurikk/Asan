package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.VpnStatus
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DimAsh
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSteel
import com.example.ui.theme.VoidSurface

/**
 * Renders the signature ASAN wordmark: white A, crimson red S, white A, white N.
 */
@Composable
fun AsanWordmark(
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 22,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PureWhite)) { append("A") }
                withStyle(SpanStyle(color = CrimsonPrimary)) { append("S") }
                withStyle(SpanStyle(color = PureWhite)) { append("AN") }
            },
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            letterSpacing = 3.sp,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "VPN",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (fontSizeSp * 0.55f).sp,
            color = MutedSlate,
            letterSpacing = 1.5.sp,
        )
    }
}

@Composable
fun LanguageQuickPill(
    currentLanguage: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_quick_pill"),
        shape = RoundedCornerShape(10.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary),
            )
            Text(
                text = currentLanguage.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = SoftSteel,
            )
        }
    }
}

@Composable
fun AsanPowerCore(
    status: VpnStatus,
    elapsedSeconds: Long,
    actionLabel: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "power_press_scale",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "power_ring_transition")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "connecting_spin",
    )
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "connected_pulse",
    )

    val isConnected = status == VpnStatus.CONNECTED
    val isTransitioning = status == VpnStatus.CONNECTING || status == VpnStatus.DISCONNECTING

    val coreColor by animateColorAsState(
        targetValue = when (status) {
            VpnStatus.CONNECTED -> CrimsonContainer
            VpnStatus.CONNECTING, VpnStatus.DISCONNECTING -> Color(0xFF190A0C)
            VpnStatus.DISCONNECTED -> VoidSurface
        },
        animationSpec = tween(260),
        label = "core_bg",
    )

    val iconTint by animateColorAsState(
        targetValue = when (status) {
            VpnStatus.CONNECTED -> PureWhite
            VpnStatus.CONNECTING, VpnStatus.DISCONNECTING -> CrimsonBright
            VpnStatus.DISCONNECTED -> SoftSteel
        },
        animationSpec = tween(260),
        label = "icon_tint",
    )

    Box(
        modifier = modifier
            .size(212.dp)
            .scale(pressScale)
            .semantics { contentDescription = actionLabel }
            .testTag("vpn_power_button"),
        contentAlignment = Alignment.Center,
    ) {
        // Outer ambient and ring canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f

            if (isConnected) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CrimsonPrimary.copy(alpha = 0.28f * pulseFactor),
                            CrimsonDeep.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = maxRadius,
                    ),
                    radius = maxRadius,
                    center = center,
                )
            }

            // Static outer hairline ring
            drawCircle(
                color = if (isConnected) CrimsonPrimary.copy(alpha = 0.45f) else HairlineBorder,
                radius = maxRadius - 12.dp.toPx(),
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Active / Spinner arc
            val arcRadius = maxRadius - 20.dp.toPx()
            val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            when {
                isTransitioning -> {
                    drawArc(
                        color = CrimsonBright,
                        startAngle = spinAngle,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                isConnected -> {
                    drawCircle(
                        color = CrimsonPrimary,
                        radius = arcRadius,
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                }
                else -> {
                    drawArc(
                        color = CrimsonPrimary.copy(alpha = 0.65f),
                        startAngle = -135f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
        }

        // Tactile Center Disc
        Box(
            modifier = Modifier
                .size(148.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isConnected) {
                            listOf(CrimsonContainer, ObsidianBlack)
                        } else {
                            listOf(CarbonCard, ObsidianBlack)
                        },
                    ),
                )
                .border(
                    width = 1.dp,
                    color = if (isConnected) CrimsonBorder else HairlineBorder,
                    shape = CircleShape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = CrimsonBright),
                    role = Role.Button,
                    onClick = onToggle,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = actionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(42.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (isConnected) {
                    Text(
                        text = formatDuration(elapsedSeconds),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PureWhite,
                        letterSpacing = 1.sp,
                    )
                } else {
                    Text(
                        text = actionLabel,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.sp,
                        color = if (isTransitioning) CrimsonBright else DimAsh,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}

fun formatDuration(totalSeconds: Long): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hrs, mins, secs)
}

fun formatSpeedBps(bps: Long): String {
    if (bps <= 0L) return "0.0 KB/s"
    val kbps = bps / 8.0 / 1024.0
    return if (kbps >= 1024.0) {
        String.format("%.2f MB/s", kbps / 1024.0)
    } else {
        String.format("%.1f KB/s", kbps)
    }
}

fun formatTotalBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}
