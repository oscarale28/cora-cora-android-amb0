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

class RegisterActivity : AppCompatActivity() {
    private lateinit var firstNameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var firstNameError: TextView
    private lateinit var lastNameError: TextView
    private lateinit var emailError: TextView
    private lateinit var passwordError: TextView
    private lateinit var registerButton: MaterialButton
    private lateinit var loginButton: TextView
    private lateinit var loading: CircularProgressIndicator
    private var passwordVisible = false

    private val passwordPattern = ".{6,}".toRegex()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        AuthManager.init(this)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        firstNameInput = findViewById(R.id.first_name_input)
        lastNameInput = findViewById(R.id.last_name_input)
        emailInput = findViewById(R.id.email_input)
        passwordInput = findViewById(R.id.password_input)
        firstNameError = findViewById(R.id.first_name_error)
        lastNameError = findViewById(R.id.last_name_error)
        emailError = findViewById(R.id.email_error)
        passwordError = findViewById(R.id.password_error)
        registerButton = findViewById(R.id.register_button)
        loginButton = findViewById(R.id.login_button)
        loading = findViewById(R.id.loading)
    }

    private fun setupListeners() {
        registerButton.setOnClickListener { attemptRegister() }
        loginButton.setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btn_toggle_password).setOnClickListener {
            handleTogglePassword()
        }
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

    private fun attemptRegister() {
        clearErrors()

        val firstName = firstNameInput.text?.toString()?.trim() ?: ""
        val lastName = lastNameInput.text?.toString()?.trim() ?: ""
        val email = emailInput.text?.toString()?.trim() ?: ""
        val password = passwordInput.text?.toString()?.trim() ?: ""

        if (!validateInputs(firstName, lastName, email, password)) {
            return
        }

        setLoading(true)

        AuthManager.getAuthService().signUp(email, password, firstName, lastName, object : AuthService.AuthCallback {
            override fun onSuccess(result: AuthService.AuthResult) {
                setLoading(false)
                if (result.sessionCreated && result.userId != null) {
                    AuthManager.setAuthenticated(result.userId)
                    navigateToHome()
                    return
                }
                result.message?.let {
                    Toast.makeText(this@RegisterActivity, it, Toast.LENGTH_LONG).show()
                }
                finish()
            }

            override fun onError(message: String) {
                setLoading(false)
                Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun validateInputs(firstName: String, lastName: String, email: String, password: String): Boolean {
        var isValid = true

        if (firstName.isEmpty()) {
            firstNameError.text = getString(R.string.register_error_first_name)
            firstNameError.visibility = View.VISIBLE
            isValid = false
        }

        if (lastName.isEmpty()) {
            lastNameError.text = getString(R.string.register_error_last_name)
            lastNameError.visibility = View.VISIBLE
            isValid = false
        }

        if (email.isEmpty()) {
            emailError.text = getString(R.string.register_error_email)
            emailError.visibility = View.VISIBLE
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError.text = getString(R.string.register_error_email_invalid)
            emailError.visibility = View.VISIBLE
            isValid = false
        }

        if (password.isEmpty()) {
            passwordError.text = getString(R.string.register_error_password)
            passwordError.visibility = View.VISIBLE
            isValid = false
        } else if (!passwordPattern.matches(password)) {
            passwordError.text = getString(R.string.register_error_password_length)
            passwordError.visibility = View.VISIBLE
            isValid = false
        }

        return isValid
    }

    private fun clearErrors() {
        firstNameError.visibility = View.GONE
        lastNameError.visibility = View.GONE
        emailError.visibility = View.GONE
        passwordError.visibility = View.GONE
    }

    private fun setLoading(isLoading: Boolean) {
        registerButton.isEnabled = !isLoading
        loginButton.isEnabled = !isLoading
        loading.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
