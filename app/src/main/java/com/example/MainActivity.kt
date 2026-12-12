package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.UserRole
import com.example.ui.components.SmartNgoMatchDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DonationDetailsScreen
import com.example.ui.screens.DonorDashboardScreen
import com.example.ui.screens.ExploreNgoScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VolunteerDashboardScreen
import com.example.ui.theme.FoodBridgeTheme
import com.example.ui.theme.ForestGreen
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
            FoodBridgeRootApp()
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
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    FoodBridgeTheme(darkTheme = state.isDarkMode) {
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
                    containerColor = MaterialTheme.colorScheme.background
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
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    Spacer(modifier = Modifier.weight(0.2f))
                                    MainTab.entries.forEach { tab ->
                                        val selected = !state.showAdminDashboard && state.activeTab == tab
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
                                containerColor = MaterialTheme.colorScheme.background,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    TopAppBar(
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background,
                                            titleContentColor = MaterialTheme.colorScheme.onBackground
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
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    state.currentUser?.let { user ->
                                                        Text(
                                                            text = "${user.role.label} • ${user.city}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        actions = {
                                            if (state.currentUser?.role == UserRole.ADMIN) {
                                                IconButton(
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        viewModel.openAdminDashboard(!state.showAdminDashboard)
                                                    },
                                                    modifier = Modifier.testTag("topbar_admin_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.AdminPanelSettings,
                                                        contentDescription = "Admin Command Center",
                                                        tint = if (state.showAdminDashboard) ForestGreen else MaterialTheme.colorScheme.onBackground
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewModel.openNotificationsScreen(true)
                                                },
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
                                                        tint = MaterialTheme.colorScheme.onBackground
                                                    )
                                                }
                                            }
                                        }
                                    )
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        FoodBridgeCenterFabBottomBar(
                                            activeTab = state.activeTab,
                                            isAdminMode = state.showAdminDashboard,
                                            onSelectTab = { tab ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                viewModel.switchTab(tab)
                                                if (tab == MainTab.DONATE) {
                                                    // Keep Donor Dashboard accessible and ready
                                                }
                                            },
                                            onCenterDonateFabClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.switchTab(MainTab.DONATE)
                                                viewModel.setShowAddDonationSheet(true)
                                            }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (state.showAdminDashboard) {
                                        AdminDashboardScreen(
                                            state = state,
                                            reportText = viewModel.buildAdminReportSummary(),
                                            onRefresh = viewModel::refreshList,
                                            onBack = { viewModel.openAdminDashboard(false) },
                                            onToggleVerifyUser = viewModel::toggleVerifyUser,
                                            onToggleBlockUser = viewModel::toggleBlockUser,
                                            onApproveDonation = viewModel::approveDonationAdmin,
                                            onDeleteDonation = viewModel::deleteDonationAdmin,
                                            onDonationClick = viewModel::openDonationDetails,
                                            onShowMessage = viewModel::showMessage
                                        )
                                    } else {
                                        AnimatedContent(
                                            targetState = state.activeTab,
                                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                                            label = "mainTabTransition"
                                        ) { tab ->
                                            when (tab) {
                                                MainTab.HOME -> HomeScreen(
                                                    state = state,
                                                    onRefresh = viewModel::refreshList,
                                                    onDonateFoodClick = {
                                                        viewModel.switchTab(MainTab.DONATE)
                                                        viewModel.setShowAddDonationSheet(true)
                                                    },
                                                    onFindFoodClick = { viewModel.switchTab(MainTab.EXPLORE) },
                                                    onUrgentBannerClick = {
                                                        if (!state.urgentOnlyFilter) viewModel.toggleUrgentOnly()
                                                        viewModel.switchTab(MainTab.EXPLORE)
                                                    },
                                                    onDonationClick = viewModel::openDonationDetails,
                                                    onShowMessage = viewModel::showMessage
                                                )

                                                MainTab.EXPLORE -> ExploreNgoScreen(
                                                    state = state,
                                                    onRefresh = viewModel::refreshList,
                                                    onSearchChange = viewModel::updateSearchQuery,
                                                    onSelectCategory = viewModel::selectCategoryFilter,
                                                    onSetVegFilter = viewModel::setVegFilter,
                                                    onSelectMaxDistance = viewModel::setMaxDistanceFilter,
                                                    onSelectMinQuantity = viewModel::setMinQuantityFilter,
                                                    onToggleUrgentOnly = viewModel::toggleUrgentOnly,
                                                    onToggleSmartMatch = viewModel::toggleSmartMatch,
                                                    onToggleMapView = viewModel::toggleMapView,
                                                    onResetFilters = viewModel::resetExploreFilters,
                                                    onDonationClick = viewModel::openDonationDetails,
                                                    onRequestDonation = { id -> viewModel.requestDonation(id, "Now") }
                                                )

                                                MainTab.DONATE -> DonorDashboardScreen(
                                                    state = state,
                                                    onRefresh = viewModel::refreshList,
                                                    onOpenAddSheet = { viewModel.setShowAddDonationSheet(true) },
                                                    onCloseAddSheet = { viewModel.setShowAddDonationSheet(false) },
                                                    onAddDonation = viewModel::addDonation,
                                                    onDonationClick = viewModel::openDonationDetails,
                                                    onAdvanceStatus = viewModel::advanceDonationStatus
                                                )

                                                MainTab.TASKS -> VolunteerDashboardScreen(
                                                    state = state,
                                                    onRefresh = viewModel::refreshList,
                                                    onAcceptTask = viewModel::acceptVolunteerTask,
                                                    onAdvanceDelivery = viewModel::advanceVolunteerDelivery,
                                                    onDonationClick = viewModel::openDonationDetails
                                                )

                                                MainTab.PROFILE -> {
                                                    val currentUser = state.currentUser
                                                    if (currentUser != null) {
                                                        ProfileScreen(
                                                            user = currentUser,
                                                            isDarkMode = state.isDarkMode,
                                                            onToggleDarkMode = viewModel::toggleDarkMode,
                                                            onSwitchRole = viewModel::demoLogin,
                                                            onOpenAdminDashboard = { viewModel.openAdminDashboard(true) },
                                                            onOpenAboutScreen = { viewModel.openAboutScreen(true) },
                                                            onLogout = viewModel::logout,
                                                            onShowMessage = viewModel::showMessage
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Overlays (Notifications, About, Donation Details)
                    AnimatedVisibility(
                        visible = state.showNotificationsScreen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NotificationsScreen(
                            notifications = state.notifications,
                            onBack = { viewModel.openNotificationsScreen(false) },
                            onMarkAllRead = viewModel::markAllNotificationsRead,
                            onTapNotification = { notif ->
                                if (notif.donationId != null) {
                                    viewModel.openDonationDetails(notif.donationId)
                                } else {
                                    viewModel.openNotificationsScreen(false)
                                }
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = state.showAboutScreen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AboutScreen(
                            onBack = { viewModel.openAboutScreen(false) },
                            onShowMessage = viewModel::showMessage
                        )
                    }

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
                                onRequestDonation = { slot -> viewModel.requestDonation(selectedDonation.id, slot) },
                                onAdvanceStatus = { viewModel.advanceDonationStatus(selectedDonation.id) },
                                onShowMessage = viewModel::showMessage
                            )
                        }
                    }

                    // Smart NGO Matching Popup (after posting donation)
                    state.matchedPopupTitle?.let { title ->
                        SmartNgoMatchDialog(
                            donationTitle = title,
                            matchedNgos = state.matchedNgosPreview,
                            onSendToAll = viewModel::sendRequestToAllMatchedNgos,
                            onDismiss = viewModel::dismissMatchedNgoPopup
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodBridgeCenterFabBottomBar(
    activeTab: MainTab,
    isAdminMode: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onCenterDonateFabClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(72.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTabItem(
                tab = MainTab.HOME,
                selected = !isAdminMode && activeTab == MainTab.HOME,
                onClick = { onSelectTab(MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                tab = MainTab.EXPLORE,
                selected = !isAdminMode && activeTab == MainTab.EXPLORE,
                onClick = { onSelectTab(MainTab.EXPLORE) },
                modifier = Modifier.weight(1f)
            )

            // Center Elevated Donate + FAB
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FloatingActionButton(
                        onClick = onCenterDonateFabClick,
                        shape = CircleShape,
                        containerColor = ForestGreen,
                        contentColor = PureWhite,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .offset(y = (-6).dp)
                            .testTag("nav_tab_donate_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Donate Food",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Donate",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (!isAdminMode && activeTab == MainTab.DONATE) FontWeight.Bold else FontWeight.Medium,
                        color = if (!isAdminMode && activeTab == MainTab.DONATE) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.offset(y = (-4).dp)
                    )
                }
            }

            BottomNavTabItem(
                tab = MainTab.TASKS,
                selected = !isAdminMode && activeTab == MainTab.TASKS,
                onClick = { onSelectTab(MainTab.TASKS) },
                modifier = Modifier.weight(1f)
            )
            BottomNavTabItem(
                tab = MainTab.PROFILE,
                selected = !isAdminMode && activeTab == MainTab.PROFILE,
                onClick = { onSelectTab(MainTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTabItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        label = "navScale_${tab.name}"
    )
    Column(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick)
            .scale(scale)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selected) FreshGreenSoft else PureWhite.copy(alpha = 0f)
        ) {
            Icon(
                imageVector = tabIcon(tab, selected),
                contentDescription = tab.label,
                tint = if (selected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).size(22.dp)
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.EXPLORE -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    MainTab.DONATE -> Icons.Filled.Add
    MainTab.TASKS -> if (selected) Icons.Filled.DeliveryDining else Icons.Outlined.DeliveryDining
    MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
