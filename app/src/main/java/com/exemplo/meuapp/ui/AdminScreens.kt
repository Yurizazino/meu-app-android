package com.exemplo.meuapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exemplo.meuapp.data.ArenaStore
import com.exemplo.meuapp.data.CATEGORIES
import com.exemplo.meuapp.data.ChannelItem
import com.exemplo.meuapp.data.EventItem
import com.exemplo.meuapp.data.SAMPLE_STREAM_MUX
import com.exemplo.meuapp.data.categoryEmoji
import com.exemplo.meuapp.ui.theme.ArenaCard
import com.exemplo.meuapp.ui.theme.ArenaGrey
import com.exemplo.meuapp.ui.theme.ArenaPurple
import com.exemplo.meuapp.ui.theme.ArenaWhite

/**
 * Painel administrativo — proteção LOCAL (PIN guardado no aparelho).
 * Não há backend nesta versão, então esta proteção não substitui
 * verificação no servidor. PIN padrão: 1234 (alterável no painel).
 */
@Composable
fun AdminScreen(store: ArenaStore, nav: NavController) {
    if (!store.adminLoggedIn.value) {
        AdminLoginScreen(store)
        return
    }
    var newPin by remember { mutableStateOf("") }
    var pinMsg by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Painel administrativo", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("Gerencie eventos, canais e destaques da ARENA+.", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            ArenaButton("＋ Novo evento", { nav.navigate("admin_evento/novo") }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            ArenaButton("＋ Novo canal", { nav.navigate("admin_canal/novo") }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        item { SectionTitle("Eventos (${store.events.size}) — ordem dos destaques") }
        items(store.featuredEvents()) { e ->
            AdminEventRow(store, e, nav)
        }
        items(store.events.filter { it.id !in store.featuredEvents().map { f -> f.id } }) { e ->
            AdminEventRow(store, e, nav)
        }
        item { SectionTitle("Canais (${store.channels.size})") }
        items(store.channels) { c ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ArenaCard), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(c.name, color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(c.category, color = ArenaGrey, fontSize = 12.sp)
                    }
                    Text("Editar", color = ArenaPurple, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { nav.navigate("admin_canal/${c.id}") })
                    Text("  Excluir", color = Color(0xFFE53935), fontWeight = FontWeight.Bold, modifier = Modifier.clickable { store.deleteChannel(c.id) })
                }
            }
        }
        item {
            SectionTitle("Alterar PIN do administrador")
            OutlinedTextField(
                value = newPin, onValueChange = { newPin = it.filter { ch -> ch.isDigit() }.take(6) },
                placeholder = { Text("Novo PIN (4 a 6 dígitos)", color = ArenaGrey) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                    focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
                )
            )
            Spacer(Modifier.height(8.dp))
            ArenaButton("Salvar novo PIN", {
                if (newPin.length < 4) { pinMsg = "O PIN precisa de ao menos 4 dígitos."; return@ArenaButton }
                store.setAdminPin(newPin)
                pinMsg = "PIN alterado com sucesso."
                newPin = ""
            }, Modifier.fillMaxWidth())
            if (pinMsg.isNotEmpty()) Text(pinMsg, color = ArenaWhite, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("Sair do painel", color = ArenaPurple, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { store.adminLoggedIn.value = false })
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdminEventRow(store: ArenaStore, e: EventItem, nav: NavController) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ArenaCard), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(e.title, color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("${e.sport} • ${e.date} ${e.time} • ${e.status}${if (e.featured) " • Destaque" else ""}", color = ArenaGrey, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (e.featured) {
                    Text("↑ Subir", color = ArenaPurple, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { store.moveFeatured(e.id, true) })
                    Text("↓ Descer", color = ArenaPurple, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { store.moveFeatured(e.id, false) })
                }
                Text("Editar", color = ArenaPurple, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { nav.navigate("admin_evento/${e.id}") })
                Text("Excluir", color = Color(0xFFE53935), fontWeight = FontWeight.Bold, modifier = Modifier.clickable { store.deleteEvent(e.id) })
            }
        }
    }
}

@Composable
fun AdminLoginScreen(store: ArenaStore) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Área do administrador", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Text("Digite o PIN para acessar o painel. Proteção local, sem servidor nesta versão.", color = ArenaGrey, fontSize = 13.sp)
        OutlinedTextField(
            value = pin, onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(6) },
            placeholder = { Text("PIN", color = ArenaGrey) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
            )
        )
        if (error.isNotEmpty()) Text(error, color = Color(0xFFE53935), fontSize = 13.sp)
        ArenaButton("Entrar", {
            if (pin == store.adminPin.value) {
                store.adminLoggedIn.value = true
                error = ""
            } else {
                error = "PIN incorreto. Tente novamente."
            }
        }, Modifier.fillMaxWidth())
        Text("PIN padrão: 1234 — altere-o dentro do painel após o primeiro acesso.", color = ArenaGrey, fontSize = 12.sp)
    }
}

