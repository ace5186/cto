package com.example.mvidemo.ui.detail

import com.example.mvidemo.mvi.MviIntent

sealed class UserDetailIntent : MviIntent {
    data class LoadUserDetail(val userId: Int) : UserDetailIntent()
}
