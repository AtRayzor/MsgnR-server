package dev.timray.messager.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.deeplink.invoke

private val looseConstraints = Constraints()

object FabLayoutDefaults {
    val padding: PaddingValues = PaddingValues(16.dp)
}

enum class FabPosition {
    BOTTOM,
    CENTER,
    ANCHORED,
}

@Composable
fun FabLayout(
    fabPadding: PaddingValues = FabLayoutDefaults.padding,
    fabPosition: FabPosition = FabPosition.ANCHORED,
    floatingActionButton: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val fabContent: @Composable () -> Unit =
        remember(floatingActionButton) { { Box { floatingActionButton() } } }
    val bodyContent: @Composable () -> Unit = remember(content) { { Box { content() } } }

    Box(modifier = Modifier.fillMaxSize()) {
        SubcomposeLayout { constraints ->
            val paddingValuesPx = fabPadding.calculatePaddingValuesPx()

            val fabPlaceable =
                subcompose(FabLayoutSlot.FAB, fabContent)
                    .first()
                    .measure(looseConstraints)
            val bodyMeasurable = subcompose(FabLayoutSlot.BODY_CONTENT, bodyContent).first()
            val fabMinRequiredVerticalSpace =
                paddingValuesPx.top + fabPlaceable.height + paddingValuesPx.bottom
            val bodyConstraints =
                computeLayoutHeightConstraints(
                    position = fabPosition,
                    baseConstraints = constraints,
                    minRequiredFabHeight = fabMinRequiredVerticalSpace,
                )
            val bodyContentPlaceable = bodyMeasurable.measure(bodyConstraints)
            val fabOffset =
                computeFabPosition(
                    fabPosition,
                    constraints,
                    paddingValuesPx,
                    fabPlaceable,
                    bodyContentPlaceable.height,
                )

            layout(width = constraints.maxWidth, height = constraints.maxHeight) {
                bodyContentPlaceable.place(0, 0)
                fabPlaceable.place(fabOffset)
            }
        }
    }
}

context(scope: SubcomposeMeasureScope)
private fun PaddingValues.calculatePaddingValuesPx(): PaddingValuesPx =
    with(scope) {
        PaddingValuesPx(
            left = calculateLeftPadding(LayoutDirection.Ltr).roundToPx(),
            right = calculateRightPadding(LayoutDirection.Ltr).roundToPx(),
            top = calculateTopPadding().roundToPx(),
            bottom = calculateBottomPadding().roundToPx(),
        )
    }

private data class PaddingValuesPx(
    val left: Int,
    val right: Int,
    val top: Int,
    val bottom: Int,
)

private fun SubcomposeMeasureScope.computeFabPosition(
    fabPosition: FabPosition,
    constraints: Constraints,
    padding: PaddingValuesPx,
    fab: Placeable,
    contentHeight: Int,
): IntOffset {
    val x = constraints.maxWidth - fab.width - padding.right

    return when (fabPosition) {
        FabPosition.BOTTOM -> {
            IntOffset(x = x, y = constraints.maxHeight - fab.height - padding.bottom)
        }

        FabPosition.CENTER -> {
            IntOffset(x = x, y = (constraints.maxHeight - fab.height) / 2)
        }

        FabPosition.ANCHORED -> {
            IntOffset(x = x, y = contentHeight + padding.top)
        }
    }
}

private fun computeLayoutHeightConstraints(
    position: FabPosition,
    baseConstraints: Constraints,
    minRequiredFabHeight: Int,
) = when (position) {
    FabPosition.CENTER -> {
        baseConstraints
    }

    else -> {
        val heightConstraint = baseConstraints.maxHeight - minRequiredFabHeight
        baseConstraints.copy(maxHeight = heightConstraint)
    }
}

private enum class FabLayoutSlot {
    FAB,
    BODY_CONTENT,
}

@Preview
@Composable
fun FabLayoutPreview() {
    Box(modifier = Modifier.fillMaxSize()) {
        FabLayout(floatingActionButton = {
            FloatingActionButton(onClick = {}) {
                Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
            }
        }) {
            Box(modifier = Modifier.background(color = Color.Cyan).fillMaxWidth().height(200.dp))
        }
    }
}
