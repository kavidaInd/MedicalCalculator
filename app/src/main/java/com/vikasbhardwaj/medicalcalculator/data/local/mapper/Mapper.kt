package com.vikasbhardwaj.medicalcalculator.data.local.mapper

import com.vikasbhardwaj.medicalcalculator.data.local.entity.CategoryEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorDetailEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail

class Mapper {
    fun CategoryEntity.toDto() = Category(id, name, slug)

    fun CalculatorEntity.toDto() = Calculator(id, name, description)

    fun CalculatorDetailEntity.toDto() = CalculatorDetail(
        id, title, description, formula, resultUnit, fields, interpretations
    )

}