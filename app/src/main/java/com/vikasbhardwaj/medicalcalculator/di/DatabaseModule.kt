package com.vikasbhardwaj.medicalcalculator.di

import android.content.Context
import androidx.room.Room
import com.vikasbhardwaj.medicalcalculator.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.local.MedicalCalculatorDatabase
import com.vikasbhardwaj.medicalcalculator.data.local.converters.FieldConverter
import com.vikasbhardwaj.medicalcalculator.data.local.converters.InterpretationConverter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides the Room database instance.
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        fieldConverter: FieldConverter,
        interpretationConverter: InterpretationConverter
    ): MedicalCalculatorDatabase {
        return Room.databaseBuilder(
            context,
            MedicalCalculatorDatabase::class.java,
            "medical_calculator_db"
        )
            .fallbackToDestructiveMigration() // Clears data but prevents crashes
            .addTypeConverter(fieldConverter)
            .addTypeConverter(interpretationConverter)
            .build()
    }

    /**
     * Provides the custom FieldConverter for Room.
     */
    @Provides
    @Singleton
    fun provideFieldConverter(): FieldConverter = FieldConverter()

    /**
     * Provides the custom InterpretationConverter for Room.
     */
    @Provides
    @Singleton
    fun provideInterpretationConverter(): InterpretationConverter = InterpretationConverter()

    /**
     * Provides the CalculatorDao for accessing calculator-related data.
     */
    @Provides
    fun provideCalculatorDao(database: MedicalCalculatorDatabase): CalculatorDao {
        return database.calculatorDao()
    }

    /**
     * Provides the CategoryDao for accessing category-related data.
     */
    @Provides
    fun provideCategoryDao(database: MedicalCalculatorDatabase): CategoryDao {
        return database.categoryDao()
    }

    /**
     * Provides the LastUpdateDao for tracking last update timestamps.
     */
    @Provides
    fun provideLastUpdateDao(database: MedicalCalculatorDatabase): LastUpdateDao {
        return database.lastUpdateDao()
    }

    /**
     * Provides the BookmarkDao for managing bookmarks.
     */
    @Provides
    fun provideBookmarkDao(database: MedicalCalculatorDatabase): BookmarkDao {
        return database.bookmarkDao()
    }

    /**
     * Provides the CalculatorDetailsDao for accessing calculator detail data.
     */
    @Provides
    fun provideCalculatorDetailsDao(database: MedicalCalculatorDatabase): CalculatorDetailsDao {
        return database.calculatorDetailDao()
    }
}