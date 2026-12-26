package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class GroupSummaryDto(
    val groupId: Long,
    val groupName: String,
    val netAmount: Double,
    val direction: String, // YOU_OWE, YOU_ARE_OWED, SETTLED
    val memberCount: Int
)
