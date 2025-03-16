package com.vikasbhardwaj.medicalcalculator.data.local.mapper

import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorCategoryEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorDetailEntity
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorCategory
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail

class Mapper {
    fun CalculatorCategoryEntity.toDto() = CalculatorCategory(id, name, slug)

    fun CalculatorEntity.toDto() = Calculator(id, name, description)

    fun CalculatorDetailEntity.toDto() = CalculatorDetail(
        id, title, description, formula, resultUnit, fields, interpretations
    )

}