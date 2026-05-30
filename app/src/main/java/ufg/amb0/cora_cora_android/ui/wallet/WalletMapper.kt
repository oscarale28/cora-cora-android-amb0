package ufg.amb0.cora_cora_android.ui.wallet

import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.dto.ProductDetailData
import ufg.amb0.cora_cora_android.data.dto.ProductKind
import ufg.amb0.cora_cora_android.data.dto.ProductSummary
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object WalletMapper {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES"))

    fun toWalletItems(products: List<ProductSummary>): List<WalletProductItem> =
        products.mapIndexed { index, summary ->
            WalletProductItem(
                productId = summary.producto.idProducto,
                label = summary.producto.nombreProducto,
                value = currencyFormat.format(summary.displayAmount),
                subtitle = summary.typeLabel,
                iconRes = iconForType(summary.typeLabel),
                isDark = index % 2 == 0
            )
        }

    fun balanceLabelRes(kind: ProductKind): Int = when (kind) {
        ProductKind.TARJETA -> R.string.wallet_balance_card
        ProductKind.CREDITO -> R.string.wallet_balance_credit
        else -> R.string.wallet_balance_account
    }

    fun toInfoItems(detail: ProductDetailData, getString: (Int) -> String): List<ProductInfoItem> {
        val items = mutableListOf<ProductInfoItem>()

        when (detail.kind) {
            ProductKind.TARJETA -> {
                val t = detail.tarjeta ?: return items
                t.fechaCorte?.let {
                    items.add(row(getString(R.string.wallet_cutoff_date), formatDate(it)))
                }
                t.fechaPago?.let {
                    items.add(row(getString(R.string.wallet_payment_date), formatDate(it)))
                }
                t.limiteCredito?.let {
                    items.add(row(getString(R.string.wallet_credit_limit), currencyFormat.format(it)))
                }
            }
            ProductKind.CREDITO -> {
                val c = detail.credito ?: return items
                c.tasaInteres?.let { items.add(row(getString(R.string.wallet_interest_rate), "$it%")) }
                c.plazoMeses?.let { items.add(row(getString(R.string.wallet_term_months), "$it meses")) }
                c.fechaInicio?.let {
                    items.add(row(getString(R.string.wallet_start_date), formatDate(it)))
                }
                c.montoPrestamo?.let {
                    items.add(row(getString(R.string.wallet_loan_amount), currencyFormat.format(it)))
                }
            }
            ProductKind.CUENTA -> {
                detail.cuenta?.tipoCuenta?.let {
                    items.add(row(getString(R.string.wallet_account_type), it))
                }
                if (detail.programadoTotal > 0) {
                    items.add(
                        row(
                            getString(R.string.wallet_scheduled_total),
                            currencyFormat.format(detail.programadoTotal)
                        )
                    )
                }
                if (detail.metasAsignado > 0) {
                    items.add(
                        row(
                            getString(R.string.wallet_goals_allocated),
                            currencyFormat.format(detail.metasAsignado)
                        )
                    )
                }
            }
            ProductKind.UNKNOWN -> Unit
        }

        detail.producto.descripcion?.takeIf { it.isNotBlank() }?.let { desc ->
            items.add(row(getString(R.string.wallet_description), desc))
        }

        return items
    }

    fun iconForType(typeLabel: String): Int = when {
        typeLabel.contains("Tarjeta", ignoreCase = true) -> R.drawable.ic_credit_card
        typeLabel.contains("Crédito", ignoreCase = true) ||
            typeLabel.contains("Credito", ignoreCase = true) -> R.drawable.ic_pie_chart
        else -> R.drawable.ic_savings
    }

    private fun row(title: String, value: String) = ProductInfoItem(title, value)

    private fun formatDate(iso: String): String = try {
        dateFormat.format(LocalDate.parse(iso.take(10)))
    } catch (_: Exception) {
        iso.take(10)
    }
}
