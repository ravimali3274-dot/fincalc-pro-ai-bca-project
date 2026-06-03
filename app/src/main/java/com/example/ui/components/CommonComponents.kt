package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.*

// --- Premium Indian Number Formatters ---

object CurrencyFormatter {
    fun formatINR(amount: Double, symbol: String = "₹"): String {
        return when {
            amount >= 10000000 -> { // 1 Crore
                val cr = amount / 10000000
                String.format(Locale.US, "%s%.2f Cr", symbol, cr)
            }
            amount >= 100000 -> { // 1 Lakh
                val lakh = amount / 100000
                String.format(Locale.US, "%s%.2f L", symbol, lakh)
            }
            else -> {
                try {
                    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
                    val formatted = format.format(amount)
                    // standard locale format often appends Rs. or INR, let's extract digits and append the custom symbol
                    val clean = formatted.replace(Regex("[^0-9,.]"), "")
                    "$symbol$clean"
                } catch (e: Exception) {
                    val format = NumberFormat.getNumberInstance(Locale("en", "IN"))
                    "$symbol${format.format(amount.toLong())}"
                }
            }
        }
    }

    fun formatINRFull(amount: Double, symbol: String = "₹"): String {
        return try {
            val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            val formatted = format.format(amount)
            val clean = formatted.replace(Regex("[^0-9,.]"), "")
            "$symbol$clean"
        } catch (e: Exception) {
            val format = NumberFormat.getNumberInstance(Locale("en", "IN"))
            "$symbol${format.format(amount.toLong())}"
        }
    }
}

// --- Glassmorphic Container ---

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = Color.Black.copy(alpha = 0.2f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1B1F24),
                        Color(0xFF12151A)
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = borderWidth,
                color = Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(16.dp),
        content = content
    )
}

// --- Dynamic Line Growth Canvas Chart ---

@Composable
fun InvestmentLineChart(
    investedTimeline: List<Double>,
    growthTimeline: List<Double>,
    modifier: Modifier = Modifier
) {
    if (investedTimeline.isEmpty() || growthTimeline.isEmpty()) return

    val maxVal = maxOf(investedTimeline.maxOrNull() ?: 1.0, growthTimeline.maxOrNull() ?: 1.0)
    val minVal = 0.0

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val pxPerUnit = height / (maxVal - minVal)
        val stepX = width / (investedTimeline.size - 1).coerceAtLeast(1)

        // Generate Path Points
        val investedPoints = investedTimeline.mapIndexed { index, value ->
            Offset(index * stepX, height - (value * pxPerUnit).toFloat())
        }

        val growthPoints = growthTimeline.mapIndexed { index, value ->
            Offset(index * stepX, height - (value * pxPerUnit).toFloat())
        }

        // Draw grid lines
        val gridLines = 4
        for (i in 1..gridLines) {
            val gridY = height * (i.toFloat() / (gridLines + 1))
            drawLine(
                color = DividerColor,
                start = Offset(0f, gridY),
                end = Offset(width, gridY),
                strokeWidth = 1f
            )
        }

        // Draw Invested Value Fill (Slight White Tint)
        val investedFillPath = Path().apply {
            moveTo(0f, height)
            investedPoints.forEach { lineTo(it.x, it.y) }
            lineTo(width, height)
            close()
        }
        drawPath(
            path = investedFillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    TextSecondary.copy(alpha = 0.15f),
                    Color.Transparent
                )
            )
        )

        // Draw Invested Stroke Line (Gray)
        val investedPath = Path().apply {
            investedPoints.forEachIndexed { i, p ->
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        drawPath(
            path = investedPath,
            color = TextSecondary.copy(alpha = 0.7f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Draw Growth Value Fill (Green Shading)
        val growthFillPath = Path().apply {
            moveTo(0f, height)
            growthPoints.forEach { lineTo(it.x, it.y) }
            lineTo(width, height)
            close()
        }
        drawPath(
            path = growthFillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    FinPrimary.copy(alpha = 0.25f),
                    Color.Transparent
                )
            )
        )

        // Draw Growth Stroke Line (Green)
        val growthPath = Path().apply {
            growthPoints.forEachIndexed { i, p ->
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        drawPath(
            path = growthPath,
            color = FinPrimary,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        // Draw interactive nodes on the last points
        if (growthPoints.isNotEmpty()) {
            val lastPoint = growthPoints.last()
            drawCircle(
                color = FinPrimary,
                radius = 12f,
                center = lastPoint
            )
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = lastPoint
            )
        }
    }
}

// --- Custom Financial Pie Chart ---

@Composable
fun InteractivePieChart(
    slices: List<PieSlice>,
    modifier: Modifier = Modifier,
    thickness: Dp = 24.dp
) {
    val total = slices.sumOf { it.value }
    if (total <= 0) return

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = minOf(width, height) / 2
        val center = Offset(width / 2, height / 2)
        
        var startAngle = -90f
        
        slices.forEach { slice ->
            val sweepAngle = ((slice.value / total) * 360f).toFloat()
            
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = thickness.toPx(), cap = StrokeCap.Round)
            )
            
            startAngle += sweepAngle
        }
    }
}

