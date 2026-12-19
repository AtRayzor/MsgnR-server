package dev.timray.messager.services

import dev.timray.messager.services.tasks.TaskRunner
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
class ServiceStarter internal constructor(
    private val taskRunner: TaskRunner,
) {
    fun run() {
        taskRunner.run()
    }
}
