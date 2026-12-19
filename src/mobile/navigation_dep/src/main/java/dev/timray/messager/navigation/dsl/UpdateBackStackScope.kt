package dev.timray.messager.navigation.dsl

import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.NavDestinationKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey

object UpdateBackStackScope {
    fun List<BaseNavDestinationKey>.filterNotInGroup(groupKey: NavEntryGroupKey) =
        filter { it != groupKey }

    fun List<BaseNavDestinationKey>.filterInGroup(groupKey: NavEntryGroupKey) =
        filter { it == groupKey }

    fun List<BaseNavDestinationKey>.push(key: BaseNavDestinationKey): List<BaseNavDestinationKey> {
        val last = lastOrNull()
        if (last == key) return this

        return plusElement(key)
    }

    fun <G : NavEntryGroupKey> List<BaseNavDestinationKey>.popToGroup(
        groupKey: G,
        fallbackKey: NavDestinationKey<G>
    ): List<BaseNavDestinationKey> {
        val removeCount = takeLastWhile { it.group != groupKey }.size
        return if (removeCount != size) {
            take(size - removeCount)
        } else push(fallbackKey)
    }

    fun List<BaseNavDestinationKey>.pushMany(keys: List<BaseNavDestinationKey>) =
        plus(keys).dedupe()

    fun List<BaseNavDestinationKey>.dedupe() =
        groupBy { it }.map { it.value.last() }

    fun List<BaseNavDestinationKey>.lastGroup(): List<BaseNavDestinationKey> {
        val lastGroupKey = lastOrNull()?.group ?: return listOf()

        return takeLastWhile { it.group == lastGroupKey }
    }

    fun List<BaseNavDestinationKey>.dropLastGroup(): List<BaseNavDestinationKey> {
        val lastGroupKey = lastOrNull()?.group ?: return listOf()

        return dropLastWhile { it.group == lastGroupKey }
    }

    fun List<BaseNavDestinationKey>.splitGroups(): List<List<BaseNavDestinationKey>> {
        var accumulator = mutableListOf<BaseNavDestinationKey>()
        val splitAccumulator = mutableListOf<List<BaseNavDestinationKey>>()
        var currentGroup: NavEntryGroupKey? = null

        forEach {
            if (it.group != currentGroup) {
                currentGroup = it.group
                splitAccumulator.add(accumulator.toList())
                accumulator = mutableListOf()
            }

            accumulator.add(it)
        }

        return splitAccumulator
    }

    fun List<BaseNavDestinationKey>.moveGroupToLast(groupKey: NavEntryGroupKey): List<BaseNavDestinationKey> {
        val split = splitGroups()
        val lastIndexOfGroup = split.indexOfLast { it[0].group == groupKey }

        if (lastIndexOfGroup < 0) {
            return this
        }

        val startingGroup = split.slice(0..<lastIndexOfGroup)
        val endGroup = if (split.size - 1 > lastIndexOfGroup)
            split.slice((lastIndexOfGroup + 1)..split.lastIndex)
        else emptyList()
        val reordered = startingGroup.plus(endGroup).plusElement(split[lastIndexOfGroup])

        return reordered.flatten()
    }

    fun List<BaseNavDestinationKey>.dropLast() = dropLast(1)
}

