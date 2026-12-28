package com.drivehub.ui.media

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.drivehub.data.media.MediaRepository
import com.drivehub.data.media.Song
import com.drivehub.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MediaScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val obd by viewModel.obdData.collectAsState()

    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        )
    }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
            })
        }
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            scope.launch {
                songs = MediaRepository(context).loadLocalSongs()
            }
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            songs = MediaRepository(context).loadLocalSongs()
        }
    }

    fun playSong(song: Song) {
        currentSong = song
        player.setMediaItem(MediaItem.fromUri(song.uri))
        player.prepare()
        player.play()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text("${obd.speed} km/h", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("${obd.rpm} rpm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
            Text("${obd.coolantTemp}°C", fontWeight = FontWeight.Bold)
            Text("%.1fV".format(obd.batteryVoltage), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.MusicNote, null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(currentSong?.title ?: "Nenhuma música", fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(currentSong?.artist ?: "Selecione uma faixa", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        val idx = songs.indexOf(currentSong)
                        if (idx > 0) playSong(songs[idx - 1])
                    }) {
                        Icon(Icons.Default.SkipPrevious, null, modifier = Modifier.size(36.dp))
                    }

                    FilledIconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }, modifier = Modifier.size(64.dp), shape = CircleShape) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, modifier = Modifier.size(36.dp))
                    }

                    IconButton(onClick = {
                        val idx = songs.indexOf(currentSong)
                        if (idx >= 0 && idx < songs.lastIndex) playSong(songs[idx + 1])
                    }) {
                        Icon(Icons.Default.SkipNext, null, modifier = Modifier.size(36.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!hasPermission) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.READ_MEDIA_AUDIO) }, modifier = Modifier.fillMaxWidth()) {
                Text("Permitir acesso às músicas")
            }
        } else if (songs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhuma música encontrada no dispositivo")
            }
        } else {
            Text("Biblioteca (${songs.size} faixas)", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(songs) { song ->
                    ListItem(
                        headlineContent = { Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingContent = { Icon(Icons.Default.MusicNote, null) },
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { playSong(song) }
                            .background(if (currentSong?.id == song.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                    )
                }
            }
        }
    }
}
