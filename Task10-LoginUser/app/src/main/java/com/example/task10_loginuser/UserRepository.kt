package com.example.task10_loginuser

class UserRepository(private val userDao: UserDao) {

    suspend fun buatUserDummy() {
        val existingUser = userDao.getUserByUsername("admin")
        if (existingUser == null) {
            userDao.insertUser(
                User(
                    username = "admin",
                    password = "12345"
                )
            )
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        return userDao.login(username, password) != null
    }
}
