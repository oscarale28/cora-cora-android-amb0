package ufg.amb0.cora_cora_android.ui.home

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class RewardItem(
    val label: String,
    val value: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val isDark: Boolean
)

data class ScheduledPaymentItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val date: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val iconBackgroundColorRes: Int,
    @ColorRes val iconTintColorRes: Int
)

data class ActivityItem(
    val title: String,
    val category: String,
    val amount: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val iconBackgroundColorRes: Int,
    @ColorRes val iconTintColorRes: Int
)
