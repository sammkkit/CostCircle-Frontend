package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class BulkMemberRequest(
    val emails: List<String>
)