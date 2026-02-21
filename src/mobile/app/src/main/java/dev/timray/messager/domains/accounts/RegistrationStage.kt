package dev.timray.messager.domains.accounts

enum class AuthStage {
    Identity, Password,
}

enum class RegistrationStage {
    Identity, Password, Verification, Notification
}

enum class SignInStage {
    Identity, Password,
}