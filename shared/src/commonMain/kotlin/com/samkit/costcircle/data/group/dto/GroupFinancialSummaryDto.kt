package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable

@Serializable
data class GroupFinancialSummaryDto(
    val groupId: Long,
    val settlements: List<SettlementEntryDto>
)
