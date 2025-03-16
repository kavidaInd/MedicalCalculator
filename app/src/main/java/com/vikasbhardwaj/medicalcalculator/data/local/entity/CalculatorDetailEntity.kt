package com.vikasbhardwaj.medicalcalculator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.vikasbhardwaj.medicalcalculator.data.local.converters.FieldConverter
import com.vikasbhardwaj.medicalcalculator.data.local.converters.InterpretationConverter
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation

@Entity(tableName = "calculator_details")
@TypeConverters(FieldConverter::class, InterpretationConverter::class)
data class CalculatorDetailEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val formula: String,
    val resultUnit: String,
    val fields: List<Field>,
    val interpretations: List<Interpretation>?
)
