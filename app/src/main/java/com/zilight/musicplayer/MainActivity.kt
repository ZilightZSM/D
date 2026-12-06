
package com.zilight.musicplayer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private lateinit var playbackManager: MediaPlaybackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        playbackManager = MediaPlaybackManager(this)
        playbackManager.connect { }

        setContent {
            MusicPlayerApp(
                onPickAudio = { uri ->
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {
                    }

                    playbackManager.play(uri.toString())
                }
            )
        }
    }

    override fun onDestroy() {
        playbackManager.release()
        super.onDestroy()
    }
}

@Composable
fun MusicPlayerApp(
    onPickAudio: (Uri) -> Unit
) {
    val background = Color(0xFF101014)
    val accent = Color(0xFF8B80FF)

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onPickAudio(uri)
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(35.dp))

                Text(
                    text = "PERSONAL MUSIC",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Your music. Your world.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(35.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Color(0xFF202027),
                            RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "♪",
                        color = accent,
                        fontSize = 80.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Nothing playing",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Choose a song to begin",
                    color = Color.Gray,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                LibraryButton("MUSIC LIBRARY", accent) {
                    audioPicker.launch(arrayOf("audio/*"))
                }

                LibraryButton("VIDEO LIBRARY", accent) {
                    audioPicker.launch(arrayOf("video/*"))
                }

                LibraryButton("MY PLAYLISTS", accent) {
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "PERSONAL MUSIC PLAYER • VERSION 1.0",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun LibraryButton(
    title: String,
    accent: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF292832)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = title,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}
