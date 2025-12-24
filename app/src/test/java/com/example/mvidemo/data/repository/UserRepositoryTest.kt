package com.example.mvidemo.data.repository

import com.example.mvidemo.data.api.UserApiService
import com.example.mvidemo.data.models.User
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserRepositoryTest {

    private lateinit var apiService: UserApiService
    private lateinit var repository: UserRepository

    private val mockUser = User(
        id = 1,
        name = "Test User",
        email = "test@example.com",
        avatar = "👤",
        phone = "+1234567890",
        company = "Test Company",
        address = "Test Address"
    )

    @Before
    fun setup() {
        apiService = mockk()
        repository = UserRepository(apiService)
    }

    @Test
    fun `getUsers should return success result`() = runTest {
        val mockUsers = listOf(mockUser)
        coEvery { apiService.getUsers() } returns Result.success(mockUsers)

        val result = repository.getUsers().first()

        assertTrue(result.isSuccess)
        assertEquals(mockUsers, result.getOrNull())
        coVerify { apiService.getUsers() }
    }

    @Test
    fun `getUsers should return failure result on error`() = runTest {
        val exception = Exception("Network error")
        coEvery { apiService.getUsers() } returns Result.failure(exception)

        val result = repository.getUsers().first()

        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    @Test
    fun `getUserById should return success result`() = runTest {
        coEvery { apiService.getUserById(1) } returns Result.success(mockUser)

        val result = repository.getUserById(1).first()

        assertTrue(result.isSuccess)
        assertEquals(mockUser, result.getOrNull())
        coVerify { apiService.getUserById(1) }
    }

    @Test
    fun `getUserById should return failure result when user not found`() = runTest {
        val exception = Exception("User not found")
        coEvery { apiService.getUserById(999) } returns Result.failure(exception)

        val result = repository.getUserById(999).first()

        assertTrue(result.isFailure)
        assertEquals(exception.message, result.exceptionOrNull()?.message)
    }

    @Test
    fun `searchUsers should return filtered results`() = runTest {
        val mockUsers = listOf(mockUser)
        coEvery { apiService.searchUsers("Test") } returns Result.success(mockUsers)

        val result = repository.searchUsers("Test").first()

        assertTrue(result.isSuccess)
        assertEquals(mockUsers, result.getOrNull())
        coVerify { apiService.searchUsers("Test") }
    }

    @Test
    fun `searchUsers with blank query should return all users`() = runTest {
        val mockUsers = listOf(mockUser)
        coEvery { apiService.getUsers() } returns Result.success(mockUsers)

        val result = repository.searchUsers("").first()

        assertTrue(result.isSuccess)
        assertEquals(mockUsers, result.getOrNull())
        coVerify { apiService.getUsers() }
    }
}
