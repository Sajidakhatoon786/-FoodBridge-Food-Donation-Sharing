package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NoFood
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.ui.components.FoodDonationCard
import com.example.ui.components.InteractiveSimulatedMapView
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.FoodBridgeUiState

@Composable
fun ExploreNgoScreen(
    state: FoodBridgeUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (FoodCategory?) -> Unit,
    onToggleVegOnly: () -> Unit,
    onSelectMaxDistance: (Float?) -> Unit,
    onToggleUrgentOnly: () -> Unit,
    onToggleSmartMatch: () -> Unit,
    onToggleMapView: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onDonationClick: (String) -> Unit,
    onRequestDonation: (String) -> Unit
) {
    val filteredDonations = remember(
        state.donations,
        state.searchQuery,
        state.selectedCategory,
        state.vegOnlyFilter,
        state.maxDistanceFilterKm,
        state.urgentOnlyFilter,
        state.smartMatchEnabled,
        state.currentTimeMillis
    ) {
        val base = state.donations.filter { d ->
            d.isApprovedByAdmin &&
                d.status != DonationStatus.COMPLETED &&
                d.status != DonationStatus.EXPIRED &&
                (state.searchQuery.isBlank() ||
                    d.title.contains(state.searchQuery, ignoreCase = true) ||
                    d.donorName.contains(state.searchQuery, ignoreCase = true) ||
                    d.pickupAddress.contains(state.searchQuery, ignoreCase = true)) &&
                (state.selectedCategory == null || d.category == state.selectedCategory) &&
                (!state.vegOnlyFilter || d.isVeg) &&
                (state.maxDistanceFilterKm == null || d.distanceKm <= state.maxDistanceFilterKm) &&
                (!state.urgentOnlyFilter || (d.expiresAtMillis - state.currentTimeMillis) <= 2 * 3600_000L)
        }
        if (state.smartMatchEnabled) {
            // Smart Matching: prioritizes shortest expiry urgency + nearest distance
            base.sortedWith(
                compareBy<com.example.model.FoodDonation> {
                    val minsLeft = ((it.expiresAtMillis - state.currentTimeMillis) / 60_000L).coerceAtLeast(0L)
                    (minsLeft / 20L) + (it.distanceKm * 2f).toLong()
                }.thenBy { it.distanceKm }
            )
        } else {
            base.sortedByDescending { it.createdAtMillis }
        }
    }

    var mapSelectedId by remember { mutableStateOf<String?>(null) }
    val selectedMapDonation = filteredDonations.find { it.id == mapSelectedId } ?: filteredDonations.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Header + Search + List/Map Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore Surplus Food",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DarkText
                    )
                    Text(
                        text = "${filteredDonations.size} active batches near you",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }

                // List <-> Map Toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        Surface(
                            onClick = { onToggleMapView(false) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (!state.isMapView) ForestGreen else PureWhite,
                            modifier = Modifier.testTag("explore_list_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.FormatListBulleted,
                                    contentDescription = "List view",
                                    tint = if (!state.isMapView) PureWhite else DarkText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "List",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!state.isMapView) PureWhite else DarkText
                                )
                            }
                        }
                        Surface(
                            onClick = { onToggleMapView(true) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (state.isMapView) ForestGreen else PureWhite,
                            modifier = Modifier.testTag("explore_map_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Map,
                                    contentDescription = "Map view",
                                    tint = if (state.isMapView) PureWhite else DarkText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Map",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.isMapView) PureWhite else DarkText
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search biryani, thali, bakery, location...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = SubtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explore_search_input")
            )

            // Smart Matching + Filter Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.smartMatchEnabled,
                    onClick = onToggleSmartMatch,
                    leadingIcon = {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Smart Match") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ForestGreen,
                        selectedLabelColor = PureWhite,
                        selectedLeadingIconColor = PureWhite
                    ),
                    modifier = Modifier.testTag("smart_match_chip")
                )
                FilterChip(
                    selected = state.vegOnlyFilter,
                    onClick = onToggleVegOnly,
                    label = { Text("Pure Veg") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FreshGreenSoft,
                        selectedLabelColor = ForestGreenDark
                    )
                )
                FilterChip(
                    selected = state.urgentOnlyFilter,
                    onClick = onToggleUrgentOnly,
                    label = { Text("Urgent < 2h") }
                )
                FilterChip(
                    selected = state.maxDistanceFilterKm == 2.5f,
                    onClick = {
                        onSelectMaxDistance(if (state.maxDistanceFilterKm == 2.5f) null else 2.5f)
                    },
                    label = { Text("< 2.5 km") }
                )
                FoodCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = {
                            onSelectCategory(if (state.selectedCategory == cat) null else cat)
                        },
                        label = { Text(cat.label) }
                    )
                }
            }
        }

        if (filteredDonations.isEmpty()) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(84.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = FreshGreenSoft
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.NoFood,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No donations nearby, check later",
                    style = MaterialTheme.typography.titleLarge,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try widening your distance or clearing active dietary filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onResetFilters,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Reset Filters", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            }
        } else if (state.isMapView) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InteractiveSimulatedMapView(
                    donations = filteredDonations,
                    selectedDonationId = selectedMapDonation?.id,
                    onSelectPin = { mapSelectedId = it.id },
                    height = 310.dp
                )
                if (selectedMapDonation != null) {
                    FoodDonationCard(
                        donation = selectedMapDonation,
                        currentTimeMillis = state.currentTimeMillis,
                        onCardClick = { onDonationClick(selectedMapDonation.id) },
                        actionLabel = if (selectedMapDonation.status == DonationStatus.AVAILABLE) "Request" else "Details",
                        onActionClick = {
                            if (selectedMapDonation.status == DonationStatus.AVAILABLE) {
                                onRequestDonation(selectedMapDonation.id)
                            } else {
                                onDonationClick(selectedMapDonation.id)
                            }
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredDonations, key = { it.id }) { donation ->
                    val actionText = when (donation.status) {
                        DonationStatus.AVAILABLE -> "Request Food"
                        else -> "View Status"
                    }
                    FoodDonationCard(
                        donation = donation,
                        currentTimeMillis = state.currentTimeMillis,
                        onCardClick = { onDonationClick(donation.id) },
                        actionLabel = actionText,
                        onActionClick = {
                            if (donation.status == DonationStatus.AVAILABLE) {
                                onRequestDonation(donation.id)
                            } else {
                                onDonationClick(donation.id)
                            }
                        }
                    )
                }
            }
        }
    }
}
