package com.kalata.groceries.ui.components

import java.text.NumberFormat
import java.util.Locale

/** Prices from the API are in US dollars. */
fun formatPrice(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.US).format(amount)

/** 12.0 -> "12", 0.3 -> "0.3" */
fun formatAmount(value: Double): String =
    NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 1 }.format(value)
