package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AppNotification
import com.example.model.AppUser
import com.example.model.DeliveryStage
import com.example.model.DonationStatus
import com.example.model.FoodCategory
import com.example.model.FoodDonation
import com.example.model.FoodImageKey
import com.example.model.MapPinLocation
import com.example.model.Testimonial
import com.example.model.UserRole
import org.json.JSONArray
import org.json.JSONObject

class FoodBridgeRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("foodbridge_local_store", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_DONATIONS = "donations_json"
        private const val KEY_USERS = "users_json"
        private const val KEY_NOTIFICATIONS = "notifications_json"
        private const val KEY_SEED_TIME = "seed_timestamp"
    }

    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun getSavedUserId(): String? = prefs.getString(KEY_CURRENT_USER_ID, null)

    fun saveCurrentUserId(userId: String?) {
        prefs.edit().putString(KEY_CURRENT_USER_ID, userId).apply()
    }

    fun loadUsers(): List<AppUser> {
        val raw = prefs.getString(KEY_USERS, null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<AppUser>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        AppUser(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            email = o.getString("email"),
                            phone = o.getString("phone"),
                            role = UserRole.valueOf(o.getString("role")),
                            organization = o.getString("organization"),
                            city = o.getString("city"),
                            isVerified = o.getBoolean("isVerified"),
                            isBlocked = o.optBoolean("isBlocked", false),
                            mealsImpacted = o.getInt("mealsImpacted")
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
                // Fall back to default seed
            }
        }
        val seeded = defaultUsers()
        saveUsers(seeded)
        return seeded
    }

    fun saveUsers(users: List<AppUser>) {
        val arr = JSONArray()
        users.forEach { u ->
            arr.put(
                JSONObject().apply {
                    put("id", u.id)
                    put("name", u.name)
                    put("email", u.email)
                    put("phone", u.phone)
                    put("role", u.role.name)
                    put("organization", u.organization)
                    put("city", u.city)
                    put("isVerified", u.isVerified)
                    put("isBlocked", u.isBlocked)
                    put("mealsImpacted", u.mealsImpacted)
                }
            )
        }
        prefs.edit().putString(KEY_USERS, arr.toString()).apply()
    }

    fun loadDonations(): List<FoodDonation> {
        val raw = prefs.getString(KEY_DONATIONS, null)
        val lastSeed = prefs.getLong(KEY_SEED_TIME, 0L)
        val now = System.currentTimeMillis()
        // Refresh demo timers if seeded over 12 hours ago so demo data remains vibrant
        if (!raw.isNullOrBlank() && (now - lastSeed) < 12 * 3600_000L) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<FoodDonation>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        FoodDonation(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            category = FoodCategory.valueOf(o.getString("category")),
                            quantityKg = o.getDouble("quantityKg").toFloat(),
                            servings = o.getInt("servings"),
                            description = o.getString("description"),
                            isVeg = o.getBoolean("isVeg"),
                            donorId = o.getString("donorId"),
                            donorName = o.getString("donorName"),
                            donorRating = o.getDouble("donorRating").toFloat(),
                            donorVerified = o.getBoolean("donorVerified"),
                            prepTimeText = o.getString("prepTimeText"),
                            expiresAtMillis = o.getLong("expiresAtMillis"),
                            pickupAddress = o.getString("pickupAddress"),
                            distanceKm = o.getDouble("distanceKm").toFloat(),
                            latitude = o.getDouble("latitude"),
                            longitude = o.getDouble("longitude"),
                            mapX = o.getDouble("mapX").toFloat(),
                            mapY = o.getDouble("mapY").toFloat(),
                            status = DonationStatus.valueOf(o.getString("status")),
                            imageKey = FoodImageKey.valueOf(o.getString("imageKey")),
                            customImageUri = o.optString("customImageUri", "").ifBlank { null },
                            requestedByNgo = o.optString("requestedByNgo", "").ifBlank { null },
                            assignedVolunteerId = o.optString("assignedVolunteerId", "").ifBlank { null },
                            deliveryStage = o.optString("deliveryStage", "").ifBlank { null }?.let {
                                DeliveryStage.valueOf(it)
                            },
                            dropLocation = o.optString("dropLocation", "Asha Kiran Shelter, Indiranagar"),
                            isApprovedByAdmin = o.optBoolean("isApprovedByAdmin", true),
                            createdAtMillis = o.optLong("createdAtMillis", now)
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
                // Fall back to fresh seed
            }
        }
        val seeded = defaultDonations(now)
        prefs.edit().putLong(KEY_SEED_TIME, now).apply()
        saveDonations(seeded)
        return seeded
    }

    fun saveDonations(donations: List<FoodDonation>) {
        val arr = JSONArray()
        donations.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("category", d.category.name)
                    put("quantityKg", d.quantityKg.toDouble())
                    put("servings", d.servings)
                    put("description", d.description)
                    put("isVeg", d.isVeg)
                    put("donorId", d.donorId)
                    put("donorName", d.donorName)
                    put("donorRating", d.donorRating.toDouble())
                    put("donorVerified", d.donorVerified)
                    put("prepTimeText", d.prepTimeText)
                    put("expiresAtMillis", d.expiresAtMillis)
                    put("pickupAddress", d.pickupAddress)
                    put("distanceKm", d.distanceKm.toDouble())
                    put("latitude", d.latitude)
                    put("longitude", d.longitude)
                    put("mapX", d.mapX.toDouble())
                    put("mapY", d.mapY.toDouble())
                    put("status", d.status.name)
                    put("imageKey", d.imageKey.name)
                    put("customImageUri", d.customImageUri ?: "")
                    put("requestedByNgo", d.requestedByNgo ?: "")
                    put("assignedVolunteerId", d.assignedVolunteerId ?: "")
                    put("deliveryStage", d.deliveryStage?.name ?: "")
                    put("dropLocation", d.dropLocation)
                    put("isApprovedByAdmin", d.isApprovedByAdmin)
                    put("createdAtMillis", d.createdAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_DONATIONS, arr.toString()).apply()
    }

    fun loadNotifications(): List<AppNotification> {
        val raw = prefs.getString(KEY_NOTIFICATIONS, null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<AppNotification>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        AppNotification(
                            id = o.getString("id"),
                            title = o.getString("title"),
                            message = o.getString("message"),
                            timeAgo = o.getString("timeAgo"),
                            donationId = o.optString("donationId", "").ifBlank { null },
                            isRead = o.optBoolean("isRead", false),
                            isUrgent = o.optBoolean("isUrgent", false)
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
            }
        }
        val seeded = defaultNotifications()
        saveNotifications(seeded)
        return seeded
    }

    fun saveNotifications(notifications: List<AppNotification>) {
        val arr = JSONArray()
        notifications.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("message", n.message)
                    put("timeAgo", n.timeAgo)
                    put("donationId", n.donationId ?: "")
                    put("isRead", n.isRead)
                    put("isUrgent", n.isUrgent)
                }
            )
        }
        prefs.edit().putString(KEY_NOTIFICATIONS, arr.toString()).apply()
    }

    fun getTestimonials(): List<Testimonial> = listOf(
        Testimonial(
            id = "t1",
            quote = "We used to throw away 15 kg of banquet food after weekend weddings. FoodBridge matches us with an NGO in under 8 minutes.",
            author = "Chef Raghavendra Rao",
            roleLabel = "Royal Orchid Banquets, Bengaluru",
            rating = 4.9f
        ),
        Testimonial(
            id = "t2",
            quote = "The live expiry timer and distance sort save us hours of coordination. Hot meals reach our shelter kids right on time.",
            author = "Ananya Deshmukh",
            roleLabel = "Robin Hood Army Chapter Lead",
            rating = 5.0f
        ),
        Testimonial(
            id = "t3",
            quote = "Picking up surplus boxes on my scooter ride home from college feels effortless with the turn-by-turn delivery tracker.",
            author = "Kabir Sharma",
            roleLabel = "FoodBridge Gold Volunteer • 142 meals",
            rating = 4.8f
        )
    )

    fun getSuggestedMapLocations(): List<MapPinLocation> = listOf(
        MapPinLocation("100ft Road, Indiranagar, Bengaluru", 0.34f, 0.38f, 1.2f),
        MapPinLocation("MG Road, Ashok Nagar, Bengaluru", 0.56f, 0.48f, 2.4f),
        MapPinLocation("4th Block, Koramangala, Bengaluru", 0.72f, 0.68f, 3.1f),
        MapPinLocation("Residency Road, Shanthala Nagar", 0.44f, 0.28f, 1.8f),
        MapPinLocation("Jayanagar 3rd Block, Bengaluru", 0.25f, 0.74f, 4.2f)
    )

    fun defaultUsers(): List<AppUser> = listOf(
        AppUser(
            id = "user_donor_1",
            name = "Aarav Mehta",
            email = "aarav@royalbanquets.in",
            phone = "+91 98450 21340",
            role = UserRole.DONOR,
            organization = "Royal Spice Kitchen & Banquets",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 420
        ),
        AppUser(
            id = "user_ngo_1",
            name = "Priya Nair",
            email = "priya@ashakiranseva.org",
            phone = "+91 99001 44512",
            role = UserRole.NGO,
            organization = "Asha Kiran Seva Trust",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 890
        ),
        AppUser(
            id = "user_ngo_2",
            name = "Vikram Joshi",
            email = "vikram@annadanafoundation.org",
            phone = "+91 97312 88901",
            role = UserRole.NGO,
            organization = "Annadana Relief Foundation",
            city = "Bengaluru",
            isVerified = false,
            mealsImpacted = 165
        ),
        AppUser(
            id = "user_vol_1",
            name = "Kabir Sharma",
            email = "kabir.rides@foodbridge.in",
            phone = "+91 96112 77320",
            role = UserRole.VOLUNTEER,
            organization = "FoodBridge Green Fleet",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 142
        ),
        AppUser(
            id = "user_admin_1",
            name = "Meera Krishnan",
            email = "admin@foodbridge.in",
            phone = "+91 98800 11223",
            role = UserRole.ADMIN,
            organization = "FoodBridge Operations HQ",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 12480
        )
    )

    private fun defaultDonations(now: Long): List<FoodDonation> = listOf(
        FoodDonation(
            id = "don_1",
            title = "5kg Hyderabadi Dum Biryani",
            category = FoodCategory.COOKED,
            quantityKg = 5.0f,
            servings = 22,
            description = "Freshly steamed aromatic biryani sealed in food-grade aluminum containers with mirchi ka salan and raita packs.",
            isVeg = false,
            donorId = "user_donor_1",
            donorName = "Royal Spice Kitchen & Banquets",
            donorRating = 4.9f,
            donorVerified = true,
            prepTimeText = "Prepared 45 mins ago",
            expiresAtMillis = now + 38 * 60_000L, // Urgent < 1 hr
            pickupAddress = "100ft Road, Indiranagar, Bengaluru",
            distanceKm = 1.2f,
            latitude = 12.9784,
            longitude = 77.6408,
            mapX = 0.36f,
            mapY = 0.32f,
            status = DonationStatus.AVAILABLE,
            imageKey = FoodImageKey.BIRYANI,
            dropLocation = "Asha Kiran Shelter, Domlur"
        ),
        FoodDonation(
            id = "don_2",
            title = "Wedding Paneer & Dal Makhani Feast",
            category = FoodCategory.COOKED,
            quantityKg = 14.0f,
            servings = 55,
            description = "Pure veg catering surplus: Paneer Butter Masala, Dal Makhani, Jeera Rice, and 80 butter rotis packed in insulated steel cambros.",
            isVeg = true,
            donorId = "user_donor_1",
            donorName = "Royal Spice Kitchen & Banquets",
            donorRating = 4.9f,
            donorVerified = true,
            prepTimeText = "Prepared 1 hr ago",
            expiresAtMillis = now + 54 * 60_000L, // Urgent < 1 hr
            pickupAddress = "12th Main, HAL 2nd Stage, Indiranagar",
            distanceKm = 1.8f,
            latitude = 12.9716,
            longitude = 77.6412,
            mapX = 0.64f,
            mapY = 0.28f,
            status = DonationStatus.AVAILABLE,
            imageKey = FoodImageKey.THALI,
            dropLocation = "Sneha Care Home, Ulsoor"
        ),
        FoodDonation(
            id = "don_3",
            title = "Artisan Croissants, Loaves & Fresh Mangoes",
            category = FoodCategory.BAKERY,
            quantityKg = 6.5f,
            servings = 28,
            description = "End-of-day sourdough loaves, butter croissants, blueberry muffins, and fresh cut Alphonso mangoes in eco kraft boxes.",
            isVeg = true,
            donorId = "user_donor_2",
            donorName = "OvenCraft Artisanal Bakery",
            donorRating = 4.8f,
            donorVerified = true,
            prepTimeText = "Baked this morning",
            expiresAtMillis = now + 135 * 60_000L,
            pickupAddress = "Church Street, MG Road, Bengaluru",
            distanceKm = 2.6f,
            latitude = 12.9756,
            longitude = 77.6066,
            mapX = 0.24f,
            mapY = 0.56f,
            status = DonationStatus.AVAILABLE,
            imageKey = FoodImageKey.BAKERY,
            dropLocation = "Little Sisters Shelter, Shivajinagar"
        ),
        FoodDonation(
            id = "don_4",
            title = "Corporate Tech Park Veg Thali Boxes",
            category = FoodCategory.PACKAGED,
            quantityKg = 11.0f,
            servings = 40,
            description = "40 unopened individually sealed nutritious lunch thalis (Phulka, Rajma, Veg Pulao, Curd) from cancelled townhall meeting.",
            isVeg = true,
            donorId = "user_donor_1",
            donorName = "Royal Spice Kitchen & Banquets",
            donorRating = 4.9f,
            donorVerified = true,
            prepTimeText = "Packed 50 mins ago",
            expiresAtMillis = now + 95 * 60_000L,
            pickupAddress = "Embassy Golf Links, Domlur",
            distanceKm = 2.1f,
            latitude = 12.9569,
            longitude = 77.6433,
            mapX = 0.72f,
            mapY = 0.62f,
            status = DonationStatus.REQUESTED,
            imageKey = FoodImageKey.THALI,
            requestedByNgo = "Asha Kiran Seva Trust",
            dropLocation = "Asha Kiran Shelter, Domlur"
        ),
        FoodDonation(
            id = "don_5",
            title = "Fresh Tropical Fruit & Juice Crates",
            category = FoodCategory.FRUITS,
            quantityKg = 9.0f,
            servings = 35,
            description = "Surplus fresh bananas, papayas, guavas, and sealed tetrapak juices from conference hospitality desk.",
            isVeg = true,
            donorId = "user_donor_3",
            donorName = "Grand Taj Vivanta",
            donorRating = 5.0f,
            donorVerified = true,
            prepTimeText = "Sorted 30 mins ago",
            expiresAtMillis = now + 210 * 60_000L,
            pickupAddress = "MG Road, Trinity Circle, Bengaluru",
            distanceKm = 3.4f,
            latitude = 12.9731,
            longitude = 77.6203,
            mapX = 0.52f,
            mapY = 0.78f,
            status = DonationStatus.ACCEPTED,
            imageKey = FoodImageKey.BAKERY,
            requestedByNgo = "Robin Hood Army Bengaluru",
            assignedVolunteerId = null,
            deliveryStage = DeliveryStage.ACCEPTED,
            dropLocation = "Night Shelter, Majestic"
        ),
        FoodDonation(
            id = "don_6",
            title = "Evening Pulao & Gulab Jamun Trays",
            category = FoodCategory.SWEETS,
            quantityKg = 8.0f,
            servings = 32,
            description = "Warm vegetable pulao and 60 pieces of saffron gulab jamun packed hygienically after corporate celebration.",
            isVeg = true,
            donorId = "user_donor_1",
            donorName = "Royal Spice Kitchen & Banquets",
            donorRating = 4.9f,
            donorVerified = true,
            prepTimeText = "Prepared 2 hrs ago",
            expiresAtMillis = now + 180 * 60_000L,
            pickupAddress = "4th Block, Koramangala, Bengaluru",
            distanceKm = 3.9f,
            latitude = 12.9352,
            longitude = 77.6245,
            mapX = 0.80f,
            mapY = 0.42f,
            status = DonationStatus.PICKED_UP,
            imageKey = FoodImageKey.BIRYANI,
            requestedByNgo = "Asha Kiran Seva Trust",
            assignedVolunteerId = "user_vol_1",
            deliveryStage = DeliveryStage.ON_THE_WAY,
            dropLocation = "Hope Foundation, Koramangala"
        ),
        FoodDonation(
            id = "don_7",
            title = "Morning Idli-Vada & Sambar Batch",
            category = FoodCategory.COOKED,
            quantityKg = 7.5f,
            servings = 30,
            description = "Hot steamed idlis, medu vadas, and drumstick sambar delivered safely to elderly care home.",
            isVeg = true,
            donorId = "user_donor_1",
            donorName = "Royal Spice Kitchen & Banquets",
            donorRating = 4.9f,
            donorVerified = true,
            prepTimeText = "Delivered earlier today",
            expiresAtMillis = now + 300 * 60_000L,
            pickupAddress = "80ft Road, Indiranagar",
            distanceKm = 1.5f,
            latitude = 12.9781,
            longitude = 77.6440,
            mapX = 0.42f,
            mapY = 0.50f,
            status = DonationStatus.COMPLETED,
            imageKey = FoodImageKey.THALI,
            requestedByNgo = "Asha Kiran Seva Trust",
            assignedVolunteerId = "user_vol_1",
            deliveryStage = DeliveryStage.DELIVERED,
            dropLocation = "Vatsalya Senior Home"
        )
    )

    private fun defaultNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "n1",
            title = "Urgent Match Nearby (1.2 km)",
            message = "New food near you: 5kg Hyderabadi Dum Biryani in 1.2 km — expires in < 40 mins!",
            timeAgo = "Just now",
            donationId = "don_1",
            isRead = false,
            isUrgent = true
        ),
        AppNotification(
            id = "n2",
            title = "NGO Request Received",
            message = "Asha Kiran Seva Trust requested 11kg Corporate Tech Park Veg Thali Boxes.",
            timeAgo = "6m ago",
            donationId = "don_4",
            isRead = false,
            isUrgent = false
        ),
        AppNotification(
            id = "n3",
            title = "Volunteer Pickup Ready",
            message = "Fresh Tropical Fruit & Juice Crates accepted — volunteer pickup needed (3.4 km).",
            timeAgo = "14m ago",
            donationId = "don_5",
            isRead = true,
            isUrgent = false
        )
    )
}
