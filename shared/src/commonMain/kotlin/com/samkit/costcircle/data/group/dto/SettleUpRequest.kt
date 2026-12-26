package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

import kotlinx.serialization.SerialName

@Serializable
data class SettleUpRequest(
    val receiverId: Long,
    val amount: Double
)