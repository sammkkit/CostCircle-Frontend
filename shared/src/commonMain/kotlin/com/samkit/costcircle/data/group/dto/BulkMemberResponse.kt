package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class BulkMemberResponse(
    val msg: String,
    val addedCount:Int = 0,
    val missingEmails: List<String>
)