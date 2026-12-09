package com.example.model

enum class UserRole(val label: String, val subtitle: String) {
    DONOR("Donor", "Share surplus meals from kitchens & events"),
    NGO("NGO", "Discover & claim nearby food for communities"),
    VOLUNTEER("Volunteer", "Pick up & deliver meals before expiry"),
    ADMIN("Admin", "Verify NGOs, oversee safety & analytics")
}

enum class FoodCategory(val label: String) {
    COOKED("Cooked Meals"),
    PACKAGED("Packaged"),
    BAKERY("Bakery"),
    FRUITS("Fruits & Veg"),
    SWEETS("Sweets & Dairy")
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
    val mapX: Float, // Normalized 0f..1f for interactive map fallback
    val mapY: Float, // Normalized 0f..1f for interactive map fallback
    val status: DonationStatus,
    val imageKey: FoodImageKey = FoodImageKey.BIRYANI,
    val customImageUri: String? = null,
    val requestedByNgo: String? = null,
    val assignedVolunteerId: String? = null,
    val deliveryStage: DeliveryStage? = null,
    val dropLocation: String = "Asha Kiran Shelter, Indiranagar",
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
    val mealsImpacted: Int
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
    val distanceKm: Float
)
