package com.vikasbhardwaj.medicalcalculator.di

import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.remote.MedicalCalculatorApi
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryProviderModule {

    @Provides
    @Singleton
    fun provideMedicalCalculatorRepository(
        api: MedicalCalculatorApi,
        calculatorDao: CalculatorDao,
        categoryDao: CategoryDao,
        lastUpdateDao: LastUpdateDao,
        calculatorDetailsDao: CalculatorDetailsDao
        ): MedicalCalculatorRepositoryImpl {
        return MedicalCalculatorRepositoryImpl(api, calculatorDao, categoryDao, lastUpdateDao, calculatorDetailsDao)
    }
}
