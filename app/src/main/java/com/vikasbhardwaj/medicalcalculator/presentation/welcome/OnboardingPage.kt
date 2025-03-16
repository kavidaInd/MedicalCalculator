package com.vikasbhardwaj.medicalcalculator.presentation.welcome

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.SoftDarkBlue
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.SoftDarkGreen
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.SoftDarkPurple

sealed class OnboardingPage(
    val color: Color,
    @RawRes
    val icon: Int,
    @StringRes
    val title: Int
) {
    data object First: OnboardingPage(
        color = SoftDarkBlue,
        icon = R.raw.first_screen_anim,
        title = R.string.first_onboarding_title,
    )

    data object Second: OnboardingPage(
        color = SoftDarkGreen,
        icon = R.raw.second_screen_anim,
        title = R.string.second_onboarding_title,
    )

    data object Third: OnboardingPage(
        color = SoftDarkPurple,
        icon = R.raw.third_screen_anim,
        title = R.string.third_onboarding_title,
    )
}