package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.TaxesData
import com.example.ui.components.TitaniumCard
import com.example.ui.theme.Charcoal600
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red300
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
import com.example.ui.theme.Red800
import com.example.ui.theme.RoyalBlue500
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.utils.FormatUtils

@Composable
fun TaxesTab(
    currentMonth: String,
    taxes: TaxesData,
    onTaxesChange: (TaxesData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TitaniumCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = RoyalBlueGlow)
                        Text(
                            text = "الضرائب، الاشتراكات، شراء المحاضر والغرامات (DZD)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    HorizontalDivider(color = Charcoal700)
                }
            }
        }

        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "IFU",
                subtitle = "الضريبة الجزافية الوحيدة",
                value = taxes.ifu,
                onValueChange = { onTaxesChange(taxes.copy(ifu = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "G50",
                subtitle = "التصريح الشهري G50",
                value = taxes.g50,
                onValueChange = { onTaxesChange(taxes.copy(g50 = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "Taxe",
                subtitle = "رسوم وضرائب أخرى",
                value = taxes.taxe,
                onValueChange = { onTaxesChange(taxes.copy(taxe = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "TPF (Taxe Parafiscale)",
                subtitle = "الرسم شبه الجبائي",
                value = taxes.tpf,
                onValueChange = { onTaxesChange(taxes.copy(tpf = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "CNAS",
                subtitle = "الضمان الاجتماعي للأجراء",
                value = taxes.cnas,
                onValueChange = { onTaxesChange(taxes.copy(cnas = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "CASNOS",
                subtitle = "الضمان الاجتماعي لغير الأجراء",
                value = taxes.casnos,
                onValueChange = { onTaxesChange(taxes.copy(casnos = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "IRG",
                subtitle = "الضريبة على الدخل الإجمالي",
                value = taxes.irg,
                onValueChange = { onTaxesChange(taxes.copy(irg = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "Achat PV et Vignettes",
                subtitle = "شراء محاضر الفحص والقسائم",
                value = taxes.pvVignettes,
                onValueChange = { onTaxesChange(taxes.copy(pvVignettes = it)) }
            )
        }
        item {
            TaxFieldCard(
                currentMonth = currentMonth,
                title = "الغرامات المالية (Amendes)",
                subtitle = "غرامات تأخير أو مخالفات",
                value = taxes.fines,
                isFine = true,
                onValueChange = { onTaxesChange(taxes.copy(fines = it)) }
            )
        }
    }
}

@Composable
private fun TaxFieldCard(
    currentMonth: String,
    title: String,
    subtitle: String,
    value: Double,
    isFine: Boolean = false,
    onValueChange: (Double) -> Unit
) {
    var text by remember(currentMonth, title) {
        mutableStateOf(FormatUtils.formatEditableNumber(value))
    }

    LaunchedEffect(value, currentMonth) {
        if (kotlin.math.abs(FormatUtils.parseNum(text) - value) > 0.001) {
            text = FormatUtils.formatEditableNumber(value)
        }
    }

    TitaniumCard(
        borderColor = if (isFine) Red800.copy(alpha = 0.65f) else Charcoal700
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isFine) Red400 else Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            OutlinedTextField(
                value = text,
                onValueChange = { raw ->
                    val clean = FormatUtils.sanitizeDecimalInput(raw)
                    text = clean
                    onValueChange(FormatUtils.parseNum(clean))
                },
                placeholder = { Text("0.00", fontFamily = JetBrainsMonoFontFamily) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (isFine) Red300 else TextPrimary
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isFine) Red500 else RoyalBlue500,
                    unfocusedBorderColor = if (isFine) Red800.copy(alpha = 0.7f) else Charcoal600,
                    focusedContainerColor = Charcoal950,
                    unfocusedContainerColor = Charcoal950
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
