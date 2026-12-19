package dev.timray.messager.di

import androidx.lifecycle.viewmodel.CreationExtras
import dev.timray.messager.app.ViewModelLifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.MetroViewModelMultibindings
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@GraphExtension(ViewModelScope::class)
interface ViewModelGraphExtension : MetroViewModelMultibindings {
    val viewModelLifecycle: ViewModelLifecycle

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    interface Factory {
        fun create(
            @Provides extras: CreationExtras,
        ): ViewModelGraphExtension
    }
}
