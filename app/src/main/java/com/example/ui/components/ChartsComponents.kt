package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.computeMonthTotals
import com.example.ui.theme.Amber500
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal800
import com.example.ui.theme.Charcoal900
import com.example.ui.theme.Emerald500
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red500
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.Sky400
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils
import kotlin.math.max
import kotlin.math.min

@Composable
fun TitaniumCard(
    modifier: Modifier = Modifier,
    borderColor: Color = Charcoal700,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = Charcoal900)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Charcoal800.copy(alpha = 0.92f), Charcoal900.copy(alpha = 0.96f))
                    )
                )
        ) {
            content()
        }
    }
}

@Composable
fun TrendLineChartCard(
    months: Map<String, MonthFinance>,
    activeMonth: String,
    modifier: Modifier = Modifier
) {
    val sortedKeys = (months.keys + activeMonth).distinct().sorted().takeLast(8)
    val totalsList = sortedKeys.map { key ->
        val m = months[key] ?: MonthFinance(key)
        key to computeMonthTotals(m)
    }

    TitaniumCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = RoyalBlueGlow)
                Text(
                    text = "تطور المداخيل والمصاريف والصافي عبر الأشهر (DZD)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LegendChip(color = Emerald500, label = "المداخيل")
                LegendChip(color = Red500, label = "المصاريف")
                LegendChip(color = RoyalBlue500, label = "الصافي")
            }

            val maxAbs = totalsList.maxOfOrNull { (_, t) ->
                max(max(t.income, t.totalExpenses), kotlin.math.abs(t.netRemaining))
            }?.coerceAtLeast(1.0) ?: 1.0
            val minVal = totalsList.minOfOrNull { (_, t) ->
                min(0.0, t.netRemaining)
            } ?: 0.0
            val range = (maxAbs - minVal).coerceAtLeast(1.0)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val padH = 12f
                    val padV = 12f
                    val drawW = (w - padH * 2).coerceAtLeast(1f)
                    val drawH = (h - padV * 2).coerceAtLeast(1f)

                    // Horizontal grid lines
                    for (i in 0..4) {
                        val y = padV + drawH * (i / 4f)
                        drawLine(
                            color = Charcoal700.copy(alpha = 0.45f),
                            start = Offset(padH, y),
                            end = Offset(w - padH, y),
                            strokeWidth = 1.5f
                        )
                    }

                    fun yFor(value: Double): Float {
                        val norm = ((value - minVal) / range).toFloat().coerceIn(0f, 1f)
                        return padV + drawH * (1f - norm)
                    }

                    val count = totalsList.size
                    fun xFor(idx: Int): Float {
                        return if (count <= 1) padH + drawW / 2f
                        else padH + (drawW * idx / (count - 1).toFloat())
                    }

                    fun drawSeries(values: List<Double>, color: Color) {
                        if (values.isEmpty()) return
                        val path = Path()
                        val fillPath = Path()
                        val zeroY = yFor(0.0)
                        values.forEachIndexed { idx, v ->
                            val x = xFor(idx)
                            val y = yFor(v)
                            if (idx == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, zeroY)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                            if (idx == values.lastIndex) {
                                fillPath.lineTo(x, zeroY)
                                fillPath.close()
                            }
                        }
                        if (values.size > 1) {
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(color.copy(alpha = 0.22f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(width = 5f, cap = StrokeCap.Round)
                            )
                        }
                        values.forEachIndexed { idx, v ->
                            val pt = Offset(xFor(idx), yFor(v))
                            drawCircle(color = Charcoal900, radius = 9f, center = pt)
                            drawCircle(color = color, radius = 6f, center = pt)
                        }
                    }

                    drawSeries(totalsList.map { it.second.income }, Emerald500)
                    drawSeries(totalsList.map { it.second.totalExpenses }, Red500)
                    drawSeries(totalsList.map { it.second.netRemaining }, RoyalBlue500)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    totalsList.forEach { (key, _) ->
                        Text(
                            text = key,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = if (key == activeMonth) RoyalBlueGlow else TextMuted,
                            fontWeight = if (key == activeMonth) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpensesDoughnutCard(
    totals: MonthTotals,
    modifier: Modifier = Modifier
) {
    val slices = listOf(
        Triple("التسبيقات/الرواتب", totals.totalAdvances, Amber500),
        Triple("الضرائب والاشتراكات", totals.taxesOnlyTotal, RoyalBlue600),
        Triple("الغرامات", totals.finesTotal, Red500),
        Triple("المصاريف اليومية", totals.dailyTotal, Emerald500)
    )
    val sum = slices.sumOf { it.second }

    TitaniumCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.DonutLarge, contentDescription = null, tint = Amber500)
                Text(
                    text = "توزيع مصاريف الشهر الحالي",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(138.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(132.dp)) {
                        val strokeW = 24.dp.toPx()
                        if (sum <= 0.0) {
                            drawArc(
                                color = Charcoal700,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW)
                            )
                        } else {
                            var startAngle = -90f
                            slices.forEach { (_, value, color) ->
                                val sweep = ((value / sum) * 360.0).toFloat()
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep - 2f,
                                        useCenter = false,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                                    )
                                }
                                startAngle += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الإجمالي", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = FormatUtils.formatCompact(sum),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slices.forEach { (label, amount, color) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = FormatUtils.formatCompact(amount),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaxesBarChartCard(
    totals: MonthTotals,
    modifier: Modifier = Modifier
) {
    val tx = totals.taxes
    val items = listOf(
        Triple("IFU", tx.ifu, RoyalBlue600),
        Triple("G50", tx.g50, Sky400),
        Triple("Taxe", tx.taxe, RoyalBlue500),
        Triple("TPF", tx.tpf, Emerald500),
        Triple("CNAS", tx.cnas, Amber500),
        Triple("CASNOS", tx.casnos, Color(0xFFA855F7)),
        Triple("IRG", tx.irg, Color(0xFF06B6D4)),
        Triple("PV/Vig", tx.pvVignettes, Color(0xFFEAB308)),
        Triple("الغرامات", tx.fines, Red500)
    )
    val maxVal = items.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0

    TitaniumCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = Emerald500)
                Text(
                    text = "مقارنة الضرائب والاشتراكات والغرامات (DZD)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { (label, value, color) ->
                    val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            modifier = Modifier.width(64.dp),
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Charcoal900)
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width * ratio, size.height),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                            }
                        }
                        Text(
                            text = FormatUtils.formatCompact(value),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.width(74.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
