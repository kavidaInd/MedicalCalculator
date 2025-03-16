package com.vikasbhardwaj.medicalcalculator.presentation.categories

sealed class CategoriesAction {
    object OnRefreshClicked : CategoriesAction()
    object ClearErrorMessage : CategoriesAction()
}