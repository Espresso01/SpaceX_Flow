package ru.fefu.spacex.domain.model

data class Launch(
    val id: String,
    val name: String,
    val date: String,
    val success: Boolean?,
    val isFavorite: Boolean = false
)