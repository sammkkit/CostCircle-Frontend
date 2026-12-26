package com.samkit.costcircle.data.common.remote

import com.samkit.costcircle.data.auth.session.SessionManager
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.bearerAuth
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

//    private const val BASE_URL = "http://10.0.2.2:4000/"
private const val BASE_URL = "https://costcircle-api.onrender.com/"

// Matches the old Gson behaviour: unknown keys ignored, nulls omitted, quoted numbers accepted.
val ApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
    isLenient = true
    coerceInputValues = true
}

fun createHttpClient(sessionManager: SessionManager): HttpClient = HttpClient {
    expectSuccess = true // non-2xx throws ResponseException, like Retrofit's HttpException
    install(ContentNegotiation) { json(ApiJson) }
    install(HttpTimeout) {
        connectTimeoutMillis = 30_000
        requestTimeoutMillis = 30_000
        socketTimeoutMillis = 30_000
    }
    install(Logging) {
        level = LogLevel.BODY
        sanitizeHeader { it == HttpHeaders.Authorization }
    }
    defaultRequest {
        url(BASE_URL)
        contentType(ContentType.Application.Json)
        sessionManager.getToken()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
    }
    HttpResponseValidator {
        handleResponseExceptionWithRequest { e, _ ->
            // Token is invalid -> clear the session (was AuthInterceptor)
            if (e is ResponseException && e.response.status == HttpStatusCode.Unauthorized) {
                sessionManager.clear()
            }
        }
    }
}
