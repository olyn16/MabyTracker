package com.mabytracker.app.auth

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM user_information WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("UPDATE user_information SET passwordHash = :newPassword WHERE userId = :userId")
    suspend fun updatePassword(userId: String, newPassword: String)

    @Query("SELECT * FROM user_information WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM user_information WHERE userId = :userId LIMIT 1")
    fun getUserByIdFlow(userId: String): kotlinx.coroutines.flow.Flow<UserEntity?>

    @Query("DELETE FROM user_information WHERE userId = :userId")
    suspend fun deleteUser(userId: String)
}