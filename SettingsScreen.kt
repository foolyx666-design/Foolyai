package com.darkdolphin.ui
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable fun SettingsScreen(vm: ChatViewModel, close: () -> Unit) {
    var url by remember { mutableStateOf(vm.settings.url) }
    var model by remember { mutableStateOf(vm.settings.model) }
    var key by remember { mutableStateOf(vm.settings.key) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(vm::importModel) }
    BackHandler(onBack = close)
    Column(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), label = { Text("رابط API (https)") })
        OutlinedTextField(model, { model = it }, Modifier.fillMaxWidth(), label = { Text("اسم النموذج") })
        OutlinedTextField(key, { key = it }, Modifier.fillMaxWidth(), label = { Text("المفتاح") },
            visualTransformation = PasswordVisualTransformation())
        Button(onClick = { vm.settings.url = url; vm.settings.model = model; vm.settings.key = key; close() }) { Text("حفظ") }
        OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !vm.busy) { Text("اختيار النموذج المحلي (.litertlm)") }
        TextButton(onClick = vm::clear, enabled = !vm.busy) { Text("مسح المحادثة") }
        Text(vm.status)
    }
}
