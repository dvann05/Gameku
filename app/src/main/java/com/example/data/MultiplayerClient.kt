package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.abs

data class RemotePlayer(
    val uid: String,
    val name: String,
    val title: String = "",
    val level: Int,
    val tier: Int = 1,
    val heroClass: String,
    val weaponId: String,
    val x: Float,
    val y: Float,
    val facing: String,
    val action: String,
    val roomId: String
) {
    fun toPartyMemberInfo(): PartyMemberInfo = PartyMemberInfo(
        uid = uid,
        displayName = name,
        level = level,
        powerScore = (level * 100L),
        outfitId = if (heroClass == "MAGE") "robe_royal" else "tunic_emerald",
        hatId = "hat_explorer",
        zone = if (roomId.startsWith("estate:")) "Wilayahku" else "Lembah Agung",
        posX = x,
        posY = y,
        title = title,
        weaponId = weaponId,
        facing = facing,
        action = action,
        equippedTier = tier.coerceIn(1, 5),
        isPartyMember = false
    )
}

data class RemoteEmoteEvent(
    val uid: String,
    val name: String,
    val emote: String,
    val ts: Long
)

data class RemoteChatMessage(
    val uid: String,
    val name: String,
    val level: Int,
    val text: String,
    val ts: Long
)

data class RemoteRaidHit(
    val raidId: String,
    val uid: String,
    val name: String,
    val damage: Int,
    val ts: Long
)

/**
 * WebSocket companion client that connects Gameku to the VPS multiplayer server
 * (`wss://lembahagung.my.id/ws`), authenticating with the player's Firebase ID token.
 * Cloud save, auth, leaderboard, and trade remain on Firebase Firestore.
 */
