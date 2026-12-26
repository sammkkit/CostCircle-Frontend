package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

// CreateGroupRequest.kt
@Serializable
data class CreateGroupRequest(
    val name: String
)