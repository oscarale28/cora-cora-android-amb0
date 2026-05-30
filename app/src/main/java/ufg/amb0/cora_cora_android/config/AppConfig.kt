package ufg.amb0.cora_cora_android.config

import ufg.amb0.cora_cora_android.BuildConfig

object AppConfig {
    val supabaseUrlValue: String = BuildConfig.SUPABASE_URL
    val supabaseAnonKeyValue: String = BuildConfig.SUPABASE_ANON_KEY

    init {
        require(supabaseUrlValue.isNotEmpty() && supabaseAnonKeyValue.isNotEmpty()) {
            "SUPABASE_URL and SUPABASE_ANON_KEY must be defined in local.properties"
        }
    }
}
