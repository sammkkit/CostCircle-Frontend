package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

// CreateGroupResponse.kt
@Serializable
data class CreateGroupResponse(
    val msg: String,
    val groupId: Long
)