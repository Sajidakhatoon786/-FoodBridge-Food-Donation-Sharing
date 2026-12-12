package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodDonation
import com.example.ui.components.DeliveryTimelineStepper
import com.example.ui.components.DonationStatusBadge
import com.example.ui.components.ExpiryCountdownChip
import com.example.ui.components.InfoPill
import com.example.ui.components.ShimmerDonationSkeleton
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.PureWhite
import com.example.viewmodel.FoodBridgeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolunteerDashboardScreen(
    state: FoodBridgeUiState,
    onRefresh: () -> Unit,
    onAcceptTask: (String) -> Unit,
    onAdvanceDelivery: (String) -> Unit,
    onDonationClick: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var historyStatusFilter by remember { mutableStateOf<DonationStatus?>(null) }
    val tabs = listOf("Available", "Accepted", "Completed", "History")

    val availableTasks = state.donations.filter {
        (it.status == DonationStatus.AVAILABLE ||
            it.status == DonationStatus.REQUESTED ||
            (it.status == DonationStatus.ACCEPTED && it.assignedVolunteerId == null)) &&
            it.status != DonationStatus.EXPIRED
    }
    val acceptedTasks = state.donations.filter {
        (it.status == DonationStatus.ACCEPTED && it.assignedVolunteerId != null) ||
            it.status == DonationStatus.PICKED_UP
    }
    val completedTasks = state.donations.filter {
        it.status == DonationStatus.COMPLETED
    }
    val historyItems = state.donations.filter {
        historyStatusFilter == null || it.status == historyStatusFilter
    }

    val mealsSaved = state.currentUser?.mealsImpacted ?: 142
    val displayedList = when (selectedTab) {
        0 -> availableTasks
        1 -> acceptedTasks
        2 -> completedTasks
        else -> historyItems
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ForestGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(modifier = Modifier.size(52.dp), shape = CircleShape, color = FreshGreenSoft) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Impact Trophy", tint = ForestGreenDark, modifier = Modifier.size(28.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "You saved $mealsSaved meals",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${completedTasks.size} deliveries • ${(mealsSaved * 0.28f * 2.5f).toInt()} kg CO₂ avoided",
                            style = MaterialTheme.typography.bodySmall,
                            color = FreshGreenSoft
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = ForestGreen
            ) {
                tabs.forEachIndexed { index, title ->
                    val count = when (index) {
                        0 -> availableTasks.size
                        1 -> acceptedTasks.size
                        2 -> completedTasks.size
                        else -> state.donations.size
                    }
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = "$title ($count)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("volunteer_tab_$index")
                    )
                }
            }

            if (selectedTab == 3) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = historyStatusFilter == null,
                        onClick = { historyStatusFilter = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ForestGreen, selectedLabelColor = PureWhite)
                    )
                    DonationStatus.entries.forEach { st ->
                        FilterChip(
                            selected = historyStatusFilter == st,
                            onClick = { historyStatusFilter = if (historyStatusFilter == st) null else st },
                            label = { Text(st.label) }
                        )
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            if (state.isRefreshing) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(2) { ShimmerDonationSkeleton() }
                }
            } else if (displayedList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (selectedTab == 3) Icons.Default.History else Icons.Default.DeliveryDining,
                            contentDescription = null,
                            tint = FreshGreen,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = when (selectedTab) {
                                0 -> "No pickup tasks available right now"
                                1 -> "No active deliveries in progress"
                                2 -> "No completed tasks yet"
                                else -> "No donations match this history filter"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(displayedList, key = { "${selectedTab}_${it.id}" }) { task ->
                        if (selectedTab == 3) {
                            HistoryItemCard(
                                donation = task,
                                onClick = { onDonationClick(task.id) }
                            )
                        } else {
                            VolunteerTaskCard(
                                donation = task,
                                currentTimeMillis = state.currentTimeMillis,
                                isAcceptedTab = selectedTab == 1,
                                isCompletedTab = selectedTab == 2,
                                onCardClick = { onDonationClick(task.id) },
                                onAccept = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAcceptTask(task.id)
                                    selectedTab = 1
                                },
                                onAdvanceDelivery = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAdvanceDelivery(task.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    donation: FoodDonation,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(donation.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "${donation.donorName} -> ${donation.requestedByNgo ?: donation.dropLocation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${donation.quantityKg} kg • ${donation.servings} meals • Slot: ${donation.selectedPickupSlot}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            DonationStatusBadge(status = donation.status)
        }
    }
}

@Composable
private fun VolunteerTaskCard(
    donation: FoodDonation,
    currentTimeMillis: Long,
    isAcceptedTab: Boolean,
    isCompletedTab: Boolean,
    onCardClick: () -> Unit,
    onAccept: () -> Unit,
    onAdvanceDelivery: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag("volunteer_task_${donation.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = donation.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Pickup", tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Text("Pickup: ${donation.pickupAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Drop", tint = FreshGreen, modifier = Modifier.size(16.dp))
                        Text("Drop: ${donation.dropLocation}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = "Slot", tint = ForestGreen, modifier = Modifier.size(15.dp))
                        Text("Pickup Slot: ${donation.selectedPickupSlot} (${donation.pickupWindow})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                InfoPill(text = "${donation.distanceKm} km route")
                InfoPill(text = "${donation.quantityKg} kg • ${donation.servings} meals")
            }

            if (isAcceptedTab || isCompletedTab) {
                DeliveryTimelineStepper(
                    stage = donation.deliveryStage ?: if (isCompletedTab) DeliveryStage.DELIVERED else DeliveryStage.ACCEPTED
                )
            }

            if (!isCompletedTab) {
                val (buttonText, onClickAction) = if (!isAcceptedTab) {
                    "Accept Pickup Task" to onAccept
                } else {
                    when (donation.deliveryStage ?: DeliveryStage.ACCEPTED) {
                        DeliveryStage.ACCEPTED -> "Start Pickup" to onAdvanceDelivery
                        DeliveryStage.PICKED_UP -> "Mark On The Way" to onAdvanceDelivery
                        DeliveryStage.ON_THE_WAY -> "Mark Delivered" to onAdvanceDelivery
                        DeliveryStage.DELIVERED -> "Delivered" to {}
                    }
                }
                Button(
                    onClick = onClickAction,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("volunteer_action_${donation.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(
                        imageVector = if (donation.deliveryStage == DeliveryStage.ON_THE_WAY) Icons.Default.CheckCircle else Icons.Default.Route,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(buttonText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
