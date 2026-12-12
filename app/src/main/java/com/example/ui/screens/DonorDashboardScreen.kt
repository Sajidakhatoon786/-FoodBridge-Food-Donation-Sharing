package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AiFreshnessResult
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.FreshnessStatus
import com.example.model.MapPinLocation
import com.example.ui.components.FoodDonationCard
import com.example.ui.components.InteractiveMapPinPicker
import com.example.ui.components.ShimmerDonationSkeleton
import com.example.ui.components.VegNonVegBadge
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreen
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed
import com.example.ui.theme.UrgentRedSoft
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeSoft
import com.example.util.analyzeFoodFreshnessOnDevice
import com.example.viewmodel.FoodBridgeUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDashboardScreen(
    state: FoodBridgeUiState,
    onRefresh: () -> Unit,
    onOpenAddSheet: () -> Unit,
    onCloseAddSheet: () -> Unit,
    onAddDonation: (
        title: String,
        category: FoodCategory,
        quantityKg: Float,
        servings: Int,
        description: String,
        prepTimeText: String,
        expiresAtMillis: Long,
        isVeg: Boolean,
        pickupAddress: String,
        pickupWindow: String,
        mapLocation: MapPinLocation,
        customImageUri: String?,
        freshnessScore: Int?
    ) -> Unit,
    onDonationClick: (String) -> Unit,
    onAdvanceStatus: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val myDonations = state.donations
    val collectedCount = myDonations.count { it.status == DonationStatus.COMPLETED }
    val pendingRequestsCount = myDonations.count { it.status == DonationStatus.REQUESTED }
    val mealsSavedByDonor = myDonations.filter {
        it.status == DonationStatus.COMPLETED || it.status == DonationStatus.PICKED_UP
    }.sumOf { it.servings }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Donor Kitchen Hub",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = state.currentUser?.organization ?: "Share surplus food safely",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenAddSheet()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("donor_add_donation_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Donation")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add New", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DonorStatCard("Total Donations", "${myDonations.size}", Icons.Default.Inventory2, ForestGreen, Modifier.weight(1f))
                        DonorStatCard("Collected", "$collectedCount", Icons.Default.CheckCircle, FreshGreen, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DonorStatCard("Pending Requests", "$pendingRequestsCount", Icons.Default.PendingActions, WarningOrange, Modifier.weight(1f))
                        DonorStatCard("Meals Saved", "$mealsSavedByDonor", Icons.Default.Restaurant, ForestGreenDark, Modifier.weight(1f))
                    }
                }
            }

            item {
                Text(
                    text = "Your Active & Past Listings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.isRefreshing) {
                items(2) { ShimmerDonationSkeleton() }
            } else if (myDonations.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = FreshGreen, modifier = Modifier.size(44.dp))
                            Text("No donations listed yet", style = MaterialTheme.typography.titleMedium)
                            Text("Tap '+ Add New' to share surplus food with nearby NGOs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(myDonations, key = { it.id }) { donation ->
                    val actionText = when (donation.status) {
                        DonationStatus.REQUESTED -> "Approve NGO"
                        DonationStatus.ACCEPTED -> "Mark Picked Up"
                        DonationStatus.PICKED_UP -> "Complete"
                        else -> null
                    }
                    FoodDonationCard(
                        donation = donation,
                        currentTimeMillis = state.currentTimeMillis,
                        onCardClick = { onDonationClick(donation.id) },
                        actionLabel = actionText,
                        onActionClick = actionText?.let { { onAdvanceStatus(donation.id) } }
                    )
                }
            }
        }
    }

    if (state.showAddDonationSheet) {
        AddDonationModalSheet(
            suggestedLocations = state.suggestedMapLocations,
            isLoading = state.isLoadingAction,
            onDismiss = onCloseAddSheet,
            onSubmit = onAddDonation
        )
    }
}

