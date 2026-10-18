package com.mabytracker.app.profile

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

// The ForeignKey ensures a baby cannot exist in the database without a valid mother attached to it.
@Entity(
    tableName = "baby_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["motherId"],
            onDelete = ForeignKey.CASCADE // If the mother deletes her account, her baby profiles are deleted too.
        )
    ]
)
data class BabyEntity(
    @PrimaryKey
    val babyId: String,
    val motherId: String, // Links back to the UserEntity
    val name: String,
    val dateOfBirth: Long?,
    val gender: String?,
    val bloodType: String?
)