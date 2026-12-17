package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MainTab
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber700
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal800
import com.example.ui.theme.Charcoal900
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.Red800
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky700
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils

@Composable
fun MainDrawerContent(
    currentMonth: String,
    monthData: MonthFinance,
    totals: MonthTotals,
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onCarriedInChange: (Double) -> Unit,
    onBaseIncomeChange: (Double) -> Unit,
    onTransferNextMonth: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val nextMonth = FormatUtils.getNextMonthStr(currentMonth)
    var carriedInText by remember(currentMonth) {
        mutableStateOf(FormatUtils.formatEditableNumber(monthData.carriedIn))
    }
    var baseIncomeText by remember(currentMonth) {
        mutableStateOf(FormatUtils.formatEditableNumber(monthData.income))
    }

    LaunchedEffect(monthData.carriedIn, currentMonth) {
        val parsedCurrent = FormatUtils.parseNum(carriedInText)
        if (kotlin.math.abs(parsedCurrent - monthData.carriedIn) > 0.001) {
            carriedInText = FormatUtils.formatEditableNumber(monthData.carriedIn)
        }
    }

    LaunchedEffect(monthData.income, currentMonth) {
        val parsedCurrent = FormatUtils.parseNum(baseIncomeText)
        if (kotlin.math.abs(parsedCurrent - monthData.income) > 0.001) {
            baseIncomeText = FormatUtils.formatEditableNumber(monthData.income)
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = Charcoal950,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .width(340.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Drawer Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Charcoal900)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.List, contentDescription = null, tint = RoyalBlueGlow)
                    Text(
                        text = stringResource(id = R.string.main_menu),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                IconButton(onClick = onCloseDrawer) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(id = R.string.close),
                        tint = TextSecondary
                    )
                }
            }
            HorizontalDivider(color = Charcoal800)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick section shortcuts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DrawerNavTile(
                        title = "المنحنيات البيانية",
                        icon = Icons.Rounded.ShowChart,
                        accent = RoyalBlueGlow,
                        selected = selectedTab == MainTab.CHARTS,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.CHARTS); onCloseDrawer() }
                    )
                    DrawerNavTile(
                        title = "المداخيل اليومية",
                        icon = Icons.Rounded.Payments,
                        accent = Emerald400,
                        selected = selectedTab == MainTab.INCOME,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.INCOME); onCloseDrawer() }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DrawerNavTile(
                        title = "الرواتب والتسبيقات",
                        icon = Icons.Rounded.Groups,
                        accent = Amber300,
                        selected = selectedTab == MainTab.SALARIES,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.SALARIES); onCloseDrawer() }
                    )
                    DrawerNavTile(
                        title = "الضرائب والغرامات",
                        icon = Icons.Rounded.AccountBalance,
                        accent = Red400,
                        selected = selectedTab == MainTab.TAXES,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.TAXES); onCloseDrawer() }
                    )
                }
                DrawerNavTile(
                    title = "المصاريف اليومية",
                    icon = Icons.Rounded.ReceiptLong,
                    accent = Sky400,
                    selected = selectedTab == MainTab.DAILY,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSelectTab(MainTab.DAILY); onCloseDrawer() }
                )

                HorizontalDivider(color = Charcoal800)

                // 4 KPI Cards
                DrawerKpiCard(
                    title = "إجمالي المتاح (المداخيل + المرحّل + آلة التغليف)",
                    mainValue = FormatUtils.formatDZD(totals.totalAvailable),
                    mainColor = Emerald400,
                    borderColor = Emerald700.copy(alpha = 0.55f),
                    subLines = listOf(
                        "مداخيل الشهر: ${FormatUtils.formatDZD(totals.income)} | مرحّل: ${FormatUtils.formatDZD(totals.carriedIn)}",
                        "مداخيل الفحص: ${FormatUtils.formatDZD(totals.recetteTotal)} | آلة التغليف: ${FormatUtils.formatDZD(totals.plastifieuseTotal)}"
                    )
                )

                DrawerKpiCard(
                    title = "إجمالي الرواتب والتسبيقات",
                    mainValue = FormatUtils.formatDZD(totals.totalSalaries),
                    mainColor = Amber300,
                    borderColor = Amber700.copy(alpha = 0.55f),
                    subLines = listOf(
                        "تسبيقات: ${FormatUtils.formatDZD(totals.totalAdvances)} | متبقي للعمال: ${FormatUtils.formatDZD(totals.totalRemainingToWorkers)}"
                    )
                )

                DrawerKpiCard(
                    title = "الضرائب والغرامات والمصاريف اليومية",
                    mainValue = FormatUtils.formatDZD(totals.taxesAndFinesTotal + totals.dailyTotal),
                    mainColor = Red400,
                    borderColor = Red800.copy(alpha = 0.55f),
                    subLines = listOf(
                        "ضرائب وغرامات: ${FormatUtils.formatDZD(totals.taxesAndFinesTotal)} | يومية: ${FormatUtils.formatDZD(totals.dailyTotal)}"
                    )
                )

                DrawerKpiCard(
                    title = "الصافي المتبقي في الصندوق",
                    mainValue = FormatUtils.formatDZD(totals.netRemaining),
                    mainColor = Color.White,
                    borderColor = RoyalBlue500,
                    subLines = listOf(
                        if (totals.netRemaining >= 0) "فائض جاهز للترحيل للشهر الموالي" else "عجز مالي في الشهر المحدد"
                    ),
                    subColor = RoyalBlueGlow
                )

                // Monthly income & Carried-In inputs + Carry-over Button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Charcoal900,
                    border = BorderStroke(1.dp, Charcoal700)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val hasDailyIncomes = totals.dailyIncomesTotal > 0.0
                        Text(
                            text = if (hasDailyIncomes) "مداخيل الشهر (مجموع المداخيل اليومية) (DZD)" else "مداخيل الشهر اليدوية (DZD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400
                        )
                        OutlinedTextField(
                            value = if (hasDailyIncomes) FormatUtils.formatDZD(totals.income) else baseIncomeText,
                            onValueChange = { raw ->
                                if (!hasDailyIncomes) {
                                    val clean = FormatUtils.sanitizeDecimalInput(raw)
                                    baseIncomeText = clean
                                    onBaseIncomeChange(FormatUtils.parseNum(clean))
                                }
                            },
                            readOnly = hasDailyIncomes,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = if (hasDailyIncomes) Emerald400 else TextPrimary
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Emerald400,
                                unfocusedBorderColor = Emerald700.copy(alpha = 0.6f),
                                focusedContainerColor = Charcoal950,
                                unfocusedContainerColor = Charcoal950
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "المبلغ المرحّل من الشهر السابق (DZD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Sky400
                        )
                        OutlinedTextField(
                            value = carriedInText,
                            onValueChange = { raw ->
                                val clean = FormatUtils.sanitizeDecimalInput(raw)
                                carriedInText = clean
                                onCarriedInChange(FormatUtils.parseNum(clean))
                            },
                            placeholder = { Text("0.00", fontFamily = JetBrainsMonoFontFamily) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = TextPrimary
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Sky400,
                                unfocusedBorderColor = Sky700.copy(alpha = 0.6f),
                                focusedContainerColor = Charcoal950,
                                unfocusedContainerColor = Charcoal950
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("carried_in_input")
                        )

                        Button(
                            onClick = onTransferNextMonth,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("carry_over_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ترحيل الصافي المتبقي إلى $nextMonth",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (monthData.carriedOutToNextMonth > 0.0) {
                            Text(
                                text = "تم ترحيل ${FormatUtils.formatDZD(monthData.carriedOutToNextMonth)} إلى الشهر $nextMonth",
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald400
                            )
                        }
                    }
                }

                // 10-item breakdown grid
                Text(
                    text = "تفصيل الضرائب والمصاريف للشهر الحالي:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                val breakdown = listOf(
                    "IFU" to totals.taxes.ifu,
                    "G50" to totals.taxes.g50,
                    "Taxe" to totals.taxes.taxe,
                    "TPF" to totals.taxes.tpf,
                    "CNAS" to totals.taxes.cnas,
                    "CASNOS" to totals.taxes.casnos,
                    "IRG" to totals.taxes.irg,
                    "PV & Vignettes" to totals.taxes.pvVignettes,
                    "الغرامات" to totals.taxes.fines,
                    "مصاريف يومية" to totals.dailyTotal
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    breakdown.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { (label, value) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Charcoal900, RoundedCornerShape(10.dp))
                                        .border(1.dp, Charcoal800, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    Text(
                                        text = FormatUtils.formatCompact(value),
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
    }
}

@Composable
private fun DrawerNavTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RoyalBlue600.copy(alpha = 0.22f) else Charcoal900,
        border = BorderStroke(1.dp, if (selected) RoyalBlue500 else Charcoal700),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DrawerKpiCard(
    title: String,
    mainValue: String,
    mainColor: Color,
    borderColor: Color,
    subLines: List<String>,
    subColor: Color = TextMuted
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Charcoal900,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = TextMuted)
            Text(
                text = mainValue,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = mainColor
            )
            subLines.forEach { line ->
                Text(text = line, style = MaterialTheme.typography.bodySmall, color = subColor)
            }
        }
    }
}
