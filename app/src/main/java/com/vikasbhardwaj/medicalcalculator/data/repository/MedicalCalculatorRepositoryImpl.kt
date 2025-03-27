package com.vikasbhardwaj.medicalcalculator.data.repository

import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*
import com.vikasbhardwaj.medicalcalculator.data.remote.MedicalCalculatorApi
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.domain.util.RootError
import com.vikasbhardwaj.medicalcalculator.domain.util.httpCodeToNetworkError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class MedicalCalculatorRepositoryImpl @Inject constructor(
    private val api: MedicalCalculatorApi,
    private val calculatorDao: CalculatorDao,
    private val categoryDao: CategoryDao,
    private val lastUpdateDao: LastUpdateDao,
    private val calculatorDetailsDao: CalculatorDetailsDao
) {

    /**
     * Get categories (Offline-First)
     */
    fun getCategories(): Flow<Result<List<Category>, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val uniqueId = "categories_list"
        val lastUpdated = lastUpdateDao.getLastUpdate(uniqueId) ?: 0

        val localData = categoryDao.getCategories()

        if (localData.isNotEmpty() && (currentTime - lastUpdated) < oneWeekInMillis) {
            emit(Result.Success(localData.map { Category(it.id, it.name, it.slug) }))
            return@flow
        }

        try {
            // Fetch from API only if necessary
            val response = api.getCategories()
            categoryDao.insertCategories(response.map { CategoryEntity(it.id, it.name, it.slug) })
            lastUpdateDao.insertOrUpdate(LastUpdateEntity(uniqueId, "categories", "category", currentTime))
            emit(Result.Success(response))
        } catch (e: Exception) {
            emit(handleError(e))
        }
    }

    /**
     * Get calculators for a category (Offline-First)
     */
    fun getCalculators(categoryId: String): Flow<Result<List<Calculator>, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val uniqueId = "${categoryId}_calculator_list"
        val lastUpdated = lastUpdateDao.getLastUpdate(uniqueId) ?: 0

        val localData = calculatorDao.getCalculators(categoryId)

        if (localData.isNotEmpty() && (currentTime - lastUpdated) < oneWeekInMillis) {
            emit(Result.Success(localData.map { Calculator(it.id, it.name, it.description) }))
            return@flow
        }

        try {
            // Fetch from API only if necessary
            val response = api.getCalculators(categoryId)
            calculatorDao.insertCalculators(response.map {
                CalculatorEntity(it.id, it.name, it.description, categoryId)
            })
            lastUpdateDao.insertOrUpdate(LastUpdateEntity(uniqueId, categoryId, "calculator_list", currentTime))
            emit(Result.Success(response))
        } catch (e: Exception) {
            emit(handleError(e))
        }
    }

    /**
     * Get calculator details (Offline-First)
     */
    fun getCalculatorDetails(id: String): Flow<Result<CalculatorDetail, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val uniqueId = "${id}_calculator"
        val lastUpdated = lastUpdateDao.getLastUpdate(uniqueId) ?: 0

        val localData = calculatorDetailsDao.getCalculatorDetail(id)

        if (localData != null && (currentTime - lastUpdated) < oneWeekInMillis) {
            emit(Result.Success(CalculatorDetail(
                id = localData.id,
                title = localData.title,
                description = localData.description,
                formula = localData.formula,
                resultUnit = localData.resultUnit,
                fields = localData.fields,
                interpretations = localData.interpretations
            )))
            return@flow
        }

        try {
            // Fetch from API only if necessary
            val response = api.getCalculatorDetails(id)
            calculatorDetailsDao.insertCalculatorDetail(CalculatorDetailEntity(
                id = response.id,
                title = response.title,
                description = response.description,
                formula = response.formula,
                resultUnit = response.resultUnit,
                fields = response.fields,
                interpretations = response.interpretations
            ))
            lastUpdateDao.insertOrUpdate(LastUpdateEntity(uniqueId, id, "calculator", currentTime))
            emit(Result.Success(response))
        } catch (e: Exception) {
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

    /**
     * Search calculators (Offline)
     */
    fun searchCalculators(query: String): Flow<Result<List<Calculator>, RootError>> = flow {
        val localData = calculatorDao.searchCalculators(query)

        if (localData.isNotEmpty()) {
            emit(Result.Success(localData.map { Calculator(it.id, it.name, it.description) }))
        } else {
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
        }
    }

    /**
     * Get all calculators (Offline-First)
     */
    fun getAllCalculators(): Flow<Result<List<Calculator>, RootError>> = flow {
        val currentTime = System.currentTimeMillis()
        val oneWeekInMillis = 7 * 24 * 60 * 60 * 1000
        val uniqueId = "all_calculators"
        val lastUpdated = lastUpdateDao.getLastUpdate(uniqueId) ?: 0

        val localData = calculatorDao.getAllCalculators()

        if (localData.isNotEmpty() && (currentTime - lastUpdated) < oneWeekInMillis) {
            emit(Result.Success(localData.map { Calculator(it.id, it.name, it.description) }))
            return@flow
        }

        try {
            val response = api.getAllCalculators()
            calculatorDao.insertCalculators(response.map { CalculatorEntity(it.id, it.name, it.description, it.categoryId ?: "") })
            lastUpdateDao.insertOrUpdate(LastUpdateEntity(uniqueId, "all", "calculator_list", currentTime))
            emit(Result.Success(response))
        } catch (e: Exception) {
            emit(handleError(e))
        }

    }

    suspend fun isCalculatorsDataExpired(): Boolean {
        val lastUpdatedTime = lastUpdateDao.getLastUpdatedTime("all_calculators") ?: return true
        val oneWeekMillis = 7 * 24 * 60 * 60 * 1000L
        return System.currentTimeMillis() - lastUpdatedTime > oneWeekMillis
    }


    suspend fun updateAllCalculators() {
        try {
            val response = api.getAllCalculators() // Fetch from API
            if (response.isNotEmpty()) {  // Ensure response is valid
                val calculators = response.map {
                    CalculatorEntity(it.id, it.name, it.description, it.categoryId ?: "")
                }
                calculatorDao.insertCalculators(calculators)

                lastUpdateDao.insertOrUpdate(
                    LastUpdateEntity(
                        id = "all_calculators",
                        categoryId = null,
                        type = "calculator_list",
                        lastUpdated = System.currentTimeMillis()
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace() // Log errors for debugging
        }
    }


}
