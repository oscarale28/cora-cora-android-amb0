package ufg.amb0.cora_cora_android.ui.wallet

import android.content.Intent
import android.util.Log
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.WalletRepository
import ufg.amb0.cora_cora_android.data.dto.ProductDetailData
import ufg.amb0.cora_cora_android.data.dto.ProductKind
import ufg.amb0.cora_cora_android.ui.home.HomeMapper
import java.text.NumberFormat
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {

    private val repository = WalletRepository()
    private val tag = "ProductDetail"
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    private lateinit var loading: CircularProgressIndicator
    private lateinit var payCardButton: MaterialButton
    private val infoAdapter = ProductInfoAdapter()
    private val movementAdapter = ProductMovementAdapter()
    private var currentProductId: String? = null

    private val payCardLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            currentProductId?.let { loadDetail(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        val productId = intent.getStringExtra(EXTRA_PRODUCT_ID)
        if (productId.isNullOrBlank()) {
            finish()
            return
        }

        findViewById<ImageButton>(R.id.btn_product_back).setOnClickListener { finish() }

        loading = findViewById(R.id.product_detail_loading)
        payCardButton = findViewById(R.id.btn_pay_card)

        findViewById<RecyclerView>(R.id.recycler_product_info).apply {
            layoutManager = LinearLayoutManager(this@ProductDetailActivity, RecyclerView.HORIZONTAL, false)
            adapter = infoAdapter
        }
        findViewById<RecyclerView>(R.id.recycler_product_movements).apply {
            layoutManager = LinearLayoutManager(this@ProductDetailActivity)
            adapter = movementAdapter
        }

        currentProductId = productId
        loadDetail(productId)
    }

    private fun loadDetail(productId: String) {
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                val detail = repository.getProductDetail(productId)
                if (detail == null) {
                    Toast.makeText(this@ProductDetailActivity, R.string.home_load_error, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }
                bindDetail(detail)

                try {
                    val movements = repository.getProductMovements(productId)
                    val activityItems = HomeMapper.toActivityItems(movements)
                    movementAdapter.submitItems(activityItems)
                    findViewById<TextView>(R.id.text_empty_movements).isVisible = activityItems.isEmpty()
                    findViewById<RecyclerView>(R.id.recycler_product_movements).isVisible =
                        activityItems.isNotEmpty()
                } catch (e: Exception) {
                    Log.e(tag, "Error cargando movimientos", e)
                    movementAdapter.submitItems(emptyList())
                    findViewById<TextView>(R.id.text_empty_movements).isVisible = true
                    findViewById<RecyclerView>(R.id.recycler_product_movements).isVisible = false
                    Toast.makeText(
                        this@ProductDetailActivity,
                        getString(R.string.wallet_movements_load_error),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(tag, "Error cargando detalle", e)
                Toast.makeText(
                    this@ProductDetailActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun bindDetail(detail: ProductDetailData) {
        findViewById<TextView>(R.id.text_product_type_chip).text = detail.typeLabel
        findViewById<TextView>(R.id.text_product_name).text = detail.producto.nombreProducto
        findViewById<TextView>(R.id.text_product_balance_label).setText(
            WalletMapper.balanceLabelRes(detail.kind)
        )
        findViewById<TextView>(R.id.text_product_balance).text =
            currencyFormat.format(detail.displayAmount)

        val infoItems = WalletMapper.toInfoItems(detail) { getString(it) }
        infoAdapter.submitItems(infoItems)
        findViewById<RecyclerView>(R.id.recycler_product_info).isVisible = infoItems.isNotEmpty()

        val cardBalance = detail.tarjeta?.saldoActual ?: 0.0
        val showPay = detail.kind == ProductKind.TARJETA && cardBalance > 0
        payCardButton.isVisible = showPay
        if (showPay) {
            payCardButton.setOnClickListener {
                payCardLauncher.launch(
                    Intent(this, PayCardActivity::class.java)
                        .putExtra(PayCardActivity.EXTRA_PRODUCT_ID, detail.producto.idProducto)
                )
            }
        }
    }

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
    }
}
