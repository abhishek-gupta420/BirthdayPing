package com.abhi.bdaywishing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val password: String
)
