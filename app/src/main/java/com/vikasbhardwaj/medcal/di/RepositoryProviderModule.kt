package com.vikasbhardwaj.medcal.di

import android.content.Context
import com.squareup.moshi.Moshi
import com.vikasbhardwaj.medcal.data.repository.MedicalCalculatorRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryProviderModule {

    @Provides
    @Singleton
    fun provideMedicalCalculatorRepository(
        @ApplicationContext context: Context,
        moshi: Moshi
        ): MedicalCalculatorRepositoryImpl {
        return MedicalCalculatorRepositoryImpl(
            context,
            moshi
        )
    }
}
