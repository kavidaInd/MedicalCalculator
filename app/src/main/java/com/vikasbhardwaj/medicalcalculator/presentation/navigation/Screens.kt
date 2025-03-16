package com.vikasbhardwaj.medicalcalculator.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.vikasbhardwaj.medicalcalculator.R

sealed class Screens(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {

    data object Welcome : Screens(
        route = "welcome_screen",
        label = -1,
        icon = -1
    )

    data object SignIn : Screens(
        route = "sign_in_screen",
        label = -1,
        icon = -1
    )
    
// ✅ Added Medical Calculator Screens
data object Categories : Screens(
    route = "categories_screen",
    label = R.string.categories_label, // Add this to your `strings.xml`
    icon = R.drawable.ic_account_circle_24 // Add an appropriate icon
)

    data object CalculatorList : Screens(
        route = "calculator_list_screen/{category}",
        label = -1,
        icon = -1
    ) {
        fun createRoute(category: String) = "calculator_list_screen/$category"
    }

    data object CalculatorDetail : Screens(
        route = "calculator_detail_screen/{calculatorId}",
        label = -1,
        icon = -1
    ) {
        fun createRoute(calculatorId: String) = "calculator_detail_screen/$calculatorId"
    }

    data object Account : Screens(
        route = "profile_screen",
        label = R.string.account_label,
        icon = R.drawable.ic_account_circle_24
    )

    data object Bookmark : Screens(
        route = "bookmarks",
        label = R.string.bookmarks_label,
        icon = R.drawable.ic_bookmark_24
    )


}
