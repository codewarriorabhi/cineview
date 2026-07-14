package com.example.cineview.domain.model

data class Playlist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val videos: List<Video> = emptyList()
)
