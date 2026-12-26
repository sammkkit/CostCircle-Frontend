package com.samkit.costcircle.data.group.remote

import com.samkit.costcircle.data.auth.dto.UserDto
import com.samkit.costcircle.data.group.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class GroupApiService(private val client: HttpClient) {

    suspend fun getGroupsSummary(): List<GroupSummaryDto> =
        client.get("groups/summary").body()

    suspend fun getGroupFinancialSummary(groupId: Long): GroupFinancialSummaryDto =
        client.get("groups/$groupId/financial-summary").body()

    suspend fun createGroup(request: CreateGroupRequest): CreateGroupResponse =
        client.post("groups") { setBody(request) }.body()

    suspend fun addExpense(groupId: Long, request: AddExpenseRequest): AddExpenseResponse =
        client.post("groups/$groupId/expenses") { setBody(request) }.body()

    suspend fun addMembersBulk(groupId: Long, request: BulkMemberRequest): BulkMemberResponse =
        client.post("groups/$groupId/members/bulk") { setBody(request) }.body()

    suspend fun getGroupExpenses(groupId: Long): List<TransactionDto> =
        client.get("groups/$groupId/expenses").body()

    suspend fun getGroupMembers(groupId: Long): List<UserDto> =
        client.get("groups/$groupId/members").body()

    suspend fun settleUp(groupId: Long, request: SettleUpRequest): SettleUpResponse =
        client.post("groups/$groupId/settle") { setBody(request) }.body()

    suspend fun getGroupStats(groupId: Long): GroupStatsDto =
        client.get("groups/$groupId/stats").body()

    suspend fun checkUserExists(request: Map<String, String>) {
        client.post("user/check-user") { setBody(request) }
    }

    suspend fun deleteGroup(groupId: Long) {
        client.delete("groups/$groupId")
    }

    suspend fun updateFcmToken(body: Map<String, String>) {
        client.post("user/fcm-token") { setBody(body) }
    }

    suspend fun getUserActivity(page: Int, limit: Int): List<TransactionDto> =
        client.get("user/activity") {
            parameter("page", page)
            parameter("limit", limit)
        }.body()
}
