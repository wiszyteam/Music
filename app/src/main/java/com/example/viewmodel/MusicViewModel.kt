package com.example.viewmodel

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LyricLine
import com.example.data.MusicRepository
import com.example.data.Song
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RepeatMode { OFF, ALL, ONE }

data class MusicUiState(
    val songs: List<Song> = MusicRepository.sampleSongs,
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val isFullScreenPlayerOpen: Boolean = false,
    val isLyricsViewOpen: Boolean = false,
    val activeTab: Int = 0, // 0: Home, 1: Search, 2: Library, 3: Settings
    val offlineModeOnly: Boolean = false,
    val aiNoticeVisible: Boolean = false,
    val aiGeneratedLyrics: String? = null,
    val isAiLoading: Boolean = false
)

class MusicViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MusicUiState())
    val uiState: StateFlow<MusicUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun selectSong(song: Song) {
        _uiState.update { it.copy(currentSong = song, aiGeneratedLyrics = null) }
        playAudio(song.audioUrl)
    }

    private fun playAudio(url: String) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(url)
                prepareAsync()
                setOnPreparedListener { mp ->
                    mp.start()
                    _uiState.update {
                        it.copy(
                            isPlaying = true,
                            durationMs = mp.duration
                        )
                    }
                    startProgressTracker()
                }
                setOnCompletionListener {
                    onSongCompleted()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("MusicViewModel", "MediaPlayer error: $what, extra: $extra")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e("MusicViewModel", "Error playing audio", e)
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        _uiState.update { it.copy(currentPositionMs = mp.currentPosition) }
                    }
                }
                delay(500)
            }
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.pause()
                _uiState.update { it.copy(isPlaying = false) }
                progressJob?.cancel()
            } else {
                mp.start()
                _uiState.update { it.copy(isPlaying = true) }
                startProgressTracker()
            }
        } ?: run {
            // If no media player initialized yet, play first song
            _uiState.value.songs.firstOrNull()?.let { selectSong(it) }
        }
    }

    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
        _uiState.update { it.copy(currentPositionMs = positionMs) }
    }

    fun playNext() {
        val state = _uiState.value
        val current = state.currentSong ?: return
        val currentList = getFilteredSongs()
        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentList.isNotEmpty()) {
            val nextIndex = if (state.isShuffleEnabled) {
                currentList.indices.random()
            } else {
                (currentIndex + 1) % currentList.size
            }
            selectSong(currentList[nextIndex])
        }
    }

    fun playPrevious() {
        val state = _uiState.value
        val current = state.currentSong ?: return
        val currentList = getFilteredSongs()
        val currentIndex = currentList.indexOfFirst { it.id == current.id }
        if (currentIndex != -1 && currentList.isNotEmpty()) {
            val prevIndex = if (currentIndex - 1 < 0) currentList.size - 1 else currentIndex - 1
            selectSong(currentList[prevIndex])
        }
    }

    private fun onSongCompleted() {
        val state = _uiState.value
        when (state.repeatMode) {
            RepeatMode.ONE -> {
                state.currentSong?.let { selectSong(it) }
            }
            RepeatMode.ALL -> {
                playNext()
            }
            RepeatMode.OFF -> {
                val currentList = getFilteredSongs()
                val current = state.currentSong
                val currentIndex = currentList.indexOfFirst { it.id == current?.id }
                if (currentIndex < currentList.size - 1) {
                    playNext()
                } else {
                    _uiState.update { it.copy(isPlaying = false, currentPositionMs = 0) }
                }
            }
        }
    }

    fun toggleFavorite(songId: String) {
        _uiState.update { state ->
            val updatedSongs = state.songs.map { song ->
                if (song.id == songId) song.copy(isFavorite = !song.isFavorite) else song
            }
            val updatedCurrent = if (state.currentSong?.id == songId) {
                state.currentSong.copy(isFavorite = !state.currentSong.isFavorite)
            } else {
                state.currentSong
            }
            state.copy(songs = updatedSongs, currentSong = updatedCurrent)
        }
    }

    fun toggleDownload(songId: String) {
        _uiState.update { state ->
            val updatedSongs = state.songs.map { song ->
                if (song.id == songId) song.copy(isDownloaded = !song.isDownloaded) else song
            }
            val updatedCurrent = if (state.currentSong?.id == songId) {
                state.currentSong.copy(isDownloaded = !state.currentSong.isDownloaded)
            } else {
                state.currentSong
            }
            state.copy(songs = updatedSongs, currentSong = updatedCurrent)
        }
    }

    fun toggleShuffle() {
        _uiState.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    fun toggleRepeatMode() {
        _uiState.update {
            val nextMode = when (it.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            it.copy(repeatMode = nextMode)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSelectedGenre(genre: String) {
        _uiState.update { it.copy(selectedGenre = genre) }
    }

    fun setFullScreenPlayerOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isFullScreenPlayerOpen = isOpen) }
    }

    fun setLyricsViewOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isLyricsViewOpen = isOpen) }
    }

    fun setActiveTab(tab: Int) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleOfflineModeOnly() {
        _uiState.update { it.copy(offlineModeOnly = !it.offlineModeOnly) }
    }

    fun generateAiLyrics(songTitle: String, artist: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true, aiNoticeVisible = true) }
            delay(1200) // Simulate AI lyric generation
            val lyrics = """
                [AI Enhanced Extended Lyrics for $songTitle by $artist]
                
                Verse 1:
                Starlight guiding through the midnight haze,
                Memories echoing from bygone days.
                We built this melody out of stone and fire,
                Lifting our spirits ever higher.
                
                Chorus:
                Oh, let the rhythm take control,
                Resonating deep within the soul.
                Echoes bouncing off the walls of night,
                Everything is gonna be alright.
                
                Bridge:
                When the world is quiet and the noise is gone,
                This is where we find our favorite song.
            """.trimIndent()
            _uiState.update { it.copy(isAiLoading = false, aiGeneratedLyrics = lyrics) }
        }
    }

    fun dismissAiNotice() {
        _uiState.update { it.copy(aiNoticeVisible = false) }
    }

    fun getFilteredSongs(): List<Song> {
        val state = _uiState.value
        return state.songs.filter { song ->
            val matchesQuery = song.title.contains(state.searchQuery, ignoreCase = true) ||
                    song.artist.contains(state.searchQuery, ignoreCase = true) ||
                    song.album.contains(state.searchQuery, ignoreCase = true)
            val matchesGenre = state.selectedGenre == "All" || song.genre.equals(state.selectedGenre, ignoreCase = true)
            val matchesOffline = !state.offlineModeOnly || song.isDownloaded
            matchesQuery && matchesGenre && matchesOffline
        }
    }

    override fun onCleared() {
        super.onCleared()
        mediaPlayer?.release()
        progressJob?.cancel()
    }
}
