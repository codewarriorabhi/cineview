package com.example.cineview.domain.model

data class Folder(
    val id: String,
    val name: String,
    val path: String,
    val videoCount: Int = 0
)
