package dev.timray.messager.core.accounts

enum class AccountStatus {
    Created,
    Active,
    Suspended,
    ;

    companion object {
        fun parse(input: String) =
            when (input) {
                "Created" -> Created
                "Active" -> Active
                "Suspended" -> Suspended
                else -> error("Invalid account status.")
            }
    }
}
