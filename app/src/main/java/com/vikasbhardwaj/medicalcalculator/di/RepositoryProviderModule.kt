package com.vikasbhardwaj.medicalcalculator.di

import android.content.Context
import com.squareup.moshi.Moshi
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.remote.MedicalCalculatorApi
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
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
