package com.example.notious.data.repository

import com.google.firebase.auth.FirebaseUser
import com.example.notious.data.model.AdminUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: FirebaseUser?
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>
    suspend fun getUserRole(): String
    fun getAllUsers(): Flow<List<AdminUser>>
    suspend fun updateUserRole(uid: String, newRole: String): Result<Unit>
    suspend fun deleteUser(uid: String): Result<Unit>
    fun logout()
}