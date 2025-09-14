package com.vikasbhardwaj.medcal.data.remote

import com.vikasbhardwaj.medcal.data.remote.dto.Calculator
import com.vikasbhardwaj.medcal.data.remote.dto.Category
import com.vikasbhardwaj.medcal.data.remote.dto.CalculatorDetail
import retrofit2.http.GET
import retrofit2.http.Path

public interface MedicalCalculatorApi {

    @GET("categories")
    public suspend fun getCategories(): List<Category>

    @GET("calculators/{category}")
    public suspend fun getCalculators(@Path("category") category: String): List<Calculator>

    @GET("calculator/{id}")
    public suspend fun getCalculatorDetails(@Path("id") id: String): CalculatorDetail

    @GET("calculators")
    public suspend fun getAllCalculators(): List<Calculator>
}
