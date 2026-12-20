package com.atpro.passhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "password_table")
data class PasswordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val siteName: String,
    val username: String,
    val encryptedPassword: String,
    val note: String
)