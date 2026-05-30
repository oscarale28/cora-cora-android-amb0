package ufg.amb0.cora_cora_android.ui.product

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.ProductRepository
import ufg.amb0.cora_cora_android.ui.home.HomeActivity
import ufg.amb0.cora_cora_android.data.product.ProductDraft
import ufg.amb0.cora_cora_android.data.product.ProductType
import java.text.NumberFormat
import java.util.Locale

class ConfirmProductActivity : AppCompatActivity() {

    private val repository = ProductRepository()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    private lateinit var draft: ProductDraft
    private lateinit var loading: CircularProgressIndicator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_product)

        draft = intent.getParcelableExtra(ProductExtras.EXTRA_DRAFT)
            ?: run {
                finish()
                return
            }

        loading = findViewById(R.id.loading)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }

        findViewById<TextView>(R.id.confirm_product_type).text = draft.displayTypeLabel()
        findViewById<TextView>(R.id.confirm_product_name).text = draft.name
        findViewById<TextView>(R.id.confirm_product_detail).text = buildDetailText(draft)

        findViewById<MaterialButton>(R.id.btn_edit).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btn_save).setOnClickListener { handleSave() }
    }

    private fun buildDetailText(draft: ProductDraft): String = when (draft.type) {
        ProductType.SAVINGS -> getString(
            R.string.confirm_savings_detail,
            draft.accountType ?: "AHORROS",
            currencyFormat.format(draft.startingBalance)
        )
        ProductType.CREDIT_CARD, ProductType.DEBIT_CARD -> getString(
            R.string.confirm_card_detail,
            currencyFormat.format(draft.creditLimit ?: 0.0),
            currencyFormat.format(draft.currentBalance ?: 0.0)
        )
    }

    private fun handleSave() {
        lifecycleScope.launch {
            loading.isVisible = true
            findViewById<MaterialButton>(R.id.btn_save).isEnabled = false
            try {
                repository.saveProduct(draft)
                setResult(RESULT_OK)
                startActivity(
                    Intent(this@ConfirmProductActivity, HomeActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                )
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ConfirmProductActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading.isVisible = false
                findViewById<MaterialButton>(R.id.btn_save).isEnabled = true
            }
        }
    }
}
