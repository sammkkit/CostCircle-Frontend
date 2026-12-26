package com.samkit.costcircle.data.group.dto
import kotlinx.serialization.Serializable


@Serializable
enum class SplitType {
    EQUAL,
    PERCENTAGE,
    EXACT
}