package ru.mks14.devlook.domain.model

data class Label(
    val id: Long,
    val name: String,
    val color: Long,
    val description: String?
)