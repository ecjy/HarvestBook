package com.example.harvestbook.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.harvestbook.core.domain.model.BookCoverPalette

@Composable
fun BookCover(
    title: String,
    coverUrl: String?,
    width: Dp = 44.dp,
    height: Dp = 60.dp,
) {
    val shape = RoundedCornerShape(4.dp)
    if (coverUrl != null) {
        Image(
            painter = rememberAsyncImagePainter(coverUrl),
            contentDescription = null,
            modifier = Modifier.size(width = width, height = height).clip(shape),
        )
    } else {
        val bg = Color(android.graphics.Color.parseColor(BookCoverPalette.colorHexFor(title)))
        Box(
            modifier = Modifier
                .size(width = width, height = height)
                .clip(shape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = BookCoverPalette.letterFor(title),
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (height.value * 0.4).sp,
                    color = Color.White,
                ),
            )
        }
    }
}
