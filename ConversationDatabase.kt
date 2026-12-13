package com.darkdolphin.memory
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity data class ChatMessage(val text: String, val fromUser: Boolean,
                               @PrimaryKey(autoGenerate = true) val id: Long = 0)
@Dao interface MessageDao {
    @Query("SELECT * FROM ChatMessage ORDER BY id") fun all(): Flow<List<ChatMessage>>
    @Query("SELECT * FROM ChatMessage ORDER BY id") suspend fun snapshot(): List<ChatMessage>
    @Insert suspend fun add(m: ChatMessage)
    @Query("DELETE FROM ChatMessage") suspend fun clear()
}
@Database(entities = [ChatMessage::class], version = 1, exportSchema = false)
abstract class ConversationDatabase : RoomDatabase() { abstract fun messages(): MessageDao }
