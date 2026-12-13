package com.darkdolphin.ai
import com.darkdolphin.memory.ChatMessage
import kotlinx.coroutines.flow.Flow

interface AIEngine {
    /** history ends with the new user message; emits text chunks */
    fun reply(history: List<ChatMessage>): Flow<String>
}
