package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AccountNavDestinationKey
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.services.account.AccountEvent
import dev.timray.messager.services.account.AccountEventSource
import dev.timray.messager.services.account.ConnectedAccountManager
import dev.timray.messager.services.account.DbUserInfoListener
import dev.timray.messager.services.account.trySetAsConnected
import dev.timray.messager.services.account.trySetAsDisconnected
import dev.timray.messager.services.connection.ConnectionState
import dev.timray.messager.statetree.builder.CompositeStateBuilderScope
import dev.timray.messager.statetree.builder.doActivity
import dev.timray.messager.statetree.builder.onExit
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.typedStateTree
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filterIsInstance
import javax.inject.Inject

class StateTreeProvider
    @Inject
    constructor(
        @AppCoroutineScope scope: CoroutineScope,
        private val accountEventSource: AccountEventSource,
        private val appEventSource: AppEventSource,
        private val connectedStateAuthBranch: ConnectedStateAuthBranch,
    ) {
        val stateTree =
            stateTreeFactory(scope)
                .apply {
                    addEventFlow(accountEventSource.eventFlow)
                    addEventFlow(appEventSource.eventFlow)
                }

        private fun stateTreeFactory(coroutineScope: CoroutineScope) =
            typedStateTree<AppState>(
                coroutineScope = coroutineScope,
                initialState = AppState.Loading(),
            ) {
                addCompositeState {
                    onTick { Status.RUNNING }

                    doActivity {
                        eventFlow.filterIsInstance<ConnectionEvent>().collect { connectionEvent ->
                            updateState { current ->
                                when (connectionEvent) {
                                    ConnectionEvent.ConnectionLost, ConnectionEvent.ConnectionConfirmed -> current.trySetAsConnected()
                                    ConnectionEvent.ConnectionNotFound -> current.trySetAsDisconnected()
                                }
                            }
                        }
                    }

                    addRepeater {
                        startOnFailure()
                        repeatUntilCount(1)

                        addFallback {
                            addCompositeState {
                                onTick {
                                    when (state.connection) {
                                        is ConnectionState.ServerAvailable -> Status.RUNNING
                                        else -> Status.FAILURE
                                    }
                                }

                                addCompositeState {
                                }
                            }

                            addCompositeState {
                                onTick {
                                    when (state.connection) {
                                        ConnectionState.Disconnected -> Status.RUNNING
                                        else -> Status.FAILURE
                                    }
                                }

                                addCompositeState {
                                    connectedStateAuthBranch.build()
                                }
                            }
                        }
                    }
                }
            }
    }

