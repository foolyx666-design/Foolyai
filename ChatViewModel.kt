package com.darkdolphin.ui
import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.darkdolphin.ai.*
import com.darkdolphin.memory.*
import kotlinx.coroutines.*

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, ConversationDatabase::class.java, "chat.db").build().messages()
    val settings = Settings(app)
    private val router = ModelRouter(app, LocalEngine(app), CloudEngine(settings), settings)
    val messages = dao.all()
    var mode by mutableStateOf(Mode.AUTO)
    var partial by mutableStateOf("")
    var busy by mutableStateOf(false)
    var status by mutableStateOf("")

    fun send(text: String) {
        if (text.isBlank() || busy) return
        busy = true; status = ""
        viewModelScope.launch {
            try {
                dao.add(ChatMessage(text.trim(), true))
                router.pick(mode).reply(dao.snapshot()).collect { partial += it }
                dao.add(ChatMessage(partial, false))
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { status = e.message ?: "حدث خطأ" }
            finally { partial = ""; busy = false }
        }
    }
    fun importModel(uri: Uri) {
        busy = true; status = "جارٍ نسخ النموذج…"
        viewModelScope.launch {
            status = try {
                withContext(Dispatchers.IO) {
                    router.local.reset()
                    val tmp = java.io.File(router.local.modelFile.path + ".tmp")
                    getApplication<Application>().contentResolver.openInputStream(uri)!!.use { input ->
                        tmp.outputStream().use { input.copyTo(it) }
                    }
                    check(tmp.renameTo(router.local.modelFile))
                }
                "تم تحميل النموذج"
            } catch (e: Exception) { "فشل النسخ: ${e.message}" }
            busy = false
        }
    }
    fun clear() { viewModelScope.launch { dao.clear() } }
}
