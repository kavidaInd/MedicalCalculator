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

    data object Categories : Screens(
        route = "categories_screen",
        label = R.string.categories_label,
        icon = R.drawable.ic_account_circle_24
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

    data object Home : Screens(
        route = "home",
        label = R.string.home_label,
        icon = R.drawable.home_24px
    )

    data object Account : Screens(
        route = "profile_screen",
        label = R.string.account_label,
        icon = R.drawable.person_24px
    )

    data object Bookmark : Screens(
        route = "bookmarks",
        label = R.string.bookmarks_label,
        icon = R.drawable.bookmark_24px
    )

    // New Screens
    data object Information : Screens(
        route = "information_screen",
        label = R.string.information_label,  // You can add the string resource for "Information"
        icon = R.drawable.info_24px  // You can choose a suitable icon
    )

    data object UpgradeToPro : Screens(
        route = "upgrade_to_pro_screen",
        label = R.string.upgrade_to_pro_label,  // Add the string resource for "Upgrade to Pro"
        icon = R.drawable.upgrade_24px  // You can choose a suitable icon
    )

    data object Settings : Screens(
        route = "settings_screen",
        label = R.string.settings_label,  // Add the string resource for "Settings"
        icon = R.drawable.settings_24px  // You can choose a suitable icon
    )
}
