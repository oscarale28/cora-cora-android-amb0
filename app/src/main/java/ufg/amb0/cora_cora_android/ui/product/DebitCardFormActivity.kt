package ufg.amb0.cora_cora_android.ui.product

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

class DebitCardFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_debit_card_form)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = android.view.View.VISIBLE
            setText(R.string.debit_card_form_title)
        }

        val nameInput = findViewById<EditText>(R.id.input_card_name)

        findViewById<MaterialButton>(R.id.btn_continue).setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                Toast.makeText(this, R.string.error_required_name, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val today = LocalDate.now()
            val draft = ProductDraft(
                type = ProductType.DEBIT_CARD,
                name = name,
                creditLimit = 0.0,
                currentBalance = 0.0,
                closingDate = today.toString(),
                paymentDueDate = today.plusDays(30).toString()
            )
            startActivity(
                Intent(this, ConfirmProductActivity::class.java)
                    .putExtra(ProductExtras.EXTRA_DRAFT, draft)
            )
        }
    }
}
