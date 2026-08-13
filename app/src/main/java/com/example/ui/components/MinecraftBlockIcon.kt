package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MinecraftBlockChip(
    colorHex: String,
    labelSymbol: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 28.dp,
    isSelected: Boolean = false
) {
    val parsedColor = parseColorHex(colorHex)
    val borderColor = if (isSelected) MaterialTheme.colorScheme.tertiary else Color.White.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .size(sizeDp)
            .background(parsedColor, RoundedCornerShape(4.dp))
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (labelSymbol.isNotBlank() && labelSymbol != ".") {
            Text(
                text = labelSymbol.take(1).uppercase(),
                color = if (isLightColor(parsedColor)) Color.Black else Color.White,
                fontSize = (sizeDp.value * 0.45f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun parseColorHex(hexStr: String): Color {
    return try {
        var clean = hexStr.trim().removePrefix("#")
        if (clean.length == 6) {
            clean = "FF$clean"
        }
        val colorInt = clean.toLong(16).toInt()
        Color(colorInt)
    } catch (e: Exception) {
        Color(0xFF888888)
    }
}

fun isLightColor(color: Color): Boolean {
    val luminance = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
    return luminance > 0.5f
}
