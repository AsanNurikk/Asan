package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.model.AppLanguage
import com.example.ui.AsanUiState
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
fun SettingsScreen(
    uiState: AsanUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleAdShield: (Boolean) -> Unit,
    onToggleAutoConnect: (Boolean) -> Unit,
    onOpenSplitTunneling: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = strings.settingsTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Language Section (EN / KK / RU)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = strings.languageSectionTitle,
                tint = CrimsonBright,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = strings.languageSectionTitle,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.languageSectionDesc,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlate,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = uiState.language == lang
                Surface(
                    onClick = { onSelectLanguage(lang) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lang_option_${lang.code}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) CrimsonContainer else CarbonCard,
                    border = BorderStroke(1.dp, if (selected) CrimsonPrimary else HairlineBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = lang.shortLabel,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) CrimsonBright else MutedSlate,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = lang.nativeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) PureWhite else SoftSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = strings.securitySectionTitle,
            style = MaterialTheme.typography.titleMedium,
            color = SoftSteel,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // DNS Ad-Shield Toggle
        SettingsToggleCard(
            icon = Icons.Rounded.Shield,
            title = strings.adShieldTitle,
            subtitle = strings.adShieldDesc,
            checked = uiState.adShieldEnabled,
            onCheckedChange = onToggleAdShield,
            testTag = "ad_shield_switch",
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Split Tunneling Row
        Surface(
            onClick = onOpenSplitTunneling,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("split_tunnel_row"),
            shape = RoundedCornerShape(16.dp),
            color = CarbonCard,
            border = BorderStroke(1.dp, HairlineBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBlack)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = strings.splitTunnelTitle,
                        tint = CrimsonBright,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.splitTunnelTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.splitTunnelAppsCount(uiState.excludedPackages.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = strings.splitTunnelTitle,
                    tint = SoftSteel,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Auto-Connect Toggle
        SettingsToggleCard(
            icon = Icons.Rounded.Bolt,
            title = strings.autoConnectTitle,
            subtitle = strings.autoConnectDesc,
            checked = uiState.autoConnectOnLaunch,
            onCheckedChange = onToggleAutoConnect,
            testTag = "auto_connect_switch",
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Engine & Free Tier Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = CarbonCard,
            border = BorderStroke(1.dp, CrimsonBorder.copy(alpha = 0.6f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoLine(
                    icon = Icons.Rounded.Tune,
                    label = strings.protocolTitle,
                    value = strings.protocolValue,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(HairlineBorder),
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoLine(
                    icon = Icons.Rounded.VerifiedUser,
                    label = strings.planTitle,
                    value = strings.planValue,
                    highlightValue = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun SplitTunnelScreen(
    uiState: AsanUiState,
    onToggleApp: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val query = uiState.appSearchQuery.trim().lowercase()
    val filteredApps = uiState.installedApps.filter { app ->
        query.isEmpty() ||
            app.appName.lowercase().contains(query) ||
            app.packageName.lowercase().contains(query)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(top = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("split_tunnel_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backLabel,
                    tint = PureWhite,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = strings.splitTunnelScreenTitle,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }

        Text(
            text = strings.splitTunnelScreenHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSlate,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        )

        OutlinedTextField(
            value = uiState.appSearchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            singleLine = true,
            placeholder = {
                Text(
                    text = strings.splitTunnelSearchHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = strings.splitTunnelSearchHint,
                    tint = MutedSlate,
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CarbonCard,
                unfocusedContainerColor = CarbonCard,
                focusedBorderColor = CrimsonPrimary,
                unfocusedBorderColor = HairlineBorder,
                focusedTextColor = PureWhite,
                unfocusedTextColor = SoftSteel,
                cursorColor = CrimsonPrimary,
            ),
        )

        if (uiState.appsLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = CrimsonPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleApp(app.packageName) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (app.isExcluded) CrimsonContainer.copy(alpha = 0.4f) else CarbonCard,
                        border = BorderStroke(
                            1.dp,
                            if (app.isExcluded) CrimsonBorder else HairlineBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (app.isExcluded) PureWhite else SoftSteel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DimAsh,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Checkbox(
                                checked = app.isExcluded,
                                onCheckedChange = { onToggleApp(app.packageName) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CrimsonPrimary,
                                    uncheckedColor = MutedSlate,
                                    checkmarkColor = PureWhite,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, if (checked) CrimsonBorder else HairlineBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBlack)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (checked) CrimsonBright else SoftSteel,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureWhite,
                    checkedTrackColor = CrimsonPrimary,
                    uncheckedThumbColor = SoftSteel,
                    uncheckedTrackColor = ObsidianBlack,
                    uncheckedBorderColor = HairlineBorder,
                ),
            )
        }
    }
}

@Composable
private fun InfoLine(
    icon: ImageVector,
    label: String,
    value: String,
    highlightValue: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlightValue) CrimsonBright else MutedSlate,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = if (highlightValue) PureWhite else SoftSteel,
            )
        }
    }
}
