package com.abhi.bdaywishing.di

import android.content.Context
import androidx.room.Room
import com.abhi.bdaywishing.data.local.AppDatabase
import com.abhi.bdaywishing.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "birthday_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun providePersonDao(database: AppDatabase): PersonDao = database.personDao()

    @Provides
    fun provideGreetingMessageDao(database: AppDatabase): GreetingMessageDao = database.greetingMessageDao()

    @Provides
    fun provideSignatureDao(database: AppDatabase): SignatureDao = database.signatureDao()

    @Provides
    fun provideAppUserDao(database: AppDatabase): AppUserDao = database.appUserDao()

    @Provides
    fun provideSentGreetingDao(database: AppDatabase): SentGreetingDao = database.sentGreetingDao()
}
