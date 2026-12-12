package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DonationStatus
import com.example.model.FoodDonation
import com.example.model.Testimonial
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.DeveloperCreditFooter
import com.example.ui.components.ExpiryCountdownChip
import com.example.ui.components.FoodImage
import com.example.ui.components.ShimmerDonationSkeleton
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedSoft
import com.example.viewmodel.FoodBridgeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: FoodBridgeUiState,
    onRefresh: () -> Unit,
    onDonateFoodClick: () -> Unit,
    onFindFoodClick: () -> Unit,
    onUrgentBannerClick: () -> Unit,
    onDonationClick: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val featured = state.donations.filter {
        it.status == DonationStatus.AVAILABLE || it.status == DonationStatus.REQUESTED
    }.sortedBy { it.expiresAtMillis }.take(5)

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Smart Feature D: Red Expiry Alert Banner when <1h batches exist
            if (state.urgentExpiringCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUrgentBannerClick()
                            }
                            .testTag("home_expiry_alert_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = UrgentRedSoft,
                        border = BorderStroke(1.5.dp, UrgentRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(38.dp),
                                shape = CircleShape,
                                color = UrgentRed
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = "Expiry Alert",
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EXPIRY ALERT: ${state.urgentExpiringCount} Batch(es) < 1 Hour Left",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = UrgentRed,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to claim urgent surplus before it expires!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UrgentRed
                                )
                            }
                        }
                    }
                }
            }

            // 1. Hero Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.background(
                            Brush.linearGradient(listOf(ForestGreen, ForestGreenDark))
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_food_share),
                                contentDescription = "Surplus food rescue",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ForestGreen.copy(alpha = 0.88f))
                                        )
                                    )
                            )
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp),
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "India's Hyperlocal Food Rescue",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreenDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Good Food Deserves a Second Chance.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "Connect surplus kitchen meals with verified NGOs and volunteer riders in minutes before expiry.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FreshGreenSoft
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDonateFoodClick()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_donate_cta"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PureWhite,
                                        contentColor = ForestGreenDark
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddCircleOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Donate Food", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onFindFoodClick()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_find_cta"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, FreshGreenSoft),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Find Food", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Animated Impact Counters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Live Community Impact",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ImpactStatTile(
                            title = "Meals Saved",
                            value = state.totalMealsSaved,
                            icon = Icons.Default.Restaurant,
                            highlight = true,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactStatTile(
                            title = "Food Donors",
                            value = state.impactStats.foodDonors,
                            icon = Icons.Default.Handshake,
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ImpactStatTile(
                            title = "NGO Partners",
                            value = state.impactStats.ngoPartners,
                            icon = Icons.Default.VolunteerActivism,
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactStatTile(
                            title = "Volunteers",
                            value = state.impactStats.activeVolunteers,
                            icon = Icons.Default.Groups,
                            highlight = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Featured Donations (with Shimmer when refreshing)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Featured Surplus Near You",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(onClick = onFindFoodClick) {
                            Text("Explore All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (state.isRefreshing) {
                        ShimmerDonationSkeleton()
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(featured, key = { it.id }) { donation ->
                                FeaturedDonationCard(
                                    donation = donation,
                                    currentTimeMillis = state.currentTimeMillis,
                                    onClick = { onDonationClick(donation.id) }
                                )
                            }
                        }
                    }
                }
            }

            // 4. How It Works (3 Steps)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "How FoodBridge Works",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    HowItWorksStep(
                        stepNumber = "1",
                        title = "List Surplus Food",
                        description = "Restaurants, hotels, and hosts post quantity, veg tag, AI freshness score, and pickup deadline.",
                        icon = Icons.Default.Restaurant
                    )
                    HowItWorksStep(
                        stepNumber = "2",
                        title = "Connect with Nearby NGOs",
                        description = "Smart Haversine matching alerts verified shelters closest to the kitchen sorted by urgency.",
                        icon = Icons.Default.VolunteerActivism
                    )
                    HowItWorksStep(
                        stepNumber = "3",
                        title = "Pick Up & Deliver",
                        description = "Volunteer riders accept the task and deliver meals with live 4-stage tracking.",
                        icon = Icons.Default.DeliveryDining
                    )
                }
            }

            // 5. Testimonials
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Stories From Our Bridge",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.testimonials, key = { it.id }) { testimonial ->
                            TestimonialCard(testimonial = testimonial)
                        }
                    }
                }
            }

            // 6. Required Clickable Developer Credit Footer
            item {
                DeveloperCreditFooter(onMessage = onShowMessage)
            }
        }
    }
}

@Composable
private fun ImpactStatTile(
    title: String,
    value: Int,
    icon: ImageVector,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (highlight) FreshGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = if (highlight) ForestGreen else FreshGreenSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (highlight) PureWhite else ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            AnimatedCounterText(
                targetValue = value,
                style = MaterialTheme.typography.headlineSmall,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeaturedDonationCard(
    donation: FoodDonation,
    currentTimeMillis: Long,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(246.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(128.dp)) {
                FoodImage(
                    imageKey = donation.imageKey,
                    customUri = donation.customImageUri,
                    contentDescription = donation.title,
                    modifier = Modifier.fillMaxSize()
                )
                VegNonVegBadge(
                    isVeg = donation.isVeg,
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                )
                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = donation.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${donation.donorName} • ${donation.distanceKm} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${donation.quantityKg} kg • ${donation.servings} meals",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HowItWorksStep(
    stepNumber: String,
    title: String,
    description: String,
    icon: ImageVector
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FreshGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = ForestGreen)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "$stepNumber. $title", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TestimonialCard(testimonial: Testimonial) {
    Surface(
        modifier = Modifier.width(276.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.FormatQuote, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(26.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                    Text("${testimonial.rating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                }
            }
            Text("\"${testimonial.quote}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Column {
                Text(testimonial.author, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(testimonial.roleLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
