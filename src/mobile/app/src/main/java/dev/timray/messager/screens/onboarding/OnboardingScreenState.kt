package dev.timray.messager.screens.onboarding

import kotlinx.datetime.LocalDate

data class OnboardingScreenState(
    val givenName: String = "",
    val givenNameError: String? = updateNameError(givenName, "Given name"),
    val familyName: String = "",
    val familyNameError: String? = updateNameError(familyName, "Family name"),
    val displayName: String = "",
    val generateDisplayName: Boolean = true,
    val displayNameError: String? = updateDisplayNameError(displayName),
    val phoneNumber: String = "",
    val phoneNumberError: String? = null,
    val birthdate: LocalDate? = null,
    val birthdateError: String? = updateBirthdateError(birthdate),
    val errorMessage: String? = null,
)

val OnboardingScreenState.givenNameHasError get() = !givenNameError.isNullOrEmpty()
val OnboardingScreenState.familyNameHasError get() = !familyNameError.isNullOrEmpty()
val OnboardingScreenState.displayNameHasError get() = !displayNameError.isNullOrEmpty()
val OnboardingScreenState.phoneNumberHasError get() = !phoneNumberError.isNullOrEmpty()
val OnboardingScreenState.birthdateHasError get() = !birthdateError.isNullOrEmpty()

val OnboardingScreenState.isValid
    get() =
        !givenNameHasError &&
            !familyNameHasError &&
            !displayNameHasError &&
            !phoneNumberHasError &&
            !birthdateHasError

fun OnboardingScreenState.updateGivenName(value: String) =
    copy(
        givenName = value,
        givenNameError = updateNameError(value, "Given name"),
    ).generateDisplayName()

fun OnboardingScreenState.updateFamilyName(value: String) =
    copy(familyName = value, familyNameError = updateNameError(value, "Family name"))

fun OnboardingScreenState.updateDisplayName(value: String) =
    copy(displayName = value, generateDisplayName = value.isEmpty())

fun OnboardingScreenState.updatePhoneNumber(value: String): OnboardingScreenState =
    copy(phoneNumber = value)

fun OnboardingScreenState.updateBirthdate(value: LocalDate): OnboardingScreenState =
    copy(birthdate = value, birthdateError = updateBirthdateError(value))

private fun OnboardingScreenState.generateDisplayName(): OnboardingScreenState {
    val updated =
        when {
            !generateDisplayName -> displayName
            givenNameHasError -> ""
            else -> givenName
        }

    return if (updated != displayName) {
        copy(
            displayName = updated,
            displayNameError =
                updateDisplayNameError(updated),
        )
    } else {
        this
    }
}

private val nameCharactersRegex = Regex("^[A-Za-z\\p{L}]+$")
private val nameLengthRegex = Regex("^.{2,64}$")

private val displayNameRegex = Regex("^[A-Za-z\\p{L}\\d-]+$")

private fun OnboardingScreenState.tryGenerateDisplayName(): String =
    when {
        displayName.isNotEmpty() -> displayName
        givenNameHasError -> ""
        else -> givenName
    }

private fun updateBirthdateError(value: LocalDate?): String? =
    when {
        value == null -> generateIsRequiredError("Birthdate", value)
        else -> null
    }

private fun updateNameError(
    value: String,
    fieldName: String,
): String? =
    when {
        value.isEmpty() -> generateIsRequiredError(fieldName, value)

        !displayNameRegex.matches(
            value,
        ) -> "Display names may only contain uppercase and lowercase letters, digits, and '-'."

        !nameLengthRegex.matches(
            value,
        ) -> "Display names are required to be between 2 and 64 characters long."

        else -> null
    }

private fun updateDisplayNameError(value: String): String? =
    when {
        value.isEmpty() -> generateIsRequiredError("Display name", value)

        !nameCharactersRegex.matches(
            value,
        ) -> "Names may only contain uppercase and lowercase letters."

        !nameLengthRegex.matches(
            value,
        ) -> "Names are required to be between 2 and 64 characters long."

        else -> null
    }

fun <T> generateIsRequiredError(
    fieldName: String,
    field: T?,
) = if ((field is String && field.isEmpty()) || field != null) "$fieldName is required." else null
