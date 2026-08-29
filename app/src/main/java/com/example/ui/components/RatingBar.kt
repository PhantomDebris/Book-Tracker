package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun RatingBar(
    rating: Float,
    onRatingChanged: ((Float) -> Unit)? = null,
    maxStars: Int = 5,
    starSize: Dp = 18.dp,
    starColor: Color = Color(0xFFD49E3D),
    unselectedColor: Color = Color(0xFFCCC0B5),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.testTag("rating_bar"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val isFull = rating >= i
            val isHalf = rating >= i - 0.5f && rating < i

            val icon = when {
                isFull -> Icons.Filled.Star
                isHalf -> Icons.Filled.StarHalf
                else -> Icons.Outlined.StarOutline
            }

            val tint = if (isFull || isHalf) starColor else unselectedColor

            Icon(
                imageVector = icon,
                contentDescription = "Rating $i",
                tint = tint,
                modifier = Modifier
                    .size(starSize)
                    .then(
                        if (onRatingChanged != null) {
                            Modifier.clickable {
                                if (rating == i.toFloat()) {
                                    onRatingChanged(i - 0.5f)
                                } else if (rating == i - 0.5f) {
                                    onRatingChanged(0f)
                                } else {
                                    onRatingChanged(i.toFloat())
                                }
                            }
                        } else Modifier
                    )
            )
        }
    }
}
