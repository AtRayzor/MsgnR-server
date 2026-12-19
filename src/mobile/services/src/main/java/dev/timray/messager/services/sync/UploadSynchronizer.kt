package dev.timray.messager.services.sync

import dev.timray.messager.services.local.data.SyncEntityType
import dev.zacsweers.metro.MapKey

@MapKey
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.CONSTRUCTOR, AnnotationTarget.FUNCTION)
annotation class UploadSynchronizerKey(
    val kind: SyncEntityType,
)

interface UploadSynchronizer {
    suspend fun execute()
}
