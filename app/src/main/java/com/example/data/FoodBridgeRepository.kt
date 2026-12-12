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
import com.example.model.MatchedNgoPreview
import com.example.model.Testimonial
import com.example.model.UserRole
import com.example.util.calculateHaversineDistanceKm
import org.json.JSONArray
import org.json.JSONObject

class FoodBridgeRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("foodbridge_local_store", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_DONATIONS = "donations_json_v2"
        private const val KEY_USERS = "users_json_v2"
        private const val KEY_NOTIFICATIONS = "notifications_json_v2"
        private const val KEY_SEED_TIME = "seed_timestamp_v2"

        // Mock User Base GPS (MG Road Center, Bengaluru)
        const val USER_BASE_LAT = 12.9716
        const val USER_BASE_LNG = 77.5946
    }

    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    fun setOnboardingDone(done: Boolean) = prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)
    fun setDarkMode(enabled: Boolean) = prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()

    fun getSavedUserId(): String? = prefs.getString(KEY_CURRENT_USER_ID, null)
    fun saveCurrentUserId(userId: String?) = prefs.edit().putString(KEY_CURRENT_USER_ID, userId).apply()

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
                            mealsImpacted = o.getInt("mealsImpacted"),
                            kgSaved = o.optDouble("kgSaved", o.getInt("mealsImpacted") * 0.28).toFloat()
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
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
                    put("kgSaved", u.kgSaved.toDouble())
                }
            )
        }
        prefs.edit().putString(KEY_USERS, arr.toString()).apply()
    }

    fun loadDonations(): List<FoodDonation> {
        val raw = prefs.getString(KEY_DONATIONS, null)
        val lastSeed = prefs.getLong(KEY_SEED_TIME, 0L)
        val now = System.currentTimeMillis()
        if (!raw.isNullOrBlank() && (now - lastSeed) < 12 * 3600_000L) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<FoodDonation>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val lat = o.getDouble("latitude")
                    val lng = o.getDouble("longitude")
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
                            distanceKm = calculateHaversineDistanceKm(USER_BASE_LAT, USER_BASE_LNG, lat, lng),
                            latitude = lat,
                            longitude = lng,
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
                            dropLocation = o.optString("dropLocation", "Seva NGO Shelter"),
                            pickupWindow = o.optString("pickupWindow", "Immediate (Within 1 hr)"),
                            selectedPickupSlot = o.optString("selectedPickupSlot", "Now"),
                            freshnessScore = o.optInt("freshnessScore", -1).takeIf { it >= 0 },
                            isApprovedByAdmin = o.optBoolean("isApprovedByAdmin", true),
                            createdAtMillis = o.optLong("createdAtMillis", now)
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (_: Exception) {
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
                    put("pickupWindow", d.pickupWindow)
                    put("selectedPickupSlot", d.selectedPickupSlot)
                    put("freshnessScore", d.freshnessScore ?: -1)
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

    fun getNearbyMatchedNgos(): List<MatchedNgoPreview> = listOf(
        MatchedNgoPreview("ngo_m1", "Seva NGO", 0.8f),
        MatchedNgoPreview("ngo_m2", "Helping Hands", 1.2f),
        MatchedNgoPreview("ngo_m3", "Annpurna Trust", 1.5f)
    )

    fun getTestimonials(): List<Testimonial> = listOf(
        Testimonial(
            id = "t1",
            quote = "We used to discard 15 kg of banquet surplus after weekend events. FoodBridge connects us with Seva NGO in under 8 minutes.",
            author = "Chef Raghavendra Rao",
            roleLabel = "Royal Orchid Banquets, Bengaluru",
            rating = 4.9f
        ),
        Testimonial(
            id = "t2",
            quote = "The live expiry timer and AI freshness score save us hours of coordination. Warm meals reach our shelter kids safely.",
            author = "Ananya Deshmukh",
            roleLabel = "Helping Hands Foundation",
            rating = 5.0f
        ),
        Testimonial(
            id = "t3",
            quote = "Picking up surplus boxes on my scooter ride back from college feels effortless with the step-by-step delivery tracker.",
            author = "Kabir Sharma",
            roleLabel = "FoodBridge Gold Volunteer • 142 meals",
            rating = 4.8f
        )
    )

    fun getSuggestedMapLocations(): List<MapPinLocation> = listOf(
        MapPinLocation("100ft Road, Indiranagar, Bengaluru", 0.34f, 0.38f, 12.9784, 77.6408),
        MapPinLocation("Church Street, MG Road, Bengaluru", 0.50f, 0.46f, 12.9756, 77.6066),
        MapPinLocation("4th Block, Koramangala, Bengaluru", 0.72f, 0.68f, 12.9352, 77.6245),
        MapPinLocation("Residency Road, Shanthala Nagar", 0.44f, 0.28f, 12.9719, 77.6012),
        MapPinLocation("Jayanagar 3rd Block, Bengaluru", 0.25f, 0.74f, 12.9308, 77.5838)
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
            mealsImpacted = 420,
            kgSaved = 112f
        ),
        AppUser(
            id = "user_ngo_1",
            name = "Priya Nair",
            email = "priya@sevango.org",
            phone = "+91 99001 44512",
            role = UserRole.NGO,
            organization = "Seva NGO",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 890,
            kgSaved = 240f
        ),
        AppUser(
            id = "user_ngo_2",
            name = "Vikram Joshi",
            email = "vikram@annpurnatrust.org",
            phone = "+91 97312 88901",
            role = UserRole.NGO,
            organization = "Annpurna Trust",
            city = "Bengaluru",
            isVerified = false,
            mealsImpacted = 165,
            kgSaved = 48f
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
            mealsImpacted = 142,
            kgSaved = 38.5f
        ),
        AppUser(
            id = "user_admin_1",
            name = "Sajida Khatoon",
            email = "wahidaakhter908@gmail.com",
            phone = "+91 7979990326",
            role = UserRole.ADMIN,
            organization = "FoodBridge Command HQ",
            city = "Bengaluru",
            isVerified = true,
            mealsImpacted = 12480,
            kgSaved = 3120f
        )
    )

    private fun defaultDonations(now: Long): List<FoodDonation> {
        fun dist(lat: Double, lng: Double) =
            calculateHaversineDistanceKm(USER_BASE_LAT, USER_BASE_LNG, lat, lng)

        return listOf(
            FoodDonation(
                id = "don_1",
                title = "5kg Hyderabadi Dum Biryani",
                category = FoodCategory.COOKED,
                quantityKg = 5.0f,
                servings = 22,
                description = "Freshly steamed aromatic biryani sealed in food-grade containers with mirchi ka salan and raita packs.",
                isVeg = false,
                donorId = "user_donor_1",
                donorName = "Royal Spice Kitchen & Banquets",
                donorRating = 4.9f,
                donorVerified = true,
                prepTimeText = "Prepared 45 mins ago",
                expiresAtMillis = now + 38 * 60_000L,
                pickupAddress = "Church Street, MG Road, Bengaluru",
                latitude = 12.9756,
                longitude = 77.6066,
                distanceKm = dist(12.9756, 77.6066),
                mapX = 0.36f,
                mapY = 0.32f,
                status = DonationStatus.AVAILABLE,
                imageKey = FoodImageKey.BIRYANI,
                dropLocation = "Seva NGO Shelter, Shivajinagar",
                pickupWindow = "Immediate (Within 1 hr)",
                freshnessScore = 90
            ),
            FoodDonation(
                id = "don_2",
                title = "10kg Paneer & Dal Makhani Feast",
                category = FoodCategory.COOKED,
                quantityKg = 10.0f,
                servings = 45,
                description = "Pure veg wedding catering surplus: Paneer Butter Masala, Dal Makhani, Jeera Rice, and 80 butter rotis.",
                isVeg = true,
                donorId = "user_donor_1",
                donorName = "Royal Spice Kitchen & Banquets",
                donorRating = 4.9f,
                donorVerified = true,
                prepTimeText = "Prepared 1 hr ago",
                expiresAtMillis = now + 45 * 60_000L,
                pickupAddress = "Residency Road, Bengaluru",
                latitude = 12.9719,
                longitude = 77.6050,
                distanceKm = dist(12.9719, 77.6050),
                mapX = 0.64f,
                mapY = 0.28f,
                status = DonationStatus.AVAILABLE,
                imageKey = FoodImageKey.THALI,
                dropLocation = "Helping Hands Home, Ulsoor",
                pickupWindow = "Within 45 mins",
                freshnessScore = 94
            ),
            FoodDonation(
                id = "don_3",
                title = "Artisan Croissants & Alphonso Mangoes",
                category = FoodCategory.BAKERY,
                quantityKg = 6.5f,
                servings = 28,
                description = "End-of-day sourdough loaves, butter croissants, muffins, and fresh cut mangoes in eco kraft boxes.",
                isVeg = true,
                donorId = "user_donor_2",
                donorName = "OvenCraft Artisanal Bakery",
                donorRating = 4.8f,
                donorVerified = true,
                prepTimeText = "Baked 2 hrs ago",
                expiresAtMillis = now + 135 * 60_000L,
                pickupAddress = "100ft Road, Indiranagar, Bengaluru",
                latitude = 12.9784,
                longitude = 77.6408,
                distanceKm = dist(12.9784, 77.6408),
                mapX = 0.24f,
                mapY = 0.56f,
                status = DonationStatus.AVAILABLE,
                imageKey = FoodImageKey.BAKERY,
                dropLocation = "Annpurna Trust, Indiranagar",
                pickupWindow = "Evening 6:00 - 8:00 PM",
                freshnessScore = 92
            ),
            FoodDonation(
                id = "don_4",
                title = "Corporate Tech Park Veg Thali Boxes",
                category = FoodCategory.PACKAGED,
                quantityKg = 11.0f,
                servings = 40,
                description = "40 unopened individually sealed nutritious lunch thalis (Phulka, Rajma, Pulao, Curd) from townhall event.",
                isVeg = true,
                donorId = "user_donor_1",
                donorName = "Royal Spice Kitchen & Banquets",
                donorRating = 4.9f,
                donorVerified = true,
                prepTimeText = "Packed 50 mins ago",
                expiresAtMillis = now + 95 * 60_000L,
                pickupAddress = "Embassy Golf Links, Domlur",
                latitude = 12.9569,
                longitude = 77.6433,
                distanceKm = dist(12.9569, 77.6433),
                mapX = 0.72f,
                mapY = 0.62f,
                status = DonationStatus.REQUESTED,
                imageKey = FoodImageKey.THALI,
                requestedByNgo = "Seva NGO",
                selectedPickupSlot = "In 30 min",
                dropLocation = "Seva NGO Shelter, Domlur",
                freshnessScore = 93
            ),
            FoodDonation(
                id = "don_5",
                title = "Fresh Milkshakes & Fruit Crates",
                category = FoodCategory.BEVERAGES,
                quantityKg = 9.0f,
                servings = 35,
                description = "Chilled sealed mango smoothies, banana crates, and fresh papayas from conference hospitality desk.",
                isVeg = true,
                donorId = "user_donor_3",
                donorName = "Grand Taj Vivanta",
                donorRating = 5.0f,
                donorVerified = true,
                prepTimeText = "Sorted 30 mins ago",
                expiresAtMillis = now + 210 * 60_000L,
                pickupAddress = "MG Road, Trinity Circle",
                latitude = 12.9731,
                longitude = 77.6203,
                distanceKm = dist(12.9731, 77.6203),
                mapX = 0.52f,
                mapY = 0.78f,
                status = DonationStatus.ACCEPTED,
                imageKey = FoodImageKey.BAKERY,
                requestedByNgo = "Helping Hands",
                selectedPickupSlot = "In 1 hour",
                deliveryStage = DeliveryStage.ACCEPTED,
                dropLocation = "Helping Hands Shelter, Majestic",
                freshnessScore = 96
            ),
            FoodDonation(
                id = "don_6",
                title = "Sweet Kheer & Paneer Pulao Trays",
                category = FoodCategory.DAIRY,
                quantityKg = 8.0f,
                servings = 32,
                description = "Warm saffron rice kheer and paneer pulao packed hygienically in sealed stainless cambros.",
                isVeg = true,
                donorId = "user_donor_1",
                donorName = "Royal Spice Kitchen & Banquets",
                donorRating = 4.9f,
                donorVerified = true,
                prepTimeText = "Prepared 2 hrs ago",
                expiresAtMillis = now + 180 * 60_000L,
                pickupAddress = "4th Block, Koramangala",
                latitude = 12.9352,
                longitude = 77.6245,
                distanceKm = dist(12.9352, 77.6245),
                mapX = 0.80f,
                mapY = 0.42f,
                status = DonationStatus.PICKED_UP,
                imageKey = FoodImageKey.BIRYANI,
                requestedByNgo = "Annpurna Trust",
                assignedVolunteerId = "user_vol_1",
                selectedPickupSlot = "Now",
                deliveryStage = DeliveryStage.ON_THE_WAY,
                dropLocation = "Hope Home, Koramangala",
                freshnessScore = 88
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
                latitude = 12.9781,
                longitude = 77.6440,
                distanceKm = dist(12.9781, 77.6440),
                mapX = 0.42f,
                mapY = 0.50f,
                status = DonationStatus.COMPLETED,
                imageKey = FoodImageKey.THALI,
                requestedByNgo = "Seva NGO",
                assignedVolunteerId = "user_vol_1",
                selectedPickupSlot = "Now",
                deliveryStage = DeliveryStage.DELIVERED,
                dropLocation = "Vatsalya Senior Home",
                freshnessScore = 95
            )
        )
    }

    private fun defaultNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "n1",
            title = "New food near you: 5kg Biryani in 1.2km",
            message = "Royal Spice Kitchen listed 5kg Hyderabadi Dum Biryani (22 meals) near MG Road.",
            timeAgo = "Just now",
            donationId = "don_1",
            isRead = false,
            isUrgent = true
        ),
        AppNotification(
            id = "n2",
            title = "Your donation accepted",
            message = "Helping Hands accepted Fresh Milkshakes & Fruit Crates — volunteer pickup scheduled.",
            timeAgo = "8m ago",
            donationId = "don_5",
            isRead = false,
            isUrgent = false
        ),
        AppNotification(
            id = "n3",
            title = "Expiry Alert: Your 10kg Paneer expires in 45 mins",
            message = "10kg Paneer & Dal Makhani Feast has less than 1 hour left. Prioritize pickup now!",
            timeAgo = "12m ago",
            donationId = "don_2",
            isRead = false,
            isUrgent = true
        )
    )
}
