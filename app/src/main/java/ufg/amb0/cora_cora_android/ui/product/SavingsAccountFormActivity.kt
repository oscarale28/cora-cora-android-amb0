package ufg.amb0.cora_cora_android.ui.product

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.product.ProductDraft
import ufg.amb0.cora_cora_android.data.product.ProductType

class SavingsAccountFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_savings_account_form)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = android.view.View.VISIBLE
            setText(R.string.savings_form_title)
        }

        val nameInput = findViewById<EditText>(R.id.input_account_name)
        val balanceInput = findViewById<EditText>(R.id.input_starting_balance)
        val chipAhorros = findViewById<Chip>(R.id.chip_ahorros)
        val chipCorriente = findViewById<Chip>(R.id.chip_corriente)

        findViewById<MaterialButton>(R.id.btn_continue).setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                Toast.makeText(this, R.string.error_required_name, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val balance = balanceInput.text?.toString()?.toDoubleOrNull() ?: 0.0
            val accountType = if (chipCorriente.isChecked) "CORRIENTE" else "AHORROS"

            val draft = ProductDraft(
                type = ProductType.SAVINGS,
                name = name,
                accountType = accountType,
                startingBalance = balance
            )
            startActivity(
                Intent(this, ConfirmProductActivity::class.java)
                    .putExtra(ProductExtras.EXTRA_DRAFT, draft)
            )
        }
    }
}
