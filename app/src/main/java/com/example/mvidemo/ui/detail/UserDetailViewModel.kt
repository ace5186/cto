package com.example.mvidemo.ui.detail

import com.example.mvidemo.data.repository.UserRepository
import com.example.mvidemo.mvi.MviViewModel

class UserDetailViewModel(
    private val repository: UserRepository = UserRepository()
) : MviViewModel<UserDetailIntent, UserDetailViewState>() {

    override fun initialState(): UserDetailViewState {
        return UserDetailViewState()
    }

    override suspend fun handleIntent(intent: UserDetailIntent) {
        when (intent) {
            is UserDetailIntent.LoadUserDetail -> loadUserDetail(intent.userId)
        }
    }

    private suspend fun loadUserDetail(userId: Int) {
        updateState { copy(isLoading = true, error = null) }

        repository.getUserById(userId).collect { result ->
            result.fold(
                onSuccess = { user ->
                    updateState {
                        copy(
                            isLoading = false,
                            user = user,
                            error = null
                        )
                    }
                },
                onFailure = { exception ->
                    updateState {
                        copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load user details"
                        )
                    }
                }
            )
        }
    }
}
