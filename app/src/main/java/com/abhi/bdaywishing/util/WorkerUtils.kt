package com.abhi.bdaywishing.util

import android.content.Context
import android.util.Log
import androidx.work.*
import com.abhi.bdaywishing.worker.DailyBirthdayWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.LocalDate

object WorkerUtils {
    private const val WORK_NAME = "DailyBirthdayWork"
    private const val TAG = "WorkerUtils"

    fun scheduleDailyBirthdayWorker(context: Context, preferenceManager: PreferenceManager) {
        val workManager = WorkManager.getInstance(context)

        // Using runBlocking here because this is usually called from App.onCreate or receivers
        // where we need to ensure the worker is enqueued with correct time immediately.
        val hour = runBlocking { preferenceManager.scheduleHour.first() }
        val minute = runBlocking { preferenceManager.scheduleMinute.first() }

        val currentTime = LocalDateTime.now()
        var scheduledTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(hour, minute))
        
        if (scheduledTime.isBefore(currentTime)) {
            scheduledTime = scheduledTime.plusDays(1)
        }
        
        val initialDelay = Duration.between(currentTime, scheduledTime).toMinutes()
        
        Log.d(TAG, "Scheduling DailyBirthdayWorker for $hour:$minute. Initial delay: $initialDelay minutes")

        val workRequest = PeriodicWorkRequestBuilder<DailyBirthdayWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE, // Update if already exists to reflect new time
            workRequest
        )
    }
}
