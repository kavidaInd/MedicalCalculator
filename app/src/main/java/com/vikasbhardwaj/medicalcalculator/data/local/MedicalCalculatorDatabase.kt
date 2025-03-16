package com.vikasbhardwaj.medicalcalculator.data.local

import androidx.room.*
import androidx.room.RoomDatabase
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*

@Database(
    entities = [
        CalculatorCategoryEntity::class,
        CalculatorEntity::class,
        CalculatorDetailEntity::class,
        LastUpdateEntity::class,
        BookmarkEntity::class
               ],
    version = 3,
    exportSchema = false
)

abstract class MedicalCalculatorDatabase : RoomDatabase() {
    abstract fun calculatorDao(): CalculatorDao
    abstract fun categoryDao(): CategoryDao
    abstract fun lastUpdateDao(): LastUpdateDao
    abstract fun bookmarkDao(): BookmarkDao
}
