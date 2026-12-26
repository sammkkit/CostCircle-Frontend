package com.samkit.costcircle.data.auth.dto
import kotlinx.serialization.Serializable


@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)
