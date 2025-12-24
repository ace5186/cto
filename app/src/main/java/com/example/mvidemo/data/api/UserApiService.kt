package com.example.mvidemo.data.api

import com.example.mvidemo.data.models.User
import kotlinx.coroutines.delay

class UserApiService {

    private val mockUsers = listOf(
        User(
            id = 1,
            name = "Alice Johnson",
            email = "alice.johnson@example.com",
            avatar = "👩‍💼",
            phone = "+1 (555) 123-4567",
            company = "Tech Corp",
            address = "123 Main St, New York, NY"
        ),
        User(
            id = 2,
            name = "Bob Smith",
            email = "bob.smith@example.com",
            avatar = "👨‍💻",
            phone = "+1 (555) 234-5678",
            company = "Dev Solutions",
            address = "456 Oak Ave, San Francisco, CA"
        ),
        User(
            id = 3,
            name = "Carol White",
            email = "carol.white@example.com",
            avatar = "👩‍🔬",
            phone = "+1 (555) 345-6789",
            company = "Science Labs",
            address = "789 Pine Rd, Boston, MA"
        ),
        User(
            id = 4,
            name = "David Brown",
            email = "david.brown@example.com",
            avatar = "👨‍🎨",
            phone = "+1 (555) 456-7890",
            company = "Creative Agency",
            address = "321 Elm St, Austin, TX"
        ),
        User(
            id = 5,
            name = "Emma Davis",
            email = "emma.davis@example.com",
            avatar = "👩‍🏫",
            phone = "+1 (555) 567-8901",
            company = "Education Inc",
            address = "654 Maple Dr, Seattle, WA"
        ),
        User(
            id = 6,
            name = "Frank Miller",
            email = "frank.miller@example.com",
            avatar = "👨‍⚕️",
            phone = "+1 (555) 678-9012",
            company = "Health Systems",
            address = "987 Cedar Ln, Chicago, IL"
        ),
        User(
            id = 7,
            name = "Grace Lee",
            email = "grace.lee@example.com",
            avatar = "👩‍⚖️",
            phone = "+1 (555) 789-0123",
            company = "Legal Services",
            address = "147 Birch Ct, Miami, FL"
        ),
        User(
            id = 8,
            name = "Henry Wilson",
            email = "henry.wilson@example.com",
            avatar = "👨‍🍳",
            phone = "+1 (555) 890-1234",
            company = "Restaurant Group",
            address = "258 Spruce Way, Denver, CO"
        )
    )

    suspend fun getUsers(): Result<List<User>> {
        return try {
            delay(1000)
            Result.success(mockUsers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserById(userId: Int): Result<User> {
        return try {
            delay(500)
            val user = mockUsers.find { it.id == userId }
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchUsers(query: String): Result<List<User>> {
        return try {
            delay(300)
            val filteredUsers = mockUsers.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.email.contains(query, ignoreCase = true) ||
                        it.company.contains(query, ignoreCase = true)
            }
            Result.success(filteredUsers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
