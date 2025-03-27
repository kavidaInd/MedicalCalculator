package com.vikasbhardwaj.medicalcalculator.data.local

import androidx.room.*
import androidx.room.RoomDatabase
import com.vikasbhardwaj.medicalcalculator.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*

@Database(
    entities = [
        CategoryEntity::class,
        CalculatorEntity::class,
        CalculatorDetailEntity::class,
        LastUpdateEntity::class,
        BookmarkEntity::class
               ],
    version = 1,
    exportSchema = false
)

abstract class MedicalCalculatorDatabase : RoomDatabase() {
    abstract fun calculatorDao(): CalculatorDao
    abstract fun categoryDao(): CategoryDao
    abstract fun calculatorDetailDao(): CalculatorDetailsDao
    abstract fun lastUpdateDao(): LastUpdateDao
    abstract fun bookmarkDao(): BookmarkDao
}
