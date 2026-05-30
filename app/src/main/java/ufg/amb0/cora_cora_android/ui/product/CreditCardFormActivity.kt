package ufg.amb0.cora_cora_android.ui.product

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.product.ProductDraft
import ufg.amb0.cora_cora_android.data.product.ProductType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class CreditCardFormActivity : AppCompatActivity() {

    private val displayFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES"))
    private var closingDate: LocalDate? = null
    private var paymentDate: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_credit_card_form)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = android.view.View.VISIBLE
            setText(R.string.credit_card_form_title)
        }

        val nameInput = findViewById<EditText>(R.id.input_card_name)
        val limitInput = findViewById<EditText>(R.id.input_credit_limit)
        val balanceInput = findViewById<EditText>(R.id.input_current_balance)
        val closingInput = findViewById<EditText>(R.id.input_closing_date)
        val paymentInput = findViewById<EditText>(R.id.input_payment_due)

        closingInput.setOnClickListener {
            showDatePicker { date ->
                closingDate = date
                closingInput.setText(displayFormat.format(date))
            }
        }
        paymentInput.setOnClickListener {
            showDatePicker { date ->
                paymentDate = date
                paymentInput.setText(displayFormat.format(date))
            }
        }

        findViewById<MaterialButton>(R.id.btn_continue).setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val limit = limitInput.text?.toString()?.toDoubleOrNull()
            if (name.isEmpty() || limit == null) {
                Toast.makeText(this, R.string.error_required_card_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (closingDate == null || paymentDate == null) {
                Toast.makeText(this, R.string.error_required_dates, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val draft = ProductDraft(
                type = ProductType.CREDIT_CARD,
                name = name,
                creditLimit = limit,
                currentBalance = balanceInput.text?.toString()?.toDoubleOrNull() ?: 0.0,
                closingDate = closingDate.toString(),
                paymentDueDate = paymentDate.toString()
            )
            startActivity(
                Intent(this, ConfirmProductActivity::class.java)
                    .putExtra(ProductExtras.EXTRA_DRAFT, draft)
            )
        }
    }

    private fun showDatePicker(onPicked: (LocalDate) -> Unit) {
        val today = LocalDate.now()
        DatePickerDialog(
            this,
            { _, year, month, day -> onPicked(LocalDate.of(year, month + 1, day)) },
            today.year,
            today.monthValue - 1,
            today.dayOfMonth
        ).show()
    }
}
