package com.example.travelexpense.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.travelexpense.R
import com.example.travelexpense.data.model.ExpenseType
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.utils.DateTimeHelper
import com.example.travelexpense.utils.FileHelper
import java.time.LocalDate

/**
 * 报销表单组件
 * 用于添加和编辑报销记录
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseForm(
    date: String,
    onDateChange: (String) -> Unit,
    type: ExpenseType,
    onTypeChange: (ExpenseType) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    startLocation: String,
    onStartLocationChange: (String) -> Unit,
    endLocation: String,
    onEndLocationChange: (String) -> Unit,
    transport: String,
    onTransportChange: (String) -> Unit,
    accommodationDays: String,
    onAccommodationDaysChange: (String) -> Unit,
    accommodationFee: String,
    onAccommodationFeeChange: (String) -> Unit,
    entertainmentFee: String,
    onEntertainmentFeeChange: (String) -> Unit,
    otherFee: String,
    onOtherFeeChange: (String) -> Unit,
    remark: String,
    onRemarkChange: (String) -> Unit,
    existingAttachments: List<AttachmentEntity> = emptyList(),
    onAttachmentsChange: (List<AttachmentEntity>) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    // 日期选择器
    val showDatePicker = remember { mutableStateOf(false) }
    if (showDatePicker.value) {
        DatePickerDialog(
            date = date,
            onDateSelected = {
                onDateChange(it)
                showDatePicker.value = false
            },
            onDismiss = { showDatePicker.value = false }
        )
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // 日期选择
        FormField(label = stringResource(R.string.form_date)) {
            OutlinedTextField(
                value = date,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker.value = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 类型选择
        FormField(label = stringResource(R.string.form_type)) {
            ExpenseTypeDropdown(
                selectedType = type,
                onTypeSelected = onTypeChange,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 金额
        FormField(label = stringResource(R.string.form_amount)) {
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Text("¥") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 条件字段：根据类型显示
        if (type.hasLocation) {
            // 出发地
            FormField(label = stringResource(R.string.form_start_location)) {
                OutlinedTextField(
                    value = startLocation,
                    onValueChange = onStartLocationChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // 目的地
            FormField(label = stringResource(R.string.form_end_location)) {
                OutlinedTextField(
                    value = endLocation,
                    onValueChange = onEndLocationChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        if (type.hasTransport) {
            // 交通工具
            FormField(label = stringResource(R.string.form_transport)) {
                OutlinedTextField(
                    value = transport,
                    onValueChange = onTransportChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        if (type.hasAccommodation) {
            // 住宿天数
            FormField(label = stringResource(R.string.form_accommodation_days)) {
                OutlinedTextField(
                    value = accommodationDays,
                    onValueChange = onAccommodationDaysChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            // 住宿费
            FormField(label = stringResource(R.string.form_accommodation_fee)) {
                OutlinedTextField(
                    value = accommodationFee,
                    onValueChange = onAccommodationFeeChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = { Text("¥") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        // 招待费
        FormField(label = stringResource(R.string.form_entertainment_fee)) {
            OutlinedTextField(
                value = entertainmentFee,
                onValueChange = onEntertainmentFeeChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Text("¥") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 其他费用
        FormField(label = stringResource(R.string.form_other_fee)) {
            OutlinedTextField(
                value = otherFee,
                onValueChange = onOtherFeeChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { Text("¥") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 备注
        FormField(label = stringResource(R.string.form_remark)) {
            OutlinedTextField(
                value = remark,
                onValueChange = onRemarkChange,
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // 附件上传区域
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.form_invoice),
            style = MaterialTheme.typography.formLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        // 发票文件
        AttachmentSection(
            title = stringResource(R.string.file_type_invoice),
            attachments = existingAttachments.filter { it.fileType == AttachmentType.INVOICE.value },
            onAddAttachments = { newAttachments ->
                onAttachmentsChange(existingAttachments + newAttachments)
            },
            onRemoveAttachment = { attachment ->
                onAttachmentsChange(existingAttachments - attachment)
            },
            acceptPdf = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 里程照片
        AttachmentSection(
            title = stringResource(R.string.file_type_mileage),
            attachments = existingAttachments.filter { it.fileType == AttachmentType.MILEAGE.value },
            onAddAttachments = { newAttachments ->
                onAttachmentsChange(existingAttachments + newAttachments)
            },
            onRemoveAttachment = { attachment ->
                onAttachmentsChange(existingAttachments - attachment)
            },
            acceptPdf = false
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 其他截图
        AttachmentSection(
            title = stringResource(R.string.file_type_screenshot),
            attachments = existingAttachments.filter { it.fileType == AttachmentType.SCREENSHOT.value },
            onAddAttachments = { newAttachments ->
                onAttachmentsChange(existingAttachments + newAttachments)
            },
            onRemoveAttachment = { attachment ->
                onAttachmentsChange(existingAttachments - attachment)
            },
            acceptPdf = false
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 操作按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
            
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.btn_save))
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * 表单字段包装器
 */
