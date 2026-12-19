package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.account.UserInfoCache
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.events.UserInfoEvent
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.ConnectionState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class UserInfoListenerTask(
    private val userInfoCache: UserInfoCache,
    private val eventDispatcher: EventDispatcher,
) : ConditionalBackgroundTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        userInfoCache.userInfoFlow.collect { info ->
            when (info) {
                is UserInfo.Loaded -> {
                    Log.d("UserInfoListener", "User info found.")
                    eventDispatcher.dispatch(UserInfoEvent.UserInfoFound(info))
                }

                UserInfo.NotFound -> {
                    if (context.state.account is AccountState.InfoLoaded) {
                        context.updateState { current ->
                            AppState.Error(
                                "The user's account information has been unloaded.",
                                previousState = current as AppState.NotError,
                            )
                        }
                    }

                    Log.d("UserInfoListener", "User info NOT found.")
                    eventDispatcher.dispatch(UserInfoEvent.UserInfoNotFound)
                }

                UserInfo.Loading -> {
                    Log.d("UserInfoListener", "User info is loading.")
                }
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            (
                context.state.account is AccountState.InfoLoaded ||
                    context.state.account is AccountState.LoadingInfo
            ) &&
            context.state.connection is ConnectionState.Running
}
