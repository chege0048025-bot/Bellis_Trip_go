package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.BellisDatabase
import com.example.data.local.RealHotelCatalog
import com.example.data.local.UserProfileEntity
import java.util.Calendar

class BellisReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dao = BellisDatabase.getInstance(applicationContext).bellisDao()
        val profile = dao.getProfileOnce() ?: UserProfileEntity()

        if (!profile.mealRemindersEnabled && !profile.dealAlertsEnabled) {
            return Result.success()
        }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val firstName = profile.name.trim().substringBefore(' ').ifBlank { "Student" }

        if (profile.dealAlertsEnabled) {
            val topDeal = RealHotelCatalog.realHotels
                .flatMap { spec -> spec.items.filter { it.featured && it.priceKsh <= 100 }.map { spec.hotel.name to it } }
                .minByOrNull { it.second.priceKsh }

            if (topDeal != null && hour in 10..20) {
                BellisNotificationManager.showDealAlert(
                    context = applicationContext,
                    title = "Campus Deal: ${topDeal.second.name} · KES ${topDeal.second.priceKsh}",
                    body = "Hot pick at ${topDeal.first}. Order now in Bellis Trips for quick hostel drop-off!"
                )
            }
        }

        if (profile.mealRemindersEnabled) {
            val (title, body) = when (hour) {
                in 6..10 -> "Morning Bite Reminder, $firstName" to
                    "Skip the hostel queue — fresh Chai, Mandazi & Chapati are ready across Njoro kitchens."
                in 11..15 -> "Lunchtime on Campus!" to
                    "Hungry between lectures? Grab Pilau, Ugali Beef or Chips from top-rated kitchens near you."
                in 17..22 -> "Dinner Delivered to Your Gate" to
                    "Relax in your room — order supper from Njoro favorites and earn +5 Bellis Points once delivered."
                else -> "Bellis Trips is Ready" to
                    "Need food or an errand across Njoro? Place an order in seconds."
            }
            BellisNotificationManager.showMealReminder(applicationContext, title, body)
        }

        return Result.success()
    }
}
