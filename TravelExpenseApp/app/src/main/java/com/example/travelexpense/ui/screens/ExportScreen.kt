package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelexpense.R
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.utils.DateTimeHelper
import com.example.travelexpense.utils.ExcelGenerator
import com.example.travelexpense.utils.FileExporter
import kotlinx.coroutines.launch

/**
 * 导出页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    var selectedYearMonth by remember { mutableStateOf(DateTimeHelper.getCurrentYearMonth()) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var showProgressDialog by remember { mutableStateOf(false) }
    
    // 获取可用月份列表
    val availableMonths = remember {
        DateTimeHelper.getAllMonthsFromYear(2024) // 从2024年开始
    }
    
    // 获取选中月份的统计数据
    val monthExpenses by repository.getExpensesByMonth(selectedYearMonth).collectAsState(initial = emptyList())
    val monthTotal by produceState(initialValue = 0.0) {
        value = repository.getTotalAmountByMonth(selectedYearMonth)
    }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.export_title)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 月份选择
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.export_select_month),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 月份下拉选择
                    MonthDropdown(
                        selectedMonth = selectedYearMonth,
                        availableMonths = availableMonths,
                        onMonthSelected = { selectedYearMonth = it }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 统计信息
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "记录条数",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${monthExpenses.size} 条",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "合计金额",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "¥${String.format("%.2f", monthTotal)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            
            // 导出选项
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "导出选项",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Excel 导出
                    ExportOptionItem(
                        icon = Icons.Default.TableChart,
                        title = "生成 Excel 报销单",
                        description = "生成与河南乔坤报销模板格式一致的Excel文件",
                        onClick = {
                            if (monthExpenses.isNotEmpty()) {
                                scope.launch {
                                    exportExcel(context, selectedYearMonth, repository, snackbarHostState)
                                }
                            } else {
                                snackbarHostState.showSnackbar("该月份暂无记录")
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // 发票打包
                    ExportOptionItem(
                        icon = Icons.Default.FolderZip,
                        title = "打包发票文件",
                        description = "将当月所有发票、里程、截图打包成zip文件",
                        onClick = {
                            scope.launch {
                                exportAttachments(context, selectedYearMonth, repository, snackbarHostState)
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // 一键导出
                    ExportOptionItem(
                        icon = Icons.Default.FileDownload,
                        title = "一键导出",
                        description = "同时生成Excel和打包发票文件",
                        onClick = {
                            scope.launch {
                                exportAll(context, selectedYearMonth, repository, snackbarHostState)
                            }
                        }
                    )
                }
            }
            
            // 导出说明
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "导出说明",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = """
                            • Excel文件将保存到 Documents/Expense 目录
                            • 发票文件按「月份/日期_类型」子目录组织
                            • 图片文件命名：yyyy-MM-dd_HH-mm-ss_原名
                            • PDF文件保留原名
                            • 包含PDF发票的备注会追加"(含PDF发票)"
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
    
    // 进度对话框
    if (showProgressDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.export_progress)) },
            text = {
                Column {
                    LinearProgressIndicator(
                        progress = exportProgress,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${(exportProgress * 100).toInt()}%",
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            },
            confirmButton = {}
        )
    }
}

/**
 * 月份下拉选择器
 */
@Composable
private fun MonthDropdown(
    selectedMonth: String,
    availableMonths: List<String>,
    onMonthSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box {
        OutlinedTextField(
            value = DateTimeHelper.formatYearMonth(selectedMonth),
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            availableMonths.forEach { month ->
                DropdownMenuItem(
                    text = { Text(DateTimeHelper.formatYearMonth(month)) },
                    onClick = {
                        onMonthSelected(month)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 导出选项项
 */
@Composable
private fun ExportOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

// 导出函数
private suspend fun exportExcel(
    context: android.content.Context,
    yearMonth: String,
    repository: ExpenseRepository,
    snackbarHostState: SnackbarHostState
) {
    try {
        val expenses = repository.getExpensesByMonth(yearMonth).first()
        if (expenses.isEmpty()) {
            snackbarHostState.showSnackbar("该月份暂无记录")
            return
        }
        
        val excelFile = ExcelGenerator.generateExpenseExcel(context, yearMonth, expenses)
        snackbarHostState.showSnackbar("Excel导出成功: ${excelFile.name}")
    } catch (e: Exception) {
        snackbarHostState.showSnackbar("Excel导出失败: ${e.message}")
    }
}

private suspend fun exportAttachments(
    context: android.content.Context,
    yearMonth: String,
    repository: ExpenseRepository,
    snackbarHostState: SnackbarHostState
) {
    try {
        val zipFile = FileExporter.exportMonthAttachments(context, yearMonth, repository)
        snackbarHostState.showSnackbar("文件打包成功: ${zipFile.name}")
    } catch (e: Exception) {
        snackbarHostState.showSnackbar("文件打包失败: ${e.message}")
    }
}

private suspend fun exportAll(
    context: android.content.Context,
    yearMonth: String,
    repository: ExpenseRepository,
    snackbarHostState: SnackbarHostState
) {
    exportExcel(context, yearMonth, repository, snackbarHostState)
    exportAttachments(context, yearMonth, repository, snackbarHostState)
}