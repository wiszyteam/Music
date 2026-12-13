package com.example.data

data class LyricLine(
    val timestampSeconds: Int,
    val text: String
)

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val audioUrl: String,
    val coverUrl: String,
    val lyrics: List<LyricLine>,
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val genre: String
)
