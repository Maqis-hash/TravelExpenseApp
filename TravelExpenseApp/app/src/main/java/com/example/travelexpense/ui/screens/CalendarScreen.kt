package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelexpense.R
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.data.database.entity.ExpenseEntity
import com.example.travelexpense.ui.navigation.Screen
import com.example.travelexpense.utils.DateTimeHelper
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

/**
 * 日历视图页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var showDateDetails by remember { mutableStateOf(false) }
    
    // 获取当前月份的日期列表
    val daysInMonth = remember(currentYearMonth) {
        val firstDay = currentYearMonth.atDay(1)
        val lastDay = currentYearMonth.atEndOfMonth()
        val days = mutableListOf<LocalDate>()
        var current = firstDay
        while (!current.isAfter(lastDay)) {
            days.add(current)
            current = current.plusDays(1)
        }
        days
    }
    
    // 获取有记录的日期
    val yearMonthStr = currentYearMonth.toString()
    val datesWithRecords by repository.getDistinctDatesByMonth(yearMonthStr).collectAsState(initial = emptyList())
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.calendar_title)) },
                actions = {
                    IconButton(onClick = {
                        currentYearMonth = currentYearMonth.minusMonths(1)
                    }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    }
                    Text(
                        text = "${currentYearMonth.year}年${currentYearMonth.monthValue}月",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    IconButton(onClick = {
                        currentYearMonth = currentYearMonth.plusMonths(1)
                    }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 星期标题行
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("日", "一", "二", "三", "四", "五", "六").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            
            // 日期网格
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(daysInMonth) { date ->
                    val dateStr = DateTimeHelper.formatDate(date)
                    val hasRecords = datesWithRecords.contains(dateStr)
                    val isToday = date == LocalDate.now()
                    val isWeekend = DateTimeHelper.isWeekend(date)
                    
                    CalendarDayItem(
                        date = date,
                        hasRecords = hasRecords,
                        isToday = isToday,
                        isWeekend = isWeekend,
                        onClick = {
                            selectedDate = date
                            showDateDetails = true
                        }
                    )
                }
            }
        }
    }
    
    // 日期详情底部弹窗
    if (showDateDetails && selectedDate != null) {
        DateDetailsBottomSheet(
            date = selectedDate!!,
            repository = repository,
            onDismiss = { showDateDetails = false },
            navController = navController
        )
    }
}

/**
 * 日历日期项
 */
@Composable
private fun CalendarDayItem(
    date: LocalDate,
    hasRecords: Boolean,
    isToday: Boolean,
    isWeekend: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = when {
                        isToday -> MaterialTheme.colorScheme.primary
                        else -> Color.Transparent
                    },
                    shape = androidx.compose.foundation.shape.CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        isToday -> MaterialTheme.colorScheme.onPrimary
                        isWeekend -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                
                if (hasRecords) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                    )
                }
            }
        }
    }
}

/**
 * 日期详情底部弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDetailsBottomSheet(
    date: LocalDate,
    repository: ExpenseRepository,
    onDismiss: () -> Unit,
    navController: NavController
) {
    val dateStr = DateTimeHelper.formatDate(date)
    val expenses by repository.getExpensesByDate(dateStr).collectAsState(initial = emptyList())
    val totalAmount by produceState(initialValue = 0.0) {
        value = repository.getTotalAmountByDate(dateStr)
    }
    
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(0.7f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 标题
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = DateTimeHelper.getWeekdayName(date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                Text(
                    text = "¥${String.format("%.2f", totalAmount)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (expenses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "该日期暂无记录",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(expenses) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onClick = {
                                scope.launch {
                                    sheetState.hide()
                                    onDismiss()
                                    navController.navigate(Screen.EditExpense.createRoute(expense.id))
                                }
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 添加记录按钮
            Button(
                onClick = {
                    scope.launch {
                        sheetState.hide()
                        onDismiss()
                        navController.navigate(Screen.AddExpense.route)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("添加记录")
            }
        }
    }
}

/**
 * 报销记录项（简化版）
 */
@Composable
private fun ExpenseItem(
    expense: ExpenseEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(expense.getExpenseType()?.labelResId ?: R.string.type_other),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                if (expense.startLocation != null || expense.endLocation != null) {
                    Text(
                        text = "${expense.startLocation ?: ""} → ${expense.endLocation ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            Text(
                text = "¥${String.format("%.2f", expense.calculateTotal())}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}