data class PieSlice(val label: String, val value: Double, val color: Color)

// --- Custom Financial Premium Interactive Slider ---

@Composable
fun PremiumSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    label: String,
    formattedValue: String,
    modifier: Modifier = Modifier,
    steps: Int = 0
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = formattedValue,
                color = FinPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                activeTrackColor = FinPrimary,
                inactiveTrackColor = FinSecondary,
                thumbColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// --- Styled Button with Glass Ripple ---

@Composable
fun FinButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSecondary: Boolean = false,
    icon: ImageVector? = null,
    colors: Color = FinPrimary
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSecondary) FinSecondary else colors,
            contentColor = if (isSecondary) TextPrimary else Color.Black
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(
                width = if (isSecondary) 1.dp else 0.dp,
                color = if (isSecondary) GlassBorder else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (isSecondary) FinPrimary else Color.Black
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- High-Fidelity Custom Fintech Branding Logo ---

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        
        // Background golden/green glow
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(FinPrimary.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w / 2, h / 2),
                radius = w / 1.3f
            ),
            size = this.size,
            cornerRadius = CornerRadius(w * 0.25f)
        )
        
        // Draw grid background line aesthetics
        val gridColor = Color.White.copy(alpha = 0.05f)
        drawLine(gridColor, Offset(w * 0.25f, 0f), Offset(w * 0.25f, h), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(w * 0.75f, 0f), Offset(w * 0.75f, h), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1.5f)

        // Draw professional growth chart path (Line chart path transitioning to an arrow)
        val growthPath = Path().apply {
            moveTo(w * 0.15f, h * 0.85f)
            cubicTo(
                w * 0.35f, h * 0.80f,
                w * 0.45f, h * 0.45f,
                w * 0.65f, h * 0.35f
            )
            lineTo(w * 0.82f, h * 0.18f)
        }
        
        val greenGoldBrush = Brush.linearGradient(
            colors = listOf(FinPrimary, FinGold),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )
        
        drawPath(
            path = growthPath,
            brush = greenGoldBrush,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        
        // Draw the Arrow Head at top right
        val arrowPath = Path().apply {
            moveTo(w * 0.62f, h * 0.17f)
            lineTo(w * 0.83f, h * 0.17f)
            lineTo(w * 0.83f, h * 0.38f)
        }
        drawPath(
            path = arrowPath,
            brush = greenGoldBrush,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw Rupee symbol ₹ elegantly in gold/green
        val rupeePath = Path().apply {
            // Horizontal bar 1
            moveTo(w * 0.34f, h * 0.38f)
            lineTo(w * 0.54f, h * 0.38f)
            
            // Horizontal bar 2
            moveTo(w * 0.32f, h * 0.48f)
            lineTo(w * 0.52f, h * 0.48f)
            
            // Curved spine
            moveTo(w * 0.40f, h * 0.38f)
            lineTo(w * 0.40f, h * 0.48f)
            
            // Curved arc
            quadraticBezierTo(w * 0.54f, h * 0.53f, w * 0.40f, h * 0.63f)
            
            // Slanted leg
            lineTo(w * 0.54f, h * 0.82f)
        }
        
        drawPath(
            path = rupeePath,
            color = FinGoldLight,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        
        // Draw a neat glowing golden center circle at the apex of the growth arrow
        drawCircle(
            color = FinGoldLight,
            radius = w * 0.035f,
            center = Offset(w * 0.83f, h * 0.17f)
        )
    }
}

