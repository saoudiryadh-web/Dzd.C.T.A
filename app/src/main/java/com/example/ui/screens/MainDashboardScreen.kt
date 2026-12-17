package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MainTab
import com.example.data.model.SyncState
import com.example.ui.components.AddWorkerDialog
import com.example.ui.components.DzdWatermarkBackground
import com.example.ui.components.MainDrawerContent
import com.example.ui.components.MonthPickerDialog
import com.example.ui.theme.Charcoal600
import com.example.ui.theme.Charcoal700
import com.example.ui.theme.Charcoal800
import com.example.ui.theme.Charcoal900
import com.example.ui.theme.Charcoal950
import com.example.ui.theme.Emerald400
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeSync
import com.example.ui.theme.Red400
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.RoyalBlueGlow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FinanceUiState
import com.example.ui.viewmodel.FinanceViewModel
import com.example.utils.ExportUtils
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Composable
fun MainDashboardScreen(
    uiState: FinanceUiState,
    toastEvents: SharedFlow<String>,
    viewModel: FinanceViewModel
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var overflowExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(toastEvents) {
        toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle back button when drawer is open or on a secondary tab
    BackHandler(enabled = drawerState.isOpen || uiState.selectedTab != MainTab.CHARTS) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.selectTab(MainTab.CHARTS)
        }
    }

    if (uiState.isAddWorkerDialogOpen) {
        AddWorkerDialog(
            onConfirm = { name, role, salary -> viewModel.addWorker(name, role, salary) },
            onDismiss = { viewModel.setAddWorkerDialogOpen(false) }
        )
    }

    if (uiState.isMonthPickerOpen) {
        MonthPickerDialog(
            currentMonth = uiState.currentMonth,
            onSelectMonth = { ym -> viewModel.selectMonth(ym) },
            onDismiss = { viewModel.setMonthPickerOpen(false) }
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                MainDrawerContent(
                    currentMonth = uiState.currentMonth,
                    monthData = uiState.currentMonthData,
                    totals = uiState.currentTotals,
                    selectedTab = uiState.selectedTab,
                    onSelectTab = viewModel::selectTab,
                    onCarriedInChange = viewModel::updateCarriedIn,
                    onBaseIncomeChange = viewModel::updateBaseIncome,
                    onTransferNextMonth = viewModel::transferRemainingToNextMonth,
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 720.dp

                Scaffold(
                    containerColor = Charcoal950,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        DashboardTopHeader(
                            uiState = uiState,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onPrevMonth = viewModel::goToPreviousMonth,
                            onNextMonth = viewModel::goToNextMonth,
                            onOpenMonthPicker = { viewModel.setMonthPickerOpen(true) },
                            onSyncClick = viewModel::syncWithCloud,
                            overflowExpanded = overflowExpanded,
                            onToggleOverflow = { overflowExpanded = it },
                            onAddWorker = {
                                overflowExpanded = false
                                viewModel.setAddWorkerDialogOpen(true)
                            },
                            onPrintA4 = {
                                overflowExpanded = false
                                ExportUtils.printFinanceReportA4(
                                    context = context,
                                    monthKey = uiState.currentMonth,
                                    monthData = uiState.currentMonthData,
                                    totals = uiState.currentTotals,
                                    workers = uiState.workers
                                )
                            },
                            onExportCsv = {
                                overflowExpanded = false
                                ExportUtils.shareCsvFile(
                                    context = context,
                                    monthKey = uiState.currentMonth,
                                    totals = uiState.currentTotals
                                )
                            }
                        )
                    },
                    bottomBar = {
                        if (!isWide) {
                            NavigationBar(
                                containerColor = Charcoal900,
                                contentColor = TextPrimary,
                                modifier = Modifier.navigationBarsPadding()
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = uiState.selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab),
                                                contentDescription = tab.titleAr
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.titleAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = RoyalBlueGlow,
                                            indicatorColor = RoyalBlue600,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(Charcoal950)
                    ) {
                        DzdWatermarkBackground()

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (isWide) {
                                NavigationRail(
                                    containerColor = Charcoal900,
                                    contentColor = TextPrimary,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .navigationBarsPadding()
                                ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    MainTab.entries.forEach { tab ->
                                        val selected = uiState.selectedTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = tabIcon(tab),
                                                    contentDescription = tab.titleAr
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.titleAr,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = Color.White,
                                                selectedTextColor = RoyalBlueGlow,
                                                indicatorColor = RoyalBlue600,
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted
                                            )
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                when (uiState.selectedTab) {
                                    MainTab.CHARTS -> ChartsTab(
                                        currentMonth = uiState.currentMonth,
                                        months = uiState.months,
                                        totals = uiState.currentTotals,
                                        isWideScreen = isWide
                                    )
                                    MainTab.INCOME -> DailyIncomeTab(
                                        incomes = uiState.currentMonthData.dailyIncomes,
                                        totals = uiState.currentTotals,
                                        onAddIncome = viewModel::addDailyIncome,
                                        onDeleteIncome = viewModel::deleteDailyIncome
                                    )
                                    MainTab.SALARIES -> SalariesTab(
                                        currentMonth = uiState.currentMonth,
                                        workers = uiState.workers,
                                        monthData = uiState.currentMonthData,
                                        onUpdateWorkerFinance = viewModel::updateWorkerFinance,
                                        onOpenAddWorker = { viewModel.setAddWorkerDialogOpen(true) }
                                    )
                                    MainTab.TAXES -> TaxesTab(
                                        currentMonth = uiState.currentMonth,
                                        taxes = uiState.currentMonthData.taxes,
                                        onTaxesChange = viewModel::updateTaxes
                                    )
                                    MainTab.DAILY -> DailyExpensesTab(
                                        expenses = uiState.currentMonthData.dailyExpenses,
                                        onAddExpense = viewModel::addDailyExpense,
                                        onDeleteExpense = viewModel::deleteDailyExpense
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
private fun DashboardTopHeader(
    uiState: FinanceUiState,
    onOpenDrawer: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenMonthPicker: () -> Unit,
    onSyncClick: () -> Unit,
    overflowExpanded: Boolean,
    onToggleOverflow: (Boolean) -> Unit,
    onAddWorker: () -> Unit,
    onPrintA4: () -> Unit,
    onExportCsv: () -> Unit
) {
    Surface(
        color = Charcoal900,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Brand Logo + Title + Overflow Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_asset),
                        contentDescription = stringResource(id = R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "C.T.A.SAOUDI",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "الإدارة المالية والمحاسبية • بن مهيدي، الطارف (DZD)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier.testTag("sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = stringResource(id = R.string.sync_now),
                            tint = RoyalBlueGlow
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { onToggleOverflow(true) },
                            modifier = Modifier.testTag("more_actions_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "المزيد من الخيارات",
                                tint = TextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { onToggleOverflow(false) },
                            containerColor = Charcoal900
                        ) {
                            DropdownMenuItem(
                                text = { Text("مزامنة وتحديث العمال", color = TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Sync, contentDescription = null, tint = RoyalBlueGlow) },
                                onClick = {
                                    onToggleOverflow(false)
                                    onSyncClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("إضافة عامل", color = Emerald400) },
                                leadingIcon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Emerald400) },
                                onClick = onAddWorker
                            )
                            DropdownMenuItem(
                                text = { Text("طباعة الحصيلة (A4)", color = TextPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Print, contentDescription = null, tint = RoyalBlueGlow) },
                                onClick = onPrintA4
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير CSV", color = Emerald400) },
                                leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null, tint = Emerald400) },
                                onClick = onExportCsv
                            )
                        }
                    }
                }
            }

            // Clock + Gregorian/Hijri Date + Sync Status strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Charcoal950,
                border = BorderStroke(1.dp, Charcoal700),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.liveGregorianDate,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1
                        )
                        if (uiState.liveHijriDate.isNotBlank()) {
                            Text(
                                text = uiState.liveHijriDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoyalBlueGlow,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        SyncBadge(syncState = uiState.syncState)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = RoyalBlueGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = uiState.liveTime,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Drawer Button + Month Switcher Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onOpenDrawer,
                    shape = RoundedCornerShape(12.dp),
                    color = RoyalBlue600,
                    border = BorderStroke(1.dp, RoyalBlueGlow.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("main_menu_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Menu, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(id = R.string.main_menu),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                // Month stepper + Month picker dialog trigger
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Charcoal950,
                    border = BorderStroke(1.dp, Charcoal700),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(onClick = onPrevMonth) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(id = R.string.previous_month),
                                tint = TextSecondary
                            )
                        }
                        Surface(
                            onClick = onOpenMonthPicker,
                            color = Color.Transparent,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("month_picker_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "اختيار الشهر",
                                    tint = RoyalBlueGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiState.currentMonth,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                        IconButton(onClick = onNextMonth) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(id = R.string.next_month),
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = Charcoal800)
    }
}

@Composable
private fun SyncBadge(syncState: SyncState) {
    val (icon, color, text) = when (syncState) {
        is SyncState.Synced -> Triple(Icons.Rounded.CloudDone, Emerald400, "متصل ومحفوظ (${syncState.timeLabel})")
        is SyncState.Syncing -> Triple(Icons.Rounded.CloudSync, OrangeSync, syncState.message)
        is SyncState.Offline -> Triple(Icons.Rounded.CloudOff, Red400, syncState.message)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

private fun tabIcon(tab: MainTab) = when (tab) {
    MainTab.CHARTS -> Icons.Rounded.ShowChart
    MainTab.INCOME -> Icons.Rounded.Payments
    MainTab.SALARIES -> Icons.Rounded.Groups
    MainTab.TAXES -> Icons.Rounded.AccountBalance
    MainTab.DAILY -> Icons.Rounded.ReceiptLong
}
