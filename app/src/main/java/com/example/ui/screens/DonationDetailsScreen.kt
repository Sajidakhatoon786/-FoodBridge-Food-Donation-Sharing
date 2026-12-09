package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DonationStatus
import com.example.model.FoodDonation
import com.example.ui.components.DeliveryTimelineStepper
import com.example.ui.components.DonationStatusBadge
import com.example.ui.components.ExpiryCountdownChip
import com.example.ui.components.FoodImage
import com.example.ui.components.InfoPill
import com.example.ui.components.InteractiveSimulatedMapView
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder

@Composable
fun DonationDetailsScreen(
    donation: FoodDonation,
    currentTimeMillis: Long,
    onBack: () -> Unit,
    onRequestDonation: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            // Big Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                FoodImage(
                    imageKey = donation.imageKey,
                    customUri = donation.customImageUri,
                    contentDescription = donation.title,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.92f),
                    shadowElevation = 4.dp
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkText
                        )
                    }
                }

                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VegNonVegBadge(isVeg = donation.isVeg)
                        Text(
                            text = donation.category.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestGreen
                        )
                    }
                    DonationStatusBadge(status = donation.status)
                }

                Text(
                    text = donation.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DarkText
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoPill(text = "${donation.quantityKg} kg")
                    InfoPill(text = "${donation.servings} meals")
                    InfoPill(text = "${donation.distanceKm} km away")
                }

                Text(
                    text = donation.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedText
                )

                // Donor Info + Rating Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = FreshGreenSoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, tint = ForestGreen)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = donation.donorName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DarkText
                                )
                                if (donation.donorVerified) {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = "Verified",
                                        tint = FreshGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = MutedText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = donation.prepTimeText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = FreshGreenSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${donation.donorRating}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreenDark
                                )
                            }
                        }
                    }
                }

                // Pickup Location + Open in Maps
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = ForestGreen)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pickup Location",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedText
                                )
                                Text(
                                    text = donation.pickupAddress,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DarkText
                                )
                            }
                        }

                        InteractiveSimulatedMapView(
                            donations = listOf(donation),
                            selectedDonationId = donation.id,
                            onSelectPin = {},
                            height = 160.dp
                        )

                        OutlinedButton(
                            onClick = {
                                val geoUri = Uri.parse(
                                    "geo:${donation.latitude},${donation.longitude}?q=${Uri.encode(donation.pickupAddress)}"
                                )
                                val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                                try {
                                    context.startActivity(mapIntent)
                                } catch (_: Exception) {
                                    onShowMessage("Navigation ready: ${donation.pickupAddress} (${donation.distanceKm} km)")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_in_maps_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null, tint = ForestGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open in Maps", color = ForestGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Live Status Timeline
                if (donation.deliveryStage != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Live Rescue Timeline",
                                style = MaterialTheme.typography.titleMedium,
                                color = DarkText
                            )
                            DeliveryTimelineStepper(stage = donation.deliveryStage)
                        }
                    }
                }
            }
        }

        // Bottom Sticky CTA Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            color = PureWhite,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (donation.status) {
                    DonationStatus.AVAILABLE -> {
                        Button(
                            onClick = onRequestDonation,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("details_request_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Request Donation (${donation.servings} Meals)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    DonationStatus.REQUESTED, DonationStatus.ACCEPTED, DonationStatus.PICKED_UP -> {
                        val nextLabel = when (donation.status) {
                            DonationStatus.REQUESTED -> "Approve & Accept Request"
                            DonationStatus.ACCEPTED -> "Confirm Volunteer Pickup"
                            DonationStatus.PICKED_UP -> "Mark as Completed"
                            else -> ""
                        }
                        Button(
                            onClick = onAdvanceStatus,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("details_advance_status_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                        ) {
                            Text(nextLabel, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    DonationStatus.COMPLETED -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = FreshGreenSoft
                        ) {
                            Text(
                                text = "Rescued & Delivered! ${donation.servings} meals saved.",
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestGreenDark,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    DonationStatus.EXPIRED -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = com.example.ui.theme.ExpiredGreySoft
                        ) {
                            Text(
                                text = "Pickup window has expired for food safety.",
                                style = MaterialTheme.typography.titleSmall,
                                color = MutedText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
