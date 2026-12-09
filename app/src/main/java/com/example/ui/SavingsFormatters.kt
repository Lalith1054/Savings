package com.example.ui

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatSavingsAmount(amount: Long, currencySymbol: String): String {
    return if (currencySymbol.isEmpty()) {
        if (amount >= 100_000L) {
            NumberFormat.getIntegerInstance(Locale.getDefault()).format(amount)
        } else {
            amount.toString()
        }
    } else {
        val formatted = NumberFormat.getIntegerInstance(Locale.getDefault()).format(amount)
        "$currencySymbol$formatted"
    }
}

fun formatTransactionDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return formatter.format(Date(timestampMillis))
}
