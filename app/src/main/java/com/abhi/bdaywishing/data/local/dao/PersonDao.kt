package com.abhi.bdaywishing.data.local.dao

import androidx.room.*
import com.abhi.bdaywishing.data.local.entity.Person
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM persons")
    fun getAllPersons(): Flow<List<Person>>

    @Query("SELECT * FROM persons WHERE id = :id")
    suspend fun getPersonById(id: Int): Person?

    @Query("SELECT * FROM persons WHERE substr(dob, 1, 5) = :dayMonth")
    suspend fun getPersonsByBirthday(dayMonth: String): List<Person>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: Person)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersons(persons: List<Person>)

    @Update
    suspend fun updatePerson(person: Person)

    @Delete
    suspend fun deletePerson(person: Person)

    @Query("SELECT COUNT(*) FROM persons")
    fun getPersonCount(): Flow<Int>
}
