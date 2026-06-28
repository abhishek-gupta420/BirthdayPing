package com.abhi.bdaywishing.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "signatures")
data class Signature(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val signatureText: String,
    val isDefault: Boolean = false
)
