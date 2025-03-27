package com.vikasbhardwaj.medicalcalculator.data.local.mapper

import com.vikasbhardwaj.medicalcalculator.data.local.entity.CategoryEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorDetailEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail

class Mapper {
    fun CategoryEntity.toDto() = Category(id, name, slug)

    fun CalculatorDetailEntity.toDto() = CalculatorDetail(
        id, title, description, formula, resultUnit, fields, interpretations
    )

    fun Calculator.toCalculatorEntity(): CalculatorEntity {
        return CalculatorEntity(
            id = this.id,
            name = this.name,  // Keep `name` consistent
            description = this.description,
            categoryId = this.categoryId ?: "" // Ensure null safety
        )
    }

    fun CalculatorEntity.toDto(): Calculator {
        return Calculator(
            id = this.id,
            name = this.name, // Use `name` from entity
            description = this.description,
            categoryId = this.categoryId
        )
    }

}