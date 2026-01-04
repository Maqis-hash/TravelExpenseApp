package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.data.model.ExpenseType
import com.example.travelexpense.ui.components.ExpenseForm
import kotlinx.coroutines.launch

/**
 * 编辑报销记录页面
 */
@Composable
fun EditExpenseScreen(
    navController: NavController,
    repository: ExpenseRepository,
    expenseId: Long
) {
    // 加载现有记录
    var expense by remember { mutableStateOf<com.example.travelexpense.data.database.entity.ExpenseEntity?>(null) }
    var attachments by remember { mutableStateOf<List<AttachmentEntity>>(emptyList()) }
    
    LaunchedEffect(expenseId) {
        expense = repository.getExpenseById(expenseId)
        attachments = repository.getAttachmentsByExpenseId(expenseId).collectInitial()
    }
    
    // 表单状态
    var date by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ExpenseType.TAXI) }
    var amount by remember { mutableStateOf("") }
    var startLocation by remember { mutableStateOf("") }
    var endLocation by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("") }
    var accommodationDays by remember { mutableStateOf("") }
    var accommodationFee by remember { mutableStateOf("") }
    var entertainmentFee by remember { mutableStateOf("") }
    var otherFee by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }
    
    // 当expense加载完成后初始化表单
    LaunchedEffect(expense) {
        expense?.let {
            date = it.date
            type = it.getExpenseType() ?: ExpenseType.TAXI
            amount = it.amount.toString()
            startLocation = it.startLocation ?: ""
            endLocation = it.endLocation ?: ""
            transport = it.transport ?: ""
            accommodationDays = it.accommodationDays?.toString() ?: ""
            accommodationFee = it.accommodationFee?.toString() ?: ""
            entertainmentFee = it.entertainmentFee?.toString() ?: ""
            otherFee = it.otherFee?.toString() ?: ""
            remark = it.remark ?: ""
        }
    }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编辑记录") },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (expense != null) {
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
                        scope.launch {
                            try {
                                // 验证输入
                                if (amount.isBlank()) {
                                    snackbarHostState.showSnackbar("请输入金额")
                                    return@launch
                                }
                                
                                val amountValue = amount.toDoubleOrNull()
                                if (amountValue == null || amountValue <= 0) {
                                    snackbarHostState.showSnackbar("请输入有效金额")
                                    return@launch
                                }
                                
                                // 更新报销记录
                                val updatedExpense = expense!!.copy(
                                    date = date,
                                    type = type.name,
                                    amount = amountValue,
                                    startLocation = startLocation.ifEmpty { null },
                                    endLocation = endLocation.ifEmpty { null },
                                    transport = transport.ifEmpty { null },
                                    accommodationDays = accommodationDays.toIntOrNull(),
                                    accommodationFee = accommodationFee.toDoubleOrNull(),
                                    entertainmentFee = entertainmentFee.toDoubleOrNull(),
                                    otherFee = otherFee.toDoubleOrNull(),
                                    remark = remark.ifEmpty { null },
                                    updatedAt = System.currentTimeMillis()
                                )
                                
                                repository.updateExpense(updatedExpense)
                                
                                // 删除旧附件，保存新附件
                                repository.deleteAttachmentsByExpenseId(expenseId)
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
                                
                                snackbarHostState.showSnackbar("更新成功")
                                navController.popBackStack()
                                
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("更新失败: ${e.message}")
                            }
                        }
                    },
                    onCancel = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    
    // 删除确认对话框
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这条记录吗？此操作不可撤销。") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                expense?.let { repository.deleteExpense(it) }
                                snackbarHostState.showSnackbar("删除成功")
                                navController.popBackStack()
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("删除失败: ${e.message}")
                            }
                        }
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}