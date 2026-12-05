package com.exemplo.meuapp.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exemplo.meuapp.data.ArenaStore
import com.exemplo.meuapp.data.CATEGORIES
import com.exemplo.meuapp.data.ProviderItem
import com.exemplo.meuapp.data.categoryEmoji
import com.exemplo.meuapp.data.parseM3u
import com.exemplo.meuapp.ui.theme.ArenaCard
import com.exemplo.meuapp.ui.theme.ArenaGrey
import com.exemplo.meuapp.ui.theme.ArenaPurple
import com.exemplo.meuapp.ui.theme.ArenaWhite
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun SectionTitle(title: String) {
    Text(
        title, color = ArenaWhite, fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp, modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SearchField(query: String, onQuery: (String) -> Unit) {
    OutlinedTextField(
        value = query, onValueChange = onQuery,
        placeholder = { Text("Buscar eventos e canais…", color = ArenaGrey) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
            focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344),
            cursorColor = ArenaPurple
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun HomeScreen(store: ArenaStore, nav: NavController) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val q = query.trim().lowercase()
    val filteredEvents = store.events.filter { e ->
        (q.isEmpty() || e.title.lowercase().contains(q) || e.sport.lowercase().contains(q) || e.channel.lowercase().contains(q)) &&
            (selectedCategory == null || e.sport == selectedCategory)
    }
    val filteredChannels = store.channels.filter { c ->
        q.isEmpty() || c.name.lowercase().contains(q) || c.category.lowercase().contains(q)
    }
    val live = filteredEvents.filter { it.status == "AO VIVO" }
    val upcoming = filteredEvents.filter { it.status == "EM BREVE" }
    val featured = store.featuredEvents().filter { it.id in filteredEvents.map { e -> e.id } }
    val popular = filteredEvents.sortedByDescending { it.popular }
    val historyEvents = store.history.mapNotNull { store.eventById(it) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("ARENA+", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            Text("Esportes e transmissões ao vivo", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            SearchField(query) { query = it }
            Spacer(Modifier.height(12.dp))
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    CategoryChip("Todos", selectedCategory == null) { selectedCategory = null }
                }
                items(CATEGORIES) { cat ->
                    CategoryChip(cat, selectedCategory == cat) {
                        selectedCategory = if (selectedCategory == cat) null else cat
                    }
                }
            }
        }
        if (featured.isNotEmpty()) {
            item {
                SectionTitle("Em destaque")
                val hero = featured.first()
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { nav.navigate("evento/${hero.id}") },
                    colors = CardDefaults.cardColors(containerColor = ArenaCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column {
                        EventCover(hero, Modifier.fillMaxWidth().height(170.dp))
                        Column(Modifier.padding(14.dp)) {
                            StatusBadge(hero.status)
                            Spacer(Modifier.height(6.dp))
                            Text(hero.title, color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text("${hero.sport} • ${hero.date} • ${hero.time}", color = ArenaGrey, fontSize = 13.sp)
                            Text(hero.channel, color = ArenaPurple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        if (live.isNotEmpty()) {
            item { SectionTitle("Ao vivo agora") }
            items(live) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (upcoming.isNotEmpty()) {
            item { SectionTitle("Próximos eventos") }
            items(upcoming) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (historyEvents.isNotEmpty()) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Continue assistindo")
                    Text("Limpar", color = ArenaPurple, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { store.clearHistory() })
                }
            }
            items(historyEvents) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (featured.size > 1) {
            item { SectionTitle("Em destaque") }
            items(featured.drop(1)) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (filteredChannels.isNotEmpty()) {
            item { SectionTitle("Canais esportivos") }
            items(filteredChannels) { c ->
                ChannelCard(c, store.favChannels.contains(c.id), { nav.navigate("canal/${c.id}") }, { store.toggleFavChannel(c.id) })
            }
        }
        if (popular.isNotEmpty()) {
            item { SectionTitle("Eventos populares") }
            items(popular.take(5)) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (filteredEvents.isEmpty() && filteredChannels.isEmpty()) {
            item { EmptyState("Nenhum evento ou canal encontrado para essa busca.") }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) ArenaPurple else ArenaCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun SportsScreen(store: ArenaStore, nav: NavController) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Esportes", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("Escolha uma categoria para ver os eventos.", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        items(CATEGORIES) { cat ->
            val count = store.events.count { it.sport == cat }
            val fav = store.favCategories.contains(cat)
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    val idx = CATEGORIES.indexOf(cat)
                    nav.navigate("categoria/$idx")
                },
                colors = CardDefaults.cardColors(containerColor = ArenaCard),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(categoryEmoji(cat), fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cat, color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("$count evento(s)", color = ArenaGrey, fontSize = 12.sp)
                    }
                    Text(if (fav) "❤️" else "🤍", fontSize = 18.sp, modifier = Modifier.clickable { store.toggleFavCategory(cat) })
                    Spacer(Modifier.width(8.dp))
                    Text("›", color = ArenaPurple, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun CategoryScreen(store: ArenaStore, categoryIndex: Int, nav: NavController) {
    val category = CATEGORIES.getOrNull(categoryIndex) ?: "Outros"
    val events = store.events.filter { it.sport == category }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("${categoryEmoji(category)} $category", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("${events.size} evento(s) nesta categoria.", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (events.isEmpty()) {
            item { EmptyState("Ainda não há eventos nesta categoria.") }
        } else {
            items(events) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun LiveScreen(store: ArenaStore, nav: NavController) {
    val live = store.events.filter { it.status == "AO VIVO" }
    val upcoming = store.events.filter { it.status == "EM BREVE" }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Ao vivo", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (live.isEmpty()) {
            item { EmptyState("Nenhum evento ao vivo no momento. Veja os próximos eventos abaixo.") }
        } else {
            items(live) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (upcoming.isNotEmpty()) {
            item { SectionTitle("Em breve") }
            items(upcoming) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun ChannelsScreen(store: ArenaStore, nav: NavController) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Canais", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("Canais esportivos da ARENA+ e canais importados por você.", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            ArenaButton("＋ Importar lista / provedor IPTV", { nav.navigate("iptv") }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
        }
        if (store.channels.isEmpty()) {
            item { EmptyState("Nenhum canal disponível.") }
        } else {
            items(store.channels) { c ->
                ChannelCard(c, store.favChannels.contains(c.id), { nav.navigate("canal/${c.id}") }, { store.toggleFavChannel(c.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun FavoritesScreen(store: ArenaStore, nav: NavController) {
    val favEvs = store.events.filter { store.favEvents.contains(it.id) }
    val favChs = store.channels.filter { store.favChannels.contains(it.id) }
    val favCats = store.favCategories
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Meus favoritos", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (favCats.isNotEmpty()) {
            item { SectionTitle("Categorias favoritas") }
            items(favCats) { cat ->
                Text("❤️ $cat", color = ArenaWhite, fontSize = 15.sp, modifier = Modifier.padding(vertical = 4.dp).clickable { store.toggleFavCategory(cat) })
            }
        }
        if (favEvs.isNotEmpty()) {
            item { SectionTitle("Eventos favoritos") }
            items(favEvs) { e ->
                EventCard(e, true, { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        if (favChs.isNotEmpty()) {
            item { SectionTitle("Canais favoritos") }
            items(favChs) { c ->
                ChannelCard(c, true, { nav.navigate("canal/${c.id}") }, { store.toggleFavChannel(c.id) })
            }
        }
        if (favEvs.isEmpty() && favChs.isEmpty() && favCats.isEmpty()) {
            item { EmptyState("Você ainda não favoritou nada. Toque no coração ❤️ em um evento, canal ou categoria.") }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun AccountScreen(store: ArenaStore, nav: NavController) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Minha conta", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text("Você está usando a ARENA+ sem login nesta versão. Favoritos, histórico e provedores ficam salvos neste aparelho.", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
        }
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ArenaCard), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Resumo", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("${store.events.size} eventos • ${store.channels.size} canais", color = ArenaGrey, fontSize = 13.sp)
                    Text("${store.favEvents.size} eventos favoritos • ${store.favChannels.size} canais favoritos", color = ArenaGrey, fontSize = 13.sp)
                    Text("${store.history.size} no histórico • ${store.providers.size} provedor(es) IPTV", color = ArenaGrey, fontSize = 13.sp)
                }
            }
        }
        item {
            ArenaButton("＋ Importar lista / provedor IPTV", { nav.navigate("iptv") }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            ArenaButton("Área do administrador", { nav.navigate("admin") }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(
                "Sobre a ARENA+: plataforma de esportes ao vivo com identidade preto e roxo elétrico. As transmissões de exemplo são streams de teste públicos (Mux / Apple).",
                color = ArenaGrey, fontSize = 12.sp
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun EventDetailScreen(store: ArenaStore, eventId: String, nav: NavController) {
    val event = store.eventById(eventId)
    if (event == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("Evento não encontrado.", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            ArenaButton("Voltar", { nav.popBackStack() })
        }
        return
    }
    val related = store.events.filter { it.sport == event.sport && it.id != event.id }.take(3)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            VideoPlayer(event.streamUrl, event.title) { store.recordWatch(event.id) }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(event.status)
                Spacer(Modifier.width(8.dp))
                Text(event.sport, color = ArenaPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(event.title, color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text("${event.date} • ${event.time}", color = ArenaGrey, fontSize = 13.sp)
            Text("Canal: ${event.channel}", color = ArenaGrey, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text(event.description, color = ArenaWhite, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            ArenaButton(
                if (store.favEvents.contains(event.id)) "❤️ Remover dos favoritos" else "🤍 Favoritar evento",
                { store.toggleFavEvent(event.id) }, Modifier.fillMaxWidth()
            )
        }
        if (related.isNotEmpty()) {
            item { SectionTitle("Outros eventos relacionados") }
            items(related) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun ChannelScreen(store: ArenaStore, channelId: String, nav: NavController) {
    val channel = store.channelById(channelId)
    if (channel == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("Canal não encontrado.", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))
            ArenaButton("Voltar", { nav.popBackStack() })
        }
        return
    }
    val channelEvents = store.events.filter { it.channelId == channel.id || it.channel == channel.name }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("${channel.logoEmoji} ${channel.name}", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(channel.category, color = ArenaPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(channel.description, color = ArenaGrey, fontSize = 13.sp)
            Text(
                if (channel.available) "● Disponível" else "○ Indisponível",
                color = if (channel.available) ArenaPurple else ArenaGrey, fontSize = 13.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            if (channel.available) {
                VideoPlayer(channel.streamUrl, channel.name)
            } else {
                Text("Este canal está indisponível no momento.", color = ArenaWhite, fontSize = 14.sp)
            }
            Spacer(Modifier.height(12.dp))
            ArenaButton(
                if (store.favChannels.contains(channel.id)) "❤️ Remover dos favoritos" else "🤍 Favoritar canal",
                { store.toggleFavChannel(channel.id) }, Modifier.fillMaxWidth()
            )
        }
        if (channelEvents.isNotEmpty()) {
            item { SectionTitle("Eventos deste canal") }
            items(channelEvents) { e ->
                EventCard(e, store.favEvents.contains(e.id), { nav.navigate("evento/${e.id}") }, { store.toggleFavEvent(e.id) })
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun IptvScreen(store: ArenaStore, nav: NavController) {
    var m3uUrl by remember { mutableStateOf("") }
    var serverUrl by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    fun importM3u() {
        if (m3uUrl.isBlank()) { status = "Informe a URL da playlist M3U/M3U8."; return }
        loading = true
        status = "Baixando playlist…"
        Thread {
            try {
                val conn = URL(m3uUrl.trim()).openConnection() as HttpURLConnection
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.connect()
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val parsed = parseM3u(text, m3uUrl.trim())
                mainHandler.post {
                    loading = false
                    if (parsed.isEmpty()) {
                        status = "Nenhum canal encontrado nesta playlist. Confira a URL."
                    } else {
                        store.addImportedChannels(parsed)
                        store.addProvider(ProviderItem("prov-${System.currentTimeMillis()}", "M3U", m3uUrl.trim(), m3uUrl.trim()))
                        status = "${parsed.size} canal(is) importado(s) com sucesso."
                        m3uUrl = ""
                    }
                }
            } catch (e: Exception) {
                mainHandler.post {
                    loading = false
                    status = "Erro ao baixar a playlist: ${e.message ?: "verifique a URL e sua conexão."}"
                }
            }
        }.start()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Importar IPTV", color = ArenaWhite, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            Text(
                "Adicione apenas listas e provedores que você tem autorização para acessar. Não inclua listas pirateadas nem credenciais de terceiros. As senhas ficam guardadas neste aparelho e nunca são exibidas em texto aberto.",
                color = ArenaGrey, fontSize = 13.sp
            )
            Spacer(Modifier.height(12.dp))
            SectionTitle("Playlist M3U / M3U8")
            OutlinedTextField(
                value = m3uUrl, onValueChange = { m3uUrl = it },
                placeholder = { Text("https://exemplo.com/playlist.m3u8", color = ArenaGrey) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                    focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
                )
            )
            Spacer(Modifier.height(8.dp))
            ArenaButton(if (loading) "Importando…" else "Importar playlist", { if (!loading) importM3u() }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            SectionTitle("Provedor (Xtream / servidor)")
            OutlinedTextField(
                value = serverUrl, onValueChange = { serverUrl = it },
                placeholder = { Text("URL do servidor", color = ArenaGrey) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                    focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
                )
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                placeholder = { Text("Nome de usuário", color = ArenaGrey) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                    focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
                )
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                placeholder = { Text("Senha", color = ArenaGrey) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ArenaWhite, unfocusedTextColor = ArenaWhite,
                    focusedBorderColor = ArenaPurple, unfocusedBorderColor = Color(0xFF333344)
                )
            )
            Text("A senha é guardada localmente e exibida apenas como ••••.", color = ArenaGrey, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            ArenaButton("Salvar provedor", {
                if (serverUrl.isBlank()) { status = "Informe a URL do servidor."; return@ArenaButton }
                store.addProvider(
                    ProviderItem(
                        "prov-${System.currentTimeMillis()}", "Xtream", serverUrl.trim(),
                        serverUrl.trim(), username.trim(), password
                    )
                )
                status = "Provedor salvo. Nenhuma verificação de login é feita nesta versão."
                serverUrl = ""; username = ""; password = ""
            }, Modifier.fillMaxWidth())
            if (status.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(status, color = ArenaWhite, fontSize = 13.sp)
            }
        }
        if (store.providers.isNotEmpty()) {
            item { SectionTitle("Meus provedores") }
            items(store.providers) { p ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = ArenaCard), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(p.label, color = ArenaWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${p.type} • ${p.url}", color = ArenaGrey, fontSize = 12.sp)
                            if (p.username.isNotEmpty()) Text("Usuário: ${p.username}", color = ArenaGrey, fontSize = 12.sp)
                            if (p.password.isNotEmpty()) Text("Senha: ••••", color = ArenaGrey, fontSize = 12.sp)
                        }
                        Text("Remover", color = ArenaPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                            modifier = Modifier.clickable { store.removeProvider(p.id) })
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
