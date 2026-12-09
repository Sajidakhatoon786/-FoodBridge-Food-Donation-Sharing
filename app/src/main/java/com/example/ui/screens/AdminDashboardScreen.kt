package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.UserRole
import com.example.ui.components.CategoryPieChart
import com.example.ui.components.DonationStatusBadge
import com.example.ui.components.WeeklyDonationsBarChart
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.MutedText
import com.example.ui.theme.PickedPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedSoft
import com.example.ui.theme.WarningOrange
import com.example.viewmodel.FoodBridgeUiState

@Composable
fun AdminDashboardScreen(
    state: FoodBridgeUiState,
    onToggleVerifyUser: (String) -> Unit,
    onToggleBlockUser: (String) -> Unit,
    onApproveDonation: (String) -> Unit,
    onDeleteDonation: (String) -> Unit,
    onDonationClick: (String) -> Unit
) {
    val activeNgos = state.users.count { it.role == UserRole.NGO && !it.isBlocked }
    val activeVols = state.users.count { it.role == UserRole.VOLUNTEER && !it.isBlocked }
    val completedPickups = state.donations.count { it.status == DonationStatus.COMPLETED }
    val expiredDonations = state.donations.count { it.status == DonationStatus.EXPIRED }

    val weeklyData = listOf(
        "Mon" to 18,
        "Tue" to 24,
        "Wed" to 21,
        "Thu" to 32,
        "Fri" to 29,
        "Sat" to 44,
        "Sun" to (36 + state.donations.size)
    )

    val categoryPalette = mapOf(
        FoodCategory.COOKED to ForestGreen,
        FoodCategory.PACKAGED to FreshGreen,
        FoodCategory.BAKERY to WarningOrange,
        FoodCategory.FRUITS to InfoBlue,
        FoodCategory.SWEETS to PickedPurple
    )
    val categoryCounts = FoodCategory.entries.map { cat ->
        Triple(cat, state.donations.count { it.category == cat }.coerceAtLeast(1), categoryPalette[cat] ?: ForestGreen)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Admin Command Center",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkText
                )
                Text(
                    text = "Real-time platform health, NGO verification & food safety oversight",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText
                )
            }
        }

        // 6 Admin Stats Cards (3 rows of 2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiCard("Total Users", "${state.users.size}", ForestGreen, Modifier.weight(1f))
                    AdminKpiCard("Total Donations", "${state.donations.size}", FreshGreen, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiCard("Active NGOs", "$activeNgos", InfoBlue, Modifier.weight(1f))
                    AdminKpiCard("Active Volunteers", "$activeVols", PickedPurple, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiCard("Completed Pickups", "$completedPickups", ForestGreenDark, Modifier.weight(1f))
                    AdminKpiCard("Expired Batches", "$expiredDonations", UrgentRed, Modifier.weight(1f))
                }
            }
        }

        // Weekly Donations Bar Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Donations Rescued Per Week",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText
                    )
                    WeeklyDonationsBarChart(values = weeklyData)
                }
            }
        }

        // Food Category Pie Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Food Category Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText
                    )
                    CategoryPieChart(slices = categoryCounts)
                }
            }
        }

        // User Management
        item {
            Text(
                text = "User & NGO Verification",
                style = MaterialTheme.typography.titleLarge,
                color = DarkText
            )
        }

        items(state.users, key = { it.id }) { user ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = user.organization,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DarkText
                                )
                                if (user.isVerified) {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = FreshGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${user.name} • ${user.role.label} • ${user.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedText
                            )
                        }
                        if (user.isBlocked) {
                            Surface(shape = RoundedCornerShape(50), color = UrgentRedSoft) {
                                Text(
                                    text = "Blocked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UrgentRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onToggleVerifyUser(user.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("admin_verify_${user.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (user.isVerified) FreshGreenSoft else ForestGreen,
                                contentColor = if (user.isVerified) ForestGreenDark else PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (user.isVerified) "Verified" else "Verify ${user.role.label}",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleBlockUser(user.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("admin_block_${user.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (user.isBlocked) ForestGreen else UrgentRed
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (user.isBlocked) "Unblock" else "Block User",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Donation Management
        item {
            Text(
                text = "Donation Moderation",
                style = MaterialTheme.typography.titleLarge,
                color = DarkText
            )
        }

        items(state.donations, key = { "admin_${it.id}" }) { donation ->
            Surface(
                onClick = { onDonationClick(donation.id) },
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = donation.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = DarkText
                        )
                        Text(
                            text = "${donation.donorName} • ${donation.quantityKg} kg",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                        DonationStatusBadge(status = donation.status)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!donation.isApprovedByAdmin) {
                            Button(
                                onClick = { onApproveDonation(donation.id) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Approve", style = MaterialTheme.typography.labelSmall)
                            }
                        } else {
                            Surface(shape = RoundedCornerShape(10.dp), color = FreshGreenSoft) {
                                Text(
                                    text = "Approved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestGreenDark,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteDonation(donation.id) },
                            modifier = Modifier.testTag("admin_delete_${donation.id}")
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete donation",
                                tint = UrgentRed
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SubtleBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}
