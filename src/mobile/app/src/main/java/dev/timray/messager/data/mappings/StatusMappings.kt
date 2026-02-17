package dev.timray.messager.data.mappings

import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun AccountStatus.Companion.parse(input: String) = when (input) {
    "Created" -> AccountStatus.Created
    "Active" -> AccountStatus.Active
    "Suspended" -> AccountStatus.Suspended
    else -> throw Exception("Invalid account status.")
}

fun EmailStatus.Companion.parse (input: String) = when (input) {
    "Unverified" -> EmailStatus.Unverified
    "Verified" -> EmailStatus.Verified
    "Modified" -> EmailStatus.Modified
    else -> throw Exception("Invalid email status")
}