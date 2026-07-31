package com.example.moviebacklog.data.repository

import com.example.moviebacklog.data.supabase.SupabaseAuthSource
import com.example.moviebacklog.domain.model.AppUser
import com.example.moviebacklog.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authSource: SupabaseAuthSource
) : AuthRepository {

    override val currentUser: Flow<AppUser?> = authSource.currentUserFlow

    override fun getCurrentUser(): AppUser? = authSource.getCurrentUser()

    override suspend fun signInAnonymously(): Result<AppUser> =
        runCatching { authSource.signInAnonymously() }

    override suspend fun signIn(email: String, password: String): Result<AppUser> =
        runCatching { authSource.signIn(email, password) }

    override suspend fun signUp(email: String, password: String): Result<AppUser> =
        runCatching { authSource.signUp(email, password) }

    override suspend fun signOut() = authSource.signOut()
}
