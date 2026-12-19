package dev.timray.messager

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import dev.timray.messager.app.LocalAppViewModelFactory
import dev.timray.messager.app.MessageRAppView
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.NotificationIntent
import dev.timray.messager.services.NotificationService
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.ui.theme.MessageRTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.android.ActivityKey
import kotlinx.coroutines.CoroutineScope

@Inject
@ActivityKey
@ContributesIntoMap(AppScope::class, binding<Activity>())
class MainActivity(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    private val vmFactory: ViewModelProvider.Factory,
    private val clientIdStore: ClientIdStore,
) : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !clientIdStore.isLoaded }

        launchNotificationService()

        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(
                LocalAppViewModelFactory provides vmFactory,
            ) {
                MessageRTheme {
                    MessageRAppView()
                }
            }
        }
    }

    private fun launchNotificationService() {
        val intent =
            Intent(this, NotificationService::class.java)
                .apply {
                    action = NotificationIntent.START.toString()
                }

        startForegroundService(intent)
    }
}
