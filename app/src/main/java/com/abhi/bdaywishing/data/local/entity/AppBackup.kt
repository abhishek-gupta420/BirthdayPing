package com.abhi.bdaywishing.data.local.entity

data class AppBackup(
    val persons: List<Person>,
    val greetingMessages: List<GreetingMessage>,
    val signatures: List<Signature>
)
