package com.example.mvidemo.ui.detail

import android.os.Bundle
import androidx.navigation.NavArgs

data class UserDetailFragmentArgs(val userId: Int) : NavArgs {
    companion object {
        @JvmStatic
        fun fromBundle(bundle: Bundle): UserDetailFragmentArgs {
            val userId = bundle.getInt("userId")
            return UserDetailFragmentArgs(userId)
        }
    }

    fun toBundle(): Bundle {
        return Bundle().apply {
            putInt("userId", userId)
        }
    }
}
