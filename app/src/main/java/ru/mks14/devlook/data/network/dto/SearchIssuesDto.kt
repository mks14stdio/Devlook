package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class SearchIssuesDto(
    @SerialName("total_count") val totalCount: Int,
)
