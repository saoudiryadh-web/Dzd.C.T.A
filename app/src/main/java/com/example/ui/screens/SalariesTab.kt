package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MonthFinance
import com.example.data.model.Worker
import com.example.data.model.WorkerFinance
import com.example.ui.components.TitaniumCard
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber700
import com.example.ui.theme.Charcoal600
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald700
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.utils.FormatUtils

@Composable
fun SalariesTab(
    currentMonth: String,
    workers: List<Worker>,
    monthData: MonthFinance,
    onUpdateWorkerFinance: (workerId: String, salary: Double, advance: Double) -> Unit,
    onOpenAddWorker: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TitaniumCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = Amber400)
                        Text(
                            text = "رواتب وتسبيقات العمال ($currentMonth)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Button(
                        onClick = onOpenAddWorker,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald700.copy(alpha = 0.35f),
                            contentColor = Emerald400
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_worker_button")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(id = R.string.add_worker), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (workers.isEmpty()) {
            item {
                TitaniumCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                        Text(
                            text = "لا يوجد عمال حالياً. اضغط على «مزامنة وتحديث العمال» أو «إضافة عامل».",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(workers, key = { it.id }) { worker ->
                val wf = monthData.workerFinance[worker.id] ?: WorkerFinance()
                WorkerSalaryCard(
                    currentMonth = currentMonth,
                    worker = worker,
                    workerFinance = wf,
                    onUpdate = { sal, adv -> onUpdateWorkerFinance(worker.id, sal, adv) }
                )
            }
        }
    }
}

@Composable
private fun WorkerSalaryCard(
    currentMonth: String,
    worker: Worker,
    workerFinance: WorkerFinance,
    onUpdate: (salary: Double, advance: Double) -> Unit
) {
    var salaryText by remember(currentMonth, worker.id) {
        mutableStateOf(FormatUtils.formatEditableNumber(workerFinance.salary))
    }
    var advanceText by remember(currentMonth, worker.id) {
        mutableStateOf(FormatUtils.formatEditableNumber(workerFinance.advance))
    }

    LaunchedEffect(workerFinance.salary, currentMonth) {
        if (kotlin.math.abs(FormatUtils.parseNum(salaryText) - workerFinance.salary) > 0.001) {
            salaryText = FormatUtils.formatEditableNumber(workerFinance.salary)
        }
    }
    LaunchedEffect(workerFinance.advance, currentMonth) {
        if (kotlin.math.abs(FormatUtils.parseNum(advanceText) - workerFinance.advance) > 0.001) {
            advanceText = FormatUtils.formatEditableNumber(workerFinance.advance)
        }
    }

    val salVal = FormatUtils.parseNum(salaryText)
    val advVal = FormatUtils.parseNum(advanceText)
    val remaining = salVal - advVal

    TitaniumCard {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = worker.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    if (worker.role.isNotBlank()) {
                        Text(text = worker.role, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("الباقي المستحق", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = FormatUtils.formatDZD(remaining),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Emerald400
                    )
                }
            }

            HorizontalDivider(color = Charcoal700)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { raw ->
                        val clean = FormatUtils.sanitizeDecimalInput(raw)
                        salaryText = clean
                        onUpdate(FormatUtils.parseNum(clean), advVal)
                    },
                    label = { Text("الراتب الشهري (DZD)") },
                    placeholder = { Text("0.00", fontFamily = JetBrainsMonoFontFamily) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue500,
                        unfocusedBorderColor = Charcoal600,
                        focusedContainerColor = Charcoal950,
                        unfocusedContainerColor = Charcoal950
                    ),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = advanceText,
                    onValueChange = { raw ->
                        val clean = FormatUtils.sanitizeDecimalInput(raw)
                        advanceText = clean
                        onUpdate(salVal, FormatUtils.parseNum(clean))
                    },
                    label = { Text("التسبيق الممنوح (DZD)") },
                    placeholder = { Text("0.00", fontFamily = JetBrainsMonoFontFamily) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = Amber300
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Amber400,
                        unfocusedBorderColor = Amber700.copy(alpha = 0.6f),
                        focusedContainerColor = Charcoal950,
                        unfocusedContainerColor = Charcoal950
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "المخصوم فعلياً في الشهر: ${FormatUtils.formatDZD(advVal)}",
                style = MaterialTheme.typography.bodySmall,
                color = Amber300
            )
        }
    }
}
