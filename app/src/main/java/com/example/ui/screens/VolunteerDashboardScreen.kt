package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodDonation
import com.example.ui.components.DeliveryTimelineStepper
import com.example.ui.components.ExpiryCountdownChip
import com.example.ui.components.InfoPill
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.FoodBridgeUiState

@Composable
fun VolunteerDashboardScreen(
    state: FoodBridgeUiState,
    onAcceptTask: (String) -> Unit,
    onAdvanceDelivery: (String) -> Unit,
    onDonationClick: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Available Tasks", "Accepted", "Completed")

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

    val mealsSaved = state.currentUser?.mealsImpacted ?: 142
    val displayedList = when (selectedTab) {
        0 -> availableTasks
        1 -> acceptedTasks
        else -> completedTasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        // Impact Banner + Tabs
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
                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        color = FreshGreenSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Impact Trophy",
                                tint = ForestGreenDark,
                                modifier = Modifier.size(28.dp)
                            )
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
                            text = "${completedTasks.size} deliveries completed • ${(mealsSaved * 0.65).toInt()} kg CO₂ avoided",
                            style = MaterialTheme.typography.bodySmall,
                            color = FreshGreenSoft
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CreamSurfaceVariant,
                contentColor = ForestGreen
            ) {
                tabs.forEachIndexed { index, title ->
                    val count = when (index) {
                        0 -> availableTasks.size
                        1 -> acceptedTasks.size
                        else -> completedTasks.size
                    }
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = "$title ($count)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("volunteer_tab_$index")
                    )
                }
            }
        }

        if (displayedList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeliveryDining,
                        contentDescription = null,
                        tint = FreshGreen,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = when (selectedTab) {
                            0 -> "No pickup tasks available right now"
                            1 -> "No active deliveries in progress"
                            else -> "No completed tasks yet"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText
                    )
                    Text(
                        text = "Check the Available Tasks tab to rescue nearby surplus batches.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(displayedList, key = { it.id }) { task ->
                    VolunteerTaskCard(
                        donation = task,
                        currentTimeMillis = state.currentTimeMillis,
                        isAcceptedTab = selectedTab == 1,
                        isCompletedTab = selectedTab == 2,
                        onCardClick = { onDonationClick(task.id) },
                        onAccept = {
                            onAcceptTask(task.id)
                            selectedTab = 1
                        },
                        onAdvanceDelivery = { onAdvanceDelivery(task.id) }
                    )
                }
            }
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
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = donation.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkText,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status
                )
            }

            // Route Box: Pickup -> Drop
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamBackground,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Pickup",
                            tint = ForestGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Pickup: ${donation.pickupAddress}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkText
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Drop",
                            tint = FreshGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Drop: ${donation.dropLocation}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestGreenDark
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("volunteer_action_${donation.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(
                        imageVector = if (donation.deliveryStage == DeliveryStage.ON_THE_WAY) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.Route
                        },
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
