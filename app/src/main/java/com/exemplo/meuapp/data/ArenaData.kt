package com.exemplo.meuapp.data

// ARENA+ — modelos e dados de exemplo.
// Sem backend nesta versão: os dados nascem aqui e as alterações do
// administrador são guardadas localmente (SharedPreferences, em ArenaStore).

const val SAMPLE_STREAM_MUX = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
const val SAMPLE_STREAM_APPLE = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_hevc/master.m3u8"

val CATEGORIES = listOf(
    "Futebol", "UFC / MMA", "Basquete", "NFL",
    "Fórmula 1", "Tênis", "Vôlei", "Outros"
)

fun categoryEmoji(sport: String): String = when (sport) {
    "Futebol" -> "⚽"
    "UFC / MMA" -> "🥊"
    "Basquete" -> "🏀"
    "NFL" -> "🏈"
    "Fórmula 1" -> "🏎️"
    "Tênis" -> "🎾"
    "Vôlei" -> "🏐"
    else -> "🏆"
}

data class EventItem(
    val id: String,
    val title: String,
    val sport: String,
    val description: String,
    val date: String,
    val time: String,
    val status: String, // AO VIVO | EM BREVE | ENCERRADO
    val channel: String,
    val channelId: String,
    val streamUrl: String,
    val featured: Boolean = false,
    val popular: Int = 50,
    val coverColor: Long = 0xFF8B00FF,
    val coverEmoji: String = "🏆"
)

data class ChannelItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val streamUrl: String,
    val available: Boolean = true,
    val logoEmoji: String = "📺",
    val provider: String = "ARENA+",
    val imported: Boolean = false
)

data class ProviderItem(
    val id: String,
    val type: String, // M3U ou Xtream
    val label: String,
    val url: String,
    val username: String = "",
    val password: String = ""
)

fun seedChannels(): List<ChannelItem> = listOf(
    ChannelItem("ch-futebol", "ARENA+ Futebol", "Futebol", "Futebol ao vivo: campeonatos nacionais e internacionais.", SAMPLE_STREAM_MUX, true, "⚽"),
    ChannelItem("ch-fight", "ARENA+ Fight", "UFC / MMA", "Lutas, UFC e MMA ao vivo e sob demanda.", SAMPLE_STREAM_APPLE, true, "🥊"),
    ChannelItem("ch-basquete", "ARENA+ Basquete", "Basquete", "Basquete nacional e internacional ao vivo.", SAMPLE_STREAM_MUX, true, "🏀"),
    ChannelItem("ch-f1", "ARENA+ F1", "Fórmula 1", "Fórmula 1: treinos, classificação e corridas.", SAMPLE_STREAM_APPLE, true, "🏎️"),
    ChannelItem("ch-tenis", "ARENA+ Tênis", "Tênis", "Tênis ao vivo: torneios e grandes confrontos.", SAMPLE_STREAM_MUX, true, "🎾")
)

