package dev.timray.messager.services.account

interface AccountEventDispatcher {
    fun dispatch(event: AccountEvent)
}
