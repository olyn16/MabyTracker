package com.mabytracker.app.auth

class AuthRepository(private val userDao: UserDao) {

    // The repository passes the data to the DAO to be saved
    suspend fun registerUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    // The repository asks the DAO for data and returns it to the ViewModel
    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun getUserById(userId: String): UserEntity? {
        return userDao.getUserById(userId)
    }
}