package dev.timray.messager.navigation.keys

import androidx.navigation3.runtime.NavMetadataKey
import kotlinx.serialization.Serializable

abstract class MetadataKey<T : Any> : NavMetadataKey<T> {
    abstract val key: String

    override fun toString(): String = key
}

@Serializable
object DestinationMetadataKey : MetadataKey<BaseNavDestinationKey>() {
    override val key: String = "DESTINATION_METADATA_KEY"

}

@Serializable
object ContentTypeMetadataKey : MetadataKey<ContentTypeKey>() {
    override val key: String = "CONTENT_TYPE_METADATA_KEY"
}

@Serializable
object GroupMetadataKey : MetadataKey<NavEntryGroupKey>() {
    override val key: String = "GROUP_METADATA_KEY"

}

@Serializable
object ViewModelScopeMetadataKey : MetadataKey<ViewModelScopeKey>() {
    override val key: String = "VIEW_MODEL_SCOPE_METADATA_KEY"
}
