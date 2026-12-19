package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.account.AccountDataLoader
import dev.timray.messager.services.account.DbUserInfoListener
import dev.timray.messager.services.events.UserInfoEvent
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.services.state.mapLoaded
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenUserInfoLoadingFailedAndServerAvailable(
    private val accountDataLoader: AccountDataLoader,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        Log.d("Tasks-info", "Attempting to fetch user info from remote server.")
        accountDataLoader.loadNew()
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading &&
            context.state.account is AccountState.LoadingInfo &&
            context.state.connection is ConnectionState.ServerAvailable &&
            context.event is UserInfoEvent.UserInfoNotFound
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenUserInfoLoadingFailedAndServerNotAvailable(
    private val accountDataLoader: AccountDataLoader,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.Loading
        Log.d("Tasks-info", "User info cannot be fetched because the server is not available.")
        context.updateState {
            AppState.Error(message = "The user's info could not be loaded", previousState = state)
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading &&
            context.state.account is AccountState.LoadingInfo &&
            context.state.connection is ConnectionState.Disconnected &&
            context.event is UserInfoEvent.UserInfoNotFound
}

/*@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenUserInfoFetchFailed(
    private val accountDataLoader: AccountDataLoader,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading &&
                context.state.account is AccountState.InfoLoaded &&
                context.event is UserInfoEvent.
}*/

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenUserInfoLoadingSuccessful(
    private val accountDataLoader: AccountDataLoader,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.Loading
        val account = state.account as AccountState.LoadingInfo
        val event = context.event as UserInfoEvent.UserInfoFound

        Log.d("Tasks-info", "User info of type '${event.info::class}' has been loaded.")
        context.updateState {
            event
                .info
                .mapLoaded(account.accountId)
                .let { updatedAccount ->
                    AppState.Running(account = updatedAccount, connection = state.connection)
                }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading &&
            context.state.account is AccountState.LoadingInfo &&
            context.state.connection is ConnectionState.Running &&
            context.event is UserInfoEvent.UserInfoFound
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenUserOnboardingSuccessful(
    private val accountDataLoader: AccountDataLoader,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.Running
        val account = state.account as AccountState.InfoLoaded.NotOnboarded
        val info = (context.event as UserInfoEvent.UserInfoFound).info as UserInfo.Onboarded

        Log.d("Tasks-info", "The user has been successfully onboarded.")
        context.updateState {
            state.copy(
                account =
                    AccountState.InfoLoaded.Onboarded(
                        userInfo = info,
                        accountId = account.accountId,
                        resourceId = account.resourceId,
                    ),
            )
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Running &&
            context.state.account.let { account ->
                account is AccountState.InfoLoaded.NotOnboarded &&
                    account.userInfo is UserInfo.NotOnboarded.RequiresOnboarding
            } &&
            context.event.let { event ->
                event is UserInfoEvent.UserInfoFound &&
                    event.info is UserInfo.Onboarded
            }
}