class ConnectedStateAuthBranch
    @Inject
    constructor(
        private val connectedAccountManager: ConnectedAccountManager,
        private val connectedAndLoadedAuthStateBranch: ConnectedAndLoadedAuthStateBranch,
    ) : CompositeStateProvider<AppState> {
        override fun CompositeStateBuilderScope<AppState>.builder() {
            onEntry {
                connectedAccountManager.start()
            }

            onExit { connectedAccountManager.stop() }

            addCompositeState {
                onTick { Status.RUNNING }

                doActivity {
                    eventFlow
                        .filterIsInstance<AccountEvent>()
                        .collect { accountEvent ->
                            updateState { current ->
                                when (accountEvent) {
                                    AccountEvent.AuthenticationFailed if current is AppState.Loading -> {
                                        AppState.Running(connection = ConnectionState.ServerAvailable, account = AccountState.Anonymous)
                                    }

                                    AccountEvent.AuthenticationRevoked if current is AppState.Running -> {
                                        current.copy(account = AccountState.Anonymous)
                                    }

                                    AccountEvent.AuthenticationStarted if current is AppState.Loading -> {
                                        current.copy(account = AccountState.Authorizing)
                                    }

                                    is AccountEvent.ConnectedAuthenticationSuccessful if current is AppState.Loading -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.LoadingInfo(
                                                    accountId = accountEvent.accountId,
                                                    resourceId = accountEvent.resourceId,
                                                ),
                                        )
                                    }

                                    is AccountEvent.ConnectedUserInfoLoaded
                                    if current is AppState.Loading &&
                                        current.account is AccountState.ConnectedAuthorized.LoadingInfo -> {
                                        val account = current.account
                                        val accountState =
                                            when (val userInfo = accountEvent.info) {
                                                is UserInfo.NotOnboarded.ConnectedNotOnboarded -> {
                                                    AccountState.ConnectedAuthorized.NotOnboarded(
                                                        accountId = account.accountId,
                                                        userInfo = userInfo,
                                                    )
                                                }

                                                is UserInfo.Onboarded -> {
                                                    AccountState.ConnectedAuthorized.Onboarded(
                                                        accountId = account.accountId,
                                                        userInfo = userInfo,
                                                    )
                                                }
                                            }
                                        AppState.Running(connection = ConnectionState.ServerAvailable, account = accountState)
                                    }

                                    is AccountEvent.OnboardingCompleted
                                    if current is AppState.Running && current.account is AccountState.ConnectedAuthorized.InfoLoaded -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.Onboarded(
                                                    accountId = current.account.accountId,
                                                    userInfo = accountEvent.info,
                                                ),
                                        )
                                    }

                                    AccountEvent.NewUserEmailConfirmed if current is AppState.Running &&
                                        current.account is AccountState.ConnectedAuthorized.NotOnboarded &&
                                        current.account.userInfo is UserInfo.NotOnboarded.EmailRequiresVerification -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.NotOnboarded(
                                                    accountId = current.account.accountId,
                                                    userInfo =
                                                        UserInfo.NotOnboarded.RequiresOnboarding(
                                                            email = current.account.userInfo.email,
                                                            resourceId = current.account.userInfo.resourceId,
                                                            emailStatus = EmailStatus.Verified,
                                                        ),
                                                ),
                                        )
                                    }

                                    is AccountEvent.UserSuspended
                                    if current is AppState.Running &&
                                        current.account is AccountState.ConnectedAuthorized.InfoLoaded -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.NotOnboarded(
                                                    accountId = current.account.accountId,
                                                    userInfo =
                                                        UserInfo.NotOnboarded.AccountSuspended(
                                                            email = current.account.userInfo.email,
                                                            resourceId = accountEvent.info.resourceId,
                                                            emailStatus = accountEvent.info.emailStatus,
                                                        ),
                                                ),
                                        )
                                    }

                                    is AccountEvent.ModifiedEmailConfirmed
                                    if current is AppState.Running &&
                                        current.account is AccountState.ConnectedAuthorized.NotOnboarded -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.Onboarded(
                                                    accountId = current.account.accountId,
                                                    userInfo = accountEvent.userInfo,
                                                ),
                                        )
                                    }

                                    is AccountEvent.UserOnboarded
                                    if current is AppState.Running &&
                                        current.account is AccountState.ConnectedAuthorized.NotOnboarded &&
                                        current.account.userInfo is UserInfo.NotOnboarded.RequiresOnboarding -> {
                                        current.copy(
                                            account =
                                                AccountState.ConnectedAuthorized.Onboarded(
                                                    accountId = current.account.accountId,
                                                    userInfo = accountEvent.info,
                                                ),
                                        )
                                    }

                                    else -> {
                                        current
                                    }
                                }
                            }
                        }
                }

                addSequence {
                    addLeafState {
                        onTick {
                            when (state.account) {
                                is AccountState.Authorizing -> {
                                    Status.RUNNING
                                }

                                else -> {
                                    Status.SUCCESS
                                }
                            }
                        }
                    }

                    addSucceeder {
                        addRepeater {
                            startOnFailure()
                            repeatUntilCount(1)

                            addFallback {
                                addCompositeState {
                                    connectedAndLoadedAuthStateBranch.build()
                                }

                                addLeafState {
                                    onTick {
                                        when (state) {
                                            is AccountState.Unauthorized -> Status.RUNNING
                                            else -> Status.FAILURE
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

class ConnectedAndLoadedAuthStateBranch
    @Inject
    constructor(
        private val navigator: Navigator,
        private val userInfoListener: DbUserInfoListener,
    ) : CompositeStateProvider<AppState> {
        override fun CompositeStateBuilderScope<AppState>.builder() {
            onTick { Status.RUNNING }

            onEntry {
                userInfoListener.start()
            }

            onExit { userInfoListener.stop() }

            addSequence {
                addLeafState {
                    onTick {
                        val account = state.account as AccountState.ConnectedAuthorized
                        when (account.userInfo) {
                            is UserInfo.Loaded -> Status.SUCCESS
                            else -> Status.RUNNING
                        }
                    }
                }

                addFallback {
                    addLeafState {
                        onTick {
                            when (val account = state.account) {
                                is AccountState.ConnectedAuthorized.NotOnboarded
                                if account.userInfo is UserInfo.NotOnboarded.AccountSuspended -> Status.RUNNING

                                else -> Status.FAILURE
                            }
                        }

                        onEntry {
                            navigator.navigate {
                                updateStack { stack -> stack.push(AccountNavDestinationKey.AccountSuspendedNavDestination) }
                            }
                        }
                    }

                    addLeafState {
                        onTick {
                            when (val account = state.account) {
                                is AccountState.ConnectedAuthorized.NotOnboarded
                                if account.userInfo is UserInfo.NotOnboarded.EmailRequiresVerification -> {
                                    Status.RUNNING
                                }

                                else -> {
                                    Status.FAILURE
                                }
                            }
                        }

                        onEntry {
                            navigator.navigate {
                                updateStack { stack -> stack.push(AccountNavDestinationKey.AccountVerificationNavDestination) }
                            }
                        }
                    }

                    addLeafState {
                        onTick {
                            when (val account = state.account) {
                                is AccountState.ConnectedAuthorized.NotOnboarded
                                if account.userInfo is UserInfo.NotOnboarded.RequiresOnboarding -> Status.RUNNING

                                else -> Status.FAILURE
                            }
                        }

                        onEntry {
                            navigator.navigate {
                                updateStack { stack -> stack.push(AccountNavDestinationKey.OnboardingNavDestination) }
                            }
                        }
                    }

                    addLeafState {
                        onTick {
                            when (state.account) {
                                is AccountState.ConnectedAuthorized.Onboarded -> {
                                    Status.RUNNING
                                }

                                else -> {
                                    Status.FAILURE
                                }
                            }
                        }

                        onEntry {
                            val account = state.account as AccountState.ConnectedAuthorized.InfoLoaded

                            navigator.navigate {
                                updateStack { stack -> stack.push(ChatNavDestinationKey.ChatList(account.userInfo.resourceId)) }
                            }
                        }
                    }
                }
            }
        }
    }
