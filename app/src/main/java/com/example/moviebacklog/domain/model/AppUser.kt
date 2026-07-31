package com.example.moviebacklog.domain.model

data class AppUser(
    val id: String,
    val email: String?,
    val isAnonymous: Boolean = false
)
