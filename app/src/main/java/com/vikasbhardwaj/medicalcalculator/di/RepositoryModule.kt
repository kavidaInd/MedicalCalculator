package com.vikasbhardwaj.medicalcalculator.di

import com.vikasbhardwaj.medicalcalculator.data.repository.DataStoreRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.data.repository.GoogleAuthRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.domain.repository.AuthRepository
import com.vikasbhardwaj.medicalcalculator.domain.repository.DataStoreRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module for providing repository bindings using Dagger Hilt.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Binds the implementation of DataStoreRepository to DataStoreRepositoryImpl.
     */
    @Binds
    @Singleton
    abstract fun bindDataStoreRepository(
        dataStoreRepositoryImpl: DataStoreRepositoryImpl
    ): DataStoreRepository

    /**
     * Binds the implementation of AuthRepository to GoogleAuthRepositoryImpl.
     */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        googleAuthRepositoryImpl: GoogleAuthRepositoryImpl
    ): AuthRepository
}