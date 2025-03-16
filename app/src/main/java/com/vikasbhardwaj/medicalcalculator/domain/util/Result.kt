package com.vikasbhardwaj.medicalcalculator.domain.util

typealias RootError = Error

sealed interface Result<out D, out E> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out D, out E>(val error: E, val data: D? = null) : Result<D, E>
}
