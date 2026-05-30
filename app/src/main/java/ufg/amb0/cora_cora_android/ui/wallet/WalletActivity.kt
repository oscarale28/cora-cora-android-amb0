package ufg.amb0.cora_cora_android.ui.wallet

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.WalletRepository

class WalletActivity : AppCompatActivity() {

    private val repository = WalletRepository()
    private lateinit var refreshLayout: SwipeRefreshLayout
    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var loading: CircularProgressIndicator
    private val adapter = WalletProductAdapter { item ->
        startActivity(
            Intent(this, ProductDetailActivity::class.java)
                .putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, item.productId)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            isVisible = true
            setText(R.string.wallet_title)
        }

        refreshLayout = findViewById(R.id.wallet_refresh)
        recycler = findViewById(R.id.recycler_wallet_products)
        emptyView = findViewById(R.id.wallet_empty)
        loading = findViewById(R.id.wallet_loading)

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        refreshLayout.setOnRefreshListener { loadProducts() }
        loadProducts()
    }

    private fun loadProducts() {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
        if (userId == null) {
            finish()
            return
        }

        lifecycleScope.launch {
            if (!refreshLayout.isRefreshing) loading.isVisible = true
            try {
                val products = repository.getAllProducts(userId)
                val items = WalletMapper.toWalletItems(products)
                adapter.submitItems(items)
                emptyView.isVisible = items.isEmpty()
                recycler.isVisible = items.isNotEmpty()
            } catch (e: Exception) {
                Toast.makeText(
                    this@WalletActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                adapter.submitItems(emptyList())
                emptyView.isVisible = true
            } finally {
                loading.isVisible = false
                refreshLayout.isRefreshing = false
            }
        }
    }
}
