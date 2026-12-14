package tachiyomi.presentation.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object IosStyle {
    val GroupedCornerRadius = 16.dp
    val GroupedHorizontalMargin = 16.dp
    val CoverCornerRadius = 14.dp
}

/**
 * One row of an iOS-style grouped card: the first and last rows round the card's
 * corners, rows in between stay square and are separated by a hairline.
 * Colors come from the theme so the card follows the app's dark palette.
 */
@Composable
fun Modifier.iosGroupedItem(
    isFirst: Boolean,
    isLast: Boolean,
    horizontalMargin: Dp = IosStyle.GroupedHorizontalMargin,
): Modifier {
    val radius = IosStyle.GroupedCornerRadius
    val shape = RoundedCornerShape(
        topStart = if (isFirst) radius else 0.dp,
        topEnd = if (isFirst) radius else 0.dp,
        bottomStart = if (isLast) radius else 0.dp,
        bottomEnd = if (isLast) radius else 0.dp,
    )
    val containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f)
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    return this
        .padding(horizontal = horizontalMargin)
        .clip(shape)
        .background(color = containerColor, shape = shape)
        .drawBehind {
            if (!isLast) {
                val stroke = 0.5.dp.toPx()
                drawLine(
                    color = dividerColor,
                    start = Offset(x = 16.dp.toPx(), y = size.height - stroke / 2),
                    end = Offset(x = size.width, y = size.height - stroke / 2),
                    strokeWidth = stroke,
                )
            }
        }
}

/** Translucent pill with a hairline edge, standing in for iOS glass. */
@Composable
fun Modifier.iosGlassPill(): Modifier {
    val containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    return this
        .clip(CircleShape)
        .background(color = containerColor, shape = CircleShape)
        .border(width = 0.5.dp, color = borderColor, shape = CircleShape)
}
