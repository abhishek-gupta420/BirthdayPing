package com.abhi.bdaywishing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "persons")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val mobileNumber: String,
    val email: String,
    val dob: String // Format: MM-DD
)
