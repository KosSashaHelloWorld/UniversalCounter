package com.unicounter.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GalaxyMark(modifier: Modifier = Modifier, onBlack: Boolean = true) {
    Box(
        modifier = modifier.background(if (onBlack) Color.Black else Color.Transparent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val unit = size.minDimension / 48f
            val centerX = size.width / 2
            val centerY = size.height / 2
            val nativeCanvas = drawContext.canvas.nativeCanvas
            repeat(28) { index ->
                val angle = index * 0.63
                val radius = (2.2 + index * 0.62).toFloat() * unit
                val pointX = centerX + cos(angle).toFloat() * radius
                val pointY = centerY + sin(angle).toFloat() * radius
                val arm = (if (index < 8) 1.6f else 1.2f) * unit
                val color = if (index % 5 == 0) Color(0xFFAAA0FF) else Color.White
                val paint = Paint().apply {
                    this.color = color.toArgb()
                    strokeWidth = (if (index < 8) 1.25f else 0.95f) * unit
                    strokeCap = Paint.Cap.ROUND
                    isAntiAlias = true
                }
                nativeCanvas.drawLine(pointX - arm, pointY, pointX + arm, pointY, paint)
                nativeCanvas.drawLine(pointX, pointY - arm, pointX, pointY + arm, paint)
            }
        }
    }
}

@Composable
fun SquareCounterButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(60.dp),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = Color.White,
        shadowElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(28.dp),
                tint = Color.White,
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        GalaxyMark(modifier = Modifier.size(112.dp))
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}
