package com.exemplo.meuapp.ui

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.exemplo.meuapp.data.ChannelItem
import com.exemplo.meuapp.data.EventItem
import com.exemplo.meuapp.ui.theme.ArenaCard
import com.exemplo.meuapp.ui.theme.ArenaGrey
import com.exemplo.meuapp.ui.theme.ArenaLiveRed
import com.exemplo.meuapp.ui.theme.ArenaPurple
import com.exemplo.meuapp.ui.theme.ArenaWhite

@Composable
fun StatusBadge(status: String) {
    val bg = when (status) {
        "AO VIVO" -> ArenaLiveRed
        "EM BREVE" -> ArenaPurple
        else -> Color(0xFF555566)
    }
    val label = if (status == "AO VIVO") "● AO VIVO" else status
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(label, color = ArenaWhite, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun EventCover(event: EventItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(Color(event.coverColor), Color(0xFF08080D))
                )
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(event.coverEmoji, fontSize = 34.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                event.sport.uppercase(), color = ArenaWhite,
                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun EventCard(
    event: EventItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column {
            Box {
                EventCover(event, Modifier.fillMaxWidth().height(130.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusBadge(event.status)
                    IconButton(onClick = onFavorite, modifier = Modifier.size(32.dp)) {
                        Text(if (isFavorite) "❤️" else "🤍", fontSize = 18.sp)
                    }
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(
                    event.title, color = ArenaWhite, fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${event.sport} • ${event.channel}", color = ArenaGrey, fontSize = 12.sp
                )
                Text(
                    "${event.date} • ${event.time}", color = ArenaGrey, fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun ChannelCard(
    channel: ChannelItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = ArenaCard),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(ArenaPurple, Color(0xFF6500CC)))),
                contentAlignment = Alignment.Center
            ) {
                Text(channel.logoEmoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(channel.name, color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(channel.category, color = ArenaGrey, fontSize = 12.sp)
                Text(channel.description, color = ArenaGrey, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (channel.available) "● Disponível" else "○ Indisponível",
                    color = if (channel.available) ArenaPurple else ArenaGrey,
                    fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = onFavorite) {
                Text(if (isFavorite) "❤️" else "🤍", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun ArenaButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick, modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = ArenaPurple, contentColor = ArenaWhite),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun EmptyState(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = ArenaGrey, fontSize = 14.sp)
    }
}

/**
 * Player de vídeo com VideoView (HLS via setVideoURI).
 * Mostra mensagem clara de erro quando a transmissão não está disponível.
 * As URLs de exemplo são streams de teste públicos, rotulados como tal.
 */
@Composable
fun VideoPlayer(streamUrl: String, title: String, onStarted: (() -> Unit)? = null) {
    var error by remember(streamUrl) { mutableStateOf<String?>(null) }
    var loading by remember(streamUrl) { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
        ) {
            if (error == null) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse(streamUrl))
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setOnPreparedListener { mp ->
                                loading = false
                                mp.isLooping = false
                                start()
                                onStarted?.invoke()
                            }
                            setOnErrorListener { _, _, _ ->
                                loading = false
                                error = "Não foi possível carregar esta transmissão. Verifique sua conexão ou tente outro canal."
                                true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            }
            if (loading && error == null) {
                Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                    Text("Carregando transmissão…", color = ArenaWhite)
                }
            }
            if (error != null) {
                Box(Modifier.fillMaxWidth().height(220.dp).padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(error!!, color = ArenaWhite, fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Transmissão de exemplo (stream de teste público).", color = ArenaGrey, fontSize = 11.sp)
    }
}
