package ufg.amb0.cora_cora_android.ui.wallet

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.CardPaymentRepository
import ufg.amb0.cora_cora_android.data.dto.CuentaForGoalDto
import ufg.amb0.cora_cora_android.data.dto.TarjetaPaymentDto
import java.text.NumberFormat
import java.util.Locale

class PayCardActivity : AppCompatActivity() {

    private val repository = CardPaymentRepository()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    private var cuentas: List<CuentaForGoalDto> = emptyList()
    private var tarjeta: TarjetaPaymentDto? = null

    private lateinit var loading: CircularProgressIndicator
    private lateinit var payButton: MaterialButton
    private lateinit var amountInput: EditText
    private lateinit var accountSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pay_card)

        val productId = intent.getStringExtra(EXTRA_PRODUCT_ID)
        if (productId.isNullOrBlank()) {
            finish()
            return
        }

        findViewById<ImageButton>(R.id.btn_nav).apply {
            setImageResource(R.drawable.ic_arrow_back)
            setOnClickListener { finish() }
        }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = View.VISIBLE
            setText(R.string.pay_card_title)
        }

        loading = findViewById(R.id.pay_card_loading)
        payButton = findViewById(R.id.btn_pay_card)
        amountInput = findViewById(R.id.input_pay_card_amount)
        accountSpinner = findViewById(R.id.spinner_pay_card_account)

        findViewById<MaterialButton>(R.id.btn_pay_card_full).setOnClickListener {
            val balance = tarjeta?.saldoActual ?: 0.0
            if (balance > 0) {
                amountInput.setText(formatAmountForInput(balance))
            }
        }

        payButton.setOnClickListener { handlePay(productId) }
        loadData(productId)
    }

    private fun loadData(productId: String) {
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                tarjeta = repository.getTarjetaForProduct(productId)
                val card = tarjeta
                if (card == null) {
                    Toast.makeText(this@PayCardActivity, R.string.home_load_error, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }

                val cardBalance = card.saldoActual ?: 0.0
                if (cardBalance <= 0) {
                    Toast.makeText(this@PayCardActivity, R.string.pay_card_no_balance, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }

                findViewById<TextView>(R.id.text_pay_card_name).text =
                    card.producto?.nombreProducto ?: getString(R.string.wallet_balance_card)
                findViewById<TextView>(R.id.text_pay_card_balance).text =
                    getString(R.string.pay_card_balance_due, currencyFormat.format(cardBalance))
                amountInput.setText(formatAmountForInput(cardBalance))

                cuentas = repository.getUserCuentas()
                if (cuentas.isEmpty()) {
                    Toast.makeText(this@PayCardActivity, R.string.pay_card_no_accounts, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }

                val labels = cuentas.map { cuenta ->
                    val name = cuenta.producto?.nombreProducto ?: cuenta.tipoCuenta ?: "Cuenta"
                    val saldo = currencyFormat.format(cuenta.saldo ?: 0.0)
                    "$name · $saldo"
                }
                accountSpinner.adapter = ArrayAdapter(
                    this@PayCardActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    labels
                )
            } catch (e: Exception) {
                Toast.makeText(
                    this@PayCardActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun handlePay(productId: String) {
        val amountText = amountInput.text?.toString()?.trim()?.replace(",", ".") ?: ""
        val monto = amountText.toDoubleOrNull()
        if (monto == null || monto <= 0) {
            Toast.makeText(this, R.string.error_required_amount, Toast.LENGTH_SHORT).show()
            return
        }

        if (cuentas.isEmpty()) {
            Toast.makeText(this, R.string.pay_card_no_accounts, Toast.LENGTH_SHORT).show()
            return
        }

        val cuenta = cuentas[accountSpinner.selectedItemPosition]
        val cuentaId = cuenta.idCuenta

        lifecycleScope.launch {
            loading.isVisible = true
            payButton.isEnabled = false
            try {
                repository.payCardBalance(productId, cuentaId, monto)
                Toast.makeText(this@PayCardActivity, R.string.pay_card_success, Toast.LENGTH_LONG).show()
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@PayCardActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading.isVisible = false
                payButton.isEnabled = true
            }
        }
    }

    private fun formatAmountForInput(amount: Double): String =
        if (amount % 1.0 == 0.0) amount.toLong().toString() else "%.2f".format(amount)

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
}
