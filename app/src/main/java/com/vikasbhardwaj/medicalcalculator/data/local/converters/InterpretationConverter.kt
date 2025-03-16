package com.vikasbhardwaj.medicalcalculator.data.local.converters

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation

@ProvidedTypeConverter
class InterpretationConverter {
    @TypeConverter
    fun fromList(value: List<Interpretation>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toList(value: String): List<Interpretation>? {
        val type = object : TypeToken<List<Interpretation>>() {}.type
        return Gson().fromJson(value, type)
    }
}
