package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class AddExpenseResponse(
    val msg: String,
    val expenseId: Long,
    val category: String?
)