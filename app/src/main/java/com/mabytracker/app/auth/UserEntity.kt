package com.mabytracker.app.auth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_information")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val phoneNumber: String?,
    val dateOfBirth: Long?,
    val pregnancyStartDate: Long?,

    val expectedDueDate: Long? = null,
    val babyProfile: String?,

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
