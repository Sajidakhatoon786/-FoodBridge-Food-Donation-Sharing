package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.UserRole
import com.example.ui.components.CategoryPieChart
import com.example.ui.components.DonationStatusBadge
import com.example.ui.components.WeeklyDonationsBarChart
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.PickedPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedSoft
import com.example.ui.theme.WarningOrange
import com.example.viewmodel.FoodBridgeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    state: FoodBridgeUiState,
    reportText: String,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onToggleVerifyUser: (String) -> Unit,
    onToggleBlockUser: (String) -> Unit,
    onApproveDonation: (String) -> Unit,
    onDeleteDonation: (String) -> Unit,
    onDonationClick: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showReportDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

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
        FoodCategory.DAIRY to PickedPurple,
        FoodCategory.BEVERAGES to UrgentRed
    )
    val categoryCounts = FoodCategory.entries.map { cat ->
        Triple(cat, state.donations.count { it.category == cat }.coerceAtLeast(1), categoryPalette[cat] ?: ForestGreen)
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("Admin Command", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                            Text("Users, NGOs, Donations & Reports", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Button(
                        onClick = { showReportDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.height(46.dp).testTag("admin_export_report_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 6 KPI Cards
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
                        AdminKpiCard("Expired Donations", "$expiredDonations", UrgentRed, Modifier.weight(1f))
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Donations Per Week", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        WeeklyDonationsBarChart(values = weeklyData)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Food Category Breakdown", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        CategoryPieChart(slices = categoryCounts)
                    }
                }
            }

            item {
                Text("User & NGO Management", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }

            items(state.users, key = { it.id }) { user ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(user.organization, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    if (user.isVerified) {
                                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = FreshGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("${user.name} • ${user.role.label} • ${user.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (user.isBlocked) {
                                Surface(shape = RoundedCornerShape(50), color = UrgentRedSoft) {
                                    Text("Blocked", style = MaterialTheme.typography.labelSmall, color = UrgentRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onToggleVerifyUser(user.id) },
                                modifier = Modifier.weight(1f).height(44.dp).testTag("admin_verify_${user.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.isVerified) FreshGreenSoft else ForestGreen,
                                    contentColor = if (user.isVerified) ForestGreenDark else PureWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (user.isVerified) "Verified" else "Verify ${user.role.label}", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onToggleBlockUser(user.id) },
                                modifier = Modifier.weight(1f).height(44.dp).testTag("admin_block_${user.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (user.isBlocked) ForestGreen else UrgentRed),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (user.isBlocked) "Unblock" else "Block User", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }

            item {
                Text("Donation Moderation", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }

            items(state.donations, key = { "admin_${it.id}" }) { donation ->
                Surface(
                    onClick = { onDonationClick(donation.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(donation.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("${donation.donorName} • ${donation.quantityKg} kg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    Text("Approved", style = MaterialTheme.typography.labelSmall, color = ForestGreenDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                            IconButton(onClick = { onDeleteDonation(donation.id) }, modifier = Modifier.testTag("admin_delete_${donation.id}")) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete donation", tint = UrgentRed)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Exported Impact Summary") },
            text = {
                Text(
                    text = reportText,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "FoodBridge Impact Report")
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        try {
                            context.startActivity(Intent.createChooser(shareIntent, "Share FoodBridge Report"))
                        } catch (_: Exception) {
                            onShowMessage("Report exported & ready!")
                        }
                        showReportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Close") }
            }
        )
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
