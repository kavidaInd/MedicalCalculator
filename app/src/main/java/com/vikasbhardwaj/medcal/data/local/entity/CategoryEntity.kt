package com.vikasbhardwaj.medcal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
public data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String
)
