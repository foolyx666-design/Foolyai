package com.darkdolphin.ai
import android.content.Context
import com.darkdolphin.memory.ChatMessage
import com.google.ai.edge.litertlm.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.io.File

class LocalEngine(private val context: Context) : AIEngine {
    val modelFile = File(context.filesDir, "model.litertlm")
    private var engine: Engine? = null

    fun reset() { engine?.close(); engine = null }

    override fun reply(history: List<ChatMessage>): Flow<String> = flow {
        check(modelFile.exists()) { "اختر ملف النموذج المحلي من الإعدادات" }
        val e = engine ?: Engine(EngineConfig(modelFile.path, cacheDir = context.cacheDir.path))
            .also { it.initialize(); engine = it }
        val past = history.dropLast(1).takeLast(10).map {
            if (it.fromUser) Message.user(it.text) else Message.model(it.text)
        }
        e.createConversation(ConversationConfig(initialMessages = past)).use { c ->
            c.sendMessageAsync(history.last().text).collect { emit(it.toString()) }
        }
    }.flowOn(Dispatchers.IO)
}
