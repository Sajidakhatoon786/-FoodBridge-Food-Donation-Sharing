package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppNotification
import com.example.model.AppUser
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.FoodDonation
import com.example.model.FoodImageKey
import com.example.model.MapPinLocation
import com.example.model.UserRole
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.DarkText
import com.example.ui.theme.ExpiredGrey
import com.example.ui.theme.ExpiredGreySoft
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.NonVegBrown
import com.example.ui.theme.PickedPurple
import com.example.ui.theme.PickedPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedSoft
import com.example.ui.theme.VegGreen
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeSoft
import kotlin.math.max

fun formatCountdown(expiresAtMillis: Long, currentTimeMillis: Long): Pair<String, Boolean> {
    val diff = expiresAtMillis - currentTimeMillis
    if (diff <= 0L) return "Expired" to true
    val totalSeconds = diff / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    val isUrgent = totalSeconds < 3600L
    val formatted = if (hours > 0) {
        String.format("%02dh %02dm %02ds", hours, minutes, seconds)
    } else {
        String.format("%02dm %02ds", minutes, seconds)
    }
    return formatted to isUrgent
}

@Composable
fun FoodImage(
    imageKey: FoodImageKey,
    customUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!customUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(customUri),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val drawableRes = when (imageKey) {
            FoodImageKey.BIRYANI -> R.drawable.img_food_biryani
            FoodImageKey.THALI -> R.drawable.img_food_thali
            FoodImageKey.BAKERY -> R.drawable.img_food_bakery
            FoodImageKey.HERO -> R.drawable.img_hero_food_share
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun VegNonVegBadge(isVeg: Boolean, modifier: Modifier = Modifier) {
    val color = if (isVeg) VegGreen else NonVegBrown
    Surface(
        modifier = modifier.size(20.dp),
        shape = RoundedCornerShape(5.dp),
        color = PureWhite,
        border = BorderStroke(1.5.dp, color)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun DonationStatusBadge(status: DonationStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        DonationStatus.AVAILABLE -> FreshGreenSoft to ForestGreen
        DonationStatus.REQUESTED -> WarningOrangeSoft to WarningOrange
        DonationStatus.ACCEPTED -> InfoBlueSoft to InfoBlue
        DonationStatus.PICKED_UP -> PickedPurpleSoft to PickedPurple
        DonationStatus.COMPLETED -> ForestGreen to PureWhite
        DonationStatus.EXPIRED -> ExpiredGreySoft to ExpiredGrey
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ExpiryCountdownChip(
    expiresAtMillis: Long,
    currentTimeMillis: Long,
    status: DonationStatus,
    modifier: Modifier = Modifier
) {
    val (timeText, isUrgent) = if (status == DonationStatus.COMPLETED) {
        "Saved!" to false
    } else if (status == DonationStatus.EXPIRED) {
        "Expired" to true
    } else {
        formatCountdown(expiresAtMillis, currentTimeMillis)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "urgentPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUrgent && status != DonationStatus.EXPIRED) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val bgColor = when {
        status == DonationStatus.COMPLETED -> FreshGreenSoft
        isUrgent -> UrgentRed
        else -> Color(0xFF1A1A1A).copy(alpha = 0.80f)
    }
    val contentColor = if (status == DonationStatus.COMPLETED) ForestGreen else PureWhite

    Surface(
        modifier = modifier.scale(pulseScale),
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Expiry countdown",
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isUrgent && status != DonationStatus.EXPIRED) "URGENT • $timeText" else timeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = DarkText
) {
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "counter"
    )
    Text(
        text = "%,d%s".format(animated, suffix),
        style = style,
        color = color
    )
}

@Composable
fun FoodDonationCard(
    donation: FoodDonation,
    currentTimeMillis: Long,
    onCardClick: () -> Unit,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("donation_card_${donation.id}")
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                FoodImage(
                    imageKey = donation.imageKey,
                    customUri = donation.customImageUri,
                    contentDescription = donation.title,
                    modifier = Modifier.fillMaxSize()
                )
                // Top Left: Veg badge + Category
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VegNonVegBadge(isVeg = donation.isVeg)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.94f)
                    ) {
                        Text(
                            text = donation.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                // Top Right: Live Countdown
                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
                // Bottom Left: Distance Pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.95f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Distance",
                            tint = ForestGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${donation.distanceKm} km away",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenDark
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    DonationStatusBadge(status = donation.status)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = donation.donorName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (donation.donorVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Donor",
                            tint = FreshGreen,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FreshGreenSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = ForestGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${donation.donorRating}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoPill(text = "${donation.quantityKg} kg")
                        InfoPill(text = "${donation.servings} meals")
                    }

                    if (actionLabel != null && onActionClick != null) {
                        Button(
                            onClick = onActionClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("card_action_${donation.id}")
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CreamSurfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = DarkText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun DeliveryTimelineStepper(
    stage: DeliveryStage,
    modifier: Modifier = Modifier
) {
    val stages = DeliveryStage.entries
    val progress by animateFloatAsState(
        targetValue = (stage.stepIndex + 1).toFloat() / stages.size.toFloat(),
        animationSpec = tween(450),
        label = "deliveryProgress"
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(CreamSurfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(FreshGreen)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEach { step ->
                val reached = step.stepIndex <= stage.stepIndex
                val dotColor by animateColorAsState(
                    targetValue = if (reached) ForestGreen else SubtleBorder,
                    label = "stepColor"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = step.label,
                                tint = PureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                        color = if (reached) ForestGreenDark else MutedText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveSimulatedMapView(
    donations: List<FoodDonation>,
    selectedDonationId: String?,
    onSelectPin: (FoodDonation) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 320.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEAF3EC))
            .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft city park zones
            drawRoundRect(
                color = Color(0xFFD6EBD9),
                topLeft = Offset(w * 0.08f, h * 0.12f),
                size = Size(w * 0.28f, h * 0.24f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = Color(0xFFD6EBD9),
                topLeft = Offset(w * 0.62f, h * 0.58f),
                size = Size(w * 0.30f, h * 0.28f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Water canal / lake
            val waterPath = Path().apply {
                moveTo(0f, h * 0.80f)
                quadraticTo(w * 0.35f, h * 0.70f, w * 0.65f, h * 0.86f)
                lineTo(w, h * 0.78f)
            }
            drawPath(
                path = waterPath,
                color = Color(0xFFCCE6F4),
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )

            // City road grid
            val roadColor = PureWhite
            val minorRoadColor = PureWhite.copy(alpha = 0.65f)
            for (i in 1..4) {
                drawLine(
                    color = minorRoadColor,
                    start = Offset(w * (i * 0.2f), 0f),
                    end = Offset(w * (i * 0.2f), h),
                    strokeWidth = 6f
                )
                drawLine(
                    color = minorRoadColor,
                    start = Offset(0f, h * (i * 0.2f)),
                    end = Offset(w, h * (i * 0.2f)),
                    strokeWidth = 6f
                )
            }
            // Major arterial roads
            drawLine(
                color = roadColor,
                start = Offset(0f, h * 0.42f),
                end = Offset(w, h * 0.35f),
                strokeWidth = 14f
            )
            drawLine(
                color = roadColor,
                start = Offset(w * 0.48f, 0f),
                end = Offset(w * 0.54f, h),
                strokeWidth = 14f
            )

            // User location radar circle (center)
            drawCircle(
                color = InfoBlue.copy(alpha = 0.16f),
                radius = 48f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            drawCircle(
                color = PureWhite,
                radius = 16f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            drawCircle(
                color = InfoBlue,
                radius = 11f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }

        // Map neighborhood watermark labels
        Text(
            text = "Indiranagar",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreenDark.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 16.dp)
        )
        Text(
            text = "Koramangala",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreenDark.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 14.dp)
        )

        // Food Pins
        androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val boxW = maxWidth
            val boxH = maxHeight
            donations.forEach { donation ->
                val isSelected = donation.id == selectedDonationId
                val isUrgent = (donation.expiresAtMillis - System.currentTimeMillis()) < 3600_000L
                val pinColor = when {
                    donation.status == DonationStatus.EXPIRED -> ExpiredGrey
                    isUrgent -> UrgentRed
                    else -> ForestGreen
                }
                val xDp = boxW * donation.mapX - 20.dp
                val yDp = boxH * donation.mapY - 36.dp

                Surface(
                    modifier = Modifier
                        .offset(x = xDp.coerceIn(8.dp, boxW - 48.dp), y = yDp.coerceIn(8.dp, boxH - 48.dp))
                        .clickable { onSelectPin(donation) }
                        .testTag("map_pin_${donation.id}"),
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) DarkText else pinColor,
                    shadowElevation = if (isSelected) 8.dp else 4.dp,
                    border = BorderStroke(2.dp, PureWhite)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = donation.title,
                            tint = PureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${donation.quantityKg.toInt()}kg",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                }
            }
        }

        // Legend Pill
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            shape = RoundedCornerShape(12.dp),
            color = PureWhite.copy(alpha = 0.92f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = UrgentRed, label = "<1h")
                LegendDot(color = ForestGreen, label = "Fresh")
                LegendDot(color = InfoBlue, label = "You")
            }
        }
    }
}

@Composable
fun InteractiveMapPinPicker(
    selectedX: Float,
    selectedY: Float,
    onPickCoordinates: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEAF3EC))
            .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val nx = (offset.x / size.width).coerceIn(0.1f, 0.9f)
                    val ny = (offset.y / size.height).coerceIn(0.15f, 0.85f)
                    onPickCoordinates(nx, ny)
                }
            }
            .testTag("map_pin_picker")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 1..4) {
                drawLine(PureWhite, Offset(w * i * 0.2f, 0f), Offset(w * i * 0.2f, h), strokeWidth = 5f)
                drawLine(PureWhite, Offset(0f, h * i * 0.2f), Offset(w, h * i * 0.2f), strokeWidth = 5f)
            }
            val pinCenter = Offset(w * selectedX, h * selectedY)
            drawCircle(
                color = ForestGreen.copy(alpha = 0.20f),
                radius = 36f,
                center = pinCenter
            )
            drawCircle(
                color = PureWhite,
                radius = 14f,
                center = pinCenter
            )
            drawCircle(
                color = ForestGreen,
                radius = 9f,
                center = pinCenter
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp),
            shape = RoundedCornerShape(50),
            color = PureWhite.copy(alpha = 0.92f)
        ) {
            Text(
                text = "Tap anywhere on map to drop pickup pin",
                style = MaterialTheme.typography.labelSmall,
                color = DarkText,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DarkText
        )
    }
}

@Composable
fun WeeklyDonationsBarChart(
    values: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val maxVal = max(1, values.maxOfOrNull { it.second } ?: 1)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEach { (day, count) ->
                val ratio = count.toFloat() / maxVal.toFloat()
                val animatedRatio by animateFloatAsState(
                    targetValue = ratio,
                    animationSpec = tween(700),
                    label = "bar_$day"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreenDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height((105.dp * animatedRatio).coerceAtLeast(10.dp))
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                if (count == maxVal) ForestGreen else FreshGreen.copy(alpha = 0.78f)
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPieChart(
    slices: List<Triple<FoodCategory, Int, Color>>,
    modifier: Modifier = Modifier
) {
    val total = max(1, slices.sumOf { it.second })
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                val strokeWidth = 34f
                slices.forEach { (_, count, color) ->
                    val sweep = (count.toFloat() / total.toFloat()) * 360f
                    if (sweep > 0f) {
                        drawArc(
                            color = color,
                            startAngle = startAngle,
                            sweepAngle = sweep - 3f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                            size = Size(size.width - strokeWidth, size.height - strokeWidth)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$total",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Text(
                    text = "Batches",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.forEach { (category, count, color) ->
                val pct = (count * 100) / total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = DarkText
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MutedText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onTapNotification: (AppNotification) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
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
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = ForestGreen
                    )
                    Text(
                        text = "Live Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        color = DarkText
                    )
                }
                TextButton(onClick = onMarkAllRead) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Mark all read",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark all read")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (notifications.isEmpty()) {
                Text(
                    text = "You're all caught up! No new alerts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTapNotification(item) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (item.isRead) PureWhite else FreshGreenSoft,
                            border = BorderStroke(
                                1.dp,
                                if (item.isUrgent) UrgentRed.copy(alpha = 0.45f) else SubtleBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (item.isUrgent) UrgentRed else ForestGreenDark
                                    )
                                    Text(
                                        text = item.timeAgo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText
                                    )
                                }
                                Text(
                                    text = item.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileImpactBottomSheet(
    user: AppUser,
    onDismiss: () -> Unit,
    onSwitchDemoRole: (UserRole) -> Unit,
    onLogout: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = FreshGreenSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = user.name.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ForestGreenDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            if (user.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = FreshGreenSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "${user.organization} • ${user.role.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${user.city} • ${user.phone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Personal Impact Tracker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = ForestGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${user.mealsImpacted}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DarkText
                        )
                        Text(
                            text = "Meals Rescued",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Default.Eco,
                            contentDescription = null,
                            tint = FreshGreen
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${(user.mealsImpacted * 0.65).toInt()} kg",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DarkText
                        )
                        Text(
                            text = "CO₂ Prevented",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                    }
                }
            }

            HorizontalDivider(color = SubtleBorder)

            // Quick Demo Role Switcher for Viva / Evaluation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Quick Switch Role (Demo Mode)",
                    style = MaterialTheme.typography.titleSmall,
                    color = DarkText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UserRole.entries.forEach { role ->
                    val selected = user.role == role
                    OutlinedButton(
                        onClick = { onSwitchDemoRole(role) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("switch_role_${role.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) ForestGreen else PureWhite,
                            contentColor = if (selected) PureWhite else DarkText
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text(
                            text = role.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UrgentRedSoft,
                    contentColor = UrgentRed
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}
