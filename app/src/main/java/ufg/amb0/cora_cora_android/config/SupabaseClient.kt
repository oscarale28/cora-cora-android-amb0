package ufg.amb0.cora_cora_android.config

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = AppConfig.supabaseUrlValue,
        supabaseKey = AppConfig.supabaseAnonKeyValue
    ) {
        install(Auth)
        install(Postgrest)
    }

    val auth: Auth get() = client.auth
    val postgrest: Postgrest get() = client.postgrest
}