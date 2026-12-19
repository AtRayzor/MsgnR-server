package dev.timray.messager.data.local.db

import app.cash.sqldelight.ColumnAdapter
import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.ChatType

internal val booleanAdapter =
    object : ColumnAdapter<Boolean, Long> {
        override fun decode(databaseValue: Long): Boolean = databaseValue > 0

        override fun encode(value: Boolean): Long = if (value) 1 else 0
    }
internal val syncStatusAdapter =
    object : ColumnAdapter<SyncStatus, Long> {
        override fun decode(databaseValue: Long): SyncStatus = SyncStatus.fromLong(databaseValue)

        override fun encode(value: SyncStatus): Long = value.value
    }

internal val chatTypeAdapter =
    object : ColumnAdapter<ChatType, Long> {
        override fun decode(databaseValue: Long): ChatType = ChatType.fromLong(databaseValue)

        override fun encode(value: ChatType): Long = value.value
    }

internal val syncOperationAdapter =
    object : ColumnAdapter<SyncOperation, Long> {
        override fun decode(databaseValue: Long): SyncOperation =
            SyncOperation.fromLong(databaseValue)

        override fun encode(value: SyncOperation): Long = value.value
    }

internal val syncEntityTypeAdapter =
    object : ColumnAdapter<SyncEntityType, String> {
        override fun decode(databaseValue: String): SyncEntityType =
            SyncEntityType.valueOf(databaseValue)

        override fun encode(value: SyncEntityType): String = value.name
    }
internal val intAdapter =
    object : ColumnAdapter<Int, Long> {
        override fun decode(databaseValue: Long): Int = databaseValue.toInt()

        override fun encode(value: Int): Long = value.toLong()
    }

internal val emailStatusAdapter =
    object : ColumnAdapter<EmailStatus, String> {
        override fun decode(databaseValue: String): EmailStatus = EmailStatus.parse(databaseValue)

        override fun encode(value: EmailStatus): String = value.name
    }
internal val accountStatusAdapter =
    object : ColumnAdapter<AccountStatus, String> {
        override fun decode(databaseValue: String): AccountStatus =
            AccountStatus.parse(databaseValue)

        override fun encode(value: AccountStatus): String = value.name
    }
