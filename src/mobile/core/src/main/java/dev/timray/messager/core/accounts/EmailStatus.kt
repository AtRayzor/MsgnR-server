package dev.timray.messager.core.accounts

enum class EmailStatus {
    Verified,
    Unverified,
    Modified;

    companion object {
        fun parse(input: String) = when(input){
            "Verified" -> Verified
            "Unverified" -> Unverified
            "Modified" -> Modified
            else -> error("Invalid email status.")
        }
    }
}