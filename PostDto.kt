package com.example.artikelkampus.data

import kotlinx.serialization.Serializable

@Serializable
data class PostDto(
    val id: Int = 0,
    val userId: Int = 1,
    val title: String,
    val body: String
)

@Serializable
data class CreatePostRequest(
    val title: String,
    val body: String,
    val userId: Int = 1
)

@Serializable
data class UpdatePostRequest(
    val title: String,
    val body: String,
    val userId: Int = 1
)
