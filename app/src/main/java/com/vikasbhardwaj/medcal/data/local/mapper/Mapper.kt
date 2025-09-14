package com.vikasbhardwaj.medcal.data.local.mapper

import com.vikasbhardwaj.medcal.data.local.entity.CategoryEntity
import com.vikasbhardwaj.medcal.data.local.entity.CalculatorDetailEntity
import com.vikasbhardwaj.medcal.data.local.entity.CalculatorEntity
import com.vikasbhardwaj.medcal.data.remote.dto.Calculator
import com.vikasbhardwaj.medcal.data.remote.dto.Category
import com.vikasbhardwaj.medcal.data.remote.dto.CalculatorDetail

public class Mapper {
    public fun CategoryEntity.toDto() = Category(id, name, slug)

    public fun CalculatorDetailEntity.toDto() = CalculatorDetail(
        id, title, description, formula, resultUnit, fields, interpretations
    )

    public fun Calculator.toCalculatorEntity(): CalculatorEntity {
        return CalculatorEntity(
            id = this.id,
            name = this.name,  // Keep `name` consistent
            description = this.description,
            categoryId = this.categoryId ?: "" // Ensure null safety
        )
    }

    public fun CalculatorEntity.toDto(): Calculator {
        return Calculator(
            id = this.id,
            name = this.name, // Use `name` from entity
            description = this.description,
            categoryId = this.categoryId
        )
    }

}