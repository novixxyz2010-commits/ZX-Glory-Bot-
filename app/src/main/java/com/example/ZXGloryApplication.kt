package com.example

import android.app.Application
import com.example.data.local.SettingsRepository
import com.example.data.local.ZXGloryDatabase
import com.example.data.network.ConnectivityMonitor
import com.example.data.remote.BackendClientFactory
import com.example.data.repository.GloryRepository

class ZXGloryApplication : Application() {

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var gloryRepository: GloryRepository
        private set

    lateinit var connectivityMonitor: ConnectivityMonitor
        private set

    private var database: ZXGloryDatabase? = null

    override fun onCreate() {
        super.onCreate()
        val db = ZXGloryDatabase.create(this)
        database = db
        settingsRepository = SettingsRepository(this)
        connectivityMonitor = ConnectivityMonitor(this)
        gloryRepository = GloryRepository(
            clientFactory = BackendClientFactory(),
            historyDao = db.requestHistoryDao()
        )
    }

    override fun onTerminate() {
        connectivityMonitor.unregister()
        super.onTerminate()
    }
}
