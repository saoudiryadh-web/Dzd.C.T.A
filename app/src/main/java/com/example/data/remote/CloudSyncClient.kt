package com.example.data.remote

import com.example.data.model.DailyExpenseEntry
import com.example.data.model.DailyIncomeEntry
import com.example.data.model.DailyIncomeType
import com.example.data.model.MonthFinance
import com.example.data.model.SharedSettings
import com.example.data.model.TaxesData
import com.example.data.model.Worker
import com.example.data.model.WorkerFinance
import com.example.utils.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CloudSnapshot(
    val workers: List<Worker>,
    val settings: SharedSettings?,
    val months: Map<String, MonthFinance>
)

class CloudSyncClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    companion object {
        const val CLOUD_SYNC_URL =
            "https://script.google.com/macros/s/AKfycbygJimNJXVx2fL70HFNUHthqQl9bln948hfTwyxdQRmR9Z2W78VNxYKxhaJK1MI67_U/exec"
    }

    suspend fun pullFromCloud(): Result<CloudSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "$CLOUD_SYNC_URL?action=read&t=${System.currentTimeMillis()}"
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val rawBody = response.body?.string().orEmpty().trim()
                val jsonText = unwrapJsonpIfNeeded(rawBody)
                val root = JSONObject(jsonText)

                val workersList = parseWorkers(root.optJSONArray("workers"))
                val settingsObj = root.optJSONObject("settings")
                val parsedSettings = settingsObj?.let { s ->
                    SharedSettings(
                        agencyName = s.optString("agencyName").ifBlank { SharedSettings().agencyName },
                        defaultStartTime = s.optString("defaultStartTime").ifBlank { "07:00" },
                        defaultEndTime = s.optString("defaultEndTime").ifBlank { "17:00" },
                        graceMinutes = s.optInt("graceMinutes", 10)
                    )
                }

                val monthsJson = root.optJSONObject("finance")?.optJSONObject("months")
                    ?: settingsObj?.optJSONObject("financeData")?.optJSONObject("months")
                val monthsMap = parseMonths(monthsJson)

                CloudSnapshot(
                    workers = workersList,
                    settings = parsedSettings,
                    months = monthsMap
                )
            }
        }
    }

    suspend fun pushToCloud(
        workers: List<Worker>,
        settings: SharedSettings,
        months: Map<String, MonthFinance>
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildCompactPayloadJson(workers, settings, months)
            val mediaType = "text/plain; charset=utf-8".toMediaType()
            val body = payload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(CLOUD_SYNC_URL)
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful || response.code in 200..399
            }
        }
    }

    fun buildCompactPayloadJson(
        workers: List<Worker>,
        settings: SharedSettings,
        months: Map<String, MonthFinance>
    ): String {
        val nowIso = FormatUtils.nowIsoUtc()
        val workersArr = JSONArray().apply {
            workers.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("name", w.name)
                    put("role", w.role)
                    put("badge", w.badge)
                    put("startTime", w.startTime)
                    put("endTime", w.endTime)
                })
            }
        }

        val monthsObj = JSONObject()
        months.forEach { (ym, m) ->
            val wfObj = JSONObject()
            m.workerFinance.forEach { (wId, wf) ->
                wfObj.put(wId, JSONObject().apply {
                    put("salary", wf.salary)
                    put("advance", wf.advance)
                })
            }

            val taxesObj = JSONObject().apply {
                put("ifu", m.taxes.ifu)
                put("g50", m.taxes.g50)
                put("taxe", m.taxes.taxe)
                put("tpf", m.taxes.tpf)
                put("cnas", m.taxes.cnas)
                put("casnos", m.taxes.casnos)
                put("irg", m.taxes.irg)
                put("pvVignettes", m.taxes.pvVignettes)
                put("fines", m.taxes.fines)
            }

            val expArr = JSONArray().apply {
                m.dailyExpenses.forEach { exp ->
                    put(JSONObject().apply {
                        put("id", exp.id)
                        put("date", exp.date)
                        put("label", exp.label)
                        put("amount", exp.amount)
                    })
                }
            }

            val incArr = JSONArray().apply {
                m.dailyIncomes.forEach { inc ->
                    put(JSONObject().apply {
                        put("id", inc.id)
                        put("date", inc.date)
                        put("type", inc.type.wireValue)
                        put("label", inc.label)
                        put("amount", inc.amount)
                    })
                }
            }

            monthsObj.put(ym, JSONObject().apply {
                put("income", m.income)
                put("carriedIn", m.carriedIn)
                put("carriedOutToNextMonth", m.carriedOutToNextMonth)
                put("workerFinance", wfObj)
                put("taxes", taxesObj)
                put("dailyExpenses", expArr)
                put("dailyIncomes", incArr)
                put("updatedAt", m.updatedAt.ifBlank { nowIso })
            })
        }

        val root = JSONObject().apply {
            put("version", "4.2")
            put("updatedAt", nowIso)
            put("workers", workersArr)
            put("finance", JSONObject().apply {
                put("updatedAt", nowIso)
                put("months", monthsObj)
            })
            put("settings", JSONObject().apply {
                put("agencyName", settings.agencyName)
                put("defaultStartTime", settings.defaultStartTime)
                put("defaultEndTime", settings.defaultEndTime)
                put("graceMinutes", settings.graceMinutes)
                put("financeData", JSONObject().apply {
                    put("updatedAt", nowIso)
                    put("months", monthsObj)
                })
            })
        }
        return root.toString()
    }

    private fun unwrapJsonpIfNeeded(raw: String): String {
        if (raw.startsWith("{")) return raw
        val start = raw.indexOf('(')
        val end = raw.lastIndexOf(')')
        return if (start >= 0 && end > start) {
            raw.substring(start + 1, end).trim()
        } else {
            raw
        }
    }

    private fun parseWorkers(arr: JSONArray?): List<Worker> {
        if (arr == null) return emptyList()
        val list = mutableListOf<Worker>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { continue }
            list.add(
                Worker(
                    id = id,
                    name = obj.optString("name", "عامل"),
                    role = obj.optString("role", ""),
                    badge = obj.optString("badge", ""),
                    startTime = obj.optString("startTime", "07:00"),
                    endTime = obj.optString("endTime", "17:00")
                )
            )
        }
        return list
    }

    private fun parseMonths(obj: JSONObject?): Map<String, MonthFinance> {
        if (obj == null) return emptyMap()
        val map = mutableMapOf<String, MonthFinance>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val ym = keys.next()
            val cm = obj.optJSONObject(ym) ?: continue
            val wfObj = cm.optJSONObject("workerFinance")
            val wfMap = mutableMapOf<String, WorkerFinance>()
            if (wfObj != null) {
                val wKeys = wfObj.keys()
                while (wKeys.hasNext()) {
                    val wId = wKeys.next()
                    val wVal = wfObj.optJSONObject(wId) ?: continue
                    wfMap[wId] = WorkerFinance(
                        salary = safeDouble(wVal, "salary"),
                        advance = safeDouble(wVal, "advance")
                    )
                }
            }

            val txObj = cm.optJSONObject("taxes")
            val taxes = if (txObj != null) {
                TaxesData(
                    ifu = safeDouble(txObj, "ifu"),
                    g50 = safeDouble(txObj, "g50"),
                    taxe = safeDouble(txObj, "taxe"),
                    tpf = safeDouble(txObj, "tpf"),
                    cnas = safeDouble(txObj, "cnas"),
                    casnos = safeDouble(txObj, "casnos"),
                    irg = safeDouble(txObj, "irg"),
                    pvVignettes = safeDouble(txObj, "pvVignettes"),
                    fines = safeDouble(txObj, "fines")
                )
            } else {
                TaxesData()
            }

            val expArr = cm.optJSONArray("dailyExpenses")
            val expenses = mutableListOf<DailyExpenseEntry>()
            if (expArr != null) {
                for (i in 0 until expArr.length()) {
                    val eObj = expArr.optJSONObject(i) ?: continue
                    expenses.add(
                        DailyExpenseEntry(
                            id = eObj.optString("id").ifBlank { "exp_${ym}_$i" },
                            date = eObj.optString("date", ""),
                            label = eObj.optString("label", ""),
                            amount = safeDouble(eObj, "amount")
                        )
                    )
                }
            }

            val incArr = cm.optJSONArray("dailyIncomes")
            val incomes = mutableListOf<DailyIncomeEntry>()
            if (incArr != null) {
                for (i in 0 until incArr.length()) {
                    val iObj = incArr.optJSONObject(i) ?: continue
                    incomes.add(
                        DailyIncomeEntry(
                            id = iObj.optString("id").ifBlank { "inc_${ym}_$i" },
                            date = iObj.optString("date", ""),
                            type = DailyIncomeType.fromWire(iObj.optString("type")),
                            label = iObj.optString("label", ""),
                            amount = safeDouble(iObj, "amount")
                        )
                    )
                }
            }

            map[ym] = MonthFinance(
                monthKey = ym,
                income = safeDouble(cm, "income"),
                carriedIn = safeDouble(cm, "carriedIn"),
                carriedOutToNextMonth = safeDouble(cm, "carriedOutToNextMonth"),
                workerFinance = wfMap,
                taxes = taxes,
                dailyExpenses = expenses,
                dailyIncomes = incomes,
                updatedAt = cm.optString("updatedAt", "")
            )
        }
        return map
    }

    private fun safeDouble(obj: JSONObject, key: String): Double {
        val raw = obj.opt(key) ?: return 0.0
        return when (raw) {
            is Number -> raw.toDouble().takeIf { it.isFinite() } ?: 0.0
            is String -> FormatUtils.parseNum(raw)
            else -> 0.0
        }
    }
}
