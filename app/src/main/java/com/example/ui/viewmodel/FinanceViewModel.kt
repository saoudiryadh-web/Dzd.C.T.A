package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DailyIncomeType
import com.example.data.model.MainTab
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.SharedSettings
import com.example.data.model.SyncState
import com.example.data.model.TaxesData
import com.example.data.model.Worker
import com.example.data.model.computeMonthTotals
import com.example.data.repository.FinanceRepository
import com.example.utils.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Date

data class FinanceUiState(
    val showSplash: Boolean = true,
    val selectedTab: MainTab = MainTab.CHARTS,
    val currentMonth: String = FormatUtils.getCurrentMonthStr(),
    val workers: List<Worker> = emptyList(),
    val months: Map<String, MonthFinance> = emptyMap(),
    val settings: SharedSettings = SharedSettings(),
    val currentMonthData: MonthFinance = MonthFinance(FormatUtils.getCurrentMonthStr()),
    val currentTotals: MonthTotals = computeMonthTotals(MonthFinance(FormatUtils.getCurrentMonthStr())),
    val syncState: SyncState = SyncState.Offline("جاهز"),
    val liveTime: String = FormatUtils.getTimeString(),
    val liveGregorianDate: String = FormatUtils.getGregorianDateAr(),
    val liveHijriDate: String = FormatUtils.getHijriDateAr(),
    val isAddWorkerDialogOpen: Boolean = false,
    val isMonthPickerOpen: Boolean = false
)

