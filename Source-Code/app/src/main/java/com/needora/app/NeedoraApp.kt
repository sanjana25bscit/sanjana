package com.needora.app

import android.app.Application
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.UserPreferencesRepository

class NeedoraApp : Application() {
    val needRepository: NeedRepository by lazy { NeedRepository() }
    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(applicationContext)
    }
}
