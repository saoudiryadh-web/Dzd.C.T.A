package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyIncomeEntry
import com.example.data.model.DailyIncomeType
import com.example.data.model.MonthTotals
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.TitaniumCard
import com.example.ui.theme.Charcoal600
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal900
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky700
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils

@Composable
fun DailyIncomeTab(
    incomes: List<DailyIncomeEntry>,
    totals: MonthTotals,
    onAddIncome: (date: String, type: DailyIncomeType, note: String, amount: Double) -> Unit,
    onDeleteIncome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dateText by remember { mutableStateOf(FormatUtils.getTodayStr()) }
    var selectedType by remember { mutableStateOf(DailyIncomeType.RECETTE) }
    var noteText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDate = dateText,
            onDateSelected = { picked ->
                dateText = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Monthly totals cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IncomeStatCard(
                        title = "مداخيل الفحص (Recette)",
                        value = FormatUtils.formatDZD(totals.recetteTotal),
                        accent = Emerald400,
                        border = Emerald500.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                    IncomeStatCard(
                        title = "آلة التغليف (Plastifieuse)",
                        value = FormatUtils.formatDZD(totals.plastifieuseTotal),
                        accent = Sky400,
                        border = Sky400.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                }
                IncomeStatCard(
                    title = "المجموع الكلي للمداخيل اليومية في الشهر",
                    value = FormatUtils.formatDZD(totals.dailyIncomesTotal),
                    accent = Color.White,
                    border = RoyalBlue500,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Add Income Form
        item {
            TitaniumCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = Emerald400)
                        Text(
                            text = "إضافة مدخول يومي (DZD)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    HorizontalDivider(color = Charcoal700)

                    // Type toggle chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyIncomeType.entries.forEach { type ->
                            val selected = selectedType == type
                            FilterChip(
                                selected = selected,
                                onClick = { selectedType = type },
                                label = {
                                    Text(
                                        text = if (type == DailyIncomeType.RECETTE) "مداخيل الفحص" else "آلة التغليف",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (type == DailyIncomeType.RECETTE) {
                                        Emerald700.copy(alpha = 0.4f)
                                    } else {
                                        Sky700.copy(alpha = 0.4f)
                                    },
                                    selectedLabelColor = if (type == DailyIncomeType.RECETTE) Emerald400 else Sky300
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                        }
                    }

                    // Date selector row
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = Charcoal950,
                        border = BorderStroke(1.dp, Charcoal600),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("التاريخ:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dateText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "اختيار التاريخ", tint = Emerald400)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("ملاحظة / بيان (اختياري)") },
                        placeholder = { Text("مثال: عدد السيارات أو التفاصيل...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald500,
                            unfocusedBorderColor = Charcoal600,
                            focusedContainerColor = Charcoal950,
                            unfocusedContainerColor = Charcoal950
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = FormatUtils.sanitizeDecimalInput(it) },
                            label = { Text("المبلغ (DZD)") },
                            placeholder = { Text("0.00", fontFamily = JetBrainsMonoFontFamily) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Emerald500,
                                unfocusedBorderColor = Charcoal600,
                                focusedContainerColor = Charcoal950,
                                unfocusedContainerColor = Charcoal950
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_income_amount_input")
                        )

                        Button(
                            onClick = {
                                val amt = FormatUtils.parseNum(amountText)
                                if (amt > 0.0) {
                                    onAddIncome(dateText, selectedType, noteText, amt)
                                    noteText = ""
                                    amountText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("add_daily_income_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(id = R.string.add), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Empty state or list
        if (incomes.isEmpty()) {
            item {
                TitaniumCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "لا توجد مداخيل يومية مسجلة في هذا الشهر.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(incomes, key = { it.id }) { item ->
                val isPlast = item.type == DailyIncomeType.PLASTIFIEUSE
                TitaniumCard(
                    borderColor = if (isPlast) Sky700.copy(alpha = 0.55f) else Emerald700.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isPlast) Sky700.copy(alpha = 0.35f) else Emerald700.copy(alpha = 0.35f)
                                ) {
                                    Text(
                                        text = item.type.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPlast) Sky300 else Emerald400,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = item.date,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = FormatUtils.formatDZD(item.amount),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Emerald400
                            )
                        }

                        IconButton(onClick = { onDeleteIncome(item.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(id = R.string.delete),
                                tint = Red400
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeStatCard(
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
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = TextMuted)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = accent
            )
        }
    }
}
