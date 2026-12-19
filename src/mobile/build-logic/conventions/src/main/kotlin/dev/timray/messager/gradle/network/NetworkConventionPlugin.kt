package dev.timray.messager.gradle.network

import com.android.build.api.dsl.ApplicationBuildType
import org.gradle.api.Plugin
import org.gradle.api.Project

class NetworkConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {}
}

data class BackendEnvironment(
    val api: String,
    val hub: String,
    val images: String,
)

object BackendEnvironments {
    private const val DEBUG_URL_BASE = "http://10.0.2.2"
    private const val STAGING_URL_BASE = "https://msgnr-api.timray.cloud"
    private const val STAGING_MEDIA_URL_BASE = "https://msgnr-media.timray.cloud"

    val debug =
        BackendEnvironment(
            api = "\"$DEBUG_URL_BASE:5050/api/v1\"",
            hub = "\"$DEBUG_URL_BASE:5050/hub\"",
            images = "\"$DEBUG_URL_BASE:9000\"",
        )

    val staging = BackendEnvironment(
        api = "\"$STAGING_URL_BASE/api/v1\"",
        hub = "\"$STAGING_URL_BASE/hub\"",
        images = "\"$STAGING_MEDIA_URL_BASE/img\""
    )

}

fun ApplicationBuildType.configureBaseUrls(environment: BackendEnvironment) {
    buildConfigField("String", "API_URL", environment.api)
    buildConfigField("String", "HUB_URL", environment.hub)
    buildConfigField("String", "IMAGE_URL", environment.images)
}
