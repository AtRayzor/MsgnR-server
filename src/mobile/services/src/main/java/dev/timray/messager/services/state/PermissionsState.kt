package dev.timray.messager.services.state

import dev.timray.messager.utils.utils.dedupe
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

enum class AppPermission {
    CONTACTS,
    CAMERA,
}

data class PermissionsState(
    val permissions: List<AppPermission> = emptyList(),
)

interface PermissionsStateProvider {
    val appPermissionStateFlow: Flow<PermissionsState>

    val permissionsState: PermissionsState

    fun hasPermission(permission: AppPermission): Boolean
}

interface PermissionsStateStore : PermissionsStateProvider {
    fun addPermission(permission: AppPermission)

    fun removePermission(permission: AppPermission)
}

@BindingContainer
@ContributesTo(AppScope::class)
object PermissionStateAppGraphContributions {
    @Provides
    @SingleIn(AppScope::class)
    fun providesPermissionStateProvider(impl: PermissionsStateStore): PermissionsStateProvider =
        impl

    @Provides
    @SingleIn(AppScope::class)
    fun providesPermissionStateStore(): PermissionsStateStore = PermissionsStateStoreImpl()
}

private class PermissionsStateStoreImpl :
    PermissionsStateStore,
    PermissionsStateProvider {
    override val appPermissionStateFlow: Flow<PermissionsState>
        field = MutableStateFlow(PermissionsState())

    override val permissionsState: PermissionsState = appPermissionStateFlow.value

    override fun hasPermission(permission: AppPermission) =
        permissionsState.permissions.contains(permission)

    override fun addPermission(permission: AppPermission) {
        appPermissionStateFlow.update { state ->
            state.copy(permissions = (state.permissions + permission).dedupe())
        }
    }

    override fun removePermission(permission: AppPermission) {
        appPermissionStateFlow.update { state ->
            state.copy(permissions = state.permissions.filter { perm -> perm != permission })
        }
    }
}
