package ufg.amb0.cora_cora_android.auth

import android.util.Log
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import ufg.amb0.cora_cora_android.config.SupabaseClient

class AuthService {
    private val scope = CoroutineScope(Dispatchers.Main)
    private val auth: Auth = SupabaseClient.auth

    fun signIn(email: String, password: String, callback: AuthCallback) {
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    auth.signInWith(Email) {
                        this.email = email
                        this.password = password
                    }
                }
                val userId = auth.currentUserOrNull()?.id
                val sessionCreated = auth.currentSessionOrNull() != null
                callback.onSuccess(
                    AuthResult(
                        success = sessionCreated,
                        userId = userId,
                        message = null,
                        sessionCreated = sessionCreated
                    )
                )
            } catch (e: Exception) {
                Log.e("AuthService", "signIn error", e)
                callback.onError(parseErrorMessage(e))
            }
        }
    }

    fun signUp(
        email: String,
        password: String,
        nombre: String,
        apellido: String,
        callback: AuthCallback
    ) {
        scope.launch {
            try {
                val userInfo = withContext(Dispatchers.IO) {
                    auth.signUpWith(Email) {
                        this.email = email
                        this.password = password
                        data = buildJsonObject {
                            put("nombre_usuario", nombre)
                            put("apellido", apellido)
                        }
                    }
                }
                val userId = auth.currentUserOrNull()?.id ?: userInfo?.id
                val sessionCreated = auth.currentSessionOrNull() != null
                callback.onSuccess(
                    AuthResult(
                        success = true,
                        userId = userId,
                        message = if (sessionCreated) {
                            null
                        } else {
                            "Registro exitoso. Por favor verifica tu correo."
                        },
                        sessionCreated = sessionCreated
                    )
                )
            } catch (e: Exception) {
                Log.e("AuthService", "signUp error", e)
                callback.onError(parseErrorMessage(e))
            }
        }
    }

    fun signOut(callback: AuthCallback) {
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    auth.signOut()
                }
                callback.onSuccess(
                    AuthResult(
                        success = true,
                        userId = null,
                        message = null,
                        sessionCreated = false
                    )
                )
            } catch (e: Exception) {
                Log.e("AuthService", "signOut error", e)
                callback.onError(parseErrorMessage(e))
            }
        }
    }

    fun isSessionValid(): Boolean {
        return try {
            auth.currentSessionOrNull() != null
        } catch (e: Exception) {
            false
        }
    }

    fun getCurrentUserId(): String? {
        return try {
            auth.currentUserOrNull()?.id
        } catch (e: Exception) {
            null
        }
    }

    private fun parseErrorMessage(e: Exception): String {
        if (e is AuthRestException) {
            return when (e.error) {
                "invalid_credentials" -> "Credenciales inválidas"
                "email_not_confirmed" -> "Por favor confirma tu correo electrónico"
                "email_exists",
                "user_already_exists" -> "El correo ya está registrado"
                "weak_password" -> "La contraseña es demasiado débil"
                "email_address_invalid" -> "Formato de correo inválido"
                else -> e.description?.ifBlank { null } ?: "Error de autenticación"
            }
        }

        val message = e.message ?: ""
        return when {
            message.contains("Invalid login credentials") -> "Credenciales inválidas"
            message.contains("Invalid email") -> "Formato de correo inválido"
            message.contains("Email not confirmed") -> "Por favor confirma tu correo electrónico"
            message.contains("User already registered") -> "El correo ya está registrado"
            else -> "Error de conexión: $message"
        }
    }

    interface AuthCallback {
        fun onSuccess(result: AuthResult)
        fun onError(message: String)
    }

    data class AuthResult(
        val success: Boolean,
        val userId: String?,
        val message: String?,
        val sessionCreated: Boolean
    )
}
