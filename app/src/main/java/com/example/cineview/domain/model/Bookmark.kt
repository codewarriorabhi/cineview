package com.example.cineview.domain.model

data class Bookmark(
    val id: Long,
    val videoId: Long,
    val timePosition: Long,
    val label: String,
    val createdAt: Long
)
