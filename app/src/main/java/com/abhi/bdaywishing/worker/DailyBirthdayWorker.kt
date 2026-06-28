package com.abhi.bdaywishing.worker

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.SmsManager
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerParameters
import com.abhi.bdaywishing.data.local.entity.SentGreeting
import com.abhi.bdaywishing.data.repository.AppRepository
import com.abhi.bdaywishing.util.NotificationUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import android.util.Log
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@HiltWorker
class DailyBirthdayWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: AppRepository
) : CoroutineWorker(context, workerParams) {

    private val tag = "DailyBirthdayWorker"

    private fun getSmsManager(): SmsManager? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                applicationContext.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to get SmsManager: ${e.message}")
            null
        }
    }

    override suspend fun doWork(): Result {
        Log.d(tag, "Daily Birthday Worker started.")
        val today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM"))
        val personsWithBirthday = repository.getPersonsByBirthday(today)
        
        if (personsWithBirthday.isEmpty()) {
            Log.d(tag, "No birthdays found today ($today). Worker finished successfully.")
            return Result.success()
        }

        Log.d(tag, "Found ${personsWithBirthday.size} persons with birthdays today.")

        val defaultMessage = repository.getDefaultMessage()
        val defaultSignature = repository.getDefaultSignature()

        if (defaultMessage == null || defaultSignature == null) {
            Log.e(tag, "Worker failed: Missing default template or signature.")
            return Result.failure()
        }

        val smsManager = getSmsManager()
        if (smsManager == null) {
            Log.e(tag, "SmsManager unavailable in background")
            return Result.retry()
        }

        for (person in personsWithBirthday) {
            val message = """
                |Dear ${person.firstName} ${person.lastName},
                |${defaultMessage.messageBody}
                |${defaultSignature.signatureText}
            """.trimMargin()

            Log.d(tag, "Sending automated SMS to ${person.firstName} (${person.mobileNumber})")

            try {
                val parts = smsManager.divideMessage(message)
                
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(person.mobileNumber, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(person.mobileNumber, null, parts[0], null, null)
                }
                
                // Record history
                repository.insertSentGreeting(
                    SentGreeting(
                        personId = person.id,
                        firstName = person.firstName,
                        lastName = person.lastName,
                        mobileNumber = person.mobileNumber,
                        message = message,
                        sentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                    )
                )

                // Show push notification
                NotificationUtils.showNotification(
                    applicationContext,
                    "Automated Greeting Sent",
                    "Birthday wish sent to ${person.firstName} ${person.lastName}",
                    person.id
                )

                Log.i(tag, "Automated SMS dispatched for ${person.firstName}")
            } catch (e: Exception) {
                Log.e(tag, "Error sending automated SMS to ${person.firstName}: ${e.message}")
            }
        }

        Log.d(tag, "Daily Birthday Worker completed successfully.")
        return Result.success()
    }
}