@Composable
fun AdminEventEditorScreen(store: ArenaStore, eventId: String, nav: NavController) {
    val existing = if (eventId == "novo") null else store.eventById(eventId)
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var sport by remember { mutableStateOf(existing?.sport ?: "Futebol") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var date by remember { mutableStateOf(existing?.date ?: "10 Dez 2026") }
    var time by remember { mutableStateOf(existing?.time ?: "20:00") }
    var status by remember { mutableStateOf(existing?.status ?: "EM BREVE") }
    var channel by remember { mutableStateOf(existing?.channel ?: "ARENA+ Futebol") }
    var streamUrl by remember { mutableStateOf(existing?.streamUrl ?: SAMPLE_STREAM_MUX) }
    var featured by remember { mutableStateOf(existing?.featured ?: false) }
    var msg by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text(if (existing == null) "Novo evento" else "Editar evento", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            AdminField("Título", title) { title = it }
            AdminField("Descrição", description) { description = it }
            AdminField("Data (ex.: 10 Dez 2026)", date) { date = it }
            AdminField("Horário (ex.: 20:00)", time) { time = it }
            AdminField("Canal", channel) { channel = it }
            AdminField("URL da transmissão (HLS)", streamUrl) { streamUrl = it }
            Text("Categoria", color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.take(4).forEach { cat ->
                    CategoryChip(cat, sport == cat) { sport = cat }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.drop(4).forEach { cat ->
                    CategoryChip(cat, sport == cat) { sport = cat }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Status", color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("AO VIVO", "EM BREVE", "ENCERRADO").forEach { s ->
                    CategoryChip(s, status == s) { status = s }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (featured) "★ Em destaque: sim (toque para remover)" else "☆ Em destaque: não (toque para destacar)",
                color = ArenaPurple, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { featured = !featured }
            )
            if (msg.isNotEmpty()) Text(msg, color = ArenaWhite, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            ArenaButton("Salvar evento", {
                if (title.isBlank()) { msg = "Informe o título do evento."; return@ArenaButton }
                val channelId = store.channels.firstOrNull { it.name == channel }?.id ?: "ch-futebol"
                store.upsertEvent(
                    EventItem(
                        id = existing?.id ?: "ev-${System.currentTimeMillis()}",
                        title = title.trim(), sport = sport, description = description.trim(),
                        date = date.trim(), time = time.trim(), status = status,
                        channel = channel.trim(), channelId = channelId,
                        streamUrl = streamUrl.trim().ifEmpty { SAMPLE_STREAM_MUX },
                        featured = featured, popular = existing?.popular ?: 50,
                        coverColor = 0xFF8B00FF, coverEmoji = categoryEmoji(sport)
                    )
                )
                nav.popBackStack()
            }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdminField(label: String, value: String, onChange: (String) -> Unit) {
    Text(label, color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    OutlinedTextField(
        value = value, onValueChange = onChange,
        singleLine = true, modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
            focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
        )
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
fun AdminChannelEditorScreen(store: ArenaStore, channelId: String, nav: NavController) {
    val existing = if (channelId == "novo") null else store.channelById(channelId)
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Futebol") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var streamUrl by remember { mutableStateOf(existing?.streamUrl ?: SAMPLE_STREAM_MUX) }
    var available by remember { mutableStateOf(existing?.available ?: true) }
    var msg by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text(if (existing == null) "Novo canal" else "Editar canal", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            AdminField("Nome do canal", name) { name = it }
            AdminField("Descrição", description) { description = it }
            AdminField("URL da transmissão (HLS)", streamUrl) { streamUrl = it }
            Text("Categoria", color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CATEGORIES.take(4).forEach { cat ->
                    CategoryChip(cat, category == cat) { category = cat }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (available) "● Disponível (toque para marcar indisponível)" else "○ Indisponível (toque para marcar disponível)",
                color = ArenaPurple, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { available = !available }
            )
            if (msg.isNotEmpty()) Text(msg, color = ArenaWhite, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            ArenaButton("Salvar canal", {
                if (name.isBlank()) { msg = "Informe o nome do canal."; return@ArenaButton }
                store.upsertChannel(
                    ChannelItem(
                        id = existing?.id ?: "ch-${System.currentTimeMillis()}",
                        name = name.trim(), category = category, description = description.trim(),
                        streamUrl = streamUrl.trim().ifEmpty { SAMPLE_STREAM_MUX },
                        available = available, logoEmoji = categoryEmoji(category),
                        provider = existing?.provider ?: "ARENA+", imported = existing?.imported ?: false
                    )
                )
                nav.popBackStack()
            }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
    }
}
