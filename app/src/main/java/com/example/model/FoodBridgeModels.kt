package com.example.model

enum class UserRole(val label: String, val subtitle: String) {
    DONOR("Donor", "Restaurants, hotels & hosts sharing surplus food"),
    NGO("NGO", "Discover & claim surplus food before expiry"),
    VOLUNTEER("Volunteer", "Pick up & deliver meals to shelters"),
    ADMIN("Admin", "Verify NGOs, manage users & view reports")
}

enum class FoodCategory(val label: String) {
    COOKED("Cooked"),
    PACKAGED("Packaged"),
    BAKERY("Bakery"),
    FRUITS("Fruits"),
    DAIRY("Dairy"),
    BEVERAGES("Beverages")
}

enum class DonationStatus(val label: String) {
    AVAILABLE("Available"),
    REQUESTED("Requested"),
    ACCEPTED("Accepted"),
    PICKED_UP("Picked Up"),
    COMPLETED("Completed"),
    EXPIRED("Expired")
}

enum class DeliveryStage(val label: String, val stepIndex: Int) {
    ACCEPTED("Accepted", 0),
    PICKED_UP("Picked Up", 1),
    ON_THE_WAY("On The Way", 2),
    DELIVERED("Delivered", 3)
}

enum class FoodImageKey(val key: String) {
    BIRYANI("biryani"),
    THALI("thali"),
    BAKERY("bakery"),
    HERO("hero")
}

enum class FreshnessStatus(val label: String, val recommendation: String) {
    FRESH("Fresh", "Safe to donate"),
    EAT_SOON("Eat Soon", "Donate within 1 hour"),
    NOT_SAFE("Not Safe", "Do not donate")
}

data class AiFreshnessResult(
    val scorePercent: Int,
    val status: FreshnessStatus,
    val confidencePercent: Int,
    val recommendation: String,
    val analysisSummary: String
)

enum class ImpactLevel(val title: String, val minMeals: Int) {
    BRONZE("Bronze", 0),
    SILVER("Silver", 100),
    GOLD("Gold", 300),
    FOOD_HERO("Food Hero", 700)
}

data class MatchedNgoPreview(
    val id: String,
    val name: String,
    val distanceKm: Float
)

data class FoodDonation(
    val id: String,
    val title: String,
    val category: FoodCategory,
    val quantityKg: Float,
    val servings: Int,
    val description: String,
    val isVeg: Boolean,
    val donorId: String,
    val donorName: String,
    val donorRating: Float,
    val donorVerified: Boolean,
    val prepTimeText: String,
    val expiresAtMillis: Long,
    val pickupAddress: String,
    val distanceKm: Float,
    val latitude: Double,
    val longitude: Double,
    val mapX: Float,
    val mapY: Float,
    val status: DonationStatus,
    val imageKey: FoodImageKey = FoodImageKey.BIRYANI,
    val customImageUri: String? = null,
    val requestedByNgo: String? = null,
    val assignedVolunteerId: String? = null,
    val deliveryStage: DeliveryStage? = null,
    val dropLocation: String = "Asha Kiran Shelter, Indiranagar",
    val pickupWindow: String = "Immediate (Within 1 hr)",
    val selectedPickupSlot: String = "Now",
    val freshnessScore: Int? = null,
    val isApprovedByAdmin: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class AppUser(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val organization: String,
    val city: String,
    val isVerified: Boolean,
    val isBlocked: Boolean = false,
    val mealsImpacted: Int,
    val kgSaved: Float = mealsImpacted * 0.28f
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val donationId: String?,
    val isRead: Boolean = false,
    val isUrgent: Boolean = false
)

data class Testimonial(
    val id: String,
    val quote: String,
    val author: String,
    val roleLabel: String,
    val rating: Float
)

data class ImpactStats(
    val baseMealsSaved: Int = 12480,
    val foodDonors: Int = 850,
    val ngoPartners: Int = 120,
    val activeVolunteers: Int = 340
)

data class MapPinLocation(
    val address: String,
    val mapX: Float,
    val mapY: Float,
    val latitude: Double,
    val longitude: Double
)
