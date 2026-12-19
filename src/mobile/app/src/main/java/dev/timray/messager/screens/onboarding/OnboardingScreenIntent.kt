package dev.timray.messager.screens.onboarding

import kotlinx.datetime.LocalDate

sealed interface OnboardingScreenIntent {
    data class UpdateGivenName(
        val givenName: String,
    ) : OnboardingScreenIntent

    data class UpdateFamilyName(
        val familyName: String,
    ) : OnboardingScreenIntent

    data class UpdateDisplayName(
        val displayName: String,
    ) : OnboardingScreenIntent

    data class UpdatePhoneNumber(
        val phoneNumber: String,
    ) : OnboardingScreenIntent

    data class UpdateBirthdate(
        val birthdate: LocalDate,
    ) : OnboardingScreenIntent

    object Submit : OnboardingScreenIntent
}
