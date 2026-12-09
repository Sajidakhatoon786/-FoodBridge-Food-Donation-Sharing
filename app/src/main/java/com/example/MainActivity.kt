package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.ProfileImpactBottomSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DonationDetailsScreen
import com.example.ui.screens.DonorDashboardScreen
import com.example.ui.screens.ExploreNgoScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VolunteerDashboardScreen
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DarkText
import com.example.ui.theme.FoodBridgeTheme
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.FreshGreenSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrgentRed
import com.example.viewmodel.AppScreenRoute
import com.example.viewmodel.FoodBridgeViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodBridgeTheme {
                FoodBridgeRootApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodBridgeRootApp(
    viewModel: FoodBridgeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    when (state.currentRoute) {
        AppScreenRoute.SPLASH -> {
            SplashScreen(onFinished = viewModel::onSplashFinished)
        }

        AppScreenRoute.ONBOARDING -> {
            OnboardingScreen(onGetStarted = viewModel::completeOnboarding)
        }

        AppScreenRoute.AUTH -> {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = CreamBackground
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    AuthScreen(
                        isLoading = state.isLoadingAction,
                        onDemoLogin = viewModel::demoLogin,
                        onLogin = viewModel::loginWithEmail,
                        onSignup = viewModel::signupUser,
                        onForgotPassword = viewModel::sendPasswordReset
                    )
                }
            }
        }

        AppScreenRoute.MAIN -> {
            val selectedDonation = state.selectedDonation
            Box(modifier = Modifier.fillMaxSize()) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 640.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = PureWhite,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.weight(0.2f))
                                MainTab.entries.forEach { tab ->
                                    val selected = state.activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.switchTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) }
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = CreamBackground,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = CreamBackground,
                                        titleContentColor = DarkText
                                    ),
                                    title = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(34.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                color = ForestGreen
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.app_icon_foodbridge),
                                                    contentDescription = "FoodBridge",
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = "FoodBridge",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ForestGreenDark
                                                )
                                                state.currentUser?.let { user ->
                                                    Text(
                                                        text = "${user.role.label} • ${user.city}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ForestGreen
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { viewModel.setShowNotificationsSheet(true) },
                                            modifier = Modifier.testTag("notifications_bell_button")
                                        ) {
                                            BadgedBox(
                                                badge = {
                                                    if (state.unreadNotificationsCount > 0) {
                                                        Badge(containerColor = UrgentRed) {
                                                            Text("${state.unreadNotificationsCount}")
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Notifications,
                                                    contentDescription = "Notifications",
                                                    tint = DarkText
                                                )
                                            }
                                        }

                                        state.currentUser?.let { user ->
                                            Surface(
                                                modifier = Modifier
                                                    .padding(end = 12.dp)
                                                    .size(38.dp)
                                                    .clickable { viewModel.setShowProfileSheet(true) }
                                                    .testTag("profile_avatar_button"),
                                                shape = CircleShape,
                                                color = ForestGreen
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = user.name.take(1).uppercase(),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = PureWhite,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = PureWhite,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = state.activeTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.switchTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = ForestGreenDark,
                                                    selectedTextColor = ForestGreenDark,
                                                    indicatorColor = FreshGreenSoft
                                                ),
                                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (state.activeTab) {
                                    MainTab.HOME -> HomeScreen(
                                        state = state,
                                        onDonateFoodClick = {
                                            viewModel.switchTab(MainTab.DONOR)
                                            viewModel.setShowAddDonationSheet(true)
                                        },
                                        onFindFoodClick = { viewModel.switchTab(MainTab.EXPLORE) },
                                        onDonationClick = viewModel::openDonationDetails
                                    )

                                    MainTab.EXPLORE -> ExploreNgoScreen(
                                        state = state,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategoryFilter,
                                        onToggleVegOnly = viewModel::toggleVegOnly,
                                        onSelectMaxDistance = viewModel::setMaxDistanceFilter,
                                        onToggleUrgentOnly = viewModel::toggleUrgentOnly,
                                        onToggleSmartMatch = viewModel::toggleSmartMatch,
                                        onToggleMapView = viewModel::toggleMapView,
                                        onResetFilters = viewModel::resetExploreFilters,
                                        onDonationClick = viewModel::openDonationDetails,
                                        onRequestDonation = viewModel::requestDonation
                                    )

                                    MainTab.DONOR -> DonorDashboardScreen(
                                        state = state,
                                        onOpenAddSheet = { viewModel.setShowAddDonationSheet(true) },
                                        onCloseAddSheet = { viewModel.setShowAddDonationSheet(false) },
                                        onAddDonation = viewModel::addDonation,
                                        onDonationClick = viewModel::openDonationDetails,
                                        onAdvanceStatus = viewModel::advanceDonationStatus
                                    )

                                    MainTab.VOLUNTEER -> VolunteerDashboardScreen(
                                        state = state,
                                        onAcceptTask = viewModel::acceptVolunteerTask,
                                        onAdvanceDelivery = viewModel::advanceVolunteerDelivery,
                                        onDonationClick = viewModel::openDonationDetails
                                    )

                                    MainTab.ADMIN -> AdminDashboardScreen(
                                        state = state,
                                        onToggleVerifyUser = viewModel::toggleVerifyUser,
                                        onToggleBlockUser = viewModel::toggleBlockUser,
                                        onApproveDonation = viewModel::approveDonationAdmin,
                                        onDeleteDonation = viewModel::deleteDonationAdmin,
                                        onDonationClick = viewModel::openDonationDetails
                                    )
                                }
                            }
                        }
                    }
                }

                // Donation Details Overlay with BackHandler
                AnimatedVisibility(
                    visible = selectedDonation != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (selectedDonation != null) {
                        DonationDetailsScreen(
                            donation = selectedDonation,
                            currentTimeMillis = state.currentTimeMillis,
                            onBack = viewModel::closeDonationDetails,
                            onRequestDonation = { viewModel.requestDonation(selectedDonation.id) },
                            onAdvanceStatus = { viewModel.advanceDonationStatus(selectedDonation.id) },
                            onShowMessage = viewModel::showMessage
                        )
                    }
                }

                if (state.showNotificationsSheet) {
                    NotificationsBottomSheet(
                        notifications = state.notifications,
                        onDismiss = { viewModel.setShowNotificationsSheet(false) },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onTapNotification = { notif ->
                            if (notif.donationId != null) {
                                viewModel.openDonationDetails(notif.donationId)
                            } else {
                                viewModel.setShowNotificationsSheet(false)
                            }
                        }
                    )
                }

                if (state.showProfileSheet && state.currentUser != null) {
                    ProfileImpactBottomSheet(
                        user = state.currentUser!!,
                        onDismiss = { viewModel.setShowProfileSheet(false) },
                        onSwitchDemoRole = { role ->
                            viewModel.setShowProfileSheet(false)
                            viewModel.demoLogin(role)
                        },
                        onLogout = viewModel::logout
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    MainTab.DONOR -> if (selected) Icons.Filled.VolunteerActivism else Icons.Outlined.VolunteerActivism
    MainTab.VOLUNTEER -> if (selected) Icons.Filled.DeliveryDining else Icons.Outlined.DeliveryDining
    MainTab.ADMIN -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}
