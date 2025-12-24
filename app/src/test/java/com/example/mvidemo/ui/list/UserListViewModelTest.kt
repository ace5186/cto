package com.example.mvidemo.ui.list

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
class UserListViewModelTest {

    private lateinit var repository: UserRepository
    private lateinit var viewModel: UserListViewModel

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
        viewModel = UserListViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be empty`() {
        val state = viewModel.state.value

        assertFalse(state.isLoading)
        assertTrue(state.users.isEmpty())
        assertNull(state.error)
        assertEquals("", state.searchQuery)
    }

    @Test
    fun `loadUsers should update state with success`() = runTest {
        val mockUsers = listOf(mockUser)
        coEvery { repository.getUsers() } returns flowOf(Result.success(mockUsers))

        viewModel.state.test {
            val initialState = awaitItem()
            assertTrue(initialState.users.isEmpty())

            viewModel.processIntent(UserListIntent.LoadUsers)

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertEquals(mockUsers, successState.users)
            assertNull(successState.error)
        }
    }

    @Test
    fun `loadUsers should update state with error`() = runTest {
        val errorMessage = "Network error"
        coEvery { repository.getUsers() } returns flowOf(Result.failure(Exception(errorMessage)))

        viewModel.state.test {
            val initialState = awaitItem()
            assertTrue(initialState.users.isEmpty())

            viewModel.processIntent(UserListIntent.LoadUsers)

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertTrue(errorState.users.isEmpty())
            assertEquals(errorMessage, errorState.error)
        }
    }

    @Test
    fun `searchUsers should update search query`() = runTest {
        val query = "Test"
        val mockUsers = listOf(mockUser)
        coEvery { repository.searchUsers(query) } returns flowOf(Result.success(mockUsers))

        viewModel.state.test {
            skipItems(1)

            viewModel.processIntent(UserListIntent.SearchUsers(query))

            val searchState = awaitItem()
            assertEquals(query, searchState.searchQuery)

            skipItems(1)

            val resultState = awaitItem()
            assertEquals(mockUsers, resultState.users)
        }
    }

    @Test
    fun `searchUsers should handle empty results`() = runTest {
        val query = "NonExistent"
        coEvery { repository.searchUsers(query) } returns flowOf(Result.success(emptyList()))

        viewModel.state.test {
            skipItems(1)

            viewModel.processIntent(UserListIntent.SearchUsers(query))

            val searchState = awaitItem()
            assertEquals(query, searchState.searchQuery)

            skipItems(1)

            val resultState = awaitItem()
            assertTrue(resultState.users.isEmpty())
            assertNull(resultState.error)
        }
    }
}
