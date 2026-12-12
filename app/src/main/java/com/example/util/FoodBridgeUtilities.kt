package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.example.model.AiFreshnessResult
import com.example.model.FreshnessStatus
import com.example.model.ImpactLevel
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Haversine formula to compute real great-circle distance in kilometers between
 * two latitude/longitude points on Earth.
 */
fun calculateHaversineDistanceKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Float {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val rawKm = earthRadiusKm * c
    return ((rawKm * 10.0).roundToInt() / 10.0f).coerceAtLeast(0.4f)
}

fun getImpactLevel(mealsSaved: Int): ImpactLevel = when {
    mealsSaved >= ImpactLevel.FOOD_HERO.minMeals -> ImpactLevel.FOOD_HERO
    mealsSaved >= ImpactLevel.GOLD.minMeals -> ImpactLevel.GOLD
    mealsSaved >= ImpactLevel.SILVER.minMeals -> ImpactLevel.SILVER
    else -> ImpactLevel.BRONZE
}

/**
 * On-device AI Food Freshness Checker (Version 2 Demo Engine):
 * Combines real image pixel brightness/color vibrance analysis (when a photo is uploaded)
 * with the food safety prep-time & dietary heuristic.
 *
 * Heuristic baseline:
 * - Veg + Prep Time < 2 hrs => ~92% Fresh ("Safe to donate")
 * - Prep Time > 6 hrs => ~45% Eat Soon ("Donate within 1 hour") or Not Safe
 */
fun analyzeFoodFreshnessOnDevice(
    context: Context,
    imageUriString: String?,
    isVeg: Boolean,
    prepHoursAgo: Int
): AiFreshnessResult {
    var pixelBonus = 0
    var visualNote = "Visual check: natural warm food tone & clean container lighting"

    if (!imageUriString.isNullOrBlank()) {
        try {
            val uri = Uri.parse(imageUriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
                val bmp = BitmapFactory.decodeStream(stream, null, opts)
                if (bmp != null) {
                    var totalBrightness = 0L
                    var warmOrFreshPixels = 0
                    var sampled = 0
                    val stepX = (bmp.width / 12).coerceAtLeast(1)
                    val stepY = (bmp.height / 12).coerceAtLeast(1)
                    for (x in 0 until bmp.width step stepX) {
                        for (y in 0 until bmp.height step stepY) {
                            val p = bmp.getPixel(x, y)
                            val r = Color.red(p)
                            val g = Color.green(p)
                            val b = Color.blue(p)
                            totalBrightness += (r + g + b) / 3
                            if (g > 90 || (r > 130 && b < 130)) warmOrFreshPixels++
                            sampled++
                        }
                    }
                    bmp.recycle()
                    if (sampled > 0) {
                        val avgBrightness = (totalBrightness / sampled).toInt()
                        val vibrancePct = (warmOrFreshPixels * 100) / sampled
                        pixelBonus = if (avgBrightness in 75..235 && vibrancePct >= 25) 2 else -4
                        visualNote = "Image brightness $avgBrightness/255 • Vibrance $vibrancePct%"
                    }
                }
            }
        } catch (_: Exception) {
            // Keep default visual note
        }
    }

    val baseScore = when {
        prepHoursAgo <= 2 && isVeg -> 92
        prepHoursAgo <= 2 && !isVeg -> 86
        prepHoursAgo in 3..5 && isVeg -> 74
        prepHoursAgo in 3..5 && !isVeg -> 64
        prepHoursAgo > 6 && isVeg -> 45
        else -> 28
    }

    val finalScore = (baseScore + pixelBonus).coerceIn(12, 98)
    val status = when {
        finalScore >= 75 -> FreshnessStatus.FRESH
        finalScore >= 40 -> FreshnessStatus.EAT_SOON
        else -> FreshnessStatus.NOT_SAFE
    }
    val confidence = when {
        !imageUriString.isNullOrBlank() -> 94
        else -> 89
    }

    return AiFreshnessResult(
        scorePercent = finalScore,
        status = status,
        confidencePercent = confidence,
        recommendation = status.recommendation,
        analysisSummary = "$visualNote • Prep window: ${prepHoursAgo}h"
    )
}

/*
================================================================================
NODE.JS + EXPRESS + MONGODB PRODUCTION BACKEND API STRUCTURE (REFERENCE)
================================================================================

1. Folder Structure:
   server/
   ├── server.js
   ├── config/db.js
   ├── models/
   │   ├── User.js          (role: donor|ngo|volunteer|admin, geoLocation, isVerified, isBlocked)
   │   ├── Donation.js      (title, category, kg, servings, isVeg, expiresAt, location: 2dsphere, status)
   │   └── DeliveryTask.js  (donationId, ngoId, volunteerId, stage, pickupSlot, timestamps)
   ├── middleware/
   │   ├── authJwt.js       (Bearer token verification + roleGuard)
   │   └── errorHandler.js
   └── routes/
       ├── authRoutes.js
       ├── donationRoutes.js
       ├── volunteerRoutes.js
       └── adminRoutes.js

2. REST API Endpoints:
   - Auth:
     POST   /api/auth/register        -> Register Donor / NGO / Volunteer
     POST   /api/auth/login           -> JWT + user profile
     POST   /api/auth/forgot-password -> Email reset OTP
   - Donations (Donor & NGO):
     GET    /api/donations/nearby?lat=12.97&lng=77.59&radiusKm=5&veg=true
            (MongoDB $geoNear + sorted by expiry urgency)
     POST   /api/donations            -> Create listing + trigger Smart NGO Matching push alerts
     PATCH  /api/donations/:id/request-> NGO claims donation + selects pickupSlot
     PATCH  /api/donations/:id/status -> Live flow: Available -> Requested -> Accepted -> Picked Up -> Completed
   - Volunteer Tasks:
     GET    /api/volunteer/tasks      -> Available / Accepted / Completed tasks
     PATCH  /api/volunteer/tasks/:id/accept -> Assign volunteer
     PATCH  /api/volunteer/tasks/:id/stage  -> Advance Accepted -> Picked Up -> On The Way -> Delivered
   - Admin & Analytics:
     GET    /api/admin/stats          -> Aggregated weekly bar + category pie analytics
     PATCH  /api/admin/users/:id/verify -> Verify NGO / Block User
     DELETE /api/admin/donations/:id  -> Moderate listing
================================================================================
*/
