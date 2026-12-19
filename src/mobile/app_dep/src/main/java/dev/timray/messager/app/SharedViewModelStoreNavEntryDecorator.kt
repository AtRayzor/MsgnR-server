package dev.timray.messager.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SAVED_STATE_REGISTRY_OWNER_KEY
import androidx.lifecycle.SavedStateViewModelFactory
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.enableSavedStateHandles
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import dev.timray.messager.navigation.NavigationState
import dev.timray.messager.navigation.keys.ViewModelScopeKey
import dev.timray.messager.navigation.keys.ViewModelScopeMetadataKey

@Composable
fun <T : Any> rememberSharedViewModelStoreNavEntryDecorator(
    viewModelStoreOwner: ViewModelStoreOwner =
        checkNotNull(LocalViewModelStoreOwner.current) {
            "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
        },
): SharedViewModelStoreNavEntryDecorator<T> {
    val navState = LocalNavState.currentOrThrow
    return remember(viewModelStoreOwner, navState) {
        SharedViewModelStoreNavEntryDecorator(
            viewModelStoreOwner.viewModelStore,
            navState = navState,
        )
    }
}

class SharedViewModelStoreNavEntryDecorator<T : Any>(
    viewModelStore: ViewModelStore,
    navState: NavigationState,
    onPop: (key: Any) -> Unit = {
        navState.removedKeys.forEach {
            viewModelStore.clearStore(it)
        }

        navState.removedGroups.forEach {
            viewModelStore.clearStore(it)
        }
    },
    decorate: @Composable ((entry: NavEntry<T>) -> Unit) = { entry ->
        val key = entry.metadata[ViewModelScopeMetadataKey.toString()] as? ViewModelScopeKey

        if (key != null) {
            val entryViewModelStore = viewModelStore.getGetStoreViewModel(key).getOrCreateStore(key)
            val savedStateRegistryOwner = LocalSavedStateRegistryOwner.current
            val childViewModelStoreOwner = remember {
                object :
                    ViewModelStoreOwner,
                    SavedStateRegistryOwner by savedStateRegistryOwner,
                    HasDefaultViewModelProviderFactory {
                    override val viewModelStore: ViewModelStore
                        get() = entryViewModelStore

                    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
                        get() = SavedStateViewModelFactory()

                    override val defaultViewModelCreationExtras: CreationExtras
                        get() =
                            MutableCreationExtras().also {
                                it[SAVED_STATE_REGISTRY_OWNER_KEY] = this
                                it[VIEW_MODEL_STORE_OWNER_KEY] = this
                            }

                    init {
                        require(this.lifecycle.currentState == Lifecycle.State.INITIALIZED) {
                            "The Lifecycle state is already beyond INITIALIZED. The " +
                                    "SharedViewModelStoreNavEntryDecorator requires adding the " +
                                    "SavedStateNavEntryDecorator to ensure support for " +
                                    "SavedStateHandles."
                        }
                        enableSavedStateHandles()
                    }
                }
            }
            CompositionLocalProvider(LocalViewModelStoreOwner provides childViewModelStoreOwner) {
                entry.Content()
            }
        }
    }
) : NavEntryDecorator<T>(onPop, decorate)


private class StoreViewModel<K : ViewModelScopeKey> : ViewModel() {
    private val owners = mutableMapOf<K, ViewModelStore>()

    fun getOrCreateStore(key: K): ViewModelStore = owners.getOrPut(key) { ViewModelStore() }

    fun clearStore(key: K) {
        owners.remove(key)?.clear()
    }

    override fun onCleared() {
        super.onCleared()
        owners.forEach { (_, store) -> store.clear() }
    }
}

private fun <K : ViewModelScopeKey> ViewModelStore.getGetStoreViewModel(key: K): StoreViewModel<K> {
    val factory = viewModelFactory { initializer { StoreViewModel<K>() } }
    val provider = ViewModelProvider.create(
        store = this,
        factory = factory
    )

    return provider[StoreViewModel::class] as? StoreViewModel<K>
        ?: error("The view model store was not successfully built.")
}

private fun ViewModelStore.clearStore(key: ViewModelScopeKey) {
    getGetStoreViewModel(key).clearStore(key)
}

