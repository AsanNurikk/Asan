package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalAppStrings
import com.example.model.ServerRegion
import com.example.model.VpnServer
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
fun ServersScreen(
    uiState: AsanUiState,
    onSelectServer: (String) -> Unit,
    onSelectRegion: (ServerRegion) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefreshPings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val query = uiState.searchQuery.trim().lowercase()

    val displayedServers = uiState.filteredServers.filter { server ->
        if (query.isEmpty()) true
        else {
            val (country, city) = strings.serverLocation(server.id)
            country.lowercase().contains(query) ||
                city.lowercase().contains(query) ||
                server.countryCode.lowercase().contains(query)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(top = 16.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.serversTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )

            Surface(
                onClick = onRefreshPings,
                shape = RoundedCornerShape(10.dp),
                color = CarbonCard,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.testTag("refresh_pings_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (uiState.isRefreshingPings) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = CrimsonBright,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.refreshPings,
                            tint = CrimsonBright,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = strings.refreshPings,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftSteel,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Input
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("server_search_input"),
            singleLine = true,
            placeholder = {
                Text(
                    text = strings.serversSearchHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = strings.serversSearchHint,
                    tint = MutedSlate,
                )
            },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.backLabel,
                            tint = SoftSteel,
                        )
                    }
                }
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

        Spacer(modifier = Modifier.height(12.dp))

        // Region Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val regions = listOf(
                ServerRegion.ALL to strings.regionAll,
                ServerRegion.EUROPE to strings.regionEurope,
                ServerRegion.ASIA to strings.regionAsia,
                ServerRegion.AMERICAS to strings.regionAmericas,
            )
            items(regions) { (region, label) ->
                val selected = uiState.selectedRegion == region
                Surface(
                    onClick = { onSelectRegion(region) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) CrimsonContainer else CarbonCard,
                    border = BorderStroke(1.dp, if (selected) CrimsonBorder else HairlineBorder),
                    modifier = Modifier.testTag("region_chip_${region.name.lowercase()}"),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) PureWhite else SoftSteel,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Server List
        if (displayedServers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = strings.noServersFound,
                        tint = DimAsh,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.noServersFound,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(displayedServers, key = { it.id }) { server ->
                    val isSelected = uiState.selectedServerId == server.id
                    ServerRowCard(
                        server = server,
                        isSelected = isSelected,
                        onClick = { onSelectServer(server.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ServerRowCard(
    server: VpnServer,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val (country, city) = strings.serverLocation(server.id)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("server_item_${server.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) CrimsonContainer.copy(alpha = 0.55f) else CarbonCard,
        border = BorderStroke(1.dp, if (isSelected) CrimsonPrimary else HairlineBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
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
                    text = server.flagEmoji,
                    fontSize = 20.sp,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = country,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) PureWhite else SoftSteel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(CrimsonContainer)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = strings.freeTag,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = CrimsonBright,
                        )
                    }
                }
                if (city.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$city • ${server.bandwidthGbps} Gbps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val pingLabel = when {
                    server.isProbing -> "..."
                    server.pingMs != null -> "${server.pingMs} ${strings.msUnit}"
                    else -> "-- ${strings.msUnit}"
                }
                Text(
                    text = pingLabel,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = when {
                        server.pingMs != null && server.pingMs < 120 -> CrimsonBright
                        server.pingMs != null -> SoftSteel
                        else -> MutedSlate
                    },
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${strings.loadLabel} ${server.loadPercent}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = DimAsh,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) CrimsonPrimary else ObsidianBlack)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) CrimsonPrimary else HairlineBorder,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = country,
                        tint = PureWhite,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
