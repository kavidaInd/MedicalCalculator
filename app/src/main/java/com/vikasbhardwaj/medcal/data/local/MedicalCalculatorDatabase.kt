package com.vikasbhardwaj.medcal.data.local

import androidx.room.*
import androidx.room.RoomDatabase
import com.vikasbhardwaj.medcal.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medcal.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medcal.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medcal.data.local.dao.CategoryDao
import com.vikasbhardwaj.medcal.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medcal.data.local.entity.*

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

public abstract class MedicalCalculatorDatabase : RoomDatabase() {
    public abstract fun calculatorDao(): CalculatorDao
    public abstract fun categoryDao(): CategoryDao
    public abstract fun calculatorDetailDao(): CalculatorDetailsDao
    public abstract fun lastUpdateDao(): LastUpdateDao
    public abstract fun bookmarkDao(): BookmarkDao
}
