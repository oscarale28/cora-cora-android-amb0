package ufg.amb0.cora_cora_android.data.product

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProductDraft(
    val type: ProductType,
    val name: String,
    val accountType: String? = null,
    val startingBalance: Double = 0.0,
    val creditLimit: Double? = null,
    val currentBalance: Double? = null,
    val closingDate: String? = null,
    val paymentDueDate: String? = null,
    val description: String? = null
) : Parcelable {

    fun displayTypeLabel(): String = when (type) {
        ProductType.SAVINGS -> "Cuenta de ahorro"
        ProductType.CREDIT_CARD -> "Tarjeta de crédito"
        ProductType.DEBIT_CARD -> "Tarjeta de débito"
    }
}
