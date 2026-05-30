package ufg.amb0.cora_cora_android.ui.home

import ufg.amb0.cora_cora_android.R

object HomeMockData {
    // TODO: cargar desde Supabase

    fun rewards(): List<RewardItem> = listOf(
        RewardItem(
            label = "Visa",
            value = "2,450",
            subtitle = "Puntos ganados",
            iconRes = R.drawable.ic_savings,
            isDark = true
        ),
        RewardItem(
            label = "Amex",
            value = "$45.20",
            subtitle = "Cashback",
            iconRes = R.drawable.ic_wallet,
            isDark = false
        ),
        RewardItem(
            label = "Beneficios",
            value = "Gold",
            subtitle = "Estado",
            iconRes = R.drawable.ic_credit_card,
            isDark = false
        )
    )

    fun scheduledPayments(): List<ScheduledPaymentItem> = listOf(
        ScheduledPaymentItem(
            title = "Renta",
            subtitle = "Apartamento 4B",
            amount = "$1,450",
            date = "30 oct",
            iconRes = R.drawable.ic_home_filled,
            iconBackgroundColorRes = R.color.indigo_50,
            iconTintColorRes = R.color.indigo_600
        ),
        ScheduledPaymentItem(
            title = "Spotify",
            subtitle = "Plan familiar",
            amount = "$16.99",
            date = "02 nov",
            iconRes = R.drawable.ic_notifications,
            iconBackgroundColorRes = R.color.green_50,
            iconTintColorRes = R.color.green_600
        ),
        ScheduledPaymentItem(
            title = "Electricidad",
            subtitle = "Servicio básico",
            amount = "$85.40",
            date = "05 nov",
            iconRes = R.drawable.ic_trending_up,
            iconBackgroundColorRes = R.color.orange_100,
            iconTintColorRes = R.color.orange_600
        )
    )

    fun dailyActivity(): List<ActivityItem> = listOf(
        ActivityItem(
            title = "Café matutino",
            category = "Café y snacks",
            amount = "-$5.50",
            iconRes = R.drawable.ic_wallet,
            iconBackgroundColorRes = R.color.orange_100,
            iconTintColorRes = R.color.orange_600
        ),
        ActivityItem(
            title = "Transporte urbano",
            category = "Transporte",
            amount = "-$2.75",
            iconRes = R.drawable.ic_pie_chart,
            iconBackgroundColorRes = R.color.blue_100,
            iconTintColorRes = R.color.blue_600
        ),
        ActivityItem(
            title = "Supermercado",
            category = "Compras",
            amount = "-$76.25",
            iconRes = R.drawable.ic_savings,
            iconBackgroundColorRes = R.color.purple_100,
            iconTintColorRes = R.color.purple_600
        )
    )
}
