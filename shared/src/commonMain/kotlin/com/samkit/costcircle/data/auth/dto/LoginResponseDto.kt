package com.samkit.costcircle.data.auth.dto
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val msg: String,
    val token: String,
    val user: UserDto
)
