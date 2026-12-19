package dev.timray.messager.services.account

import dev.timray.messager.services.state.AccessKey
import javax.inject.Inject
import javax.inject.Singleton

interface AccessKeyProvider {
    val accessKey: AccessKey?
}

@Singleton
internal class AccessKeyInMemoryStore @Inject constructor() : AccessKeyProvider {
    var mutableAccessKey: AccessKey? = null

    override val accessKey: AccessKey?
        get() = mutableAccessKey
}