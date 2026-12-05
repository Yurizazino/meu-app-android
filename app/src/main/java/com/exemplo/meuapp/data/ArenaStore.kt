package com.exemplo.meuapp.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject

/**
 * ARENA+ — armazenamento local (SharedPreferences + JSON).
 *
 * Não há backend nesta versão: eventos/canais criados ou editados no
 * painel administrativo, favoritos, histórico, provedores IPTV e o PIN
 * do administrador ficam guardados apenas neste aparelho.
 * A proteção do administrador é local; não é segurança de servidor.
 */
class ArenaStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("arena_plus", Context.MODE_PRIVATE)

    val events = mutableStateListOf<EventItem>()
    val channels = mutableStateListOf<ChannelItem>()
    val providers = mutableStateListOf<ProviderItem>()
    val favEvents = mutableStateListOf<String>()
    val favChannels = mutableStateListOf<String>()
    val favCategories = mutableStateListOf<String>()
    val history = mutableStateListOf<String>()
    val featuredOrder = mutableStateListOf<String>()
    val adminPin = mutableStateOf("1234")
    val adminLoggedIn = mutableStateOf(false)

    private val customEvents = mutableListOf<EventItem>()
    private val deletedEventIds = mutableSetOf<String>()
    private val customChannels = mutableListOf<ChannelItem>()
    private val deletedChannelIds = mutableSetOf<String>()

    init {
        loadAll()
    }

    // ---------- JSON helpers ----------

    private fun eventToJson(e: EventItem): JSONObject = JSONObject().apply {
        put("id", e.id); put("title", e.title); put("sport", e.sport)
        put("description", e.description); put("date", e.date); put("time", e.time)
        put("status", e.status); put("channel", e.channel); put("channelId", e.channelId)
        put("streamUrl", e.streamUrl); put("featured", e.featured); put("popular", e.popular)
        put("coverColor", e.coverColor); put("coverEmoji", e.coverEmoji)
    }

    private fun jsonToEvent(o: JSONObject): EventItem = EventItem(
        id = o.optString("id"), title = o.optString("title"), sport = o.optString("sport"),
        description = o.optString("description"), date = o.optString("date"), time = o.optString("time"),
        status = o.optString("status", "EM BREVE"), channel = o.optString("channel"),
        channelId = o.optString("channelId"), streamUrl = o.optString("streamUrl"),
        featured = o.optBoolean("featured", false), popular = o.optInt("popular", 50),
        coverColor = o.optLong("coverColor", 0xFF8B00FF), coverEmoji = o.optString("coverEmoji", "🏆")
    )

    private fun channelToJson(c: ChannelItem): JSONObject = JSONObject().apply {
        put("id", c.id); put("name", c.name); put("category", c.category)
        put("description", c.description); put("streamUrl", c.streamUrl)
        put("available", c.available); put("logoEmoji", c.logoEmoji)
        put("provider", c.provider); put("imported", c.imported)
    }

    private fun jsonToChannel(o: JSONObject): ChannelItem = ChannelItem(
        id = o.optString("id"), name = o.optString("name"), category = o.optString("category"),
        description = o.optString("description"), streamUrl = o.optString("streamUrl"),
        available = o.optBoolean("available", true), logoEmoji = o.optString("logoEmoji", "📺"),
        provider = o.optString("provider", "ARENA+"), imported = o.optBoolean("imported", false)
    )

    private fun providerToJson(p: ProviderItem): JSONObject = JSONObject().apply {
        put("id", p.id); put("type", p.type); put("label", p.label)
        put("url", p.url); put("username", p.username); put("password", p.password)
    }

    private fun jsonToProvider(o: JSONObject): ProviderItem = ProviderItem(
        id = o.optString("id"), type = o.optString("type"), label = o.optString("label"),
        url = o.optString("url"), username = o.optString("username"), password = o.optString("password")
    )

    private fun loadStringList(key: String): List<String> {
        val raw = prefs.getString(key, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotEmpty() }
        } catch (_: Exception) {
            raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
    }

    private fun saveStringList(key: String, values: List<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    // ---------- load / save ----------

    private fun loadAll() {
        customEvents.clear()
        try {
            val arr = JSONArray(prefs.getString("custom_events", "[]") ?: "[]")
            for (i in 0 until arr.length()) customEvents.add(jsonToEvent(arr.getJSONObject(i)))
        } catch (_: Exception) { }
        deletedEventIds.clear()
        deletedEventIds.addAll(loadStringList("deleted_events"))
        customChannels.clear()
        try {
            val arr = JSONArray(prefs.getString("custom_channels", "[]") ?: "[]")
            for (i in 0 until arr.length()) customChannels.add(jsonToChannel(arr.getJSONObject(i)))
        } catch (_: Exception) { }
        deletedChannelIds.clear()
        deletedChannelIds.addAll(loadStringList("deleted_channels"))

        events.clear()
        val byId = customEvents.associateBy { it.id }
        seedEvents().filter { it.id !in deletedEventIds }.forEach { seed ->
            events.add(byId[seed.id] ?: seed)
        }
        customEvents.filter { it.id !in events.map { e -> e.id } }.forEach { events.add(it) }

        channels.clear()
        val chById = customChannels.associateBy { it.id }
        seedChannels().filter { it.id !in deletedChannelIds }.forEach { seed ->
            channels.add(chById[seed.id] ?: seed)
        }
        customChannels.filter { it.id !in channels.map { c -> c.id } }.forEach { channels.add(it) }

        providers.clear()
        try {
            val arr = JSONArray(prefs.getString("providers", "[]") ?: "[]")
            for (i in 0 until arr.length()) providers.add(jsonToProvider(arr.getJSONObject(i)))
        } catch (_: Exception) { }

        favEvents.clear(); favEvents.addAll(loadStringList("fav_events"))
        favChannels.clear(); favChannels.addAll(loadStringList("fav_channels"))
        favCategories.clear(); favCategories.addAll(loadStringList("fav_categories"))
        history.clear(); history.addAll(loadStringList("history"))
        featuredOrder.clear(); featuredOrder.addAll(loadStringList("featured_order"))
        if (featuredOrder.isEmpty()) featuredOrder.addAll(events.filter { it.featured }.map { it.id })
        adminPin.value = prefs.getString("admin_pin", "1234") ?: "1234"
    }

    private fun saveEvents() {
        val arr = JSONArray()
        customEvents.forEach { arr.put(eventToJson(it)) }
        prefs.edit().putString("custom_events", arr.toString()).apply()
        saveStringList("deleted_events", deletedEventIds.toList())
        saveStringList("featured_order", featuredOrder.toList())
    }

    private fun saveChannels() {
        val arr = JSONArray()
        customChannels.forEach { arr.put(channelToJson(it)) }
        prefs.edit().putString("custom_channels", arr.toString()).apply()
        saveStringList("deleted_channels", deletedChannelIds.toList())
    }

    private fun saveProviders() {
        val arr = JSONArray()
        providers.forEach { arr.put(providerToJson(it)) }
        prefs.edit().putString("providers", arr.toString()).apply()
    }

    // ---------- eventos / canais (admin) ----------

    fun upsertEvent(event: EventItem) {
        val idx = events.indexOfFirst { it.id == event.id }
        if (idx >= 0) events[idx] = event else events.add(event)
        val cIdx = customEvents.indexOfFirst { it.id == event.id }
        if (cIdx >= 0) customEvents[cIdx] = event else customEvents.add(event)
        deletedEventIds.remove(event.id)
        if (event.featured && event.id !in featuredOrder) featuredOrder.add(event.id)
        if (!event.featured) featuredOrder.remove(event.id)
        saveEvents()
    }

    fun deleteEvent(id: String) {
        events.removeAll { it.id == id }
        customEvents.removeAll { it.id == id }
        if (seedEvents().any { it.id == id }) deletedEventIds.add(id)
        featuredOrder.remove(id)
        favEvents.remove(id)
        history.remove(id)
        saveEvents()
        saveStringList("fav_events", favEvents.toList())
        saveStringList("history", history.toList())
    }

    fun moveFeatured(id: String, up: Boolean) {
        val i = featuredOrder.indexOf(id)
        if (i < 0) return
        val j = if (up) i - 1 else i + 1
        if (j < 0 || j >= featuredOrder.size) return
        val tmp = featuredOrder[i]
        featuredOrder[i] = featuredOrder[j]
        featuredOrder[j] = tmp
        saveStringList("featured_order", featuredOrder.toList())
    }

    fun featuredEvents(): List<EventItem> {
        val byId = events.associateBy { it.id }
        val ordered = featuredOrder.mapNotNull { byId[it] }
        val rest = events.filter { it.featured && it.id !in featuredOrder }
        return ordered + rest
    }

    fun upsertChannel(channel: ChannelItem) {
        val idx = channels.indexOfFirst { it.id == channel.id }
        if (idx >= 0) channels[idx] = channel else channels.add(channel)
        val cIdx = customChannels.indexOfFirst { it.id == channel.id }
        if (cIdx >= 0) customChannels[cIdx] = channel else customChannels.add(channel)
        deletedChannelIds.remove(channel.id)
        saveChannels()
    }

    fun deleteChannel(id: String) {
        channels.removeAll { it.id == id }
        customChannels.removeAll { it.id == id }
        if (seedChannels().any { it.id == id }) deletedChannelIds.add(id)
        favChannels.remove(id)
        saveChannels()
        saveStringList("fav_channels", favChannels.toList())
    }

    fun addProvider(provider: ProviderItem) {
        providers.add(provider)
        saveProviders()
    }

    fun removeProvider(id: String) {
        providers.removeAll { it.id == id }
        saveProviders()
    }

    fun addImportedChannels(newChannels: List<ChannelItem>) {
        newChannels.forEach { upsertChannel(it) }
    }

    // ---------- favoritos / histórico ----------

    fun toggleFavEvent(id: String) {
        if (favEvents.contains(id)) favEvents.remove(id) else favEvents.add(id)
        saveStringList("fav_events", favEvents.toList())
    }

    fun toggleFavChannel(id: String) {
        if (favChannels.contains(id)) favChannels.remove(id) else favChannels.add(id)
        saveStringList("fav_channels", favChannels.toList())
    }

    fun toggleFavCategory(name: String) {
        if (favCategories.contains(name)) favCategories.remove(name) else favCategories.add(name)
        saveStringList("fav_categories", favCategories.toList())
    }

    fun recordWatch(id: String) {
        history.remove(id)
        history.add(0, id)
        while (history.size > 10) history.removeAt(history.size - 1)
        saveStringList("history", history.toList())
    }

    fun clearHistory() {
        history.clear()
        saveStringList("history", history.toList())
    }

    // ---------- admin ----------

    fun setAdminPin(newPin: String) {
        adminPin.value = newPin
        prefs.edit().putString("admin_pin", newPin).apply()
    }

    fun eventById(id: String): EventItem? = events.firstOrNull { it.id == id }
    fun channelById(id: String): ChannelItem? = channels.firstOrNull { it.id == id }
}
