package com.example.mvidemo.ui.list

import com.example.mvidemo.mvi.MviIntent

sealed class UserListIntent : MviIntent {
    object LoadUsers : UserListIntent()
    data class SearchUsers(val query: String) : UserListIntent()
    data class UserClicked(val userId: Int) : UserListIntent()
}
