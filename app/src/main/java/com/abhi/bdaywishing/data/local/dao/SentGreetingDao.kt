package com.abhi.bdaywishing.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abhi.bdaywishing.data.local.entity.SentGreeting
import kotlinx.coroutines.flow.Flow

@Dao
interface SentGreetingDao {
    @Query("SELECT * FROM sent_greetings WHERE sentDate = :date ORDER BY id DESC")
    fun getSentGreetingsByDate(date: String): Flow<List<SentGreeting>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentGreeting(sentGreeting: SentGreeting)
    
    @Query("SELECT * FROM sent_greetings ORDER BY id DESC")
    fun getAllSentGreetings(): Flow<List<SentGreeting>>
}
