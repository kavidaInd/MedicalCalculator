package com.vikasbhardwaj.medcal.data.local.converters

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vikasbhardwaj.medcal.data.remote.dto.Interpretation

@ProvidedTypeConverter
public class InterpretationConverter {
    @TypeConverter
    public fun fromList(value: List<Interpretation>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    public fun toList(value: String): List<Interpretation>? {
        val type = object : TypeToken<List<Interpretation>>() {}.type
        return Gson().fromJson(value, type)
    }
}
