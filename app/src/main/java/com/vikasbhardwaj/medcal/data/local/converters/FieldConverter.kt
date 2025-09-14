package com.vikasbhardwaj.medcal.data.local.converters

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.vikasbhardwaj.medcal.data.remote.dto.Field

@ProvidedTypeConverter
public class FieldConverter {
    @TypeConverter
    public fun fromList(value: List<Field>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    public fun toList(value: String): List<Field>? {
        val type = object : TypeToken<List<Field>>() {}.type
        return Gson().fromJson(value, type)
    }
}
