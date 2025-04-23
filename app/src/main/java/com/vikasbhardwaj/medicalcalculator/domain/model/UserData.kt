package com.vikasbhardwaj.medicalcalculator.domain.model

data class UserData(
    val id: String,
    val imageUrl: String? = null,
    val name: String? = null,
    val email:String ? = null
) {
    val isGuest: Boolean
        get() = name == null || name == "Guest"
}
