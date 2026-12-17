package com.example.data.model

data class Worker(
    val id: String,
    val name: String,
    val role: String,
    val badge: String = "",
    val startTime: String = "07:00",
    val endTime: String = "17:00"
)

data class WorkerFinance(
    val salary: Double = 0.0,
    val advance: Double = 0.0
)

data class TaxesData(
    val ifu: Double = 0.0,
    val g50: Double = 0.0,
    val taxe: Double = 0.0,
    val tpf: Double = 0.0,
    val cnas: Double = 0.0,
    val casnos: Double = 0.0,
    val irg: Double = 0.0,
    val pvVignettes: Double = 0.0,
    val fines: Double = 0.0
)

enum class DailyIncomeType(val wireValue: String, val labelAr: String) {
    RECETTE("recette", "مداخيل الفحص (Recette)"),
    PLASTIFIEUSE("plastifieuse", "آلة التغليف (Plastifieuse)");

    companion object {
        fun fromWire(value: String?): DailyIncomeType =
            if (value == "plastifieuse") PLASTIFIEUSE else RECETTE
    }
}

data class DailyIncomeEntry(
    val id: String,
    val date: String,
    val type: DailyIncomeType,
    val label: String,
    val amount: Double
)

data class DailyExpenseEntry(
    val id: String,
    val date: String,
    val label: String,
    val amount: Double
)

data class MonthFinance(
    val monthKey: String,
    val income: Double = 0.0,
    val carriedIn: Double = 0.0,
    val carriedOutToNextMonth: Double = 0.0,
    val workerFinance: Map<String, WorkerFinance> = emptyMap(),
    val taxes: TaxesData = TaxesData(),
    val dailyExpenses: List<DailyExpenseEntry> = emptyList(),
    val dailyIncomes: List<DailyIncomeEntry> = emptyList(),
    val updatedAt: String = ""
)

data class SharedSettings(
    val agencyName: String = "C.T.A.SAOUDI - وكالة المراقبة التقنية للسيارات (بن مهيدي، الطارف)",
    val defaultStartTime: String = "07:00",
    val defaultEndTime: String = "17:00",
    val graceMinutes: Int = 10
)

data class MonthTotals(
    val baseIncome: Double,
    val recetteTotal: Double,
    val plastifieuseTotal: Double,
    val dailyIncomesTotal: Double,
    val income: Double,
    val carriedIn: Double,
    val totalAvailable: Double,
    val totalSalaries: Double,
    val totalAdvances: Double,
    val totalRemainingToWorkers: Double,
    val taxes: TaxesData,
    val taxesOnlyTotal: Double,
    val finesTotal: Double,
    val taxesAndFinesTotal: Double,
    val dailyTotal: Double,
    val totalExpenses: Double,
    val netRemaining: Double
)

fun computeMonthTotals(month: MonthFinance): MonthTotals {
    val recetteTotal = month.dailyIncomes
        .filter { it.type == DailyIncomeType.RECETTE }
        .sumOf { it.amount }
    val plastifieuseTotal = month.dailyIncomes
        .filter { it.type == DailyIncomeType.PLASTIFIEUSE }
        .sumOf { it.amount }
    val dailyIncomesTotal = recetteTotal + plastifieuseTotal
    val baseIncome = month.income
    val income = if (dailyIncomesTotal > 0.0) dailyIncomesTotal else baseIncome
    val carriedIn = month.carriedIn
    val totalAvailable = income + carriedIn + plastifieuseTotal

    var totalSalaries = 0.0
    var totalAdvances = 0.0
    var totalRemainingToWorkers = 0.0
    month.workerFinance.values.forEach { wf ->
        totalSalaries += wf.salary
        totalAdvances += wf.advance
        totalRemainingToWorkers += (wf.salary - wf.advance)
    }

    val taxes = month.taxes
    val taxesOnlyTotal = taxes.ifu + taxes.g50 + taxes.taxe + taxes.tpf +
        taxes.cnas + taxes.casnos + taxes.irg + taxes.pvVignettes
    val finesTotal = taxes.fines
    val taxesAndFinesTotal = taxesOnlyTotal + finesTotal
    val dailyTotal = month.dailyExpenses.sumOf { it.amount }
    val totalExpenses = totalAdvances + taxesAndFinesTotal + dailyTotal
    val netRemaining = totalAvailable - totalExpenses

    return MonthTotals(
        baseIncome = baseIncome,
        recetteTotal = recetteTotal,
        plastifieuseTotal = plastifieuseTotal,
        dailyIncomesTotal = dailyIncomesTotal,
        income = income,
        carriedIn = carriedIn,
        totalAvailable = totalAvailable,
        totalSalaries = totalSalaries,
        totalAdvances = totalAdvances,
        totalRemainingToWorkers = totalRemainingToWorkers,
        taxes = taxes,
        taxesOnlyTotal = taxesOnlyTotal,
        finesTotal = finesTotal,
        taxesAndFinesTotal = taxesAndFinesTotal,
        dailyTotal = dailyTotal,
        totalExpenses = totalExpenses,
        netRemaining = netRemaining
    )
}

enum class MainTab(val titleAr: String) {
    CHARTS("المنحنيات"),
    INCOME("المداخيل"),
    SALARIES("الرواتب"),
    TAXES("الضرائب"),
    DAILY("المصاريف")
}

sealed interface SyncState {
    data class Synced(val timeLabel: String) : SyncState
    data class Syncing(val message: String) : SyncState
    data class Offline(val message: String) : SyncState
}
