package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.data.model.ExpenseType
import com.example.travelexpense.ui.components.ExpenseForm
import com.example.travelexpense.utils.DateTimeHelper
import kotlinx.coroutines.launch

/**
 * 添加报销记录页面
 */
@Composable
fun AddExpenseScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    // 表单状态
    var date by remember { mutableStateOf(DateTimeHelper.getCurrentDate()) }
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
    var attachments by remember { mutableStateOf<List<AttachmentEntity>>(emptyList()) }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                            
                            // 创建报销记录
                            val expenseId = repository.createExpense(
                                date = date,
                                type = type,
                                amount = amountValue,
                                startLocation = startLocation.ifEmpty { null },
                                endLocation = endLocation.ifEmpty { null },
                                transport = transport.ifEmpty { null },
                                accommodationDays = accommodationDays.toIntOrNull(),
                                accommodationFee = accommodationFee.toDoubleOrNull(),
                                entertainmentFee = entertainmentFee.toDoubleOrNull(),
                                otherFee = otherFee.toDoubleOrNull(),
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
                            
                            snackbarHostState.showSnackbar("保存成功")
                            navController.popBackStack()
                            
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("保存失败: ${e.message}")
                        }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}