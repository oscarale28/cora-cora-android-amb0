package ufg.amb0.cora_cora_android.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.ui.home.HomeActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var emailError: TextView
    private lateinit var passwordError: TextView
    private lateinit var loginButton: MaterialButton
    private lateinit var registerButton: TextView
    private lateinit var loading: CircularProgressIndicator
    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        AuthManager.init(this)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        emailError = findViewById(R.id.email_error)
        passwordError = findViewById(R.id.password_error)
        loginButton = findViewById(R.id.login_button)
        registerButton = findViewById(R.id.register_button)
        loading = findViewById(R.id.loading)
    }

    private fun setupListeners() {
        loginButton.setOnClickListener { attemptLogin() }
        registerButton.setOnClickListener { navigateToRegister() }
        findViewById<ImageButton>(R.id.btn_toggle_password).setOnClickListener {
            handleTogglePassword()
        }
        findViewById<TextView>(R.id.link_terms).setOnClickListener { showComingSoon() }
        findViewById<TextView>(R.id.link_privacy).setOnClickListener { showComingSoon() }
    }

    private fun handleTogglePassword() {
        passwordVisible = !passwordVisible
        val selection = passwordInput.selectionEnd
        if (passwordVisible) {
            passwordInput.transformationMethod = null
            findViewById<ImageButton>(R.id.btn_toggle_password)
                .setImageResource(R.drawable.ic_visibility_off)
        } else {
            passwordInput.transformationMethod = PasswordTransformationMethod.getInstance()
            findViewById<ImageButton>(R.id.btn_toggle_password)
                .setImageResource(R.drawable.ic_visibility)
        }
        passwordInput.setSelection(selection.coerceAtLeast(0))
    }

    private fun showComingSoon() {
        Toast.makeText(this, R.string.login_coming_soon, Toast.LENGTH_SHORT).show()
    }

    private fun attemptLogin() {
        clearErrors()

        val email = emailInput.text?.toString()?.trim() ?: ""
        val password = passwordInput.text?.toString()?.trim() ?: ""

        if (!validateInputs(email, password)) {
            return
        }

        setLoading(true)

        AuthManager.getAuthService().signIn(email, password, object : AuthService.AuthCallback {
            override fun onSuccess(result: AuthService.AuthResult) {
                setLoading(false)
                if (!result.sessionCreated || result.userId == null) {
                    Toast.makeText(
                        this@LoginActivity,
                        result.message ?: "Por favor confirma tu correo electrónico",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
                AuthManager.setAuthenticated(result.userId)
                navigateToHome()
            }

            override fun onError(message: String) {
                setLoading(false)
                showErrors(message)
            }
        })
    }

    private fun validateInputs(email: String, password: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            emailError.text = "Este campo es requerido"
            emailError.visibility = View.VISIBLE
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError.text = "Ingresa un correo válido"
            emailError.visibility = View.VISIBLE
            isValid = false
        }

        if (password.isEmpty()) {
            passwordError.text = "Este campo es requerido"
            passwordError.visibility = View.VISIBLE
            isValid = false
        }

        return isValid
    }

    private fun clearErrors() {
        emailError.visibility = View.GONE
        passwordError.visibility = View.GONE
    }

    private fun showErrors(message: String) {
        if (message.contains("Credenciales") || message.contains("inválidas")) {
            emailError.text = "Credenciales inválidas"
            passwordError.text = "Credenciales inválidas"
            emailError.visibility = View.VISIBLE
            passwordError.visibility = View.VISIBLE
        } else {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        loginButton.isEnabled = !isLoading
        registerButton.isEnabled = !isLoading
        loading.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun navigateToRegister() {
        startActivity(Intent(this, RegisterActivity::class.java))
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
