package ufg.amb0.cora_cora_android.ui.product

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import ufg.amb0.cora_cora_android.R

class ProductTypeSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_type_selection)

        findViewById<ImageButton>(R.id.btn_nav).apply {
            setImageResource(R.drawable.ic_close)
            setOnClickListener { finish() }
        }

        setupOption(
            rootId = R.id.option_credit_card,
            title = R.string.product_type_credit_card,
            subtitle = R.string.product_type_manual_entry,
            iconRes = R.drawable.ic_credit_card
        ) {
            startActivity(Intent(this, CreditCardFormActivity::class.java))
        }

        setupOption(
            rootId = R.id.option_debit_card,
            title = R.string.product_type_debit_card,
            subtitle = R.string.product_type_manual_entry,
            iconRes = R.drawable.ic_wallet
        ) {
            startActivity(Intent(this, DebitCardFormActivity::class.java))
        }

        setupOption(
            rootId = R.id.option_savings,
            title = R.string.product_type_savings,
            subtitle = R.string.product_type_track_balance,
            iconRes = R.drawable.ic_savings
        ) {
            startActivity(Intent(this, SavingsAccountFormActivity::class.java))
        }
    }

    private fun setupOption(
        rootId: Int,
        title: Int,
        subtitle: Int,
        iconRes: Int,
        onClick: () -> Unit
    ) {
        val root = findViewById<View>(rootId)
        root.findViewById<TextView>(R.id.product_type_title).setText(title)
        root.findViewById<TextView>(R.id.product_type_subtitle).setText(subtitle)
        root.findViewById<ImageView>(R.id.product_type_icon).setImageResource(iconRes)
        root.setOnClickListener { onClick() }
    }
}
