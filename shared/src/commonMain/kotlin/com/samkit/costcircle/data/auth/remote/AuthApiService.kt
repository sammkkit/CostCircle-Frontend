package com.samkit.costcircle.data.auth.remote

import com.samkit.costcircle.data.auth.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AuthApiService(private val client: HttpClient) {

    suspend fun login(request: LoginRequestDto): LoginResponseDto =
        client.post("auth/login") { setBody(request) }.body()

    suspend fun register(request: RegisterRequestDto): RegisterResponseDto =
        client.post("auth/register") { setBody(request) }.body()

    suspend fun googleLogin(request: GoogleLoginRequest): AuthResponse =
        client.post("auth/google") { setBody(request) }.body()
}
