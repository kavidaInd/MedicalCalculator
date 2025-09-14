package com.vikasbhardwaj.medcal.presentation.categories

sealed class CategoriesAction {
    object OnRefreshClicked : CategoriesAction()
    object ClearErrorMessage : CategoriesAction()
}