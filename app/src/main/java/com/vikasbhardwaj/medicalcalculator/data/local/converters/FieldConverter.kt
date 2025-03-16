package com.vikasbhardwaj.medicalcalculator.data.local.converters

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field

@ProvidedTypeConverter
class FieldConverter {
    @TypeConverter
    fun fromList(value: List<Field>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toList(value: String): List<Field>? {
        val type = object : TypeToken<List<Field>>() {}.type
        return Gson().fromJson(value, type)
    }
}
