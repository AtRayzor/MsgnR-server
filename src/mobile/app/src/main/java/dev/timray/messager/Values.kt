package dev.timray.messager

const val LOCAL_TESTING = true
const val BASE_URL: String = "http://10.0.2.2:5050/"
const val LOCAL_TESTING_BASE_URL = "http://192.168.1.168:8888/apps/messager/server/"

val baseUrl = if(!LOCAL_TESTING) BASE_URL else LOCAL_TESTING_BASE_URL
val apiUrl = baseUrl + "api/v1/"
val sseEndpointUrl = baseUrl + "accounts/messages/events"
val hubConnectionUrl = baseUrl + "hub/"