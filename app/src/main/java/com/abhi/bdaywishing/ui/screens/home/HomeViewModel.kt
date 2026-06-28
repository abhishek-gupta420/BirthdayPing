package com.abhi.bdaywishing.ui.screens.home

import android.Manifest
import android.app.Activity
import android.app.Application
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.Person
import com.abhi.bdaywishing.data.local.entity.SentGreeting
import com.abhi.bdaywishing.data.repository.AppRepository
import com.abhi.bdaywishing.util.NotificationUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val tag = "HomeViewModel"
    private val SENT_ACTION = "SMS_SENT"

    val personCount = repository.personCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val todayBirthdays: StateFlow<List<Person>> = repository.allPersons
        .map { persons ->
            val today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM"))
            Log.d(tag, "Filtering birthdays for today: $today")
            val filtered = persons.filter { it.dob.startsWith(today) }
            Log.d(tag, "Found ${filtered.size} birthdays today in reactive flow")
            filtered
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedPersonIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedPersonIds: StateFlow<Set<Int>> = _selectedPersonIds

    private val sentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d(tag, "Sent Receiver triggered. Result Code: $resultCode")
            when (resultCode) {
                Activity.RESULT_OK -> {
                    Log.i(tag, "SMS sent successfully (Broadcast confirmation)")
                    Toast.makeText(getApplication(), "SMS Sent Successfully!", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Log.e(tag, "SMS failed with resultCode: $resultCode")
                    Toast.makeText(getApplication(), "SMS Failed! Error code: $resultCode", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    init {
        val filter = IntentFilter(SENT_ACTION)
        ContextCompat.registerReceiver(
            getApplication(),
            sentReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(sentReceiver)
        } catch (e: Exception) {
            Log.e(tag, "Error unregistering receiver: ${e.message}")
        }
    }

    fun toggleSelection(personId: Int) {
        _selectedPersonIds.update { current ->
            if (current.contains(personId)) {
                Log.d(tag, "Deselected person ID: $personId")
                current - personId
            } else {
                Log.d(tag, "Selected person ID: $personId")
                current + personId
            }
        }
    }

    private fun getSmsManager(): SmsManager? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // For API 31+, get instance from system service
                getApplication<Application>().getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to get SmsManager: ${e.message}")
            null
        }
    }

    fun wishNow() {
        viewModelScope.launch {
            if (ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(getApplication(), "SMS Permission not granted!", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val selectedIds = _selectedPersonIds.value
            if (selectedIds.isEmpty()) return@launch

            val defaultMessage = repository.getDefaultMessage()
            val defaultSignature = repository.getDefaultSignature()

            if (defaultMessage == null || defaultSignature == null) {
                Toast.makeText(getApplication(), "Set default message & signature first!", Toast.LENGTH_LONG).show()
                return@launch
            }

            val smsManager = getSmsManager()
            if (smsManager == null) {
                Log.e(tag, "Could not obtain SmsManager instance")
                Toast.makeText(getApplication(), "SMS service unavailable", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val todayBirthdaysList = todayBirthdays.value

            selectedIds.forEach { id ->
                val person = todayBirthdaysList.find { it.id == id }
                if (person != null) {
                    val message = """
                        |Dear ${person.firstName} ${person.lastName},
                        |${defaultMessage.messageBody}
                        |${defaultSignature.signatureText}
                    """.trimMargin()

                    Log.d(tag, "Processing SMS for ${person.firstName} (${person.mobileNumber})")

                    try {
                        val parts = smsManager.divideMessage(message)
                        Log.d(tag, "Message divided into ${parts.size} parts")
                        
                        val sentIntents = ArrayList<PendingIntent>()
                        val deliveredIntents = ArrayList<PendingIntent>()
                        
                        repeat(parts.size) { index ->
                            val sentIntent = PendingIntent.getBroadcast(
                                getApplication(), 
                                person.id + index, // Unique request code per part
                                Intent(SENT_ACTION).apply { 
                                    setPackage(getApplication<Application>().packageName)
                                    putExtra("person_name", person.firstName)
                                }, 
                                PendingIntent.FLAG_IMMUTABLE
                            )
                            sentIntents.add(sentIntent)
                        }

                        if (parts.size > 1) {
                            smsManager.sendMultipartTextMessage(person.mobileNumber, null, parts, sentIntents, null)
                        } else {
                            smsManager.sendTextMessage(person.mobileNumber, null, parts[0], sentIntents[0], null)
                        }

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
                        
                        NotificationUtils.showNotification(
                            getApplication(),
                            "Greeting Sent",
                            "Birthday wish sent to ${person.firstName} ${person.lastName}",
                            person.id
                        )
                        
                        Log.i(tag, "SMS command sent to system for ${person.firstName}")
                    } catch (e: Exception) {
                        Log.e(tag, "Critical failure during SMS dispatch: ${e.message}")
                        Toast.makeText(getApplication(), "Failed to send: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            _selectedPersonIds.value = emptySet()
        }
    }
}
