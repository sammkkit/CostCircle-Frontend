package com.samkit.costcircle.data.subscription.dto
import kotlinx.serialization.Serializable


import kotlinx.serialization.SerialName

@Serializable
data class CreateSubscriptionResponse(
    @SerialName("msg") val message: String,
    @SerialName("subscription") val subscription: SubscriptionDto
)

@Serializable
data class SubscriptionStatusResponse(
    @SerialName("hasSubscription") val hasSubscription: Boolean,
    @SerialName("isPremium") val isPremium: Boolean,
    @SerialName("subscription") val subscription: SubscriptionDto?
)

@Serializable
data class CancelSubscriptionResponse(
    @SerialName("msg") val message: String,
    @SerialName("currentPeriodEnd") val currentPeriodEnd: String?,
    @SerialName("cancelledAt") val cancelledAt: String?
)