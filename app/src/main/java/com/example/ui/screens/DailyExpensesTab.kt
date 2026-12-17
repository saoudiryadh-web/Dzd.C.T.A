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
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.model.DailyExpenseEntry
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.components.TitaniumCard
import com.example.ui.theme.Charcoal600
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.Red800
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils

@Composable
fun DailyExpensesTab(
    expenses: List<DailyExpenseEntry>,
    onAddExpense: (date: String, label: String, amount: Double) -> Unit,
    onDeleteExpense: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dateText by remember { mutableStateOf(FormatUtils.getTodayStr()) }
    var labelText by remember { mutableStateOf("") }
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
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = RoyalBlueGlow)
                        Text(
                            text = "إضافة مصروف يومي (DZD)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    HorizontalDivider(color = Charcoal700)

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
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "اختيار التاريخ", tint = RoyalBlueGlow)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = labelText,
                        onValueChange = { labelText = it },
                        label = { Text("بيان المصروف اليومي") },
                        placeholder = { Text("مثال: تنظيف، كهرباء، قرطاسية، صيانة...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlue500,
                            unfocusedBorderColor = Charcoal600,
                            focusedContainerColor = Charcoal950,
                            unfocusedContainerColor = Charcoal950
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_expense_label_input")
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
                                focusedBorderColor = RoyalBlue500,
                                unfocusedBorderColor = Charcoal600,
                                focusedContainerColor = Charcoal950,
                                unfocusedContainerColor = Charcoal950
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_expense_amount_input")
                        )

                        Button(
                            onClick = {
                                val amt = FormatUtils.parseNum(amountText)
                                if (labelText.isNotBlank() && amt > 0.0) {
                                    onAddExpense(dateText, labelText, amt)
                                    labelText = ""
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
                                .testTag("add_daily_expense_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(id = R.string.add), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        if (expenses.isEmpty()) {
            item {
                TitaniumCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                        Text(
                            text = "لا توجد مصاريف يومية مسجلة في هذا الشهر.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(expenses, key = { it.id }) { item ->
                TitaniumCard(borderColor = Red800.copy(alpha = 0.45f)) {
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
                            Text(
                                text = item.date,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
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
                                color = Red400
                            )
                        }
                        IconButton(onClick = { onDeleteExpense(item.id) }) {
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
