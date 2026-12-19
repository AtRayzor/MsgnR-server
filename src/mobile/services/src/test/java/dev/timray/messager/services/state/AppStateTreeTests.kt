package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.RedirectPublisher
import dev.timray.messager.services.RedirectTarget
import dev.timray.messager.services.account.AuthTokensListener
import dev.timray.messager.services.account.DbUserInfoListener
import dev.timray.messager.services.events.AppEvent
import dev.timray.messager.statetree.StateTree
import dev.timray.messager.statetree.getTestSyncJob
import dev.timray.messager.utils.newCoroutineScope
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.datatest.withData
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.CapturingSlot
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class AppStateTreeTests :
    ShouldSpec({
        coroutineTestScope = true

        context("AppStateTreeProvider should correctly transition") {
            withData(createTestData()) { (events, expected, emitted) ->
                val testEventFlow = MutableSharedFlow<AppEvent>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                val stateTrace = mutableListOf<AppState>()
                val redirectSlot = slot<RedirectTarget>()
                var watchJob: Job? = null
                var testSyncJob: Job? = null
                val scope = newCoroutineScope(testCoroutineScheduler)

                try {
                    testCoroutineScheduler.advanceTimeBy(100.milliseconds)
                    delay(105.milliseconds)
                    val stateTree = appStateTreeFactory(scope, testEventFlow, redirectSlot)

                    watchJob =
                        launch {
                            stateTree.stateFlow.collect { state ->
                                stateTrace.add(state)
                            }
                        }

                    events.forEach { event ->
                        testSyncJob = stateTree.getTestSyncJob()
                        testEventFlow.emit(event)
                        testCoroutineScheduler.advanceUntilIdle()
                        testSyncJob.join()
                    }

                    stateTrace shouldContainExactly expected
                    redirectSlot.captured shouldBe emitted
                } finally {
                    scope.cancel()
                    watchJob?.cancel()
                    testSyncJob?.cancel()
                }
            }

            context("AppStateTreeProvider") {
                should("correctly transition from connected to disconnected") {
                    val scope = newCoroutineScope(testCoroutineScheduler)
                    val testEventFlow = MutableSharedFlow<AppEvent>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                    val redirectSlot = slot<RedirectTarget>()
                    var appEventJob: Job? = null
                    val stateTrace = mutableListOf<AppState>()
                    val initialState =
                        AppState.Running(
                            connection = ConnectionState.ServerAvailable,
                            account =
                                AccountState.ConnectedAuthorized.Onboarded(
                                    accountId = "",
                                    userInfo = onboardedUserInfo,
                                ),
                        )

                    try {
                        val stateTree =
                            appStateTreeFactory(
                                scope,
                                testEventFlow,
                                redirectSlot,
                                initialState = initialState,
                            )

                        appEventJob =
                            launch {
                                stateTree.stateFlow.collect { state ->
                                    stateTrace.add(state)
                                }
                            }

                        testEventFlow.emit(ConnectionEvent.ConnectionLost)
                        testCoroutineScheduler.advanceUntilIdle()

                        stateTrace.lastOrNull().shouldBeInstanceOf<AppState.Loading> { state ->
                            state.connection shouldBe ConnectionState.Disconnected
                        }
                    } finally {
                        appEventJob?.cancel()
                        scope.cancel()
                    }
                }

                should("correctly transition from authorized to unauthorized") {
                    val scope = newCoroutineScope(testCoroutineScheduler)
                    val testEventFlow = MutableSharedFlow<AppEvent>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                    val redirectSlot = slot<RedirectTarget>()
                    var appEventJob: Job? = null
                    val stateTrace = mutableListOf<AppState>()
                    val initialState =
                        AppState.Running(
                            connection = ConnectionState.ServerAvailable,
                            account =
                                AccountState.ConnectedAuthorized.Onboarded(
                                    accountId = "",
                                    userInfo = onboardedUserInfo,
                                ),
                        )

                    try {
                        val stateTree =
                            appStateTreeFactory(
                                scope,
                                testEventFlow,
                                redirectSlot,
                                initialState = initialState,
                            )

                        appEventJob =
                            launch {
                                stateTree.stateFlow.collect { state ->
                                    stateTrace.add(state)
                                }
                            }

                        testEventFlow.emit(AccountEvent.AuthenticationFailed)
                        testCoroutineScheduler.advanceUntilIdle()

                        stateTrace.lastOrNull().shouldBeInstanceOf<AppState.Running> { state ->
                            state.account shouldBe AccountState.Anonymous
                        }
                    } finally {
                        appEventJob?.cancel()
                        scope.cancel()
                    }
                }
            }
        }
    }) {
    private data class TestCaseData(
        val dispatchEvents: List<AppEvent>,
        val expectedTrace: List<AppState>,
        val emittedRedirectTarget: RedirectTarget,
        val initialState: AppState = AppState.Loading(),
    )

    private companion object {
        private fun appStateTreeFactory(
            scope: CoroutineScope,
            testEventFlow: Flow<AppEvent>,
            redirectSlot: CapturingSlot<RedirectTarget>,
            initialState: AppState = AppState.Loading(),
        ): StateTree<AppState> {
            val appEventSource =
                mockk<AppEventSource> {
                    every { subscribeByContext() } returns testEventFlow
                }
            val redirectDispatcher =
                mockk<RedirectPublisher> {
                    every { publish(capture(redirectSlot)) } returns Unit
                }
            val userInfoListener =
                mockk<DbUserInfoListener> {
                    every { start() } returns Unit
                    every { stop() } returns Unit
                }
            val tokenListener =
                mockk<AuthTokensListener> {
                    every { start() } returns Unit
                    every { stop() } returns Unit
                }

            val connectedAndLoadedBranch =
                ConnectedAndLoadedAuthStateBranch(
                    dispatcher = redirectDispatcher,
                    userInfoListener = userInfoListener,
                )

            val connectedStateBranch =
                ConnectedStateAuthBranch(
                    tokensListener = tokenListener,
                    connectedAndLoadedAuthStateBranch = connectedAndLoadedBranch,
                    redirectDispatcher = redirectDispatcher,
                )

            val disconnectedStateAuthBranch =
                DisconnectedStateAuthBranch(
                    authTokensListener = tokenListener,
                    userinfoListener = userInfoListener,
                    redirectDispatcher = redirectDispatcher,
                )

            val provider =
                StateTreeProvider(
                    scope = scope,
                    appEventSource = appEventSource,
                    connectedStateAuthBranch = connectedStateBranch,
                    disconnectedStateAuthBranch = disconnectedStateAuthBranch,
                )

            provider.initialTestState = initialState

            return provider.stateTree
        }

        val onboardedUserInfo =
            UserInfo.Onboarded(
                displayName = "",
                email = "",
                resourceId = "",
                profileId = "",
                avatarPhoto = null,
                accountStatus = AccountStatus.Active,
                emailStatus = EmailStatus.Verified,
            )

        fun createConnectedUserTestInfo() =
            listOf(
                UserInfo.NotOnboarded.AccountSuspended(
                    email = "",
                    resourceId = "",
                    emailStatus = EmailStatus.Verified,
                ),
                UserInfo.NotOnboarded.EmailUnverified(
                    email = "",
                    resourceId = "",
                ),
                UserInfo.NotOnboarded.RequiresOnboarding(
                    email = "",
                    resourceId = "",
                    emailStatus = EmailStatus.Verified,
                ),
                onboardedUserInfo,
            )

        fun createTestData() =
            createConnectedUserTestInfo()
                .map { info ->
                    TestCaseData(
                        dispatchEvents =
                            listOf(
                                ConnectionEvent.ConnectionConfirmed,
                                AccountEvent.CheckingCredentials,
                                AccountEvent.AuthenticationSuccessful("", ""),
                                AccountEvent.ConnectedUserInfoLoaded(info),
                            ),
                        expectedTrace =
                            listOf(
                                AppState.Loading(connection = ConnectionState.CheckingConnection),
                                AppState.Loading(connection = ConnectionState.ServerAvailable),
                                AppState.Loading(connection = ConnectionState.ServerAvailable, account = AccountState.Authorizing),
                                AppState.Loading(
                                    connection = ConnectionState.ServerAvailable,
                                    account =
                                        AccountState.ConnectedAuthorized.LoadingInfo(
                                            accountId = "",
                                            resourceId = "",
                                        ),
                                ),
                                AppState.Running(
                                    connection = ConnectionState.ServerAvailable,
                                    account =
                                        when (info) {
                                            is UserInfo.NotOnboarded.NotOnboarded -> {
                                                AccountState.ConnectedAuthorized.NotOnboarded(accountId = "", userInfo = info)
                                            }

                                            is UserInfo.Onboarded -> {
                                                AccountState.ConnectedAuthorized.Onboarded(userInfo = info, accountId = "")
                                            }
                                        },
                                ),
                            ),
                        emittedRedirectTarget =
                            when (info) {
                                is UserInfo.NotOnboarded.AccountSuspended -> {
                                    RedirectTarget.ACCOUNT_SUSPENDED_SCREEN
                                }

                                is UserInfo.NotOnboarded.EmailModified, is UserInfo.NotOnboarded.EmailUnverified -> {
                                    RedirectTarget.EMAIL_VALIDATION_SCREEN
                                }

                                is UserInfo.NotOnboarded.RequiresOnboarding -> {
                                    RedirectTarget.ONBOARDING_SCREEN
                                }

                                is UserInfo.Onboarded -> {
                                    RedirectTarget.AUTHORIZED_DEFAULT_SCREEN
                                }
                            },
                    )
                } +
                TestCaseData(
                    dispatchEvents =
                        listOf(
                            ConnectionEvent.ConnectionConfirmed,
                            AccountEvent.CheckingCredentials,
                            AccountEvent.AuthenticationFailed,
                        ),
                    expectedTrace =
                        listOf(
                            AppState.Loading(connection = ConnectionState.CheckingConnection),
                            AppState.Loading(connection = ConnectionState.ServerAvailable),
                            AppState.Loading(connection = ConnectionState.ServerAvailable, account = AccountState.Authorizing),
                            AppState.Running(
                                connection = ConnectionState.ServerAvailable,
                                account = AccountState.Anonymous,
                            ),
                        ),
                    emittedRedirectTarget = RedirectTarget.UNAUTHORIZED_DEFAULT_SCREEN,
                ) +
                TestCaseData(
                    dispatchEvents =
                        listOf(
                            ConnectionEvent.ConnectionNotFound,
                            AccountEvent.CheckingCredentials,
                            AccountEvent.AuthenticationSuccessful(accountId = "", resourceId = ""),
                            AccountEvent.OfflineUserInfoLoaded(onboardedUserInfo),
                        ),
                    expectedTrace =
                        listOf(
                            AppState.Loading(connection = ConnectionState.CheckingConnection),
                            AppState.Loading(connection = ConnectionState.Disconnected),
                            AppState.Loading(connection = ConnectionState.Disconnected, account = AccountState.Authorizing),
                            AppState.Loading(
                                connection = ConnectionState.Disconnected,
                                account = AccountState.OfflineAuthorized.LoadingInfo(accountId = "", resourceId = ""),
                            ),
                            AppState.Running(
                                connection = ConnectionState.Disconnected,
                                account = AccountState.OfflineAuthorized.InfoLoaded.Onboarded(userInfo = onboardedUserInfo, accountId = ""),
                            ),
                        ),
                    emittedRedirectTarget = RedirectTarget.AUTHORIZED_DEFAULT_SCREEN,
                ) +
                TestCaseData(
                    dispatchEvents =
                        listOf(
                            ConnectionEvent.ConnectionNotFound,
                            AccountEvent.CheckingCredentials,
                            AccountEvent.AuthenticationFailed,
                        ),
                    expectedTrace =
                        listOf(
                            AppState.Loading(connection = ConnectionState.CheckingConnection),
                            AppState.Loading(connection = ConnectionState.Disconnected),
                            AppState.Loading(connection = ConnectionState.Disconnected, account = AccountState.Authorizing),
                            AppState.Running(
                                connection = ConnectionState.Disconnected,
                                account = AccountState.Anonymous,
                            ),
                        ),
                    emittedRedirectTarget = RedirectTarget.UNAUTHORIZED_DEFAULT_SCREEN,
                )
    }
}
