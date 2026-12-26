package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class SettlementEntryDto(
    val payerUserId: Long,
    val payerName: String,
    val receiverUserId: Long,
    val receiverName: String,
    val amount: Double
)
