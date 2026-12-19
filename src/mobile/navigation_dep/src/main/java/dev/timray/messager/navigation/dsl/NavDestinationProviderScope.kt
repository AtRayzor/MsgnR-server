package dev.timray.messager.navigation.dsl

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.FallbackDestinationKey
import dev.timray.messager.navigation.keys.GroupMetadataKey
import dev.timray.messager.navigation.keys.NavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey
import dev.timray.messager.navigation.keys.ViewModelScopeKey
import dev.timray.messager.navigation.keys.ViewModelScopeMetadataKey
import kotlin.reflect.KClass

enum class DisplayStrategy {
    Content,
    Overlay,
    BottomSheet,
    Modal,
    FullScreenModal,
}

@Composable
fun DefaultLayout(content: @Composable () -> Unit) {
    Scaffold { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}

@DslMarker
annotation class EntryDsl

@EntryDsl
interface NavDestinationDslScope

class EntryScope<out K : NavDestinationKey<*>>(
    val key: K,
) : NavDestinationDslScope

class LayoutScope<out K : NavDestinationKey<*>>(
    val key: K,
) : NavDestinationDslScope

interface NavDestinationEntryProviderScope<out G : NavEntryGroupKey, out K : NavDestinationKey<G>> : NavDestinationDslScope {
    val key: K

    fun entry(content: @Composable EntryScope<K>.() -> Unit)

    fun layout(definition: @Composable LayoutScope<K>.(@Composable () -> Unit) -> Unit = { content -> DefaultLayout { content() } })
}

private class NavDestinationEntryProviderScopeImpl<G : NavEntryGroupKey, K : NavDestinationKey<G>>(
    override val key: K,
) : NavDestinationEntryProviderScope<G, K> {
    var layoutDefinition: (@Composable LayoutScope<K>.(@Composable (() -> Unit)) -> Unit)? = null
        private set
    var entryContent: (@Composable EntryScope<K>.() -> Unit)? = null
        private set

    override fun entry(content: @Composable (EntryScope<K>.() -> Unit)) {
        entryContent = content
    }

    override fun layout(definition: @Composable (LayoutScope<K>.(@Composable (() -> Unit)) -> Unit)) {
        layoutDefinition = definition
    }
}

@EntryDsl
class NavDestinationProviderScope : NavDestinationDslScope {
    private val clazzEntryProviders =
        mutableMapOf<KClass<NavDestinationKey<NavEntryGroupKey>>, ClazzEntryProvider<NavEntryGroupKey, NavDestinationKey<NavEntryGroupKey>>>()

    inline fun <reified G : NavEntryGroupKey, reified K : NavDestinationKey<G>> destination(
        viewModelScopeKey: ViewModelScopeKey,
        additionalMetadata: Map<String, Any> = emptyMap(),
        noinline definition: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
    ) {
        destination<G, K>(
            viewModelScopeKey = { viewModelScopeKey },
            additionalMetadata = additionalMetadata,
            definition = definition,
        )
    }

    inline fun <reified G : NavEntryGroupKey, reified K : NavDestinationKey<G>> destination(
        noinline clazzContentKey: (@JvmSuppressWildcards K) -> Any = { it.toString() },
        noinline viewModelScopeKey: (K) -> ViewModelScopeKey = { it },
        additionalMetadata: Map<String, Any> = emptyMap(),
        noinline definition: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
    ) {
        val groupMetadataKey =
            G::class.objectInstance ?: error("The group key should be an object declaration.")

        destination(
            clazzKey = K::class,
            clazzContentKey = clazzContentKey,
            groupKey = groupMetadataKey,
            viewModelScopeKey = viewModelScopeKey,
            additionalMetadata = additionalMetadata,
            definition = definition,
        )
    }

    inline fun <reified G : NavEntryGroupKey, reified K : NavDestinationKey<G>> destination(
        noinline clazzContentKey: (@JvmSuppressWildcards K) -> Any = { it.toString() },
        viewModelScopeKey: ViewModelScopeKey,
        additionalMetadata: Map<String, Any> = emptyMap(),
        noinline definition: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
    ) {
        val groupMetadataKey =
            G::class.objectInstance ?: error("The group key should be an object declaration.")

        destination(
            clazzKey = K::class,
            clazzContentKey = clazzContentKey,
            groupKey = groupMetadataKey,
            viewModelScopeKey = { viewModelScopeKey },
            additionalMetadata = additionalMetadata,
            definition = definition,
        )
    }

    fun <G : NavEntryGroupKey, K : NavDestinationKey<G>> destination(
        clazzKey: KClass<K>,
        clazzContentKey: (@JvmSuppressWildcards K) -> Any = { it.toString() },
        groupKey: G,
        viewModelScopeKey: ViewModelScopeKey,
        additionalMetadata: Map<String, Any> = emptyMap(),
        definition: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
    ) {
        destination(
            clazzKey = clazzKey,
            clazzContentKey = clazzContentKey,
            groupKey = groupKey,
            viewModelScopeKey = { viewModelScopeKey },
            additionalMetadata = additionalMetadata,
            definition = definition,
        )
    }

    fun <G : NavEntryGroupKey, K : NavDestinationKey<G>> destination(
        clazzKey: KClass<K>,
        clazzContentKey: (@JvmSuppressWildcards K) -> Any = { it.toString() },
        groupKey: G,
        viewModelScopeKey: (K) -> ViewModelScopeKey = { it },
        additionalMetadata: Map<String, Any> = emptyMap(),
        definition: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
    ) {
        val provider =
            ClazzEntryProvider(
                clazz = clazzKey,
                clazzContentKey = {
                    clazzContentKey(it as K)
                },
                groupKey = groupKey,
                viewModelScopeKey = { viewModelScopeKey(it as K) },
                metadata = additionalMetadata,
                content = definition,
            ) as ClazzEntryProvider<NavEntryGroupKey, NavDestinationKey<NavEntryGroupKey>>

        clazzEntryProviders[provider.clazz] = provider
    }

    internal fun build(): (BaseNavDestinationKey) -> NavEntry<BaseNavDestinationKey> =
        bld@{ key ->
            val provider = clazzEntryProviders[key::class] ?: return@bld fallback(key)
            val entryKey = key as NavDestinationKey<*>
            val metadata =
                mapOf(
                    ViewModelScopeMetadataKey.key to provider.viewModelScopeKey(entryKey),
                    GroupMetadataKey.key to provider.groupKey,
                ) + provider.metadata

            NavEntry(
                key = entryKey,
                contentKey = provider.clazzContentKey.invoke(key),
                metadata = metadata,
                content = {
                    val contentKey =
                        it as? NavDestinationKey<NavEntryGroupKey>
                            ?: error(
                                "Invalid key type.  " +
                                    "All destination keys are required to inherit from 'NavDestinationKey<T>'.",
                            )

                    val scope =
                        NavDestinationEntryProviderScopeImpl(key).apply {
                            provider.content.invoke(this, contentKey)
                        }
                    val content = scope.entryContent ?: error("No entry content was provided.")
                    val layout =
                        scope.layoutDefinition ?: { c -> DefaultLayout { c() } }

                    with(LayoutScope(contentKey)) {
                        layout {
                            with(EntryScope(contentKey)) { content() }
                        }
                    }
                },
            )
        }
}

private fun fallback(key: BaseNavDestinationKey): NavEntry<BaseNavDestinationKey> =
    NavEntry(
        key = FallbackDestinationKey,
        contentKey = FallbackDestinationKey.toString(),
        metadata = emptyMap(),
        content = {
            error("No destination was registered with the key $it.")
        },
    )

private data class ClazzEntryProvider<G : NavEntryGroupKey, K : NavDestinationKey<G>>(
    val clazz: KClass<K>,
    val clazzContentKey: (key: @JvmSuppressWildcards K) -> Any,
    val groupKey: G,
    val viewModelScopeKey: (K) -> ViewModelScopeKey,
    val metadata: Map<String, Any>,
    val content: NavDestinationEntryProviderScope<G, K>.(K) -> Unit,
)

@Composable
fun destinationNavEntryProvider(builder: NavDestinationProviderScope.() -> Unit): (NavKey) -> NavEntry<NavKey> =
    NavDestinationProviderScope().run {
        builder()

        (
            { key ->
                key as? BaseNavDestinationKey ?: error("Invalid key type.")
                build().invoke(key) as NavEntry<NavKey>
            }
        )
    }
