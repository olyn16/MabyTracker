package com.mabytracker.app.profile

import com.mabytracker.app.auth.UserDao
import com.mabytracker.app.auth.UserEntity
import kotlinx.coroutines.flow.Flow

class ProfileRepository(
    private val userDao: UserDao,
    private val babyDao: BabyDao
) {
    suspend fun getMother(userId: String): UserEntity? {
        return userDao.getUserById(userId)
    }

    fun getMotherFlow(userId: String): Flow<UserEntity?> {
        return userDao.getUserByIdFlow(userId)
    }

    suspend fun updateMother(user: UserEntity) {
        userDao.insertUser(user)
    }

    fun getBabies(motherId: String): Flow<List<BabyEntity>> {
        return babyDao.getBabiesForMother(motherId)
    }

    suspend fun addBaby(baby: BabyEntity) {
        babyDao.insertBaby(baby)
    }

    suspend fun deleteBaby(babyId: String) {
        babyDao.deleteBaby(babyId)
    }
}