class FinanceViewModel(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var saveDebounceJob: Job? = null
    private var hasUnsavedChanges = false

    init {
        startClockTicker()
        observeRepository()
        viewModelScope.launch {
            repository.ensureInitialized()
            pullFromCloud(silent = true)
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = Date()
                _uiState.update { state ->
                    state.copy(
                        liveTime = FormatUtils.getTimeString(now),
                        liveGregorianDate = FormatUtils.getGregorianDateAr(now),
                        liveHijriDate = FormatUtils.getHijriDateAr(now)
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun observeRepository() {
        viewModelScope.launch {
            repository.domainStateFlow.collect { domain ->
                val curMonthData = domain.months[domain.currentMonth]
                    ?: MonthFinance(monthKey = domain.currentMonth)
                val totals = computeMonthTotals(curMonthData)
                _uiState.update { state ->
                    state.copy(
                        currentMonth = domain.currentMonth,
                        workers = domain.workers,
                        months = domain.months,
                        settings = domain.settings,
                        currentMonthData = curMonthData,
                        currentTotals = totals
                    )
                }
            }
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setAddWorkerDialogOpen(open: Boolean) {
        _uiState.update { it.copy(isAddWorkerDialogOpen = open) }
    }

    fun setMonthPickerOpen(open: Boolean) {
        _uiState.update { it.copy(isMonthPickerOpen = open) }
    }

    fun selectMonth(monthKey: String) {
        viewModelScope.launch {
            repository.setCurrentMonth(monthKey)
        }
    }

    fun goToPreviousMonth() {
        val prev = FormatUtils.getPrevMonthStr(_uiState.value.currentMonth)
        selectMonth(prev)
    }

    fun goToNextMonth() {
        val next = FormatUtils.getNextMonthStr(_uiState.value.currentMonth)
        selectMonth(next)
    }

    fun updateCarriedIn(amount: Double) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateCarriedIn(month, amount)
            scheduleCloudPush()
        }
    }

    fun updateBaseIncome(amount: Double) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateBaseIncome(month, amount)
            scheduleCloudPush()
        }
    }

    fun updateTaxes(taxes: TaxesData) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateTaxes(month, taxes)
            scheduleCloudPush()
        }
    }

    fun updateWorkerFinance(workerId: String, salary: Double, advance: Double) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateWorkerFinance(month, workerId, salary, advance)
            scheduleCloudPush()
        }
    }

    fun addWorker(name: String, role: String, salary: Double) {
        val cleanName = name.trim()
        val cleanRole = role.trim()
        if (cleanName.isBlank() || cleanRole.isBlank()) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addWorker(cleanName, cleanRole, salary, month)
            _uiState.update { it.copy(isAddWorkerDialogOpen = false) }
            pushNow(silent = false)
            _toastEvents.tryEmit("تمت إضافة العامل ($cleanName) ومزامنته")
        }
    }

    fun addDailyIncome(date: String, type: DailyIncomeType, note: String, amount: Double) {
        if (amount <= 0.0) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addDailyIncome(month, date, type, note.trim(), amount)
            scheduleCloudPush()
            _toastEvents.tryEmit("تمت إضافة المدخول اليومي بنجاح")
        }
    }

    fun deleteDailyIncome(id: String) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.deleteDailyIncome(month, id)
            scheduleCloudPush()
            _toastEvents.tryEmit("تم حذف المدخول اليومي")
        }
    }

    fun addDailyExpense(date: String, label: String, amount: Double) {
        val cleanLabel = label.trim()
        if (cleanLabel.isBlank() || amount <= 0.0) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addDailyExpense(month, date, cleanLabel, amount)
            scheduleCloudPush()
            _toastEvents.tryEmit("تمت إضافة المصروف اليومي بنجاح")
        }
    }

    fun deleteDailyExpense(id: String) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.deleteDailyExpense(month, id)
            scheduleCloudPush()
            _toastEvents.tryEmit("تم حذف المصروف اليومي")
        }
    }

    fun transferRemainingToNextMonth() {
        val state = _uiState.value
        val remaining = state.currentTotals.netRemaining.coerceAtLeast(0.0)
        viewModelScope.launch {
            val nextYm = repository.transferRemainingToNextMonth(state.currentMonth, remaining)
            pushNow(silent = true)
            _toastEvents.tryEmit("تم ترحيل ${FormatUtils.formatDZD(remaining)} إلى الشهر $nextYm")
        }
    }

    fun syncWithCloud() {
        viewModelScope.launch {
            if (hasUnsavedChanges) {
                pushNow(silent = true)
            }
            pullFromCloud(silent = false)
        }
    }

    private fun scheduleCloudPush() {
        hasUnsavedChanges = true
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري الحفظ...")) }
        saveDebounceJob?.cancel()
        saveDebounceJob = viewModelScope.launch {
            delay(900L)
            pushNow(silent = true)
        }
    }

    private suspend fun pushNow(silent: Boolean) {
        saveDebounceJob?.cancel()
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري الحفظ...")) }
        val result = repository.pushAllToCloud()
        if (result.isSuccess && result.getOrDefault(false)) {
            hasUnsavedChanges = false
            _uiState.update { it.copy(syncState = SyncState.Synced(FormatUtils.getShortTimeString())) }
            if (!silent) _toastEvents.tryEmit("تم حفظ جميع البيانات في Google Sheets")
        } else {
            _uiState.update { it.copy(syncState = SyncState.Offline("محفوظ محلياً")) }
            if (!silent) _toastEvents.tryEmit("تعذر الوصول للسحابة؛ تم الحفظ محلياً")
        }
    }

    private suspend fun pullFromCloud(silent: Boolean) {
        if (hasUnsavedChanges) return
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري التحديث...")) }
        val result = repository.pullAndMergeFromCloud()
        if (result.isSuccess) {
            _uiState.update { it.copy(syncState = SyncState.Synced(FormatUtils.getShortTimeString())) }
            if (!silent) _toastEvents.tryEmit("تم تحديث البيانات من Google Sheets")
        } else {
            _uiState.update { it.copy(syncState = SyncState.Offline("محفوظ محلياً")) }
            if (!silent) _toastEvents.tryEmit("تعذر الاتصال بالسحابة؛ يتم العمل بالنسخة المحلية")
        }
    }

    class Factory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinanceViewModel(repository) as T
        }
    }
}
