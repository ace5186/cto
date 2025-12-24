package com.example.mvidemo.data.repository

import com.example.mvidemo.data.api.UserApiService
import com.example.mvidemo.data.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepository(
    private val apiService: UserApiService = UserApiService()
) {

    fun getUsers(): Flow<Result<List<User>>> = flow {
        emit(apiService.getUsers())
    }

    fun getUserById(userId: Int): Flow<Result<User>> = flow {
        emit(apiService.getUserById(userId))
    }

    fun searchUsers(query: String): Flow<Result<List<User>>> = flow {
        if (query.isBlank()) {
            emit(apiService.getUsers())
        } else {
            emit(apiService.searchUsers(query))
        }
    }
}
