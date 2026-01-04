package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.data.model.ExpenseType
import com.example.travelexpense.ui.components.ExpenseForm
import com.example.travelexpense.ui.navigation.Screen
import com.example.travelexpense.utils.DateTimeHelper
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * 今日记账页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    // 状态管理
    val todayExpenses by repository.getTodayExpenses().collectAsState(initial = emptyList())
    val todayTotal by produceState(initialValue = 0.0) {
        value = repository.getTodayTotalAmount()
    }
    
    var showAddDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.today_title)) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 今日合计
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.today_total, todayTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${todayExpenses.size} 条记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            
            // 记录列表
            if (todayExpenses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.today_no_records),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(todayExpenses) { expense ->
                        ExpenseItem(
                            expense = expense,
                            onClick = {
                                editingExpense = expense
                                showAddDialog = true
                            },
                            onDelete = {
                                scope.launch {
                                    repository.deleteExpense(expense)
                                    snackbarHostState.showSnackbar("已删除")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    
    // 添加/编辑对话框
    if (showAddDialog) {
        AddExpenseDialog(
            expense = editingExpense,
            repository = repository,
            onDismiss = {
                showAddDialog = false
                editingExpense = null
            },
            onSaved = {
                showAddDialog = false
                editingExpense = null
                scope.launch {
                    snackbarHostState.showSnackbar("保存成功")
                }
            }
        )
    }
}

/**
 * 报销记录项
 */
@Composable
private fun ExpenseItem(
    expense: ExpenseEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(expense.getExpenseType()?.labelResId ?: R.string.type_other),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (expense.startLocation != null || expense.endLocation != null) {
                        Text(
                            text = "${expense.startLocation ?: ""} → ${expense.endLocation ?: ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    if (expense.remark != null) {
                        Text(
                            text = expense.remark,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "¥${String.format("%.2f", expense.calculateTotal())}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = expense.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            
            // 附件指示器
            if (expense.getAttachmentCount() > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (expense.hasInvoice()) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (expense.hasMileage()) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (expense.hasScreenshot()) {
                        Icon(
                            imageVector = Icons.Default.Screenshot,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

/**
 * 添加/编辑报销对话框
 */
@Composable
private fun AddExpenseDialog(
    expense: ExpenseEntity?,
    repository: ExpenseRepository,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    // 表单状态
    var date by remember { mutableStateOf(expense?.date ?: DateTimeHelper.getCurrentDate()) }
    var type by remember { mutableStateOf(expense?.getExpenseType() ?: ExpenseType.TAXI) }
    var amount by remember { mutableStateOf(expense?.amount?.toString() ?: "") }
    var startLocation by remember { mutableStateOf(expense?.startLocation ?: "") }
    var endLocation by remember { mutableStateOf(expense?.endLocation ?: "") }
    var transport by remember { mutableStateOf(expense?.transport ?: "") }
    var accommodationDays by remember { mutableStateOf(expense?.accommodationDays?.toString() ?: "") }
    var accommodationFee by remember { mutableStateOf(expense?.accommodationFee?.toString() ?: "") }
    var entertainmentFee by remember { mutableStateOf(expense?.entertainmentFee?.toString() ?: "") }
    var otherFee by remember { mutableStateOf(expense?.otherFee?.toString() ?: "") }
    var remark by remember { mutableStateOf(expense?.remark ?: "") }
    var attachments by remember { mutableStateOf<List<AttachmentEntity>>(emptyList()) }
    
    // 如果是编辑模式，加载现有附件
    LaunchedEffect(expense) {
        expense?.let {
            attachments = repository.getAttachmentsByExpenseId(it.id).collectInitial()
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (expense == null) stringResource(R.string.today_add_record) 
                       else stringResource(R.string.btn_edit)
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                ExpenseForm(
                    date = date,
                    onDateChange = { date = it },
                    type = type,
                    onTypeChange = { type = it },
                    amount = amount,
                    onAmountChange = { amount = it },
                    startLocation = startLocation,
                    onStartLocationChange = { startLocation = it },
                    endLocation = endLocation,
                    onEndLocationChange = { endLocation = it },
                    transport = transport,
                    onTransportChange = { transport = it },
                    accommodationDays = accommodationDays,
                    onAccommodationDaysChange = { accommodationDays = it },
                    accommodationFee = accommodationFee,
                    onAccommodationFeeChange = { accommodationFee = it },
                    entertainmentFee = entertainmentFee,
                    onEntertainmentFeeChange = { entertainmentFee = it },
                    otherFee = otherFee,
                    onOtherFeeChange = { otherFee = it },
                    remark = remark,
                    onRemarkChange = { remark = it },
                    existingAttachments = attachments,
                    onAttachmentsChange = { attachments = it },
                    onSave = {
                        // 保存逻辑
                        val scope = rememberCoroutineScope()
                        scope.launch {
                            try {
                                val totalAmount = amount.toDoubleOrNull() ?: 0.0
                                val accomDays = accommodationDays.toIntOrNull()
                                val accomFee = accommodationFee.toDoubleOrNull()
                                val entFee = entertainmentFee.toDoubleOrNull()
                                val othFee = otherFee.toDoubleOrNull()
                                
                                if (expense == null) {
                                    // 新增记录
                                    val expenseId = repository.createExpense(
                                        date = date,
                                        type = type,
                                        amount = totalAmount,
                                        startLocation = startLocation.ifEmpty { null },
                                        endLocation = endLocation.ifEmpty { null },
                                        transport = transport.ifEmpty { null },
                                        accommodationDays = accomDays,
                                        accommodationFee = accomFee,
                                        entertainmentFee = entFee,
                                        otherFee = othFee,
                                        remark = remark.ifEmpty { null }
                                    )
                                    
                                    // 保存附件
                                    attachments.forEach { attachment ->
                                        repository.createAttachment(
                                            expenseId = expenseId,
                                            fileType = AttachmentType.fromValue(attachment.fileType),
                                            filePath = attachment.filePath,
                                            originalName = attachment.originalName,
                                            fileSize = attachment.fileSize,
                                            isPdf = attachment.isPdf
                                        )
                                    }
                                } else {
                                    // 更新记录
                                    val updatedExpense = expense.copy(
                                        date = date,
                                        type = type.name,
                                        amount = totalAmount,
                                        startLocation = startLocation.ifEmpty { null },
                                        endLocation = endLocation.ifEmpty { null },
                                        transport = transport.ifEmpty { null },
                                        accommodationDays = accomDays,
                                        accommodationFee = accomFee,
                                        entertainmentFee = entFee,
                                        otherFee = othFee,
                                        remark = remark.ifEmpty { null },
                                        updatedAt = System.currentTimeMillis()
                                    )
                                    repository.updateExpense(updatedExpense)
                                    
                                    // 删除旧附件，保存新附件
                                    repository.deleteAttachmentsByExpenseId(expense.id)
                                    attachments.forEach { attachment ->
                                        repository.createAttachment(
                                            expenseId = expense.id,
                                            fileType = AttachmentType.fromValue(attachment.fileType),
                                            filePath = attachment.filePath,
                                            originalName = attachment.originalName,
                                            fileSize = attachment.fileSize,
                                            isPdf = attachment.isPdf
                                        )
                                    }
                                }
                                
                                onSaved()
                            } catch (e: Exception) {
                                // 错误处理
                            }
                        }
                    },
                    onCancel = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

// 扩展函数：获取附件数量
private fun ExpenseEntity.getAttachmentCount(): Int {
    return (if (hasInvoice()) 1 else 0) + 
           (if (hasMileage()) 1 else 0) + 
           (if (hasScreenshot()) 1 else 0)
}

private fun ExpenseEntity.hasInvoice(): Boolean = false // 实际实现需要从数据库查询
private fun ExpenseEntity.hasMileage(): Boolean = false
private fun ExpenseEntity.hasScreenshot(): Boolean = false

// 扩展函数：收集初始值
private suspend fun <T> Flow<T>.collectInitial(): T {
    return this.first()
}