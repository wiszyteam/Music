package com.example.data

object MusicRepository {
    val sampleSongs = listOf(
        Song(
            id = "1",
            title = "Neon Horizon",
            artist = "CyberPulse",
            album = "Synthwave Odyssey",
            durationSeconds = 215,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=600&q=80",
            genre = "Synthwave",
            isDownloaded = true,
            isFavorite = true,
            lyrics = listOf(
                LyricLine(0, "(Instrumental Intro)"),
                LyricLine(12, "Neon lights fading in the distance"),
                LyricLine(25, "Running through the digital night"),
                LyricLine(40, "Can you feel the electric pulse?"),
                LyricLine(55, "We are chasing shadows on the screen"),
                LyricLine(72, "Neon horizon, take us away"),
                LyricLine(95, "Into the cyber glowing dreams"),
                LyricLine(120, "No turning back now"),
                LyricLine(150, "Forever in the rhythm"),
                LyricLine(185, "(Outro synth solo)")
            )
        ),
        Song(
            id = "2",
            title = "Midnight Coffee",
            artist = "Lofi Dreamer",
            album = "Late Night Study",
            durationSeconds = 180,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            coverUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?auto=format&fit=crop&w=600&q=80",
            genre = "Lofi",
            isDownloaded = true,
            isFavorite = false,
            lyrics = listOf(
                LyricLine(0, "(Rain drops falling on the window)"),
                LyricLine(15, "Warm steam rising from the cup"),
                LyricLine(32, "Clock ticks softly in the quiet room"),
                LyricLine(50, "Pages turning, thoughts unwinding"),
                LyricLine(70, "Midnight coffee keeps me company"),
                LyricLine(100, "In this peaceful solitude"),
                LyricLine(135, "Let the stress dissolve away"),
                LyricLine(160, "(Gentle piano outro)")
            )
        ),
        Song(
            id = "3",
            title = "Electric Sunset",
            artist = "Aura Sound",
            album = "Golden Hour",
            durationSeconds = 240,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            coverUrl = "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?auto=format&fit=crop&w=600&q=80",
            genre = "Electronic",
            isDownloaded = false,
            isFavorite = true,
            lyrics = listOf(
                LyricLine(0, "(Synth pad intro)"),
                LyricLine(20, "The sun is sinking low over the coast"),
                LyricLine(45, "Colors bleeding into purple skies"),
                LyricLine(70, "Feel the bass line kick in slow"),
                LyricLine(100, "Electric sunset in our eyes"),
                LyricLine(135, "We could stay right here forever"),
                LyricLine(170, "Dancing in the fading light"),
                LyricLine(210, "(Fade to ambient hum)")
            )
        ),
        Song(
            id = "4",
            title = "Acoustic Breeze",
            artist = "River & Woods",
            album = "Unplugged Sessions",
            durationSeconds = 195,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            coverUrl = "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?auto=format&fit=crop&w=600&q=80",
            genre = "Acoustic",
            isDownloaded = false,
            isFavorite = false,
            lyrics = listOf(
                LyricLine(0, "(Acoustic guitar strumming)"),
                LyricLine(18, "Wind whispering through the pine trees"),
                LyricLine(38, "Footsteps on the winding dirt path"),
                LyricLine(60, "No destination in mind today"),
                LyricLine(85, "Just taking time to breathe"),
                LyricLine(115, "Let the guitar strings heal your soul"),
                LyricLine(145, "Simple melodies of home"),
                LyricLine(175, "(Harmonica solo)")
            )
        ),
        Song(
            id = "5",
            title = "Cosmic Journey",
            artist = "Stellar Echo",
            album = "Interstellar",
            durationSeconds = 260,
            audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            coverUrl = "https://images.unsplash.com/photo-1506703719100-a0f3a48c0f86?auto=format&fit=crop&w=600&q=80",
            genre = "Ambient",
            isDownloaded = true,
            isFavorite = true,
            lyrics = listOf(
                LyricLine(0, "(Cosmic drone sounds)"),
                LyricLine(30, "Passing distant galaxies of light"),
                LyricLine(65, "Zero gravity and timeless space"),
                LyricLine(105, "Looking back at the pale blue marble"),
                LyricLine(145, "Infinite wonders waiting ahead"),
                LyricLine(190, "We are travelers of the cosmos"),
                LyricLine(230, "(Deep space outro)")
            )
        )
    )
}
