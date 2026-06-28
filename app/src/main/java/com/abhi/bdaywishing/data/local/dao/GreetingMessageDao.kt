package com.abhi.bdaywishing.data.local.dao

import androidx.room.*
import com.abhi.bdaywishing.data.local.entity.GreetingMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface GreetingMessageDao {
    @Query("SELECT * FROM greeting_messages")
    fun getAllMessages(): Flow<List<GreetingMessage>>

    @Query("SELECT * FROM greeting_messages WHERE id = :id")
    suspend fun getMessageById(id: Int): GreetingMessage?

    @Query("SELECT * FROM greeting_messages WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultMessage(): GreetingMessage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: GreetingMessage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<GreetingMessage>)

    @Update
    suspend fun updateMessage(message: GreetingMessage)

    @Delete
    suspend fun deleteMessage(message: GreetingMessage)

    @Transaction
    suspend fun setDefaultMessage(messageId: Int) {
        resetDefaultMessages()
        markAsDefault(messageId)
    }

    @Query("UPDATE greeting_messages SET isDefault = 0")
    suspend fun resetDefaultMessages()

    @Query("UPDATE greeting_messages SET isDefault = 1 WHERE id = :messageId")
    suspend fun markAsDefault(messageId: Int)
}
