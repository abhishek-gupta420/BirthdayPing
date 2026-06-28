package com.abhi.bdaywishing.data.repository

import android.util.Log
import com.abhi.bdaywishing.data.local.dao.*
import com.abhi.bdaywishing.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    private val personDao: PersonDao,
    private val greetingMessageDao: GreetingMessageDao,
    private val signatureDao: SignatureDao,
    private val appUserDao: AppUserDao,
    private val sentGreetingDao: SentGreetingDao
) {
    private val tag = "AppRepository"

    // Persons
    val allPersons: Flow<List<Person>> = personDao.getAllPersons()
    val personCount: Flow<Int> = personDao.getPersonCount()

    suspend fun getPersonById(id: Int): Person? {
        Log.d(tag, "Fetching person by ID: $id")
        return personDao.getPersonById(id)
    }
    
    suspend fun getPersonsByBirthday(dayMonth: String): List<Person> {
        Log.d(tag, "Querying birthdays for: $dayMonth")
        val results = personDao.getPersonsByBirthday(dayMonth)
        return results
    }
    
    suspend fun insertPerson(person: Person) {
        Log.d(tag, "Inserting person: ${person.firstName}")
        personDao.insertPerson(person)
    }

    suspend fun insertPersons(persons: List<Person>) {
        personDao.insertPersons(persons)
    }
    
    suspend fun updatePerson(person: Person) {
        personDao.updatePerson(person)
    }
    
    suspend fun deletePerson(person: Person) {
        personDao.deletePerson(person)
    }

    // Greeting Messages
    val allMessages: Flow<List<GreetingMessage>> = greetingMessageDao.getAllMessages()
    
    suspend fun getMessageById(id: Int): GreetingMessage? = greetingMessageDao.getMessageById(id)
    suspend fun getDefaultMessage(): GreetingMessage? = greetingMessageDao.getDefaultMessage()
    
    suspend fun insertMessage(message: GreetingMessage) {
        greetingMessageDao.insertMessage(message)
    }

    suspend fun insertMessages(messages: List<GreetingMessage>) {
        greetingMessageDao.insertMessages(messages)
    }
    
    suspend fun updateMessage(message: GreetingMessage) {
        greetingMessageDao.updateMessage(message)
    }
    
    suspend fun deleteMessage(message: GreetingMessage) {
        greetingMessageDao.deleteMessage(message)
    }
    
    suspend fun setDefaultMessage(id: Int) {
        greetingMessageDao.setDefaultMessage(id)
    }

    // Signatures
    val allSignatures: Flow<List<Signature>> = signatureDao.getAllSignatures()
    
    suspend fun getSignatureById(id: Int): Signature? = signatureDao.getSignatureById(id)
    suspend fun getDefaultSignature(): Signature? = signatureDao.getDefaultSignature()
    
    suspend fun insertSignature(signature: Signature) {
        signatureDao.insertSignature(signature)
    }

    suspend fun insertSignatures(signatures: List<Signature>) {
        signatureDao.insertSignatures(signatures)
    }
    
    suspend fun updateSignature(signature: Signature) {
        signatureDao.updateSignature(signature)
    }
    
    suspend fun deleteSignature(signature: Signature) {
        signatureDao.deleteSignature(signature)
    }
    
    suspend fun setDefaultSignature(id: Int) {
        signatureDao.setDefaultSignature(id)
    }

    // App User
    suspend fun getUserByUsername(username: String): AppUser? = appUserDao.getUserByUsername(username)
    suspend fun insertUser(user: AppUser) = appUserDao.insertUser(user)
    suspend fun getUserCount(): Int = appUserDao.getUserCount()

    // Sent Greetings
    fun getSentGreetingsByDate(date: String): Flow<List<SentGreeting>> = sentGreetingDao.getSentGreetingsByDate(date)
    fun getAllSentGreetings(): Flow<List<SentGreeting>> = sentGreetingDao.getAllSentGreetings()
    
    suspend fun insertSentGreeting(sentGreeting: SentGreeting) {
        Log.d(tag, "Recording sent greeting for ${sentGreeting.firstName}")
        sentGreetingDao.insertSentGreeting(sentGreeting)
    }
}
