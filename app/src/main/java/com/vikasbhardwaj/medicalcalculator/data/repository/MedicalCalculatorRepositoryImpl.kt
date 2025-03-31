package com.vikasbhardwaj.medicalcalculator.data.repository

import android.content.Context
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CalculatorDetailsDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.CategoryDao
import com.vikasbhardwaj.medicalcalculator.data.local.dao.LastUpdateDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.domain.util.RootError
import com.vikasbhardwaj.medicalcalculator.util.JsonReader.readJsonFromRaw
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject

class MedicalCalculatorRepositoryImpl @Inject constructor(
    private val context: Context,
    private val moshi: Moshi
) {

    private fun readJsonFromAssets(fileName: String): String? {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Timber.e(e, "Error reading JSON file from assets: $fileName")
            null
        }
    }

    private fun readJsonFromRaw(resourceId: Int): String? {
        return try {
            val inputStream = context.resources.openRawResource(resourceId)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.use { it.readText() }
        } catch (e: Exception) {
            Timber.e(e, "Error reading JSON file from raw: $resourceId")
            null
        }
    }

    private fun getJsonResourceIdFromIndex(categoryId: String): Int? {
        val resourceName = "calculators_$categoryId"
        val resourceId = context.resources.getIdentifier(resourceName, "raw", context.packageName)
        return if (resourceId != 0) resourceId else null
    }


    private fun getJsonFileNameFromIndex(categoryId: String): String? {
        val fileName = "calculators_$categoryId.json"
        return try {
            context.assets.open(fileName)
            fileName
        } catch (e: Exception) {
            Timber.e("File not found in assets: $fileName")
            null
        }
    }

    fun getCategories(): Flow<Result<List<Category>, RootError>> = flow {
        val json = readJsonFromRaw(context, R.raw.categories)
        if (json == null) {
            Timber.e("Failed to read categories.json")
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
            return@flow
        }

        try {
            val adapter: JsonAdapter<List<Category>> = moshi.adapter(
                Types.newParameterizedType(List::class.java, Category::class.java)
            )
            val categories = adapter.fromJson(json)
            if (categories != null) {
                Timber.d("Successfully parsed categories: $categories")
//                categoryDao.insertCategories(categories.map { CategoryEntity(it.id, it.name, it.slug) })
                emit(Result.Success(categories))
            } else {
                Timber.e("Failed to parse categories.json")
                emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception during parsing")
            emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
        }

    }

    fun getCalculators(categoryId: String): Flow<Result<List<Calculator>, RootError>> = flow {
        Timber.d("Fetching calculators for Category ID: $categoryId")

        val resourceId = getJsonResourceIdFromIndex(categoryId)
        if (resourceId == null) {
            Timber.e("File not found for Category ID: $categoryId")
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
            return@flow
        }

        val json = readJsonFromRaw(resourceId)
        if (json == null) {
            Timber.e("Failed to read JSON from raw for category: $categoryId")
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
            return@flow
        }

        try {
            val adapter: JsonAdapter<List<Calculator>> = moshi.adapter(
                Types.newParameterizedType(List::class.java, Calculator::class.java)
            )
            val calculators = adapter.fromJson(json)
            if (calculators != null) {
                Timber.d("Successfully parsed ${calculators.size} calculators for Category ID: $categoryId")
                emit(Result.Success(calculators))
            } else {
                Timber.e("Failed to parse JSON for Category ID: $categoryId")
                emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception during JSON parsing for Category ID: $categoryId")
            emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
        }
    }



    fun getCalculatorDetails(id: String): Flow<Result<CalculatorDetail, RootError>> = flow {
        val resourceId = context.resources.getIdentifier("calculator_$id", "raw", context.packageName)

        if (resourceId == 0) {
            Timber.e("Calculator detail JSON not found for ID: $id")
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
            return@flow
        }

        val json = readJsonFromRaw(resourceId)
        if (json != null) {
            val adapter: JsonAdapter<CalculatorDetail> = moshi.adapter(CalculatorDetail::class.java)
            val calculatorDetail = adapter.fromJson(json)
            if (calculatorDetail != null) {
                emit(Result.Success(calculatorDetail))
            } else {
                emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
            }
        } else {
            emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
        }
    }


    fun searchCalculators(query: String): Flow<Result<List<Calculator>, RootError>> = flow {
        try {
            val calculators = readAllCalculatorsFromJson()
            Timber.d("Loaded ${calculators.size} calculators from JSON")

            if (calculators.isEmpty()) {
                emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
                return@flow
            }

            val filteredCalculators = calculators.filter {
                it.name.contains(query, ignoreCase = true) || it.description?.contains(query, ignoreCase = true) == true
            }
            Timber.d("Found ${filteredCalculators.size} calculators matching query: $query")

            if (filteredCalculators.isNotEmpty()) {
                emit(Result.Success(filteredCalculators))
            } else {
                emit(Result.Error(DataError.Database.NO_RESULTS_FOUND, null))
            }
        } catch (e: Exception) {
            Timber.e(e, "Error during searchCalculators")
            emit(Result.Error(DataError.Database.DATA_PARSE_ERROR, null))
        }
    }


    private fun readAllCalculatorsFromJson(): List<Calculator> {
        val calculators = mutableListOf<Calculator>()

        return try {
            // Read the index file from raw
            val indexResourceId = context.resources.getIdentifier("calculator_index", "raw", context.packageName)
            if (indexResourceId == 0) {
                Timber.e("Index JSON not found in raw resources")
                return emptyList()
            }

            val indexJson = readJsonFromRaw(indexResourceId) ?: return emptyList()

            val adapter: JsonAdapter<Map<String, String>> = moshi.adapter(
                Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
            )
            val indexMap = adapter.fromJson(indexJson) ?: return emptyList()

            indexMap.values.forEach { fileName ->
                val resourceId = context.resources.getIdentifier(fileName.removeSuffix(".json"), "raw", context.packageName)
                if (resourceId != 0) {
                    val json = readJsonFromRaw(resourceId)
                    if (json != null) {
                        val type = Types.newParameterizedType(List::class.java, Calculator::class.java)
                        val calculatorsAdapter = moshi.adapter<List<Calculator>>(type)
                        val parsedCalculators = calculatorsAdapter.fromJson(json) ?: emptyList()
                        calculators.addAll(parsedCalculators)
                    } else {
                        Timber.e("Failed to read JSON for: $fileName")
                    }
                } else {
                    Timber.e("File not found in raw resources: $fileName")
                }
            }
            calculators
        } catch (e: Exception) {
            Timber.e(e, "Error while reading calculators from JSON")
            emptyList()
        }
    }


}
