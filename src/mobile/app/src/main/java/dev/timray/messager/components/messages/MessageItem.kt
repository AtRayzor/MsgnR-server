package dev.timray.messager.components.messages

import android.icu.util.Measure
import android.os.Message
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.constraintlayout.compose.ConstraintLayout
import kotlin.math.min

@Composable
context(context: MessagesListContext, scope: MessageListItemScopeImpl)
internal fun MessageItem(
    modifier: Modifier = Modifier,
) {
    val leadingContent = scope.provider.leading
    val content = scope.provider.content
    val trailingContent = scope.provider.trailing

    SubcomposeLayout() { containerConstraints ->
        val supportingContentMaxWidth = context.gutterWidth.roundToPx()
        val measuredMainContentItem = measureMainContent(containerConstraints, content)
        val contentHeight = measuredMainContentItem?.placeable?.measuredHeight ?: 0
        val supportingContentConstraints =
            Constraints(maxWidth = supportingContentMaxWidth, maxHeight = contentHeight)
        val (measuredLeadingContentItem, measuredTrailingContentItem) = measureSupportingItems(
            constraints = supportingContentConstraints,
            leadingContent,
            trailingContent
        )
        val measuredItems = if (measuredMainContentItem != null)
            MeasuredContentItems(
                leading = measuredLeadingContentItem,
                content = measuredMainContentItem,
                trailing = measuredTrailingContentItem
            )
        else null
        val measuredItemsWithOffsets =
            context.run {
                scope.run {
                    this@SubcomposeLayout.run {
                        setOffsetValues(measuredItems, containerConstraints.maxWidth)
                    }
                }
            }

        val (width, height) =
            if (measuredItemsWithOffsets != null)
                containerConstraints.maxWidth to measuredItemsWithOffsets.content.placeable.measuredHeight
            else 0 to 0

        layout(width, height) {
            measuredItemsWithOffsets?.place()
        }
    }
}

internal data class MeasuredItem(val placeable: Placeable, val offset: IntOffset = IntOffset(0, 0))

internal data class MeasuredContentItems(
    val leading: MeasuredItem?,
    val content: MeasuredItem,
    val trailing: MeasuredItem?,
) {
    context(measureScope: SubcomposeMeasureScope, placementScope: Placeable.PlacementScope)
    fun place() = measureScope.run {
        placementScope.run {
            leading?.placeable?.place(leading.offset)
            content.placeable.place(content.offset)
            trailing?.placeable?.place(trailing.offset)
        }
    }
}


context(context: MessagesListContext, scope: MessageListItemScopeImpl)
internal fun SubcomposeMeasureScope.setOffsetValues(
    measuredItems: MeasuredContentItems?,
    containerWidth: Int,
): MeasuredContentItems? {
    if (measuredItems == null) return null
    val padding = context.horizontalPadding.roundToPx()
    val gap = context.contentGap.roundToPx()
    val leading = measuredItems.leading
    val mainContent = measuredItems.content
    val trailing = measuredItems.trailing
    val height = mainContent.placeable.measuredHeight
    var currentOffset = 0
    val leadingOffsetDisplacement =
        if (leading != null) leading.placeable.measuredWidth + gap
        else 0
    val mainContentOffsetDisplacement = mainContent.placeable.measuredWidth + gap

    if (!scope.isReversed) {
        currentOffset = padding
        val leadingContentOffset = leading.let {
            if (it == null) return@let null
            val offset = IntOffset(
                x = currentOffset,
                y = (height - it.placeable.measuredHeight) - 2.dp.roundToPx()
            )
            currentOffset += leadingOffsetDisplacement
            offset
        }
        val contentOffset = IntOffset(x = currentOffset, y = 0)
        currentOffset += mainContentOffsetDisplacement
        val trailingOffset = if (trailing != null) IntOffset(
            x = currentOffset,
            y = (height - trailing.placeable.measuredHeight) / 2
        )
        else null

        return measuredItems
            .copy(
                leading =
                    if (leadingContentOffset != null)
                        measuredItems.leading?.copy(offset = leadingContentOffset)
                    else null,
                content = measuredItems.content.copy(offset = contentOffset),
                trailing = if (trailingOffset != null)
                    measuredItems.trailing?.copy(offset = trailingOffset)
                else null,
            )
    }

    currentOffset = containerWidth - padding
    val leadingContentOffset = leading.let {
        if (it == null) return@let null
        val offset = IntOffset(
            x = currentOffset - it.placeable.width,
            y = (height - it.placeable.measuredHeight - 2.dp.roundToPx())
        )
        currentOffset -= leadingOffsetDisplacement
        offset
    }
    val mainContentOffset = IntOffset(x = currentOffset - mainContent.placeable.width, y = 0)
    currentOffset -= mainContentOffsetDisplacement
    val trailingContentOffset =
        if (trailing != null)
            IntOffset(
                x = currentOffset - trailing.placeable.width,
                y = (height - trailing.placeable.measuredHeight) / 2
            )
        else null

    return measuredItems
        .copy(
            leading =
                if (leadingContentOffset != null)
                    measuredItems.leading?.copy(offset = leadingContentOffset)
                else null,
            content = measuredItems.content.copy(offset = mainContentOffset),
            trailing = if (trailingContentOffset != null)
                measuredItems.trailing?.copy(offset = trailingContentOffset)
            else null,
        )

}

internal fun SubcomposeMeasureScope.measureMainContent(
    containerConstraints: Constraints,
    content: (@Composable () -> Unit)?
): MeasuredItem? {
    if (content == null) return null
    val measurable = subcompose("main", content).firstOrNull() ?: return null
    val maxWidth = (containerConstraints.maxWidth * 0.80f).fastRoundToInt()
    val estimatedWidth = (2.5f * measurable.maxIntrinsicHeight(maxWidth)).fastRoundToInt()
    val width = min(maxWidth, estimatedWidth)
    val restrictedWidthConstraints = containerConstraints.copy(maxWidth = width)
    val placeable = measurable.measure(restrictedWidthConstraints)

    return MeasuredItem(placeable = placeable)
}

internal fun SubcomposeMeasureScope.measureSupportingItems(
    constraints: Constraints?,
    leadingContent: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?,
): Pair<MeasuredItem?, MeasuredItem?> {
    if (constraints == null) return null to null
    val leadingContentPlaceable =
        if (leadingContent != null)
            subcompose("leading", leadingContent)
                .firstOrNull()
                ?.measure(constraints)
        else null
    val trailingContentPlaceable =
        if (trailingContent != null)
            subcompose("trailing", trailingContent)
                .firstOrNull()
                ?.measure(constraints)
        else null
    val leadingContentItem =
        if (leadingContentPlaceable != null)
            MeasuredItem(placeable = leadingContentPlaceable)
        else null
    val trailingContentItem =
        if (trailingContentPlaceable != null)
            MeasuredItem(placeable = trailingContentPlaceable)
        else null

    return leadingContentItem to trailingContentItem
}
