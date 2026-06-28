package com.abhi.bdaywishing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sent_greetings")
data class SentGreeting(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val firstName: String,
    val lastName: String,
    val mobileNumber: String,
    val message: String,
    val sentDate: String // Format: DD-MM-YYYY
)
