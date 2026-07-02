package com.bpepper.shopapp.feature.products.presentation.list.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material3.Card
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
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.ui.components.ProductImage
import com.bpepper.shopapp.core.ui.components.formatPrice
import com.bpepper.shopapp.core.ui.theme.ShopAppTheme
import com.bpepper.shopapp.feature.products.R

/** A single product tile in the catalogue grid. */
@Composable
internal fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            ProductImage(
                imageUrl = product.imageUrl,
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = formatPrice(product.price),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onAddToCart) {
                        Icon(
                            imageVector = Icons.Filled.AddShoppingCart,
                            contentDescription = stringResource(
                                R.string.product_add_to_cart_cd,
                                product.title
                            )
                        )
                    }
                }
            }
        }
    }
}

private val previewShortTitleProduct = Product(
    id = 1,
    title = "Blue Backpack",
    price = 49.99,
    description = "A sturdy backpack.",
    category = "bags",
    imageUrl = "",
    rating = 4.2,
    ratingCount = 120
)

private val previewLongTitleProduct = Product(
    id = 2,
    title = "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
    price = 109.95,
    description = "A long product title to check truncation.",
    category = "men's clothing",
    imageUrl = "",
    rating = 4.3,
    ratingCount = 259
)

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun ProductCardPreview() {
    ShopAppTheme {
        ProductCard(product = previewShortTitleProduct, onClick = {}, onAddToCart = {})
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun ProductCardLongTitlePreview() {
    ShopAppTheme {
        ProductCard(product = previewLongTitleProduct, onClick = {}, onAddToCart = {})
    }
}
