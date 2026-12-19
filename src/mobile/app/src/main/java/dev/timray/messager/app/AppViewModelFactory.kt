package dev.timray.messager.app

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import dev.timray.messager.di.ViewModelGraphExtension
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import kotlin.reflect.KClass

val LocalViewModelFactory =
    compositionLocalOf<AppViewModelFactory> {
        error("No view model factory was provided.")
    }

class ViewModelGraphHolder(
    var graph: ViewModelGraphExtension?,
) : AutoCloseable {
    override fun close() {
        (graph?.viewModelLifecycle as? AutoCloseable)?.close()
        graph = null
    }
}

@Inject
@ContributesBinding(
    AppScope::class,
    binding = binding<ViewModelProvider.Factory>(),
)
class AppViewModelFactory(
    val viewModelGraphFactory: ViewModelGraphExtension.Factory,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: KClass<T>,
        extras: CreationExtras,
    ): T =
        viewModelGraphFactory
            .create(extras)
            .let { viewModelGraph ->
                viewModelGraph.assistedFactoryProviders[modelClass]
                    ?.invoke()
                    ?.also { assistedFactory ->
                        return (assistedFactory.create(extras) as T)
                            .also { viewModel ->
                                addClosableViewModelGraphHolder(
                                    viewModel,
                                    viewModelGraph,
                                )
                            }
                    }

                viewModelGraph.viewModelProviders[modelClass]
                    ?.also { provider ->
                        return (provider() as T)
                            .also { viewModel ->
                                addClosableViewModelGraphHolder(
                                    viewModel,
                                    viewModelGraph,
                                )
                            }
                    }
                error(
                    "No view model of type ${modelClass::class.qualifiedName} was registered.",
                )
            }

    inline fun <reified VM, reified F> createManualAssistedViewModelFactory(
        factoryKlass: KClass<F>,
        extras: CreationExtras,
        crossinline factory: F.(CreationExtras) -> VM,
    ): ViewModelProvider.Factory
     where VM : ViewModel, F : ManualViewModelAssistedFactory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras,
            ): T =
                viewModelGraphFactory.create(extras).let { graph ->
                    val factoryKlass = F::class
                    val provider =
                        this@AppViewModelFactory.createManualAssistedFactory(
                            graph,
                            factoryKlass,
                        )

                    return (modelClass.cast(provider().factory(extras)) as T)
                        .also { viewModel -> addClosableViewModelGraphHolder(viewModel, graph) }
                }
        }

    @Suppress("UNCHECKED_CAST")
    fun <F : ManualViewModelAssistedFactory> createManualAssistedFactory(
        graph: ViewModelGraphExtension,
        factoryKlass: KClass<F>,
    ): () -> F =
        graph
            .manualAssistedFactoryProviders[factoryKlass] as? () -> F
            ?: error(
                "No assisted factory was found for the class '$factoryKlass'.",
            )
}

fun addClosableViewModelGraphHolder(
    viewModel: ViewModel,
    graph: ViewModelGraphExtension,
) {
    viewModel.addCloseable(ViewModelGraphHolder(graph))
}

val LocalAppViewModelFactory =
    staticCompositionLocalOf<ViewModelProvider.Factory> {
        error(
            "No view mode factory was provided.",
        )
    }
