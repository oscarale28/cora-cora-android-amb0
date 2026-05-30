package ufg.amb0.cora_cora_android

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.config.SupabaseClient

class CoraCoraApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            SupabaseClient.auth.awaitInitialization()
        }
    }
}
