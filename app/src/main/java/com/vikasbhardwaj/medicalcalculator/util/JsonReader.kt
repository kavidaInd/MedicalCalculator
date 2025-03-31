package com.vikasbhardwaj.medicalcalculator.util

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

object JsonReader {

    fun readJsonFromRaw(context: Context, resId: Int): String? {
        return try {
            val inputStream = context.resources.openRawResource(resId)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val content = reader.use { it.readText() }
            content
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
