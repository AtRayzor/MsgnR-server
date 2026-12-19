package dev.timray.messager.data.local.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver.Callback
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

private fun createCallback(schema: SqlSchema<QueryResult.Value<Unit>>) =
    object : Callback(schema) {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            db.setForeignKeyConstraintsEnabled(true)
        }
    }

@BindingContainer
@ContributesTo(AppScope::class)
object DbGraphContributions {
    @Provides
    @SingleIn(AppScope::class)
    fun providesDatabase(context: Context): Database =
        Database.Schema
            .synchronous()
            .let { schema ->
                AndroidSqliteDriver(
                    schema = schema,
                    context = context,
                    name = "message.db",
                    callback = createCallback(schema),
                )
            }.let { driver ->
                Database(
                    driver = driver,
                    ImageAdapter =
                        Image.Adapter(
                            syncStatusAdapter = syncStatusAdapter,
                        ),
                    UserAdapter =
                        User.Adapter(
                            accountStatusAdapter = accountStatusAdapter,
                            emailStatusAdapter = emailStatusAdapter,
                        ),
                    SyncOutboxAdapter =
                        SyncOutbox.Adapter(
                            entityTypeAdapter = syncEntityTypeAdapter,
                            operationAdapter = syncOperationAdapter,
                        ),
                    ConversationAdapter =
                        Conversation.Adapter(
                            typeAdapter = chatTypeAdapter,
                        ),
                    SyncMetadataAdapter =
                        SyncMetadata.Adapter(
                            entityTypeAdapter = syncEntityTypeAdapter,
                        ),
                )
            }
}
