package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.FoodDonation
import com.example.model.FoodImageKey
import com.example.model.MatchedNgoPreview
import com.example.ui.theme.DarkText
import com.example.ui.theme.ExpiredGrey
import com.example.ui.theme.ExpiredGreySoft
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueSoft
import com.example.ui.theme.NonVegBrown
import com.example.ui.theme.PickedPurple
import com.example.ui.theme.PickedPurpleSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed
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
fun DeveloperCreditFooter(
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("developer_credit_footer"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Developed by Sajida Khatoon",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Email Sajida Khatoon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Email: wahidaakhter908@gmail.com",
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:wahidaakhter908@gmail.com")
                                putExtra(Intent.EXTRA_SUBJECT, "FoodBridge Android App Inquiry")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                onMessage("Email: wahidaakhter908@gmail.com")
                            }
                        }
                        .testTag("footer_email_link")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Call +91 7979990326",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Email: wahidaakhter908@gmail.com | Contact: +91 7979990326",
                    style = MaterialTheme.typography.labelSmall.copy(
                        textDecoration = TextDecoration.Underline
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:+917979990326")
                            }
                            try {
                                context.startActivity(dialIntent)
                            } catch (_: Exception) {
                                onMessage("Contact: +91 7979990326")
                            }
                        }
                        .testTag("footer_phone_link")
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            )

            Text(
                text = "FoodBridge - Good Food Deserves a Second Chance",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ShimmerDonationSkeleton(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        start = Offset(translateAnim - 300f, 0f),
        end = Offset(translateAnim, 220f)
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .background(shimmerBrush)
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerBrush)
                )
            }
        }
    }
}

@Composable
fun SmartNgoMatchDialog(
    donationTitle: String,
    matchedNgos: List<MatchedNgoPreview>,
    onSendToAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = FreshGreenSoft
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = ForestGreen
                    )
                }
            }
        },
        title = {
            Text(
                text = "${matchedNgos.size} NGOs matched nearby!",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Smart Haversine matching found verified partners closest to '$donationTitle':",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                matchedNgos.forEach { ngo ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = FreshGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = ngo.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${ngo.distanceKm} km",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSendToAll()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("send_request_all_ngos_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Request to All")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later")
            }
        }
    )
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
        targetValue = if (isUrgent && status != DonationStatus.EXPIRED) 1.06f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val bgColor = when {
        status == DonationStatus.COMPLETED -> FreshGreenSoft
        isUrgent -> UrgentRed
        else -> DarkText.copy(alpha = 0.82f)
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
    color: Color = MaterialTheme.colorScheme.onSurface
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
    isBestMatch: Boolean = false,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("donation_card_${donation.id}")
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(
            width = if (isBestMatch) 1.5.dp else 1.dp,
            color = if (isBestMatch) FreshGreen else MaterialTheme.colorScheme.outline
        )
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
                    if (isBestMatch) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ForestGreen
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Best Match for You",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
                ExpiryCountdownChip(
                    expiresAtMillis = donation.expiresAtMillis,
                    currentTimeMillis = currentTimeMillis,
                    status = donation.status,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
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
                        color = MaterialTheme.colorScheme.onSurface,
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoPill(text = "${donation.quantityKg} kg")
                        InfoPill(text = "${donation.servings} meals")
                        donation.freshnessScore?.let { score ->
                            InfoPill(text = "AI $score%")
                        }
                    }

                    if (actionLabel != null && onActionClick != null) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onActionClick()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen,
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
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
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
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
                .background(MaterialTheme.colorScheme.surfaceVariant)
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
                    targetValue = if (reached) ForestGreen else MaterialTheme.colorScheme.outline,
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
                        color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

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

            val roadColor = PureWhite
            val minorRoadColor = PureWhite.copy(alpha = 0.65f)
            for (i in 1..4) {
                drawLine(minorRoadColor, Offset(w * (i * 0.2f), 0f), Offset(w * (i * 0.2f), h), strokeWidth = 6f)
                drawLine(minorRoadColor, Offset(0f, h * (i * 0.2f)), Offset(w, h * (i * 0.2f)), strokeWidth = 6f)
            }
            drawLine(roadColor, Offset(0f, h * 0.42f), Offset(w, h * 0.35f), strokeWidth = 14f)
            drawLine(roadColor, Offset(w * 0.48f, 0f), Offset(w * 0.54f, h), strokeWidth = 14f)

            drawCircle(InfoBlue.copy(alpha = 0.16f), radius = 48f, center = Offset(w * 0.5f, h * 0.5f))
            drawCircle(PureWhite, radius = 16f, center = Offset(w * 0.5f, h * 0.5f))
            drawCircle(InfoBlue, radius = 11f, center = Offset(w * 0.5f, h * 0.5f))
        }

        Text(
            text = "Indiranagar",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreenDark.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp)
        )
        Text(
            text = "Koramangala",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreenDark.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 14.dp)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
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

        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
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
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEAF3EC))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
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
            drawCircle(ForestGreen.copy(alpha = 0.20f), radius = 36f, center = pinCenter)
            drawCircle(PureWhite, radius = 14f, center = pinCenter)
            drawCircle(ForestGreen, radius = 9f, center = pinCenter)
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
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
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = DarkText)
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
            modifier = Modifier.fillMaxWidth().height(150.dp),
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
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height((105.dp * animatedRatio).coerceAtLeast(10.dp))
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (count == maxVal) ForestGreen else FreshGreen.copy(alpha = 0.78f))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
        Box(modifier = Modifier.size(130.dp), contentAlignment = Alignment.Center) {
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
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Batches",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEach { (category, count, color) ->
                val pct = (count * 100) / total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
