package com.needora.app

import android.app.Application
import com.needora.app.data.local.NeedoraDatabase
import com.needora.app.data.network.ConnectivityObserver
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.NotificationRepository
import com.needora.app.data.repository.SavedProgressRepository
import com.needora.app.data.repository.UserPreferencesRepository

class NeedoraApp : Application() {
    val needRepository: NeedRepository by lazy { NeedRepository() }
    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(applicationContext)
    }
    val savedProgressRepository: SavedProgressRepository by lazy {
        SavedProgressRepository(NeedoraDatabase.getInstance(applicationContext).savedProgressDao())
    }
    val notificationRepository: NotificationRepository by lazy {
        NotificationRepository(NeedoraDatabase.getInstance(applicationContext).savedProgressDao())
    }
    val connectivityObserver: ConnectivityObserver by lazy {
        ConnectivityObserver(applicationContext)
    }
}
