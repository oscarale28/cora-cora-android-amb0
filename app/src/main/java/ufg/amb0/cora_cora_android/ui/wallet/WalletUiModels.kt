package ufg.amb0.cora_cora_android.ui.wallet

import androidx.annotation.DrawableRes

data class WalletProductItem(
    val productId: String,
    val label: String,
    val value: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val isDark: Boolean
)

data class ProductInfoItem(
    val title: String,
    val value: String
)
