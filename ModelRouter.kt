package com.darkdolphin.ai
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

enum class Mode(val label: String) { AUTO("تلقائي"), LOCAL("محلي"), CLOUD("سحابي") }

class ModelRouter(private val context: Context, val local: LocalEngine, private val cloud: CloudEngine,
                  private val settings: Settings) {
    private fun online(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        return cm.getNetworkCapabilities(cm.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }
    fun pick(mode: Mode): AIEngine = when (mode) {
        Mode.LOCAL -> local
        Mode.CLOUD -> cloud
        Mode.AUTO -> if (online() && settings.key.isNotBlank()) cloud else local
    }
}
