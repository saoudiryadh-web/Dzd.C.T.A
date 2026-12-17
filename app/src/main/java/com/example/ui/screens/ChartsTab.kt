package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.ui.components.ExpensesDoughnutCard
import com.example.ui.components.TaxesBarChartCard
import com.example.ui.components.TrendLineChartCard
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber700
import com.example.ui.theme.Charcoal900
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.Red800
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.TextMuted
import com.example.utils.FormatUtils

@Composable
fun ChartsTab(
    currentMonth: String,
    months: Map<String, MonthFinance>,
    totals: MonthTotals,
    isWideScreen: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick summary KPI strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMiniCard(
                        title = "إجمالي المتاح",
                        value = FormatUtils.formatDZD(totals.totalAvailable),
                        accent = Emerald400,
                        border = Emerald700.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniCard(
                        title = "الصافي المتبقي",
                        value = FormatUtils.formatDZD(totals.netRemaining),
                        accent = if (totals.netRemaining >= 0) RoyalBlueGlow else Red400,
                        border = RoyalBlue500.copy(alpha = 0.7f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMiniCard(
                        title = "الرواتب والتسبيقات",
                        value = FormatUtils.formatDZD(totals.totalSalaries),
                        accent = Amber300,
                        border = Amber700.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniCard(
                        title = "الضرائب والمصاريف",
                        value = FormatUtils.formatDZD(totals.taxesAndFinesTotal + totals.dailyTotal),
                        accent = Red400,
                        border = Red800.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isWideScreen) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TrendLineChartCard(
                        months = months,
                        activeMonth = currentMonth,
                        modifier = Modifier.weight(1.4f)
                    )
                    ExpensesDoughnutCard(
                        totals = totals,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                TrendLineChartCard(
                    months = months,
                    activeMonth = currentMonth
                )
            }
            item {
                ExpensesDoughnutCard(totals = totals)
            }
        }

        item {
            TaxesBarChartCard(totals = totals)
        }
    }
}

@Composable
private fun SummaryMiniCard(
    title: String,
    value: String,
    accent: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Charcoal900,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = TextMuted)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = accent,
                maxLines = 1
            )
        }
    }
}
