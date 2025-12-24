package com.example.mvidemo.ui.list

import androidx.lifecycle.viewModelScope
import com.example.mvidemo.data.repository.UserRepository
import com.example.mvidemo.mvi.MviViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class UserListViewModel(
    private val repository: UserRepository = UserRepository()
) : MviViewModel<UserListIntent, UserListViewState>() {

    private val searchQueryFlow = MutableSharedFlow<String>()

    init {
        setupSearchDebounce()
    }

    override fun initialState(): UserListViewState {
        return UserListViewState()
    }

    override suspend fun handleIntent(intent: UserListIntent) {
        when (intent) {
            is UserListIntent.LoadUsers -> loadUsers()
            is UserListIntent.SearchUsers -> handleSearch(intent.query)
            is UserListIntent.UserClicked -> {
                // Navigation will be handled in the Fragment
            }
        }
    }

    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    private suspend fun loadUsers() {
        updateState { copy(isLoading = true, error = null) }

        repository.getUsers().collect { result ->
            result.fold(
                onSuccess = { users ->
                    updateState {
                        copy(
                            isLoading = false,
                            users = users,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = exception.message ?: "Unknown error occurred"
                        )
                    }
                }
            )
        }
    }

    private suspend fun handleSearch(query: String) {
        updateState { copy(searchQuery = query) }
        searchQueryFlow.emit(query)
    }

    private suspend fun performSearch(query: String) {
        updateState { copy(isLoading = true, error = null) }

        repository.searchUsers(query).collect { result ->
            result.fold(
                onSuccess = { users ->
                    updateState {
                        copy(
                            isLoading = false,
                            users = users,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = exception.message ?: "Search failed"
                        )
                    }
                }
            )
        }
    }
}
