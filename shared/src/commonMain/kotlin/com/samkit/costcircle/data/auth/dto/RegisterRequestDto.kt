package com.samkit.costcircle.data.auth.dto
import kotlinx.serialization.Serializable


@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String
)
