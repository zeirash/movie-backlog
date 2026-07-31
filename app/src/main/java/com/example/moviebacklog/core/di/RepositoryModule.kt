package com.example.moviebacklog.core.di

import com.example.moviebacklog.data.repository.AuthRepositoryImpl
import com.example.moviebacklog.data.repository.MediaRepositoryImpl
import com.example.moviebacklog.domain.repository.AuthRepository
import com.example.moviebacklog.domain.repository.MediaRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMediaRepository(impl: MediaRepositoryImpl): MediaRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
