package com.example.mvidemo.ui.detail

import com.example.mvidemo.data.models.User
import com.example.mvidemo.mvi.MviViewState

data class UserDetailViewState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null
) : MviViewState
