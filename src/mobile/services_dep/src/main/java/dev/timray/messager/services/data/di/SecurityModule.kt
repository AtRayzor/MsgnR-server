package dev.timray.messager.services.data.di

import dev.timray.messager.data.security.RefreshTokenStoreImpl
import dev.timray.messager.services.security.RefreshTokenStore

interface SecurityModule {
    fun bindsRefreshTokenProvider(impl: RefreshTokenStoreImpl): RefreshTokenStore
}
