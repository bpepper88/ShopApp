package com.bpepper.shopapp.feature.cart.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bpepper.shopapp.core.domain.model.CartItem
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.ui.components.ProductImage
import com.bpepper.shopapp.core.ui.components.QuantityStepper
import com.bpepper.shopapp.core.ui.components.formatPrice
import com.bpepper.shopapp.core.ui.theme.ShopAppTheme
import com.bpepper.shopapp.feature.cart.R

/** A single basket line: product thumbnail, title/price, quantity stepper, remove button. */
@Composable
internal fun CartLineRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        ProductImage(
            imageUrl = item.product.imageUrl,
            contentDescription = item.product.title,
            modifier = Modifier
                .size(72.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = item.product.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatPrice(item.lineTotal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            QuantityStepper(
                quantity = item.quantity,
                onDecrement = onDecrement,
                onIncrement = onIncrement
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                Icons.Filled.DeleteOutline,
                contentDescription = stringResource(R.string.cart_remove_cd)
            )
        }
    }
}

private val previewCartItem = CartItem(
    product = Product(
        id = 1,
        title = "Blue Backpack",
        price = 49.99,
        description = "A sturdy backpack.",
        category = "bags",
        imageUrl = "",
        rating = 4.2,
        ratingCount = 120
    ),
    quantity = 2
)

@Preview(showBackground = true)
@Composable
private fun CartLineRowPreview() {
    ShopAppTheme {
        CartLineRow(item = previewCartItem, onIncrement = {}, onDecrement = {}, onRemove = {})
    }
}
