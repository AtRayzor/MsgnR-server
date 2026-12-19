package dev.timray.messager.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.ui.theme.LocalTheme

@Composable
fun BottomNavBaseScaffold(
    bottomNavBar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) = BaseScaffold {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            content()
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            bottomNavBar()
        }
    }
}

@Composable
fun SideNavRailBaseScaffold(
    sideNav: @Composable () -> Unit,
    content: @Composable () -> Unit,
) = BaseScaffold {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxHeight()) {
            sideNav()
        }
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

@Composable
private fun BaseScaffold(content: @Composable () -> Unit) {
    val theme = LocalTheme.current

    Surface(
        modifier =
            Modifier
                .background(theme.colorScheme.background)
                .fillMaxSize(),
    ) {
        content()
    }
}
