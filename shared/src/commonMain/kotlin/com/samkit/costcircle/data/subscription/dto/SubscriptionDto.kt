package com.samkit.costcircle.data.subscription.dto
import kotlinx.serialization.Serializable

import kotlinx.serialization.SerialName

@Serializable
data class SubscriptionDto(
    @SerialName("id") val id: String, // "sub_ABC123xyz"
    @SerialName("status") val status: String,
    @SerialName("short_url") val shortUrl: String?,
    @SerialName("plan_id") val planId: String,
    @SerialName("currentPeriodStart") val currentPeriodStart: String?,
    @SerialName("currentPeriodEnd") val currentPeriodEnd: String?,
    @SerialName("createdAt") val createdAt: String?
)