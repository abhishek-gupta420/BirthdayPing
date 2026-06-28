package com.abhi.bdaywishing.ui.screens.settings

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abhi.bdaywishing.data.local.entity.AppBackup
import com.abhi.bdaywishing.data.repository.AppRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val tag = "SettingsViewModel"
    private val gson = Gson()

    private val _events = MutableSharedFlow<BackupEvent>()
    val events: SharedFlow<BackupEvent> = _events

    fun exportData(uri: Uri) {
        viewModelScope.launch {
            try {
                Log.d(tag, "Starting export to: $uri")
                val persons = repository.allPersons.first()
                val messages = repository.allMessages.first()
                val signatures = repository.allSignatures.first()

                val backup = AppBackup(persons, messages, signatures)
                val json = gson.toJson(backup)

                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                }
                
                Log.i(tag, "Export successful!")
                _events.emit(BackupEvent.Success("Data exported successfully!"))
            } catch (e: Exception) {
                Log.e(tag, "Export failed: ${e.message}")
                _events.emit(BackupEvent.Error("Export failed: ${e.message}"))
            }
        }
    }

    fun importData(uri: Uri) {
        viewModelScope.launch {
            try {
                Log.d(tag, "Starting import from: $uri")
                val contentResolver = getApplication<Application>().contentResolver
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val backup = gson.fromJson(reader, AppBackup::class.java)

                    if (backup != null) {
                        repository.insertPersons(backup.persons)
                        repository.insertMessages(backup.greetingMessages)
                        repository.insertSignatures(backup.signatures)
                        
                        Log.i(tag, "Import successful!")
                        _events.emit(BackupEvent.Success("Data imported successfully!"))
                    } else {
                        throw Exception("Invalid backup file")
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Import failed: ${e.message}")
                _events.emit(BackupEvent.Error("Import failed: ${e.message}"))
            }
        }
    }
}

sealed class BackupEvent {
    data class Success(val message: String) : BackupEvent()
    data class Error(val message: String) : BackupEvent()
}
