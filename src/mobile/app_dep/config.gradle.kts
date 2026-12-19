import org.gradle.internal.extensions.core.extra

private val DEBUG_BASE_URL = "http://10.0.2.2:5050"
private val DEBUG_IMAGE_BASE_URL = "http://10.0.2.2:9000"
private val DEV_TESTING_BASE_URL = "http://192.168.1.168:8888/apps/messager/server/"
private val DEV_TESTING_IMAGE_BASE_URL = "http://192.168.1.168:8888/apps/messager/images/"

val urlConfigMap =
    mapOf<String, Map<String, String>>(
        "debug" to
            mapOf(
                "API_URL" to "\"$DEBUG_BASE_URL/api/v1/\"",
                "SSE_URL" to "\"$DEBUG_BASE_URL/api/v1/accounts/messages/events/\"",
                "HUB_URL" to "\"$DEBUG_BASE_URL/hub/\"",
                "IMAGE_URL" to "\"$DEBUG_IMAGE_BASE_URL\"",
            ),
        "dev_testing" to
            mapOf(
                "API_URL" to "\"$DEV_TESTING_BASE_URL/api/v1/\"",
                "SSE_URL" to "\"$DEV_TESTING_BASE_URL/api/v1/accounts/messages/events/\"",
                "HUB_URL" to "\"$DEV_TESTING_BASE_URL/hub/\"",
                "IMAGE_URL" to "\"$DEV_TESTING_IMAGE_BASE_URL\"",
            ),
    )

extra["urlConfigMap"] = urlConfigMap
