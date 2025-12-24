package com.example.mvidemo.ui.detail

import app.cash.turbine.test
import com.example.mvidemo.data.models.User
import com.example.mvidemo.data.repository.UserRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserDetailViewModelTest {

    private lateinit var repository: UserRepository
    private lateinit var viewModel: UserDetailViewModel

    private val testDispatcher = UnconfinedTestDispatcher()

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
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = UserDetailViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be empty`() {
        val state = viewModel.state.value

        assertFalse(state.isLoading)
        assertNull(state.user)
        assertNull(state.error)
    }

    @Test
    fun `loadUserDetail should update state with success`() = runTest {
        coEvery { repository.getUserById(1) } returns flowOf(Result.success(mockUser))

        viewModel.state.test {
            val initialState = awaitItem()
            assertNull(initialState.user)

            viewModel.processIntent(UserDetailIntent.LoadUserDetail(1))

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertEquals(mockUser, successState.user)
            assertNull(successState.error)
        }
    }

    @Test
    fun `loadUserDetail should update state with error`() = runTest {
        val errorMessage = "User not found"
        coEvery { repository.getUserById(999) } returns flowOf(Result.failure(Exception(errorMessage)))

        viewModel.state.test {
            val initialState = awaitItem()
            assertNull(initialState.user)

            viewModel.processIntent(UserDetailIntent.LoadUserDetail(999))

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertNull(errorState.user)
            assertEquals(errorMessage, errorState.error)
        }
    }

    @Test
    fun `loadUserDetail should handle different user ids`() = runTest {
        val user2 = mockUser.copy(id = 2, name = "Another User")
        coEvery { repository.getUserById(2) } returns flowOf(Result.success(user2))

        viewModel.state.test {
            skipItems(1)

            viewModel.processIntent(UserDetailIntent.LoadUserDetail(2))

            skipItems(1)

            val successState = awaitItem()
            assertEquals(user2, successState.user)
            assertEquals(2, successState.user?.id)
            assertEquals("Another User", successState.user?.name)
        }
    }
}
