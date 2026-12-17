package com.example.utils

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.Worker
import java.io.File
import java.nio.charset.StandardCharsets

object ExportUtils {

    fun buildFinanceCsvContent(monthKey: String, totals: MonthTotals): String {
        val rows = listOf(
            listOf("البند", "القيمة (DZD)"),
            listOf("الشهر", monthKey),
            listOf("مداخيل الشهر", totals.income.toString()),
            listOf("مرحّل", totals.carriedIn.toString()),
            listOf("مداخيل الفحص (Recette)", totals.recetteTotal.toString()),
            listOf("آلة التغليف (Plastifieuse)", totals.plastifieuseTotal.toString()),
            listOf("إجمالي المتاح", totals.totalAvailable.toString()),
            listOf("الرواتب", totals.totalSalaries.toString()),
            listOf("التسبيقات", totals.totalAdvances.toString()),
            listOf("IFU", totals.taxes.ifu.toString()),
            listOf("G50", totals.taxes.g50.toString()),
            listOf("Taxe", totals.taxes.taxe.toString()),
            listOf("TPF", totals.taxes.tpf.toString()),
            listOf("CNAS", totals.taxes.cnas.toString()),
            listOf("CASNOS", totals.taxes.casnos.toString()),
            listOf("IRG", totals.taxes.irg.toString()),
            listOf("PV/Vignettes", totals.taxes.pvVignettes.toString()),
            listOf("الغرامات", totals.taxes.fines.toString()),
            listOf("المصاريف اليومية", totals.dailyTotal.toString()),
            listOf("الصافي المتبقي", totals.netRemaining.toString())
        )
        val csvBody = rows.joinToString("\n") { row ->
            row.joinToString(",") { cell ->
                "\"${cell.replace("\"", "\"\"")}\""
            }
        }
        return "\uFEFF$csvBody"
    }

    fun shareCsvFile(context: Context, monthKey: String, totals: MonthTotals) {
        val csv = buildFinanceCsvContent(monthKey, totals)
        val file = File(context.cacheDir, "مالية_CTA_SAOUDI_$monthKey.csv")
        file.writeBytes(csv.toByteArray(StandardCharsets.UTF_8))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "الحصيلة المالية C.T.A. SAOUDI - $monthKey")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة أو حفظ ملف CSV"))
    }

    fun printFinanceReportA4(
        context: Context,
        monthKey: String,
        monthData: MonthFinance,
        totals: MonthTotals,
        workers: List<Worker>
    ) {
        val html = buildPrintableHtml(monthKey, monthData, totals, workers)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter("CTA_SAOUDI_$monthKey")
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
                printManager.print("الحصيلة المالية C.T.A. SAOUDI ($monthKey)", adapter, attributes)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun buildPrintableHtml(
        monthKey: String,
        monthData: MonthFinance,
        totals: MonthTotals,
        workers: List<Worker>
    ): String {
        val workerRows = workers.joinToString("") { w ->
            val wf = monthData.workerFinance[w.id]
            val sal = wf?.salary ?: 0.0
            val adv = wf?.advance ?: 0.0
            val rem = sal - adv
            """
            <tr>
              <td>${esc(w.name)} (${esc(w.role)})</td>
              <td dir="ltr">${FormatUtils.formatDZD(sal)}</td>
              <td dir="ltr">${FormatUtils.formatDZD(adv)}</td>
              <td dir="ltr">${FormatUtils.formatDZD(rem)}</td>
            </tr>
            """.trimIndent()
        }

        val dailyExpRows = monthData.dailyExpenses.joinToString("") { exp ->
            """
            <tr>
              <td dir="ltr">${esc(exp.date)}</td>
              <td>${esc(exp.label)}</td>
              <td dir="ltr">${FormatUtils.formatDZD(exp.amount)}</td>
            </tr>
            """.trimIndent()
        }

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            body { font-family: sans-serif; color: #111; margin: 20px; font-size: 11pt; }
            h1, h2 { margin: 4px 0; }
            .header { text-align: center; border-bottom: 2px solid #111; padding-bottom: 10px; margin-bottom: 16px; }
            table { width: 100%; border-collapse: collapse; margin-bottom: 16px; }
            th, td { border: 1px solid #444; padding: 6px 8px; text-align: right; }
            th { background: #f1f5f9; }
          </style>
        </head>
        <body>
          <div class="header">
            <h1>C.T.A. SAOUDI - وكالة المراقبة التقنية للسيارات (بن مهيدي، ولاية الطارف)</h1>
            <p>الحصيلة المالية والمحاسبية الشهرية (DZD) — الشهر المالي: <strong dir="ltr">${esc(monthKey)}</strong></p>
          </div>
          <h2>الملخص المالي العام</h2>
          <table>
            <tr><th>البند</th><th>المبلغ (DZD)</th></tr>
            <tr><td>مداخيل الشهر</td><td dir="ltr">${FormatUtils.formatDZD(totals.income)}</td></tr>
            <tr><td>مداخيل الفحص (Recette)</td><td dir="ltr">${FormatUtils.formatDZD(totals.recetteTotal)}</td></tr>
            <tr><td>آلة التغليف (Plastifieuse)</td><td dir="ltr">${FormatUtils.formatDZD(totals.plastifieuseTotal)}</td></tr>
            <tr><td>المبلغ المرحّل من الشهر السابق</td><td dir="ltr">${FormatUtils.formatDZD(totals.carriedIn)}</td></tr>
            <tr><td>إجمالي المتاح</td><td dir="ltr"><strong>${FormatUtils.formatDZD(totals.totalAvailable)}</strong></td></tr>
            <tr><td>إجمالي الرواتب / التسبيقات المخصومة</td><td dir="ltr">${FormatUtils.formatDZD(totals.totalSalaries)} / ${FormatUtils.formatDZD(totals.totalAdvances)}</td></tr>
            <tr><td>الضرائب والاشتراكات</td><td dir="ltr">${FormatUtils.formatDZD(totals.taxesOnlyTotal)}</td></tr>
            <tr><td>الغرامات المالية (Amendes)</td><td dir="ltr">${FormatUtils.formatDZD(totals.finesTotal)}</td></tr>
            <tr><td>المصاريف اليومية</td><td dir="ltr">${FormatUtils.formatDZD(totals.dailyTotal)}</td></tr>
            <tr><td><strong>الصافي المتبقي في الصندوق</strong></td><td dir="ltr"><strong>${FormatUtils.formatDZD(totals.netRemaining)}</strong></td></tr>
          </table>
          <h2>تفصيل الضرائب والاشتراكات</h2>
          <table>
            <tr><th>IFU</th><th>G50</th><th>Taxe</th><th>TPF</th><th>CNAS</th><th>CASNOS</th><th>IRG</th><th>PV &amp; Vignettes</th></tr>
            <tr dir="ltr">
              <td>${FormatUtils.formatCompact(totals.taxes.ifu)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.g50)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.taxe)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.tpf)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.cnas)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.casnos)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.irg)}</td>
              <td>${FormatUtils.formatCompact(totals.taxes.pvVignettes)}</td>
            </tr>
          </table>
          ${if (workers.isNotEmpty()) """
          <h2>رواتب وتسبيقات العمال</h2>
          <table>
            <tr><th>العامل</th><th>الراتب الشهري</th><th>التسبيق</th><th>الباقي المستحق</th></tr>
            $workerRows
          </table>
          """ else ""}
          ${if (monthData.dailyExpenses.isNotEmpty()) """
          <h2>المصاريف اليومية</h2>
          <table>
            <tr><th>التاريخ</th><th>البيان</th><th>المبلغ</th></tr>
            $dailyExpRows
          </table>
          """ else ""}
        </body>
        </html>
        """.trimIndent()
    }
}
