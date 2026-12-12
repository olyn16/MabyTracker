package com.mabytracker.app.profile

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "baby_profiles")
data class BabyEntity(
    @PrimaryKey
    val babyId: String,
    val motherId: String,
    val name: String,
    val dateOfBirth: Long?,
    val gender: String?,
    val bloodType: String?,
    val birthWeightKg: Float? = null,
    val birthLengthCm: Float? = null,
    val birthHeadCircumferenceCm: Float? = null,
    val profileImageUri: String? = null
)
