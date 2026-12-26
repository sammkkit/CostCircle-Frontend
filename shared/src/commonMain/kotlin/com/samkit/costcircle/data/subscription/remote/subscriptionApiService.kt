package com.samkit.costcircle.data.subscription.remote

import com.samkit.costcircle.data.subscription.dto.CancelSubscriptionResponse
import com.samkit.costcircle.data.subscription.dto.CreateSubscriptionResponse
import com.samkit.costcircle.data.subscription.dto.SubscriptionStatusResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post

class SubscriptionApi(private val client: HttpClient) {

    suspend fun createSubscription(): CreateSubscriptionResponse =
        client.post("subscription/create").body()

    suspend fun getSubscriptionStatus(): SubscriptionStatusResponse =
        client.get("subscription/status").body()

    suspend fun cancelSubscription(): CancelSubscriptionResponse =
        client.post("subscription/cancel").body()
}
