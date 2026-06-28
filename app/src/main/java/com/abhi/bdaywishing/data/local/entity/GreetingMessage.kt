package com.abhi.bdaywishing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "greeting_messages")
data class GreetingMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val messageBody: String,
    val isDefault: Boolean = false
)
