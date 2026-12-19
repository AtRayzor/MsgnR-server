package dev.timray.messager.model

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

abstract class IntentHandlerViewModelBase<S : Any, I : Any>(
    viewModelScope: CoroutineScope,
) : ViewModel() {
    abstract val state: StateFlow<S>

    abstract fun handle(intent: I)
}
