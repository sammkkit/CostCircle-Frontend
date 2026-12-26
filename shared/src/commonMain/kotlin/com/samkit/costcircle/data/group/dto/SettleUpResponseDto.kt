package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

import kotlinx.serialization.SerialName

@Serializable
data class SettleUpResponse(
    val msg: String,
    @SerialName("payment_id")
    val paymentId: Long
)