package com.mabytracker.app.auth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_information")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String, // Note: Always store hashed passwords, never plain text!
    val phoneNumber: String?,
    val dateOfBirth: Long?, // Room handles dates best as Unix timestamps (Long)
    val pregnancyStartDate: Long?,
    val expectedDueDate: Long,
    val babyProfile: String?
)