@Composable
private fun DonorStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = label, tint = tint)
                }
            }
            Column {
                Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDonationModalSheet(
    suggestedLocations: List<MapPinLocation>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        category: FoodCategory,
        quantityKg: Float,
        servings: Int,
        description: String,
        prepTimeText: String,
        expiresAtMillis: Long,
        isVeg: Boolean,
        pickupAddress: String,
        pickupWindow: String,
        mapLocation: MapPinLocation,
        customImageUri: String?,
        freshnessScore: Int?
    ) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(FoodCategory.COOKED) }
    var quantityKg by remember { mutableFloatStateOf(5f) }
    var description by remember { mutableStateOf("") }
    var prepHoursAgo by remember { mutableIntStateOf(1) }
    var prepTimeText by remember { mutableStateOf("Prepared 1 hr ago") }
    var pickupWindow by remember { mutableStateOf("Immediate (Within 1 hr)") }
    var isVeg by remember { mutableStateOf(true) }
    var pickupAddress by remember {
        mutableStateOf(suggestedLocations.firstOrNull()?.address ?: "100ft Road, Indiranagar, Bengaluru")
    }
    var pinX by remember { mutableFloatStateOf(0.45f) }
    var pinY by remember { mutableFloatStateOf(0.45f) }

    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var samplePhotoAttached by remember { mutableStateOf(false) }

    // Smart Feature C: AI Food Freshness Checker State
    var isAnalyzingFreshness by remember { mutableStateOf(false) }
    var freshnessResult by remember { mutableStateOf<AiFreshnessResult?>(null) }

    val initialExpiry = remember { System.currentTimeMillis() + 2 * 3600_000L }
    var expiresAtMillis by remember { mutableLongStateOf(initialExpiry) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            samplePhotoAttached = false
            freshnessResult = null
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Post Surplus Food",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validationError = null },
                label = { Text("Food Name * (e.g. Veg Pulao & Raita)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("add_food_title_input")
            )

            // Category Chips (Cooked / Packaged / Bakery / Fruits / Dairy / Beverages)
            Text("Category", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FoodCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            // Veg / Non-Veg Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VegNonVegBadge(isVeg = isVeg)
                        Column {
                            Text(
                                text = if (isVeg) "Pure Vegetarian" else "Contains Non-Veg",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Used by NGOs & AI Freshness Checker",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = isVeg,
                        onCheckedChange = {
                            isVeg = it
                            freshnessResult = null
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = ForestGreen)
                    )
                }
            }

            // Quantity Slider
            val servings = (quantityKg * 4).roundToInt().coerceAtLeast(2)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Quantity", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${quantityKg.roundToInt()} kg (~$servings servings)",
                            style = MaterialTheme.typography.titleSmall,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = quantityKg,
                        onValueChange = { quantityKg = it },
                        valueRange = 1f..50f,
                        colors = SliderDefaults.colors(thumbColor = ForestGreen, activeTrackColor = ForestGreen)
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; validationError = null },
                label = { Text("Description & Packaging Notes *") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("add_food_desc_input")
            )

            // Preparation Time (controls AI Freshness Heuristic)
            Text("Preparation Time", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            val prepOptions = listOf(
                "Prepared 30 mins ago" to 1,
                "Prepared 1 hr ago" to 1,
                "Prepared 4 hrs ago" to 4,
                "Prepared 7 hrs ago" to 7
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                prepOptions.forEach { (label, hrs) ->
                    FilterChip(
                        selected = prepTimeText == label,
                        onClick = {
                            prepTimeText = label
                            prepHoursAgo = hrs
                            freshnessResult = null
                        },
                        label = { Text(label) }
                    )
                }
            }

            // Pickup Window Scheduling
            Text("Donor Pickup Window", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Immediate (Within 1 hr)", "Within 2 hours", "Evening 6-8 PM").forEach { win ->
                    FilterChip(
                        selected = pickupWindow == win,
                        onClick = { pickupWindow = win },
                        label = { Text(win) }
                    )
                }
            }

            // Expiry Date + Time Picker
            Text("Expiry / Safe Pickup Deadline", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Date", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Time", maxLines = 1)
                }
            }
            Text(
                text = "Deadline: ${dateFormatter.format(Date(expiresAtMillis))}",
                style = MaterialTheme.typography.labelMedium,
                color = ForestGreen,
                fontWeight = FontWeight.SemiBold
            )

            // Image Upload + Sample Photo Trigger for AI Freshness Checker
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("add_food_photo_picker"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (pickedImageUri != null) {
                            AsyncImage(
                                model = pickedImageUri,
                                contentDescription = "Uploaded food photo",
                                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else if (samplePhotoAttached) {
                            Image(
                                painter = painterResource(id = R.drawable.img_food_thali),
                                contentDescription = "Sample food photo",
                                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = ForestGreen)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    pickedImageUri != null -> "Gallery photo uploaded"
                                    samplePhotoAttached -> "Kitchen dish photo attached"
                                    else -> "Upload Food Photo (Gallery / Sample)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Upload photo to unlock AI Food Freshness Checker",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (pickedImageUri == null && !samplePhotoAttached) {
                        TextButton(
                            onClick = {
                                samplePhotoAttached = true
                                freshnessResult = null
                            },
                            modifier = Modifier.testTag("use_sample_photo_button")
                        ) {
                            Text("Attach Sample Kitchen Photo (Viva Demo)", color = ForestGreen)
                        }
                    }

                    // Smart Feature C: AI Food Freshness Checker Button + Result Card
                    if (pickedImageUri != null || samplePhotoAttached) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    isAnalyzingFreshness = true
                                    freshnessResult = null
                                    delay(2000L) // 2 sec AI scanning simulation + real pixel analysis
                                    freshnessResult = analyzeFoodFreshnessOnDevice(
                                        context = context,
                                        imageUriString = pickedImageUri?.toString(),
                                        isVeg = isVeg,
                                        prepHoursAgo = prepHoursAgo
                                    )
                                    isAnalyzingFreshness = false
                                }
                            },
                            enabled = !isAnalyzingFreshness,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("check_freshness_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAnalyzingFreshness) "Analyzing Freshness..." else "Check Freshness with AI",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isAnalyzingFreshness) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                color = FreshGreen
                            )
                            Text(
                                text = "Scanning brightness, color tone & prep safety window...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    freshnessResult?.let { ai ->
                        val (badgeBg, accentColor) = when (ai.status) {
                            FreshnessStatus.FRESH -> FreshGreenSoft to ForestGreen
                            FreshnessStatus.EAT_SOON -> WarningOrangeSoft to WarningOrange
                            FreshnessStatus.NOT_SAFE -> UrgentRedSoft to UrgentRed
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = badgeBg,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().testTag("ai_freshness_result_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "AI Score: ${ai.scorePercent}% • ${ai.status.label}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Confidence ${ai.confidencePercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ai.scorePercent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                    color = accentColor,
                                    trackColor = PureWhite
                                )
                                Text(
                                    text = "Recommendation: ${ai.recommendation}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ai.analysisSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = pickupAddress,
                onValueChange = { pickupAddress = it; validationError = null },
                label = { Text("Pickup Address *") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("add_food_address_input")
            )

            InteractiveMapPinPicker(
                selectedX = pinX,
                selectedY = pinY,
                onPickCoordinates = { nx, ny -> pinX = nx; pinY = ny }
            )

            if (validationError != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = UrgentRedSoft) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = UrgentRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    when {
                        title.trim().length < 3 -> validationError = "Please enter a food name (at least 3 characters)."
                        description.trim().length < 6 -> validationError = "Please add a short description for NGOs."
                        pickupAddress.trim().length < 5 -> validationError = "Please enter a complete pickup address."
                        expiresAtMillis <= System.currentTimeMillis() + 5 * 60_000L -> {
                            validationError = "Pickup deadline must be at least 10 minutes in the future."
                        }
                        freshnessResult?.status == FreshnessStatus.NOT_SAFE -> {
                            validationError = "AI Freshness Checker marked this batch Not Safe. Do not donate."
                        }
                        else -> {
                            val lat = 12.9716 + (0.5f - pinY) * 0.05
                            val lng = 77.5946 + (pinX - 0.5f) * 0.06
                            onSubmit(
                                title,
                                category,
                                quantityKg.roundToInt().toFloat(),
                                servings,
                                description,
                                prepTimeText,
                                expiresAtMillis,
                                isVeg,
                                pickupAddress,
                                pickupWindow,
                                MapPinLocation(pickupAddress, pinX, pinY, lat, lng),
                                pickedImageUri?.toString(),
                                freshnessResult?.scorePercent
                            )
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_donation_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Publish Surplus Donation", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = expiresAtMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { pickedDate ->
                        val calOld = Calendar.getInstance().apply { timeInMillis = expiresAtMillis }
                        val calNew = Calendar.getInstance().apply { timeInMillis = pickedDate }
                        calNew.set(Calendar.HOUR_OF_DAY, calOld.get(Calendar.HOUR_OF_DAY))
                        calNew.set(Calendar.MINUTE, calOld.get(Calendar.MINUTE))
                        expiresAtMillis = calNew.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        val cal = remember(expiresAtMillis) { Calendar.getInstance().apply { timeInMillis = expiresAtMillis } }
        val timePickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Expiry Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val updatedCal = Calendar.getInstance().apply {
                        timeInMillis = expiresAtMillis
                        set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        set(Calendar.MINUTE, timePickerState.minute)
                    }
                    expiresAtMillis = updatedCal.timeInMillis
                    showTimePicker = false
                }) { Text("Set Time") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } }
        )
    }
}