class MultiplayerClient(
    private val scope: CoroutineScope,
    private val selfUid: String,
    private val wsUrl: String = BuildConfig.MP_WS_URL
) {
    private val client = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val playersMap = ConcurrentHashMap<String, RemotePlayer>()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _onlineCount = MutableStateFlow(1)
    val onlineCount: StateFlow<Int> = _onlineCount.asStateFlow()

    private val _remotePlayers = MutableStateFlow<List<RemotePlayer>>(emptyList())
    val remotePlayers: StateFlow<List<RemotePlayer>> = _remotePlayers.asStateFlow()

    private val _chatEvents = MutableSharedFlow<RemoteChatMessage>(extraBufferCapacity = 32)
    val chatEvents: SharedFlow<RemoteChatMessage> = _chatEvents.asSharedFlow()

    private val _raidHitEvents = MutableSharedFlow<RemoteRaidHit>(extraBufferCapacity = 32)
    val raidHitEvents: SharedFlow<RemoteRaidHit> = _raidHitEvents.asSharedFlow()

    private val _emoteEvents = MutableSharedFlow<RemoteEmoteEvent>(extraBufferCapacity = 32)
    val emoteEvents: SharedFlow<RemoteEmoteEvent> = _emoteEvents.asSharedFlow()

    @Volatile
    private var webSocket: WebSocket? = null

    @Volatile
    private var shouldRun = false

    @Volatile
    private var authenticated = false

    @Volatile
    private var currentRoomId: String = "valley"

    private var reconnectJob: Job? = null
    private var lastDisplayName: String = "Perintis"
    private var lastTitle: String = ""
    private var lastLevel: Int = 1
    private var lastTier: Int = 1
    private var lastHeroClass: String = "WARRIOR"
    private var lastWeaponId: String = ""
    private var lastX: Float = 4220f
    private var lastY: Float = 2960f
    private var lastFacing: String = "down"
    private var lastAction: String = "idle"
    private var lastMoveSentMs: Long = 0L

    fun start(
        displayName: String,
        level: Int,
        heroClass: String,
        weaponId: String,
        x: Float,
        y: Float,
        roomId: String = "valley",
        title: String = "",
        tier: Int = 1
    ) {
        if (wsUrl.isBlank() || selfUid.isBlank()) return
        lastDisplayName = displayName
        lastTitle = title.take(32)
        lastLevel = level
        lastTier = tier.coerceIn(1, 5)
        lastHeroClass = heroClass
        lastWeaponId = weaponId
        lastX = x
        lastY = y
        currentRoomId = roomId
        if (shouldRun) return
        shouldRun = true
        connect()
    }

    fun stop() {
        shouldRun = false
        authenticated = false
        reconnectJob?.cancel()
        reconnectJob = null
        try {
            webSocket?.close(1000, "Client closed")
        } catch (_: Exception) {
        }
        webSocket = null
        playersMap.clear()
        _remotePlayers.value = emptyList()
        _connected.value = false
    }

    fun joinRoom(roomId: String) {
        if (roomId == currentRoomId) return
        currentRoomId = roomId
        playersMap.clear()
        _remotePlayers.value = emptyList()
        if (!authenticated) return
        sendJson(
            JSONObject()
                .put("type", "join_room")
                .put("roomId", roomId)
        )
    }

    fun sendMoveIfNeeded(
        x: Float,
        y: Float,
        facing: String,
        action: String,
        heroClass: String,
        weaponId: String,
        level: Int,
        nowMs: Long,
        title: String = lastTitle,
        tier: Int = lastTier
    ) {
        if (!authenticated) return
        if (nowMs - lastMoveSentMs < MOVE_MIN_INTERVAL_MS) return

        val cleanTitle = title.take(32)
        val cleanTier = tier.coerceIn(1, 5)
        val changed = abs(x - lastX) > 1.5f ||
            abs(y - lastY) > 1.5f ||
            facing != lastFacing ||
            action != lastAction ||
            heroClass != lastHeroClass ||
            weaponId != lastWeaponId ||
            level != lastLevel ||
            cleanTier != lastTier ||
            cleanTitle != lastTitle

        if (!changed) return

        lastMoveSentMs = nowMs
        lastX = x
        lastY = y
        lastFacing = facing
        lastAction = action
        lastHeroClass = heroClass
        lastWeaponId = weaponId
        lastLevel = level
        lastTier = cleanTier
        lastTitle = cleanTitle

        sendJson(
            JSONObject()
                .put("type", "move")
                .put("x", x.toDouble())
                .put("y", y.toDouble())
                .put("facing", facing)
                .put("action", action)
                .put("heroClass", heroClass)
                .put("weaponId", weaponId)
                .put("level", level)
                .put("tier", cleanTier)
                .put("title", cleanTitle)
        )
    }

    fun sendEmote(emoteText: String) {
        val clean = emoteText.trim().take(36)
        if (!authenticated || clean.isEmpty()) return
        sendJson(
            JSONObject()
                .put("type", "emote")
                .put("emote", clean)
        )
    }

    fun sendChat(text: String) {
        val clean = text.trim().take(180)
        if (!authenticated || clean.isEmpty()) return
        sendJson(
            JSONObject()
                .put("type", "chat")
                .put("text", clean)
        )
    }

    fun sendRaidHit(raidId: String, damage: Int) {
        if (!authenticated || raidId.isBlank() || damage <= 0) return
        sendJson(
            JSONObject()
                .put("type", "raid_hit")
                .put("raidId", raidId)
                .put("damage", damage)
        )
    }

    private fun connect(attempt: Int = 0) {
        if (!shouldRun) return
        scope.launch(Dispatchers.IO) {
            val token = fetchFirebaseIdToken()
            if (!shouldRun) return@launch
            if (token.isNullOrBlank()) {
                scheduleReconnect(attempt + 1)
                return@launch
            }

            try {
                val request = Request.Builder().url(wsUrl).build()
                webSocket = client.newWebSocket(request, createListener(token, attempt))
            } catch (e: Exception) {
                Log.w(TAG, "WebSocket connect error: ${e.message}")
                scheduleReconnect(attempt + 1)
            }
        }
    }

    private fun createListener(token: String, attempt: Int) = object : WebSocketListener() {
        override fun onOpen(ws: WebSocket, response: Response) {
            val authPayload = JSONObject()
                .put("type", "auth")
                .put("token", token)
                .put("name", lastDisplayName)
                .put("title", lastTitle)
                .put("level", lastLevel)
                .put("tier", lastTier)
                .put("heroClass", lastHeroClass)
                .put("weaponId", lastWeaponId)
                .put("x", lastX.toDouble())
                .put("y", lastY.toDouble())
                .put("facing", lastFacing)
                .put("action", lastAction)
                .put("roomId", currentRoomId)
            ws.send(authPayload.toString())
        }

        override fun onMessage(ws: WebSocket, text: String) {
            try {
                handleMessage(JSONObject(text))
            } catch (e: Exception) {
                Log.w(TAG, "Invalid WS payload: ${e.message}")
            }
        }

        override fun onClosing(ws: WebSocket, code: Int, reason: String) {
            ws.close(1000, null)
        }

        override fun onClosed(ws: WebSocket, code: Int, reason: String) {
            handleDisconnect(attempt)
        }

        override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
            Log.w(TAG, "WebSocket failure: ${t.message}")
            handleDisconnect(attempt + 1)
        }
    }

    private fun handleDisconnect(nextAttempt: Int) {
        authenticated = false
        _connected.value = false
        playersMap.clear()
        _remotePlayers.value = emptyList()
        if (shouldRun) scheduleReconnect(nextAttempt)
    }

    private fun scheduleReconnect(attempt: Int) {
        if (!shouldRun) return
        reconnectJob?.cancel()
        val delayMs = (BASE_RECONNECT_MS * (1L shl attempt.coerceAtMost(4))).coerceAtMost(MAX_RECONNECT_MS)
        reconnectJob = scope.launch(Dispatchers.IO) {
            delay(delayMs)
            if (isActive && shouldRun) {
                connect(attempt)
            }
        }
    }

    private fun handleMessage(msg: JSONObject) {
        when (msg.optString("type")) {
            "auth_ok" -> {
                authenticated = true
                _connected.value = true
                _onlineCount.value = msg.optInt("onlineTotal", 1).coerceAtLeast(1)
            }

            "room_joined" -> {
                playersMap.clear()
                _onlineCount.value = msg.optInt("online", 1).coerceAtLeast(1)
                msg.optJSONArray("players")?.let { arr ->
                    upsertPlayersArray(arr)
                }
                publishPlayers()
            }

            "player_joined" -> {
                _onlineCount.value = msg.optInt("online", _onlineCount.value + 1).coerceAtLeast(1)
                msg.optJSONObject("player")?.let { p ->
                    val parsed = parseRemotePlayer(p)
                    if (parsed != null && parsed.uid != selfUid) {
                        playersMap[parsed.uid] = parsed
                        publishPlayers()
                    }
                }
            }

            "player_left" -> {
                val uid = msg.optString("uid")
                if (uid.isNotBlank()) playersMap.remove(uid)
                _onlineCount.value = msg.optInt("online", playersMap.size + 1).coerceAtLeast(1)
                publishPlayers()
            }

            "state_tick" -> {
                msg.optJSONArray("players")?.let { arr ->
                    if (upsertPlayersArray(arr)) {
                        publishPlayers()
                    }
                }
            }

            "chat" -> {
                _chatEvents.tryEmit(
                    RemoteChatMessage(
                        uid = msg.optString("uid"),
                        name = msg.optString("name", "Petualang"),
                        level = msg.optInt("level", 1),
                        text = msg.optString("text"),
                        ts = msg.optLong("ts", System.currentTimeMillis())
                    )
                )
            }

            "raid_hit" -> {
                _raidHitEvents.tryEmit(
                    RemoteRaidHit(
                        raidId = msg.optString("raidId"),
                        uid = msg.optString("uid"),
                        name = msg.optString("name", "Petualang"),
                        damage = msg.optInt("damage", 0),
                        ts = msg.optLong("ts", System.currentTimeMillis())
                    )
                )
            }

            "emote" -> {
                val emote = msg.optString("emote")
                if (emote.isNotBlank()) {
                    _emoteEvents.tryEmit(
                        RemoteEmoteEvent(
                            uid = msg.optString("uid"),
                            name = msg.optString("name", "Petualang"),
                            emote = emote,
                            ts = msg.optLong("ts", System.currentTimeMillis())
                        )
                    )
                }
            }

            "error" -> {
                Log.w(TAG, "Server error [${msg.optString("code")}]: ${msg.optString("message")}")
            }
        }
    }

    private fun upsertPlayersArray(arr: JSONArray): Boolean {
        var changed = false
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val parsed = parseRemotePlayer(obj) ?: continue
            if (parsed.uid == selfUid) continue
            playersMap[parsed.uid] = parsed
            changed = true
        }
        return changed
    }

    private fun parseRemotePlayer(obj: JSONObject): RemotePlayer? {
        val uid = obj.optString("uid")
        if (uid.isBlank()) return null
        val lvl = obj.optInt("level", 1)
        val rawTier = obj.optInt("tier", 0)
        val resolvedTier = if (rawTier in 1..5) {
            rawTier
        } else {
            CharacterTiers.all.lastOrNull { lvl >= it.minLevel }?.tier ?: 1
        }
        return RemotePlayer(
            uid = uid,
            name = obj.optString("name", "Petualang"),
            title = obj.optString("title", ""),
            level = lvl,
            tier = resolvedTier,
            heroClass = obj.optString("heroClass", "WARRIOR"),
            weaponId = obj.optString("weaponId", ""),
            x = obj.optDouble("x", 4220.0).toFloat(),
            y = obj.optDouble("y", 2960.0).toFloat(),
            facing = obj.optString("facing", "down"),
            action = obj.optString("action", "idle"),
            roomId = obj.optString("roomId", currentRoomId)
        )
    }

    private fun publishPlayers() {
        _remotePlayers.value = playersMap.values.toList()
    }

    private fun sendJson(obj: JSONObject) {
        val ws = webSocket ?: return
        try {
            ws.send(obj.toString())
        } catch (e: Exception) {
            Log.w(TAG, "WS send failed: ${e.message}")
        }
    }

    private suspend fun fetchFirebaseIdToken(): String? = suspendCancellableCoroutine { cont ->
        val user = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
        if (user == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        user.getIdToken(false)
            .addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result.token)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }

    private companion object {
        const val TAG = "MultiplayerClient"
        const val MOVE_MIN_INTERVAL_MS = 85L // ~12 Hz outgoing updates
        const val BASE_RECONNECT_MS = 3000L
        const val MAX_RECONNECT_MS = 30000L
    }
}