@Composable
private fun FormField(
    label: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.formLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        content()
    }
}

/**
 * 报销类型下拉选择器
 */
@Composable
private fun ExpenseTypeDropdown(
    selectedType: ExpenseType,
    onTypeSelected: (ExpenseType) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box(modifier = modifier) {
        OutlinedTextField(
            value = stringResource(selectedType.labelResId),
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
            ExpenseType.getAllTypes().forEach { type ->
                DropdownMenuItem(
                    text = { Text(stringResource(type.labelResId)) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 附件上传区域
 */
@Composable
private fun AttachmentSection(
    title: String,
    attachments: List<AttachmentEntity>,
    onAddAttachments: (List<AttachmentEntity>) -> Unit,
    onRemoveAttachment: (AttachmentEntity) -> Unit,
    acceptPdf: Boolean
) {
    val context = LocalContext.current
    
    // 文件选择器
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris ->
            val newAttachments = uris.mapNotNull { uri ->
                FileHelper.copyFileToAppStorage(context, uri)?.let { fileInfo ->
                    AttachmentEntity(
                        expenseId = 0, // 临时ID，保存时更新
                        fileType = when (title) {
                            context.getString(R.string.file_type_invoice) -> AttachmentType.INVOICE.value
                            context.getString(R.string.file_type_mileage) -> AttachmentType.MILEAGE.value
                            else -> AttachmentType.SCREENSHOT.value
                        },
                        filePath = fileInfo.first,
                        originalName = fileInfo.second,
                        fileSize = File(fileInfo.first).length(),
                        isPdf = fileInfo.second.endsWith(".pdf", ignoreCase = true)
                    )
                }
            }
            onAddAttachments(newAttachments)
        }
    )
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$title (${attachments.size})",
                style = MaterialTheme.typography.bodyMedium
            )
            
            TextButton(
                onClick = {
                    val mimeTypes = if (acceptPdf) {
                        arrayOf("image/*", "application/pdf")
                    } else {
                        arrayOf("image/*")
                    }
                    filePicker.launch(mimeTypes)
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.btn_add))
            }
        }
        
        if (attachments.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(attachments.size) { index ->
                    AttachmentItem(
                        attachment = attachments[index],
                        onRemove = { onRemoveAttachment(attachments[index]) }
                    )
                }
            }
        }
    }
}

/**
 * 附件项
 */
@Composable
private fun AttachmentItem(
    attachment: AttachmentEntity,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (attachment.isPdf) {
            // PDF 文件显示红色图标
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PdfIcon),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        } else {
            // 图片文件
            AsyncImage(
                model = attachment.filePath,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // 删除按钮
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        
        // PDF 标识
        if (attachment.isPdf) {
            Text(
                text = stringResource(R.string.file_type_pdf),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .fillMaxWidth()
                    .padding(2.dp)
            )
        }
    }
}

/**
 * 日期选择对话框
 */
@Composable
private fun DatePickerDialog(
    date: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val localDate = DateTimeHelper.parseDate(date) ?: LocalDate.now()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.form_date)) },
        text = {
            DatePicker(
                state = rememberDatePickerState(
                    initialSelectedDateMillis = DateTimeHelper.toMillis(localDate)
                )
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    // 这里需要实现日期选择逻辑
                    onDateSelected(date)
                }
            ) {
                Text(stringResource(R.string.dialog_confirm))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}