package dev.timray.messager.model.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.timray.messager.services.UserManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignOutViewModel @Inject constructor(private val userManager: UserManager) : ViewModel() {
    fun signOut() = viewModelScope.launch { userManager.signOut() }
}