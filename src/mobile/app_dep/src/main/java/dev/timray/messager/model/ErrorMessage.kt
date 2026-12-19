package dev.timray.messager.model

import dev.timray.messager.navigation.keys.NavDestinationKey

data class ErrorMessage<K: NavDestinationKey<*>>(
  val sourceKey: K,
  val message: String,
)