fun seedEvents(): List<EventItem> = listOf(
    EventItem("ev1", "Brasil x Argentina — Clássico Sul-Americano", "Futebol", "O maior clássico do futebol sul-americano, ao vivo na ARENA+.", "04 Dez 2026", "21:00", "AO VIVO", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_MUX, featured = true, popular = 98, coverColor = 0xFF8B00FF, coverEmoji = "⚽"),
    EventItem("ev2", "UFC 325: Cinturão dos Pesos-Pesados", "UFC / MMA", "Disputa de cinturão com card principal completo e preliminares.", "05 Dez 2026", "23:00", "EM BREVE", "ARENA+ Fight", "ch-fight", SAMPLE_STREAM_APPLE, featured = true, popular = 96, coverColor = 0xFF6500CC, coverEmoji = "🥊"),
    EventItem("ev3", "Flamengo x Palmeiras — Brasileirão", "Futebol", "Duelo direto na briga pelo título do Brasileirão.", "06 Dez 2026", "18:30", "EM BREVE", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_MUX, featured = true, popular = 94, coverColor = 0xFF8B00FF, coverEmoji = "⚽"),
    EventItem("ev4", "NBA: Lakers x Celtics", "Basquete", "Clássico da NBA entre Lakers e Celtics.", "04 Dez 2026", "22:30", "AO VIVO", "ARENA+ Basquete", "ch-basquete", SAMPLE_STREAM_APPLE, featured = true, popular = 92, coverColor = 0xFF6500CC, coverEmoji = "🏀"),
    EventItem("ev5", "GP de Abu Dhabi — Fórmula 1", "Fórmula 1", "A grande final da temporada de Fórmula 1.", "07 Dez 2026", "10:00", "EM BREVE", "ARENA+ F1", "ch-f1", SAMPLE_STREAM_MUX, featured = true, popular = 90, coverColor = 0xFF8B00FF, coverEmoji = "🏎️"),
    EventItem("ev6", "NFL: Chiefs x Bills", "NFL", "Confronto de gigantes da NFL, ao vivo.", "06 Dez 2026", "19:00", "EM BREVE", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_APPLE, featured = false, popular = 88, coverColor = 0xFF6500CC, coverEmoji = "🏈"),
    EventItem("ev7", "Final de Tênis — Masters", "Tênis", "A decisão do Masters com os dois melhores do mundo.", "05 Dez 2026", "16:00", "EM BREVE", "ARENA+ Tênis", "ch-tenis", SAMPLE_STREAM_MUX, featured = false, popular = 84, coverColor = 0xFF8B00FF, coverEmoji = "🎾"),
    EventItem("ev8", "Brasil x Itália — Vôlei Masculino", "Vôlei", "Seleção brasileira de vôlei em mais um grande desafio.", "08 Dez 2026", "20:00", "EM BREVE", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_APPLE, featured = false, popular = 80, coverColor = 0xFF6500CC, coverEmoji = "🏐"),
    EventItem("ev9", "São Paulo x Corinthians — Derby", "Futebol", "O derby paulista que para a cidade.", "03 Dez 2026", "20:00", "ENCERRADO", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_MUX, featured = false, popular = 97, coverColor = 0xFF8B00FF, coverEmoji = "⚽"),
    EventItem("ev10", "UFC Fight Night: Brasil", "UFC / MMA", "Noite de lutas com atletas brasileiros no card principal.", "04 Dez 2026", "19:00", "AO VIVO", "ARENA+ Fight", "ch-fight", SAMPLE_STREAM_APPLE, featured = false, popular = 86, coverColor = 0xFF6500CC, coverEmoji = "🥊"),
    EventItem("ev11", "Real Madrid x Barcelona — El Clásico", "Futebol", "El Clásico espanhol, ao vivo na ARENA+.", "09 Dez 2026", "17:00", "EM BREVE", "ARENA+ Futebol", "ch-futebol", SAMPLE_STREAM_MUX, featured = false, popular = 99, coverColor = 0xFF8B00FF, coverEmoji = "⚽"),
    EventItem("ev12", "NBB: Franca x Minas", "Basquete", "Clássico do basquete brasileiro pelo NBB.", "05 Dez 2026", "20:30", "EM BREVE", "ARENA+ Basquete", "ch-basquete", SAMPLE_STREAM_APPLE, featured = false, popular = 72, coverColor = 0xFF6500CC, coverEmoji = "🏀"),
    EventItem("ev13", "Tênis: Brasil Open — Semifinal", "Tênis", "Semifinal do Brasil Open com brasileiro na disputa.", "06 Dez 2026", "15:00", "EM BREVE", "ARENA+ Tênis", "ch-tenis", SAMPLE_STREAM_MUX, featured = false, popular = 68, coverColor = 0xFF8B00FF, coverEmoji = "🎾"),
    EventItem("ev14", "F1 Sprint — GP do Brasil", "Fórmula 1", "Corrida sprint do GP do Brasil em Interlagos.", "02 Dez 2026", "14:30", "ENCERRADO", "ARENA+ F1", "ch-f1", SAMPLE_STREAM_APPLE, featured = false, popular = 91, coverColor = 0xFF6500CC, coverEmoji = "🏎️")
)

/** Parse de playlist M3U/M3U8: lê #EXTINF e a URL da linha seguinte. */
fun parseM3u(text: String, providerLabel: String): List<ChannelItem> {
    val out = mutableListOf<ChannelItem>()
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    var i = 0
    var n = 0
    while (i < lines.size) {
        val line = lines[i]
        if (line.startsWith("#EXTINF")) {
            val name = line.substringAfter(",", "").trim().ifEmpty { "Canal ${n + 1}" }
            val group = Regex("group-title=\"([^\"]+)\"").find(line)?.groupValues?.getOrNull(1) ?: "Outros"
            val url = lines.getOrNull(i + 1)?.takeIf { !it.startsWith("#") } ?: ""
            if (url.startsWith("http")) {
                n++
                out.add(
                    ChannelItem(
                        id = "imp-${System.currentTimeMillis()}-$n",
                        name = name,
                        category = if (CATEGORIES.contains(group)) group else "Outros",
                        description = "Canal importado de $providerLabel.",
                        streamUrl = url,
                        available = true,
                        logoEmoji = categoryEmoji(if (CATEGORIES.contains(group)) group else "Outros"),
                        provider = providerLabel,
                        imported = true
                    )
                )
            }
            i += 2
        } else {
            i++
        }
    }
    return out
}
