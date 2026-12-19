package dev.timray.messager.core.accounts

enum class AuthStage {
    Identity, Password,
}

enum class RegistrationStage {
    Identity, Password, Verification, Notification
}

enum class SignInStage {
    Identity, Password,
}