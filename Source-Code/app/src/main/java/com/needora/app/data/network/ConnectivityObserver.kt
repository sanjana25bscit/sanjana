package com.needora.app.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object OfflinePolicy {
    val availableOfflineFeatures: List<String> = listOf(
        "Cached relief requests & priority board",
        "Completed requests & status history",
        "Saved bookmarks, quiz results & checklists",
        "Activity history & local profile edits",
        "Learning & safety preparedness guides"
    )

    val unavailableOnlineFeatures: List<String> = listOf(
        "Live cloud sync across multiple devices",
        "Remote helper messaging & dispatch",
        "Cloud account authentication & backup",
        "Real-time push alerts from external servers"
    )
}

class ConnectivityObserver(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isOnline = MutableStateFlow(queryIsConnected())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = queryIsConnected()
        }

        override fun onLost(network: Network) {
            _isOnline.value = queryIsConnected()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            _isOnline.value = networkCapabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_INTERNET
            ) && networkCapabilities.hasCapability(
                NetworkCapabilities.NET_CAPABILITY_VALIDATED
            )
        }
    }

    init {
        runCatching {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        }
    }

    fun checkNow(): Boolean {
        val connected = queryIsConnected()
        _isOnline.value = connected
        return connected
    }

    private fun queryIsConnected(): Boolean = runCatching {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(false)
}
