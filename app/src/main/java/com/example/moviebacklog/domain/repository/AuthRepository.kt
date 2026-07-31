package com.example.moviebacklog.domain.repository

import com.example.moviebacklog.domain.model.AppUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<AppUser?>
    fun getCurrentUser(): AppUser?
    suspend fun signInAnonymously(): Result<AppUser>
    suspend fun signIn(email: String, password: String): Result<AppUser>
    suspend fun signUp(email: String, password: String): Result<AppUser>
    suspend fun signOut()
}
