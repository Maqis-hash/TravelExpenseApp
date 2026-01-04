package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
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
import coil.compose.AsyncImage
import com.example.travelexpense.R
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.utils.FileHelper
import kotlinx.coroutines.launch

/**
 * 发票照片页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    var selectedAttachments by remember { mutableStateOf<Set<AttachmentEntity>>(emptySet()) }
    var showExportDialog by remember { mutableStateOf(false) }
    
    // 获取所有附件
    val allAttachments by repository.getAllAttachments().collectAsState(initial = emptyList())
    
    // 按日期和类型分组
    val groupedAttachments = remember(allAttachments) {
        allAttachments.groupBy { attachment ->
            val date = attachment.createdAt.let { timestamp ->
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(java.util.Date(timestamp))
            }
            val type = when (attachment.fileType) {
                AttachmentType.INVOICE.value -> "发票"
                AttachmentType.MILEAGE.value -> "里程"
                AttachmentType.SCREENSHOT.value -> "截图"
                else -> "其他"
            }
            "$date - $type"
        }.toSortedMap(reverseOrder())
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.documents_title)) },
                actions = {
                    if (selectedAttachments.isNotEmpty()) {
                        IconButton(onClick = { showExportDialog = true }) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                        }
                        IconButton(onClick = { selectedAttachments = emptySet() }) {
                            Icon(Icons.Default.ClearAll, contentDescription = null)
                        }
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
            if (groupedAttachments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "暂无发票照片",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    groupedAttachments.forEach { (groupName, attachments) ->
                        item {
                            Column {
                                // 分组标题
                                Text(
                                    text = groupName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                
                                // 附件网格
                                LazyVerticalStaggeredGrid(
                                    columns = StaggeredGridCells.Fixed(3),
                                    verticalItemSpacing = 8.dp,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(attachments) { attachment ->
                                        AttachmentItem(
                                            attachment = attachment,
                                            isSelected = selectedAttachments.contains(attachment),
                                            onClick = {
                                                selectedAttachments = if (selectedAttachments.contains(attachment)) {
                                                    selectedAttachments - attachment
                                                } else {
                                                    selectedAttachments + attachment
                                                }
                                            },
                                            onLongClick = {
                                                selectedAttachments = selectedAttachments + attachment
                                            }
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
    
    // 导出对话框
    if (showExportDialog) {
        ExportDialog(
            attachments = selectedAttachments.toList(),
            onDismiss = { showExportDialog = false },
            onExportComplete = { success ->
                showExportDialog = false
                selectedAttachments = emptySet()
                // 显示导出结果
            }
        )
    }
}

/**
 * 附件项
 */
@Composable
private fun AttachmentItem(
    attachment: AttachmentEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    if (attachment.isPdf) {
                        // PDF 显示红色图标
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Red),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else {
                        AsyncImage(
                            model = attachment.filePath,
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    // 选择指示器
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        )
                    }
                    
                    // PDF 标识
                    if (attachment.isPdf) {
                        Text(
                            text = "PDF",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .fillMaxWidth()
                                .padding(2.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
                
                // 文件信息
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = attachment.originalName,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = FileHelper.formatFileSize(attachment.fileSize),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

/**
 * 导出对话框
 */
@Composable
private fun ExportDialog(
    attachments: List<AttachmentEntity>,
    onDismiss: () -> Unit,
    onExportComplete: (Boolean) -> Unit
) {
    var isExporting by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        title = { Text("导出选中文件") },
        text = {
            Column {
                Text("将导出 ${attachments.size} 个文件到 Documents/Expense 目录")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "文件命名规则：yyyy-MM-dd_HH-mm-ss_原名",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isExporting = true
                    // 实际导出逻辑
                    onExportComplete(true)
                },
                enabled = !isExporting
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("导出")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = { if (!isExporting) onDismiss() },
                enabled = !isExporting
            ) {
                Text("取消")
            }
        }
    )
}