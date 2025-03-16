package com.vikasbhardwaj.medicalcalculator.data.repository

import android.util.Log
import com.vikasbhardwaj.medicalcalculator.data.local.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*
import com.vikasbhardwaj.medicalcalculator.data.remote.MedicalCalculatorApi
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorCategory
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.domain.util.RootError
import com.vikasbhardwaj.medicalcalculator.domain.util.httpCodeToNetworkError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

class MedicalCalculatorRepositoryImpl @Inject constructor(
    private val api: MedicalCalculatorApi,
    private val calculatorDao: CalculatorDao,
    private val categoryDao: CategoryDao,
    private val lastUpdateDao: LastUpdateDao
) {

    /**
     * Get categories (Offline-First)
     */
    fun getCategories(): Flow<Result<List<CalculatorCategory>, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val lastUpdated = lastUpdateDao.getLastUpdate("categories", "category") ?: 0

        try {
            val localData = categoryDao.getCategories()

            if (localData.isNotEmpty() && currentTime - lastUpdated < oneWeekInMillis) {
                emit(Result.Success(localData.map { CalculatorCategory(it.id, it.name, it.slug) }))
            } else {
                val response = api.getCategories()
                categoryDao.insertCategories(response.map { CalculatorCategoryEntity(it.id, it.name, it.slug) })
                lastUpdateDao.insertOrUpdate(LastUpdateEntity("categories", "category", currentTime))
                emit(Result.Success(response))
            }
        } catch (e: Exception) {
            Timber.e( "Error fetching categories: ${e.message}")
            emit(handleError(e))
        }
    }

    /**
     * Get calculators for a category (Offline-First)
     */
    fun getCalculators(categoryId: String): Flow<Result<List<Calculator>, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val lastUpdated = lastUpdateDao.getLastUpdate(categoryId, "calculator_list") ?: 0

        try {
            val localData = calculatorDao.getCalculators(categoryId)

            if (localData.isNotEmpty() && currentTime - lastUpdated < oneWeekInMillis) {
                emit(Result.Success(localData.map { Calculator(it.id, it.name, it.description) }))
            } else {
                val response = api.getCalculators(categoryId)
                calculatorDao.insertCalculators(response.map {
                    CalculatorEntity(it.id, it.name, it.description, categoryId)
                })
                lastUpdateDao.insertOrUpdate(LastUpdateEntity(categoryId, "calculator_list", currentTime))
                emit(Result.Success(response))
            }
        } catch (e: Exception) {
            Timber.e( "Error fetching calculators: ${e.message}")
            emit(handleError(e))
        }
    }

    /**
     * Get calculator details (Offline-First)
     */
    fun getCalculatorDetails(id: String): Flow<Result<CalculatorDetail, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val lastUpdated = lastUpdateDao.getLastUpdate(id, "calculator") ?: 0

        try {
            val localData = calculatorDao.getCalculatorDetail(id)

            if (localData != null && currentTime - lastUpdated < oneWeekInMillis) {
                emit(Result.Success(
                    CalculatorDetail(
                        id = localData.id,
                        title = localData.title,
                        description = localData.description,
                        formula = localData.formula,
                        resultUnit = localData.resultUnit,
                        fields = localData.fields,
                        interpretations = localData.interpretations
                    )
                ))
            } else {
                val response = api.getCalculatorDetails(id)
                calculatorDao.insertCalculatorDetail(
                    CalculatorDetailEntity(
                        id = response.id,
                        title = response.title,
                        description = response.description,
                        formula = response.formula,
                        resultUnit = response.resultUnit,
                        fields = response.fields,
                        interpretations = response.interpretations
                    )
                )
                lastUpdateDao.insertOrUpdate(LastUpdateEntity(id, "calculator", currentTime))
                emit(Result.Success(response))
            }
        } catch (e: Exception) {
            Timber.e( "Error fetching calculator details: ${e.message}")
            emit(handleError(e))
        }
    }

    /**
     * Handle common API and IO errors
     */
    private fun handleError(e: Exception): Result<Nothing, RootError> {
        return when (e) {
            is HttpException -> {
                val error = httpCodeToNetworkError(e.code())
                Result.Error(error, null)
            }
            is IOException -> {
                Result.Error(DataError.Network.NO_INTERNET_CONNECTION, null)
            }
            else -> {
                Result.Error(DataError.Network.UNKNOWN, null)
            }
        }
    }

}
