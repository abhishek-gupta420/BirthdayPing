package com.abhi.bdaywishing.data.local.dao

import androidx.room.*
import com.abhi.bdaywishing.data.local.entity.AppUser

@Dao
interface AppUserDao {
    @Query("SELECT * FROM app_users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): AppUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AppUser)

    @Query("SELECT COUNT(*) FROM app_users")
    suspend fun getUserCount(): Int
}
