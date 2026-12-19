package dev.timray.messager.services.remote.data.dtos.notification

enum class AccountVerificationRequiredReason {
    NEVER_VERIFIED,
    MODIFIED,
    ;

    companion object {
        fun parse(input: String) =
            when (input) {
                "NeverVerified" -> NEVER_VERIFIED
                "Modified" -> MODIFIED
                else -> error("The input value '$input' cannot be parsed to 'AccountVerificationRedirectReason'.")
            }
    }
}
