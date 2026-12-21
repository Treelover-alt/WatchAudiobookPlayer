package com.example.watchaudiobookplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.wear.compose.material.*

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ExoPlayer with a sample public-domain MP3 stream so we can test right away
        val exoPlayer = ExoPlayer.Builder(this).build().apply {
            val mediaItem = MediaItem.fromUri(
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
            )
            setMediaItem(mediaItem)
            prepare()
        }
        player = exoPlayer

        setContent {
            MaterialTheme {
                PlayerScreen(player = exoPlayer)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}

@Composable
fun PlayerScreen(player: ExoPlayer) {
    var isPlaying by remember { mutableStateOf(false) }

    Scaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Audiobook Player",
                style = MaterialTheme.typography.title3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (player.isPlaying) {
                        player.pause()
                        isPlaying = false
                    } else {
                        player.play()
                        isPlaying = true
                    }
                },
                modifier = Modifier.size(64.dp)
            ) {
                Text(text = if (isPlaying) "Pause" else "Play")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactButton(
                    onClick = {
                        val newPos = (player.currentPosition - 30_000L).coerceAtLeast(0L)
                        player.seekTo(newPos)
                    }
                ) {
                    Text("-30s")
                }

                CompactButton(
                    onClick = {
                        player.seekTo(player.currentPosition + 30_000L)
                    }
                ) {
                    Text("+30s")
                }
            }
        }
    }
}
