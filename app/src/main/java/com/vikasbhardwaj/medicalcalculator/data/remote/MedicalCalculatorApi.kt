package com.vikasbhardwaj.medicalcalculator.data.remote

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorCategory
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import retrofit2.http.GET
import retrofit2.http.Path

interface MedicalCalculatorApi {

    @GET("categories")
    suspend fun getCategories(): List<CalculatorCategory>

    @GET("calculators/{category}")
    suspend fun getCalculators(@Path("category") category: String): List<Calculator>

    @GET("calculator/{id}")
    suspend fun getCalculatorDetails(@Path("id") id: String): CalculatorDetail
}
