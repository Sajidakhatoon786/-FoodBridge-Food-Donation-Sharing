package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FoodBridgeRepository
import com.example.model.AppNotification
import com.example.model.AppUser
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.FoodDonation
import com.example.model.FoodImageKey
import com.example.model.ImpactStats
import com.example.model.MapPinLocation
import com.example.model.MatchedNgoPreview
import com.example.model.Testimonial
import com.example.model.UserRole
import com.example.util.calculateHaversineDistanceKm
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreenRoute {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN
}

enum class MainTab(val label: String) {
    HOME("Home"),
    EXPLORE("Explore"),
    DONATE("Donate"),
    TASKS("Tasks"),
    PROFILE("Profile")
}

data class FoodBridgeUiState(
    val currentRoute: AppScreenRoute = AppScreenRoute.SPLASH,
    val activeTab: MainTab = MainTab.HOME,
    val showAdminDashboard: Boolean = false,
    val showAboutScreen: Boolean = false,
    val showNotificationsScreen: Boolean = false,
    val isDarkMode: Boolean = false,
    val isRefreshing: Boolean = false,
    val currentUser: AppUser? = null,
    val users: List<AppUser> = emptyList(),
    val donations: List<FoodDonation> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val testimonials: List<Testimonial> = emptyList(),
    val suggestedMapLocations: List<MapPinLocation> = emptyList(),
    val matchedNgosPreview: List<MatchedNgoPreview> = emptyList(),
    val matchedPopupTitle: String? = null,
    val impactStats: ImpactStats = ImpactStats(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val selectedDonationId: String? = null,
    val showAddDonationSheet: Boolean = false,
    val isLoadingAction: Boolean = false,
    val snackbarMessage: String? = null,
    // Explore Filters
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val vegOnlyFilter: Boolean? = null, // null = all, true = veg, false = non-veg
    val maxDistanceFilterKm: Float? = null,
    val minQuantityKg: Float? = null,
    val urgentOnlyFilter: Boolean = false,
    val smartMatchEnabled: Boolean = true,
    val isMapView: Boolean = false
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val totalMealsSaved: Int
        get() = impactStats.baseMealsSaved +
            donations.filter { it.status == DonationStatus.COMPLETED }.sumOf { it.servings }

    val urgentExpiringCount: Int
        get() = donations.count {
            (it.status == DonationStatus.AVAILABLE || it.status == DonationStatus.REQUESTED) &&
                (it.expiresAtMillis - currentTimeMillis) in 1L..3600_000L
        }

    val selectedDonation: FoodDonation?
        get() = donations.find { it.id == selectedDonationId }
}

class FoodBridgeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FoodBridgeRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(FoodBridgeUiState())
    val uiState: StateFlow<FoodBridgeUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
        startLiveCountdownTicker()
    }

    private fun loadInitialData() {
        val users = repository.loadUsers()
        val donations = repository.loadDonations()
        val notifications = repository.loadNotifications()
        val savedUserId = repository.getSavedUserId()
        val savedUser = users.find { it.id == savedUserId && !it.isBlocked }

        _uiState.update {
            it.copy(
                isDarkMode = repository.isDarkMode(),
                users = users,
                donations = donations,
                notifications = notifications,
                testimonials = repository.getTestimonials(),
                suggestedMapLocations = repository.getSuggestedMapLocations(),
                matchedNgosPreview = repository.getNearbyMatchedNgos(),
                currentUser = savedUser
            )
        }
    }

    private fun startLiveCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                var changed = false
                val updatedDonations = _uiState.value.donations.map { d ->
                    if ((d.status == DonationStatus.AVAILABLE || d.status == DonationStatus.REQUESTED) &&
                        d.expiresAtMillis <= now
                    ) {
                        changed = true
                        d.copy(status = DonationStatus.EXPIRED)
                    } else {
                        d
                    }
                }
                if (changed) {
                    repository.saveDonations(updatedDonations)
                }
                _uiState.update { state ->
                    state.copy(
                        currentTimeMillis = now,
                        donations = if (changed) updatedDonations else state.donations
                    )
                }
            }
        }
    }

    fun onSplashFinished() {
        val onboardingDone = repository.isOnboardingDone()
        val loggedUser = _uiState.value.currentUser
        val nextRoute = when {
            loggedUser != null -> AppScreenRoute.MAIN
            onboardingDone -> AppScreenRoute.AUTH
            else -> AppScreenRoute.ONBOARDING
        }
        val tab = loggedUser?.let { defaultTabForRole(it.role) } ?: MainTab.HOME
        val showAdmin = loggedUser?.role == UserRole.ADMIN
        _uiState.update {
            it.copy(
                currentRoute = nextRoute,
                activeTab = tab,
                showAdminDashboard = showAdmin
            )
        }
    }

    fun completeOnboarding() {
        repository.setOnboardingDone(true)
        _uiState.update { it.copy(currentRoute = AppScreenRoute.AUTH) }
    }

    fun demoLogin(role: UserRole) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(250L)
            val user = _uiState.value.users.firstOrNull { it.role == role && !it.isBlocked }
                ?: _uiState.value.users.first()
            repository.setOnboardingDone(true)
            repository.saveCurrentUserId(user.id)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    currentUser = user,
                    currentRoute = AppScreenRoute.MAIN,
                    activeTab = defaultTabForRole(role),
                    showAdminDashboard = role == UserRole.ADMIN,
                    showAboutScreen = false,
                    showNotificationsScreen = false,
                    snackbarMessage = "Signed in as ${user.name} (${role.label})"
                )
            }
        }
    }

    fun loginWithEmail(email: String, password: String): String? {
        if (email.isBlank() || !email.contains("@")) return "Enter a valid email address"
        if (password.length < 4) return "Password must be at least 4 characters"
        val existing = _uiState.value.users.find { it.email.equals(email.trim(), ignoreCase = true) }
        if (existing?.isBlocked == true) {
            return "This account has been suspended by Admin."
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(300L)
            val targetUser = existing ?: _uiState.value.users.first { it.role == UserRole.DONOR }
            repository.setOnboardingDone(true)
            repository.saveCurrentUserId(targetUser.id)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    currentUser = targetUser,
                    currentRoute = AppScreenRoute.MAIN,
                    activeTab = defaultTabForRole(targetUser.role),
                    showAdminDashboard = targetUser.role == UserRole.ADMIN,
                    snackbarMessage = "Welcome back, ${targetUser.name}!"
                )
            }
        }
        return null
    }

    fun signupUser(
        name: String,
        email: String,
        phone: String,
        organization: String,
        city: String,
        role: UserRole
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(300L)
            val newUser = AppUser(
                id = "user_${UUID.randomUUID().toString().take(6)}",
                name = name.trim(),
                email = email.trim(),
                phone = phone.trim(),
                role = role,
                organization = organization.trim().ifBlank { name.trim() },
                city = city.trim().ifBlank { "Bengaluru" },
                isVerified = role != UserRole.NGO,
                mealsImpacted = 0,
                kgSaved = 0f
            )
            val updatedUsers = listOf(newUser) + _uiState.value.users
            repository.saveUsers(updatedUsers)
            repository.setOnboardingDone(true)
            repository.saveCurrentUserId(newUser.id)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    users = updatedUsers,
                    currentUser = newUser,
                    currentRoute = AppScreenRoute.MAIN,
                    activeTab = defaultTabForRole(role),
                    showAdminDashboard = role == UserRole.ADMIN,
                    snackbarMessage = "Account created! Welcome to FoodBridge, ${newUser.name}."
                )
            }
        }
    }

    fun sendPasswordReset(email: String) {
        _uiState.update { it.copy(snackbarMessage = "Password reset link sent to $email") }
    }

    fun logout() {
        repository.saveCurrentUserId(null)
        _uiState.update {
            it.copy(
                currentUser = null,
                selectedDonationId = null,
                showAdminDashboard = false,
                showAboutScreen = false,
                showNotificationsScreen = false,
                currentRoute = AppScreenRoute.AUTH,
                snackbarMessage = "Logged out safely"
            )
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        repository.setDarkMode(enabled)
        _uiState.update { it.copy(isDarkMode = enabled) }
    }

    fun refreshList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            delay(650L)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    currentTimeMillis = System.currentTimeMillis(),
                    snackbarMessage = "Live surplus feed refreshed"
                )
            }
        }
    }

    fun switchTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                showAdminDashboard = false,
                showAboutScreen = false,
                showNotificationsScreen = false,
                selectedDonationId = null
            )
        }
    }

    fun openAdminDashboard(open: Boolean) {
        _uiState.update {
            it.copy(
                showAdminDashboard = open,
                showAboutScreen = false,
                showNotificationsScreen = false,
                selectedDonationId = null
            )
        }
    }

    fun openAboutScreen(open: Boolean) {
        _uiState.update { it.copy(showAboutScreen = open, showNotificationsScreen = false) }
    }

    fun openNotificationsScreen(open: Boolean) {
        _uiState.update { it.copy(showNotificationsScreen = open) }
    }

    fun openDonationDetails(donationId: String) {
        _uiState.update { it.copy(selectedDonationId = donationId, showNotificationsScreen = false) }
    }

    fun closeDonationDetails() {
        _uiState.update { it.copy(selectedDonationId = null) }
    }

    fun setShowAddDonationSheet(show: Boolean) {
        _uiState.update { it.copy(showAddDonationSheet = show) }
    }

    fun dismissMatchedNgoPopup() {
        _uiState.update { it.copy(matchedPopupTitle = null) }
    }

    fun sendRequestToAllMatchedNgos() {
        val title = _uiState.value.matchedPopupTitle ?: "Surplus food"
        val ngos = _uiState.value.matchedNgosPreview.joinToString(", ") { "${it.name} (${it.distanceKm}km)" }
        val notif = AppNotification(
            id = "notif_${UUID.randomUUID().toString().take(5)}",
            title = "Smart Broadcast Sent",
            message = "Sent '$title' alert to 3 nearby NGOs: $ngos.",
            timeAgo = "Just now",
            donationId = _uiState.value.donations.firstOrNull()?.id,
            isRead = false
        )
        val updatedNotifs = listOf(notif) + _uiState.value.notifications
        repository.saveNotifications(updatedNotifs)
        _uiState.update {
            it.copy(
                matchedPopupTitle = null,
                notifications = updatedNotifs,
                snackbarMessage = "Pickup alerts sent to Seva NGO, Helping Hands & Annpurna Trust!"
            )
        }
    }

    fun markAllNotificationsRead() {
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        repository.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
    }

    fun consumeSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }
    fun showMessage(message: String) = _uiState.update { it.copy(snackbarMessage = message) }

    // Explore Filter Updates
    fun updateSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }
    fun selectCategoryFilter(category: FoodCategory?) = _uiState.update { it.copy(selectedCategory = category) }
    fun setVegFilter(vegOnly: Boolean?) = _uiState.update { it.copy(vegOnlyFilter = vegOnly) }
    fun setMaxDistanceFilter(distanceKm: Float?) = _uiState.update { it.copy(maxDistanceFilterKm = distanceKm) }
    fun setMinQuantityFilter(minKg: Float?) = _uiState.update { it.copy(minQuantityKg = minKg) }
    fun toggleUrgentOnly() = _uiState.update { it.copy(urgentOnlyFilter = !it.urgentOnlyFilter) }
    fun toggleSmartMatch() = _uiState.update { it.copy(smartMatchEnabled = !it.smartMatchEnabled) }
    fun toggleMapView(isMap: Boolean) = _uiState.update { it.copy(isMapView = isMap) }

    fun resetExploreFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                vegOnlyFilter = null,
                maxDistanceFilterKm = null,
                minQuantityKg = null,
                urgentOnlyFilter = false
            )
        }
    }

    fun addDonation(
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
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(350L)
            val user = _uiState.value.currentUser
            val imageKey = when (category) {
                FoodCategory.BAKERY, FoodCategory.FRUITS -> FoodImageKey.BAKERY
                FoodCategory.COOKED -> if (title.contains("biryani", ignoreCase = true)) FoodImageKey.BIRYANI else FoodImageKey.THALI
                else -> FoodImageKey.THALI
            }
            val newId = "don_${UUID.randomUUID().toString().take(6)}"
            val haversineKm = calculateHaversineDistanceKm(
                FoodBridgeRepository.USER_BASE_LAT,
                FoodBridgeRepository.USER_BASE_LNG,
                mapLocation.latitude,
                mapLocation.longitude
            )
            val isUrgent = (expiresAtMillis - System.currentTimeMillis()) <= 3600_000L

            val newDonation = FoodDonation(
                id = newId,
                title = title.trim(),
                category = category,
                quantityKg = quantityKg,
                servings = servings,
                description = description.trim(),
                isVeg = isVeg,
                donorId = user?.id ?: "user_donor_1",
                donorName = user?.organization ?: "Community Donor",
                donorRating = 4.9f,
                donorVerified = user?.isVerified ?: true,
                prepTimeText = prepTimeText,
                expiresAtMillis = expiresAtMillis,
                pickupAddress = pickupAddress.trim(),
                distanceKm = haversineKm,
                latitude = mapLocation.latitude,
                longitude = mapLocation.longitude,
                mapX = mapLocation.mapX,
                mapY = mapLocation.mapY,
                status = DonationStatus.AVAILABLE,
                imageKey = imageKey,
                customImageUri = customImageUri,
                dropLocation = "Seva NGO Shelter, Domlur",
                pickupWindow = pickupWindow,
                freshnessScore = freshnessScore
            )
            val updatedList = listOf(newDonation) + _uiState.value.donations
            val newNotifs = mutableListOf(
                AppNotification(
                    id = "notif_${UUID.randomUUID().toString().take(5)}",
                    title = "New food near you: ${quantityKg.toInt()}kg ${title.trim()} in ${haversineKm}km",
                    message = "Posted by ${newDonation.donorName} ($servings meals) • Pickup: $pickupWindow",
                    timeAgo = "Just now",
                    donationId = newId,
                    isRead = false,
                    isUrgent = isUrgent
                )
            )
            if (isUrgent) {
                newNotifs.add(
                    AppNotification(
                        id = "exp_${UUID.randomUUID().toString().take(5)}",
                        title = "Expiry Alert: ${title.trim()} expires in < 1 hr",
                        message = "Urgent pickup needed within ${((expiresAtMillis - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1)} mins!",
                        timeAgo = "Just now",
                        donationId = newId,
                        isRead = false,
                        isUrgent = true
                    )
                )
            }

            val updatedNotifications = newNotifs + _uiState.value.notifications
            repository.saveDonations(updatedList)
            repository.saveNotifications(updatedNotifications)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    donations = updatedList,
                    notifications = updatedNotifications,
                    showAddDonationSheet = false,
                    matchedPopupTitle = title.trim(),
                    snackbarMessage = "Donation published! Smart NGO matching found 3 partners nearby."
                )
            }
        }
    }

    fun requestDonation(donationId: String, pickupSlot: String = "Now") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(250L)
            val ngoName = _uiState.value.currentUser?.organization ?: "Seva NGO"
            val target = _uiState.value.donations.find { it.id == donationId }
            val updated = _uiState.value.donations.map { d ->
                if (d.id == donationId && d.status == DonationStatus.AVAILABLE) {
                    d.copy(
                        status = DonationStatus.REQUESTED,
                        requestedByNgo = ngoName,
                        selectedPickupSlot = pickupSlot
                    )
                } else d
            }
            val notif = AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(5)}",
                title = "Your donation requested ($pickupSlot)",
                message = "$ngoName requested '${target?.title ?: "Food"}' for pickup slot: $pickupSlot.",
                timeAgo = "Just now",
                donationId = donationId,
                isRead = false
            )
            val updatedNotifs = listOf(notif) + _uiState.value.notifications
            repository.saveDonations(updated)
            repository.saveNotifications(updatedNotifs)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    donations = updated,
                    notifications = updatedNotifs,
                    snackbarMessage = "Requested! Pickup slot '$pickupSlot' confirmed."
                )
            }
        }
    }

    fun advanceDonationStatus(donationId: String) {
        val current = _uiState.value.donations.find { it.id == donationId } ?: return
        val nextStatus = when (current.status) {
            DonationStatus.AVAILABLE -> DonationStatus.REQUESTED
            DonationStatus.REQUESTED -> DonationStatus.ACCEPTED
            DonationStatus.ACCEPTED -> DonationStatus.PICKED_UP
            DonationStatus.PICKED_UP -> DonationStatus.COMPLETED
            DonationStatus.COMPLETED, DonationStatus.EXPIRED -> current.status
        }
        if (nextStatus == current.status) return

        val nextStage = when (nextStatus) {
            DonationStatus.ACCEPTED -> DeliveryStage.ACCEPTED
            DonationStatus.PICKED_UP -> DeliveryStage.PICKED_UP
            DonationStatus.COMPLETED -> DeliveryStage.DELIVERED
            else -> current.deliveryStage
        }
        val updated = _uiState.value.donations.map { d ->
            if (d.id == donationId) {
                d.copy(
                    status = nextStatus,
                    requestedByNgo = d.requestedByNgo ?: "Seva NGO",
                    deliveryStage = nextStage
                )
            } else d
        }
        val notif = if (nextStatus == DonationStatus.ACCEPTED) {
            listOf(
                AppNotification(
                    id = "acc_${UUID.randomUUID().toString().take(5)}",
                    title = "Your donation accepted",
                    message = "${current.title} has been accepted and queued for volunteer pickup.",
                    timeAgo = "Just now",
                    donationId = donationId,
                    isRead = false
                )
            ) + _uiState.value.notifications
        } else _uiState.value.notifications

        repository.saveDonations(updated)
        repository.saveNotifications(notif)
        _uiState.update {
            it.copy(
                donations = updated,
                notifications = notif,
                snackbarMessage = "Status updated to ${nextStatus.label}"
            )
        }
    }

    fun acceptVolunteerTask(donationId: String) {
        val volId = _uiState.value.currentUser?.id ?: "user_vol_1"
        val updated = _uiState.value.donations.map { d ->
            if (d.id == donationId) {
                d.copy(
                    status = DonationStatus.ACCEPTED,
                    assignedVolunteerId = volId,
                    deliveryStage = DeliveryStage.ACCEPTED
                )
            } else d
        }
        repository.saveDonations(updated)
        _uiState.update {
            it.copy(donations = updated, snackbarMessage = "Pickup task accepted! Navigate to pickup point.")
        }
    }

    fun advanceVolunteerDelivery(donationId: String) {
        val target = _uiState.value.donations.find { it.id == donationId } ?: return
        val currentStage = target.deliveryStage ?: DeliveryStage.ACCEPTED
        val (nextStage, nextStatus, msg) = when (currentStage) {
            DeliveryStage.ACCEPTED -> Triple(DeliveryStage.PICKED_UP, DonationStatus.PICKED_UP, "Pickup confirmed! Food loaded safely.")
            DeliveryStage.PICKED_UP -> Triple(DeliveryStage.ON_THE_WAY, DonationStatus.PICKED_UP, "En route to ${target.dropLocation}!")
            DeliveryStage.ON_THE_WAY -> Triple(DeliveryStage.DELIVERED, DonationStatus.COMPLETED, "Delivered! You saved ${target.servings} meals today!")
            DeliveryStage.DELIVERED -> return
        }

        val updatedDonations = _uiState.value.donations.map { d ->
            if (d.id == donationId) d.copy(status = nextStatus, deliveryStage = nextStage) else d
        }
        val updatedUsers = if (nextStage == DeliveryStage.DELIVERED) {
            val volId = _uiState.value.currentUser?.id ?: "user_vol_1"
            _uiState.value.users.map { u ->
                if (u.id == volId) {
                    u.copy(
                        mealsImpacted = u.mealsImpacted + target.servings,
                        kgSaved = u.kgSaved + target.quantityKg
                    )
                } else u
            }
        } else _uiState.value.users

        val updatedCurrentUser = updatedUsers.find { it.id == _uiState.value.currentUser?.id } ?: _uiState.value.currentUser
        repository.saveDonations(updatedDonations)
        repository.saveUsers(updatedUsers)
        _uiState.update {
            it.copy(
                donations = updatedDonations,
                users = updatedUsers,
                currentUser = updatedCurrentUser,
                snackbarMessage = msg
            )
        }
    }

    fun toggleVerifyUser(userId: String) {
        val updated = _uiState.value.users.map { u ->
            if (u.id == userId) u.copy(isVerified = !u.isVerified) else u
        }
        repository.saveUsers(updated)
        val user = updated.find { it.id == userId }
        _uiState.update {
            it.copy(
                users = updated,
                snackbarMessage = "${user?.organization ?: "User"}: ${if (user?.isVerified == true) "Verified" else "Unverified"}"
            )
        }
    }

    fun toggleBlockUser(userId: String) {
        if (userId == _uiState.value.currentUser?.id) {
            _uiState.update { it.copy(snackbarMessage = "Cannot block active Admin session") }
            return
        }
        val updated = _uiState.value.users.map { u ->
            if (u.id == userId) u.copy(isBlocked = !u.isBlocked) else u
        }
        repository.saveUsers(updated)
        val user = updated.find { it.id == userId }
        _uiState.update {
            it.copy(
                users = updated,
                snackbarMessage = if (user?.isBlocked == true) "${user.name} blocked" else "${user?.name} unblocked"
            )
        }
    }

    fun approveDonationAdmin(donationId: String) {
        val updated = _uiState.value.donations.map { d ->
            if (d.id == donationId) d.copy(isApprovedByAdmin = true) else d
        }
        repository.saveDonations(updated)
        _uiState.update { it.copy(donations = updated, snackbarMessage = "Donation safety check approved") }
    }

    fun deleteDonationAdmin(donationId: String) {
        val updated = _uiState.value.donations.filterNot { it.id == donationId }
        repository.saveDonations(updated)
        _uiState.update {
            it.copy(
                donations = updated,
                selectedDonationId = if (_uiState.value.selectedDonationId == donationId) null else _uiState.value.selectedDonationId,
                snackbarMessage = "Donation removed by Admin"
            )
        }
    }

    fun buildAdminReportSummary(): String {
        val s = _uiState.value
        val completed = s.donations.count { it.status == DonationStatus.COMPLETED }
        val totalKg = s.donations.sumOf { it.quantityKg.toDouble() }
        val totalCo2 = totalKg * 2.5
        return buildString {
            appendLine("=== FoodBridge Impact & Safety Report ===")
            appendLine("Total Registered Users: ${s.users.size}")
            appendLine("Verified NGOs: ${s.users.count { it.role == UserRole.NGO && it.isVerified }}")
            appendLine("Total Surplus Batches: ${s.donations.size}")
            appendLine("Completed Deliveries: $completed")
            appendLine("Total Food Listed: ${"%.1f".format(totalKg)} kg")
            appendLine("Estimated CO2 Saved: ${"%.1f".format(totalCo2)} kg")
            appendLine("Community Meals Rescued: ${s.totalMealsSaved}")
        }
    }

    private fun defaultTabForRole(role: UserRole): MainTab = when (role) {
        UserRole.DONOR -> MainTab.DONATE
        UserRole.NGO -> MainTab.EXPLORE
        UserRole.VOLUNTEER -> MainTab.TASKS
        UserRole.ADMIN -> MainTab.HOME
    }
}
