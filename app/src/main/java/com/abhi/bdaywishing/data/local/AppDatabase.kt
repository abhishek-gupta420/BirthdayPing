package com.abhi.bdaywishing.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.abhi.bdaywishing.data.local.dao.*
import com.abhi.bdaywishing.data.local.entity.*

@Database(
    entities = [Person::class, GreetingMessage::class, Signature::class, AppUser::class, SentGreeting::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao
    abstract fun greetingMessageDao(): GreetingMessageDao
    abstract fun signatureDao(): SignatureDao
    abstract fun appUserDao(): AppUserDao
    abstract fun sentGreetingDao(): SentGreetingDao
}
