package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavEntryDecorator

interface RouteDecoratorsProvider {
    fun getRouteDecorators(key: RouteKey<*>): List<NavEntryDecorator<*>>
}