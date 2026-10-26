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
    val dateOfBirth: Long?,
    val pregnancyStartDate: Long?,

    // Fixed: Made nullable so new registrations don't crash before setting a date
    val expectedDueDate: Long? = null,
    val babyProfile: String?,

    // Added Buku Pink (Rekod Kesihatan Ibu) fields
    val bloodType: String? = null,
    val icNumber: String? = null,
    val lnmp: Long? = null,
    val pregnancyCount: String? = null,
    val previousBirth: String? = null,
    val heightCm: Float? = null,
    val allergies: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val profileImageUri: String? = null
)
