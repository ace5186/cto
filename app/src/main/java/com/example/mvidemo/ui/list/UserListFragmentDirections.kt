package com.example.mvidemo.ui.list

import androidx.navigation.NavDirections
import com.example.mvidemo.R

object UserListFragmentDirections {
    fun actionUserListToUserDetail(userId: Int): NavDirections {
        return ActionUserListToUserDetail(userId)
    }

    private class ActionUserListToUserDetail(private val userId: Int) : NavDirections {
        override val actionId: Int = R.id.action_user_list_to_user_detail
        override val arguments: android.os.Bundle
            get() = android.os.Bundle().apply {
                putInt("userId", userId)
            }
    }
}
