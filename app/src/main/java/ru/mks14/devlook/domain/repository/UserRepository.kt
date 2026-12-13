package ru.mks14.devlook.domain.repository

import ru.mks14.devlook.domain.model.User

interface UserRepository {
    suspend fun getMe(): User
}