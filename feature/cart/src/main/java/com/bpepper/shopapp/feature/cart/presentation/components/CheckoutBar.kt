package com.bpepper.shopapp.feature.cart.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bpepper.shopapp.core.ui.components.formatPrice
import com.bpepper.shopapp.core.ui.theme.ShopAppTheme
import com.bpepper.shopapp.feature.cart.R

/** Sticky bottom bar showing the running total and the checkout action. */
@Composable
internal fun CheckoutBar(
    totalPrice: Double,
    totalQuantity: Int,
    onCheckout: () -> Unit
) {
    Surface(tonalElevation = 3.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.cart_total_label),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = formatPrice(totalPrice),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(
                    onClick = onCheckout,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.cart_checkout, totalQuantity))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckoutBarPreview() {
    ShopAppTheme {
        CheckoutBar(totalPrice = 159.97, totalQuantity = 3, onCheckout = {})
    }
}
