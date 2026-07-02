package com.bpepper.shopapp.core.ui.components

import java.text.NumberFormat
import java.util.Locale

private val currencyFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale.US)

/** Formats a raw price (e.g. 12.5) as a currency string (e.g. "$12.50"). */
fun formatPrice(value: Double): String = currencyFormat.format(value)
