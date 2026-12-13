package com.darkdolphin.ai
import com.darkdolphin.memory.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Works with any OpenAI-compatible /chat/completions endpoint */
class CloudEngine(private val settings: Settings) : AIEngine {
    override fun reply(history: List<ChatMessage>): Flow<String> = flow {
        check(settings.url.startsWith("https://") && settings.key.isNotBlank()) { "أكمل إعدادات السحابة" }
        val messages = JSONArray()
        history.takeLast(20).forEach {
            messages.put(JSONObject().put("role", if (it.fromUser) "user" else "assistant").put("content", it.text))
        }
        val body = JSONObject().put("model", settings.model).put("messages", messages).toString()
        val con = URL(settings.url).openConnection() as HttpURLConnection
        try {
            con.requestMethod = "POST"; con.doOutput = true
            con.connectTimeout = 20_000; con.readTimeout = 90_000
            con.setRequestProperty("Content-Type", "application/json")
            con.setRequestProperty("Authorization", "Bearer ${settings.key}")
            con.outputStream.use { it.write(body.toByteArray()) }
            check(con.responseCode in 200..299) { "خطأ من الخادم: ${con.responseCode}" }
            val json = JSONObject(con.inputStream.bufferedReader().readText())
            emit(json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"))
        } finally { con.disconnect() }
    }.flowOn(Dispatchers.IO)
}
