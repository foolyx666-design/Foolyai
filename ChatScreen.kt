package com.darkdolphin.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun ChatScreen(vm: ChatViewModel, openSettings: () -> Unit) {
    val messages by vm.messages.collectAsState(emptyList())
    var input by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModelSelector(vm.mode) { vm.mode = it }
            TextButton(onClick = openSettings) { Text("⚙") }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), reverseLayout = true) {
            if (vm.partial.isNotEmpty()) item { Bubble(vm.partial, false) }
            items(messages.asReversed(), key = { it.id }) { Bubble(it.text, it.fromUser) }
        }
        if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (vm.status.isNotEmpty()) Text(vm.status)
        Row {
            OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text("اكتب…") })
            Button(onClick = { vm.send(input); input = "" }, enabled = !vm.busy && input.isNotBlank()) { Text("إرسال") }
        }
    }
}
@Composable private fun Bubble(text: String, user: Boolean) {
    Card(Modifier.fillMaxWidth().padding(start = if (user) 48.dp else 0.dp, end = if (user) 0.dp else 48.dp, top = 8.dp),
        colors = CardDefaults.cardColors(containerColor =
            if (user) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
        Text(text, Modifier.padding(12.dp))
    }
}
