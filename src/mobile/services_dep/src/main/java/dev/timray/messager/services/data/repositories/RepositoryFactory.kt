package dev.timray.messager.services.data.repositories

interface RepositoryFactory<R : DataRepository> {
    fun getRemoteRepository(): R

    fun getLocalRepository(): R
}
