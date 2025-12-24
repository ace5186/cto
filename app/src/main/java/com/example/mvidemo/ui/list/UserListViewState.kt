package com.example.mvidemo.ui.list

import com.example.mvidemo.data.models.User
import com.example.mvidemo.mvi.MviViewState

data class UserListViewState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null,
    val searchQuery: String = ""
) : MviViewState
