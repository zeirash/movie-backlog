package com.example.moviebacklog.data.supabase

import com.example.moviebacklog.domain.model.AppUser
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseAuthSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    val currentUserFlow: Flow<AppUser?> = supabase.auth.sessionStatus
        .map { status ->
            when (status) {
                is SessionStatus.Authenticated -> {
                    val user = status.session.user ?: return@map null
                    AppUser(
                        id = user.id,
                        email = user.email,
                        isAnonymous = user.email == null
                    )
                }
                else -> null
            }
        }

    fun getCurrentUser(): AppUser? {
        val user = supabase.auth.currentUserOrNull() ?: return null
        return AppUser(id = user.id, email = user.email, isAnonymous = user.email == null)
    }

    suspend fun signInAnonymously(): AppUser {
        supabase.auth.signInAnonymously()
        val user = supabase.auth.currentUserOrNull() ?: error("Anonymous sign-in succeeded but user is null")
        return AppUser(id = user.id, email = user.email, isAnonymous = true)
    }

    suspend fun signIn(email: String, password: String): AppUser {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        val user = supabase.auth.currentUserOrNull() ?: error("Sign-in succeeded but user is null")
        return AppUser(id = user.id, email = user.email, isAnonymous = false)
    }

    suspend fun signUp(email: String, password: String): AppUser {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        // If email confirmation is enabled, no session is created yet — sign in immediately after.
        val user = supabase.auth.currentUserOrNull() ?: run {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            supabase.auth.currentUserOrNull() ?: error("Sign-up succeeded but user is null")
        }
        return AppUser(id = user.id, email = user.email, isAnonymous = false)
    }

    suspend fun signOut() = supabase.auth.signOut()
}
