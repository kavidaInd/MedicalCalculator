package com.vikasbhardwaj.medcal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.vikasbhardwaj.medcal.data.local.converters.FieldConverter
import com.vikasbhardwaj.medcal.data.local.converters.InterpretationConverter
import com.vikasbhardwaj.medcal.data.remote.dto.Field
import com.vikasbhardwaj.medcal.data.remote.dto.Interpretation

@Entity(tableName = "calculator_details")
@TypeConverters(FieldConverter::class, InterpretationConverter::class)
public data class CalculatorDetailEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val formula: String,
    val resultUnit: String,
    val fields: List<Field>,
    val interpretations: List<Interpretation>?
)
