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
import com.example.model.Testimonial
import com.example.model.UserRole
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
    DONOR("Donate"),
    VOLUNTEER("Deliver"),
    ADMIN("Admin")
}

data class FoodBridgeUiState(
    val currentRoute: AppScreenRoute = AppScreenRoute.SPLASH,
    val activeTab: MainTab = MainTab.HOME,
    val currentUser: AppUser? = null,
    val users: List<AppUser> = emptyList(),
    val donations: List<FoodDonation> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val testimonials: List<Testimonial> = emptyList(),
    val suggestedMapLocations: List<MapPinLocation> = emptyList(),
    val impactStats: ImpactStats = ImpactStats(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val selectedDonationId: String? = null,
    val showAddDonationSheet: Boolean = false,
    val showNotificationsSheet: Boolean = false,
    val showProfileSheet: Boolean = false,
    val isLoadingAction: Boolean = false,
    val snackbarMessage: String? = null,
    // Explore Filters
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val vegOnlyFilter: Boolean = false,
    val maxDistanceFilterKm: Float? = null,
    val urgentOnlyFilter: Boolean = false,
    val smartMatchEnabled: Boolean = true,
    val isMapView: Boolean = false
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val totalMealsSaved: Int
        get() = impactStats.baseMealsSaved +
            donations.filter { it.status == DonationStatus.COMPLETED }.sumOf { it.servings }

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
                users = users,
                donations = donations,
                notifications = notifications,
                testimonials = repository.getTestimonials(),
                suggestedMapLocations = repository.getSuggestedMapLocations(),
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
        val defaultTab = loggedUser?.let { defaultTabForRole(it.role) } ?: MainTab.HOME
        _uiState.update { it.copy(currentRoute = nextRoute, activeTab = defaultTab) }
    }

    fun completeOnboarding() {
        repository.setOnboardingDone(true)
        _uiState.update { it.copy(currentRoute = AppScreenRoute.AUTH) }
    }

    fun demoLogin(role: UserRole) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(280L)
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
            delay(320L)
            val targetUser = existing ?: _uiState.value.users.first { it.role == UserRole.DONOR }
            repository.setOnboardingDone(true)
            repository.saveCurrentUserId(targetUser.id)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    currentUser = targetUser,
                    currentRoute = AppScreenRoute.MAIN,
                    activeTab = defaultTabForRole(targetUser.role),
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
            delay(350L)
            val newUser = AppUser(
                id = "user_${UUID.randomUUID().toString().take(6)}",
                name = name.trim(),
                email = email.trim(),
                phone = phone.trim(),
                role = role,
                organization = organization.trim().ifBlank { name.trim() },
                city = city.trim().ifBlank { "Bengaluru" },
                isVerified = role != UserRole.NGO, // NGOs get verified by Admin
                mealsImpacted = 0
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
                    snackbarMessage = "Account created! Welcome to FoodBridge, ${newUser.name}."
                )
            }
        }
    }

    fun sendPasswordReset(email: String) {
        _uiState.update {
            it.copy(snackbarMessage = "Password reset link sent to $email")
        }
    }

    fun logout() {
        repository.saveCurrentUserId(null)
        _uiState.update {
            it.copy(
                currentUser = null,
                showProfileSheet = false,
                selectedDonationId = null,
                currentRoute = AppScreenRoute.AUTH,
                snackbarMessage = "Logged out safely"
            )
        }
    }

    fun switchTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, selectedDonationId = null) }
    }

    fun openDonationDetails(donationId: String) {
        _uiState.update { it.copy(selectedDonationId = donationId, showNotificationsSheet = false) }
    }

    fun closeDonationDetails() {
        _uiState.update { it.copy(selectedDonationId = null) }
    }

    fun setShowAddDonationSheet(show: Boolean) {
        _uiState.update { it.copy(showAddDonationSheet = show) }
    }

    fun setShowNotificationsSheet(show: Boolean) {
        _uiState.update { it.copy(showNotificationsSheet = show) }
    }

    fun setShowProfileSheet(show: Boolean) {
        _uiState.update { it.copy(showProfileSheet = show) }
    }

    fun markAllNotificationsRead() {
        val updated = _uiState.value.notifications.map { it.copy(isRead = true) }
        repository.saveNotifications(updated)
        _uiState.update { it.copy(notifications = updated) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    // Explore Filter Updates
    fun updateSearchQuery(query: String) = _uiState.update { it.copy(searchQuery = query) }
    fun selectCategoryFilter(category: FoodCategory?) = _uiState.update { it.copy(selectedCategory = category) }
    fun toggleVegOnly() = _uiState.update { it.copy(vegOnlyFilter = !it.vegOnlyFilter) }
    fun setMaxDistanceFilter(distanceKm: Float?) = _uiState.update { it.copy(maxDistanceFilterKm = distanceKm) }
    fun toggleUrgentOnly() = _uiState.update { it.copy(urgentOnlyFilter = !it.urgentOnlyFilter) }
    fun toggleSmartMatch() = _uiState.update { it.copy(smartMatchEnabled = !it.smartMatchEnabled) }
    fun toggleMapView(isMap: Boolean) = _uiState.update { it.copy(isMapView = isMap) }

    fun resetExploreFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = null,
                vegOnlyFilter = false,
                maxDistanceFilterKm = null,
                urgentOnlyFilter = false
            )
        }
    }

    // Add New Donation (Donor)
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
        mapLocation: MapPinLocation,
        customImageUri: String?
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
                distanceKm = mapLocation.distanceKm,
                latitude = 12.9716,
                longitude = 77.6412,
                mapX = mapLocation.mapX,
                mapY = mapLocation.mapY,
                status = DonationStatus.AVAILABLE,
                imageKey = imageKey,
                customImageUri = customImageUri,
                dropLocation = "Asha Kiran Shelter, Domlur"
            )
            val updatedList = listOf(newDonation) + _uiState.value.donations
            val newNotification = AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(5)}",
                title = "New Surplus Posted (${mapLocation.distanceKm} km)",
                message = "New food near you: ${quantityKg.toInt()}kg ${title.trim()} in ${mapLocation.distanceKm} km.",
                timeAgo = "Just now",
                donationId = newId,
                isRead = false,
                isUrgent = (expiresAtMillis - System.currentTimeMillis()) <= 3600_000L
            )
            val updatedNotifications = listOf(newNotification) + _uiState.value.notifications
            repository.saveDonations(updatedList)
            repository.saveNotifications(updatedNotifications)
            _uiState.update {
                it.copy(
                    isLoadingAction = false,
                    donations = updatedList,
                    notifications = updatedNotifications,
                    showAddDonationSheet = false,
                    snackbarMessage = "Donation published! Nearby NGOs have been notified."
                )
            }
        }
    }

    // Live Status Flow Actions
    fun requestDonation(donationId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAction = true) }
            delay(250L)
            val ngoName = _uiState.value.currentUser?.organization ?: "Asha Kiran Seva Trust"
            val updated = _uiState.value.donations.map { d ->
                if (d.id == donationId && d.status == DonationStatus.AVAILABLE) {
                    d.copy(status = DonationStatus.REQUESTED, requestedByNgo = ngoName)
                } else d
            }
            val notif = AppNotification(
                id = "notif_${UUID.randomUUID().toString().take(5)}",
                title = "Food Request Sent",
                message = "$ngoName requested surplus food. Ready for donor approval.",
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
                    snackbarMessage = "Donation requested successfully! Status: Requested"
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
                    requestedByNgo = d.requestedByNgo ?: "Asha Kiran Seva Trust",
                    deliveryStage = nextStage
                )
            } else d
        }
        repository.saveDonations(updated)
        _uiState.update {
            it.copy(
                donations = updated,
                snackbarMessage = "Status updated to ${nextStatus.label}"
            )
        }
    }

    // Volunteer Delivery Flow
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
            it.copy(
                donations = updated,
                snackbarMessage = "Pickup task accepted! Navigate to pickup point."
            )
        }
    }

    fun advanceVolunteerDelivery(donationId: String) {
        val target = _uiState.value.donations.find { it.id == donationId } ?: return
        val currentStage = target.deliveryStage ?: DeliveryStage.ACCEPTED
        val (nextStage, nextStatus, msg) = when (currentStage) {
            DeliveryStage.ACCEPTED -> Triple(
                DeliveryStage.PICKED_UP,
                DonationStatus.PICKED_UP,
                "Pickup confirmed! Food loaded safely."
            )
            DeliveryStage.PICKED_UP -> Triple(
                DeliveryStage.ON_THE_WAY,
                DonationStatus.PICKED_UP,
                "En route to ${target.dropLocation}!"
            )
            DeliveryStage.ON_THE_WAY -> Triple(
                DeliveryStage.DELIVERED,
                DonationStatus.COMPLETED,
                "Delivered! You saved ${target.servings} meals today!"
            )
            DeliveryStage.DELIVERED -> return
        }

        val updatedDonations = _uiState.value.donations.map { d ->
            if (d.id == donationId) d.copy(status = nextStatus, deliveryStage = nextStage) else d
        }
        val updatedUsers = if (nextStage == DeliveryStage.DELIVERED) {
            val volId = _uiState.value.currentUser?.id ?: "user_vol_1"
            _uiState.value.users.map { u ->
                if (u.id == volId) u.copy(mealsImpacted = u.mealsImpacted + target.servings) else u
            }
        } else _uiState.value.users

        val updatedCurrentUser = updatedUsers.find { it.id == _uiState.value.currentUser?.id }
            ?: _uiState.value.currentUser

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

    // Admin Controls
    fun toggleVerifyUser(userId: String) {
        val updated = _uiState.value.users.map { u ->
            if (u.id == userId) u.copy(isVerified = !u.isVerified) else u
        }
        repository.saveUsers(updated)
        val user = updated.find { it.id == userId }
        _uiState.update {
            it.copy(
                users = updated,
                snackbarMessage = "${user?.organization ?: "User"} verification: ${if (user?.isVerified == true) "Verified" else "Unverified"}"
            )
        }
    }

    fun toggleBlockUser(userId: String) {
        if (userId == _uiState.value.currentUser?.id) {
            _uiState.update { it.copy(snackbarMessage = "Cannot block currently active Admin account") }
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
        _uiState.update {
            it.copy(donations = updated, snackbarMessage = "Donation safety check approved")
        }
    }

    fun deleteDonationAdmin(donationId: String) {
        val updated = _uiState.value.donations.filterNot { it.id == donationId }
        repository.saveDonations(updated)
        _uiState.update {
            it.copy(
                donations = updated,
                selectedDonationId = if (_uiState.value.selectedDonationId == donationId) null else _uiState.value.selectedDonationId,
                snackbarMessage = "Donation listing removed by Admin"
            )
        }
    }

    private fun defaultTabForRole(role: UserRole): MainTab = when (role) {
        UserRole.DONOR -> MainTab.HOME
        UserRole.NGO -> MainTab.EXPLORE
        UserRole.VOLUNTEER -> MainTab.VOLUNTEER
        UserRole.ADMIN -> MainTab.ADMIN
    }
}
