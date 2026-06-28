package com.abhi.bdaywishing.data.local.dao

import androidx.room.*
import com.abhi.bdaywishing.data.local.entity.Signature
import kotlinx.coroutines.flow.Flow

@Dao
interface SignatureDao {
    @Query("SELECT * FROM signatures")
    fun getAllSignatures(): Flow<List<Signature>>

    @Query("SELECT * FROM signatures WHERE id = :id")
    suspend fun getSignatureById(id: Int): Signature?

    @Query("SELECT * FROM signatures WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultSignature(): Signature?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignature(signature: Signature)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignatures(signatures: List<Signature>)

    @Update
    suspend fun updateSignature(signature: Signature)

    @Delete
    suspend fun deleteSignature(signature: Signature)

    @Transaction
    suspend fun setDefaultSignature(signatureId: Int) {
        resetDefaultSignatures()
        markAsDefault(signatureId)
    }

    @Query("UPDATE signatures SET isDefault = 0")
    suspend fun resetDefaultSignatures()

    @Query("UPDATE signatures SET isDefault = 1 WHERE id = :signatureId")
    suspend fun markAsDefault(signatureId: Int)
}
