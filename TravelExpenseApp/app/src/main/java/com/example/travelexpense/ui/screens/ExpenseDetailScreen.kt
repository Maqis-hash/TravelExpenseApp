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
import coil.compose.AsyncImage
import com.example.travelexpense.R
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.ui.navigation.Screen
import kotlinx.coroutines.launch

/**
 * 报销记录详情页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    navController: NavController,
    repository: ExpenseRepository,
    expenseId: Long
) {
    var expenseWithAttachments by remember { mutableStateOf<Pair<com.example.travelexpense.data.database.entity.ExpenseEntity, List<AttachmentEntity>>?>(null) }
    
    LaunchedEffect(expenseId) {
        expenseWithAttachments = repository.getExpenseWithAttachments(expenseId)
    }
    
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("记录详情") },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(Screen.EditExpense.createRoute(expenseId))
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        expenseWithAttachments?.let { (expense, attachments) ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // 基本信息卡片
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(expense.getExpenseType()?.labelResId ?: R.string.type_other),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = expense.date,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "¥${String.format("%.2f", expense.calculateTotal())}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        // 显示条件字段
                        if (expense.startLocation != null || expense.endLocation != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${expense.startLocation ?: ""} → ${expense.endLocation ?: ""}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        
                        if (expense.transport != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "交通工具: ${expense.transport}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        
                        if (expense.remark != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = expense.remark,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
                
                // 费用详情
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "费用详情",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // 主金额
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("金额")
                            Text("¥${String.format("%.2f", expense.amount)}")
                        }
                        
                        // 住宿费
                        expense.accommodationFee?.let { fee ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("住宿费")
                                Text("¥${String.format("%.2f", fee)}")
                            }
                        }
                        
                        // 招待费
                        expense.entertainmentFee?.let { fee ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("招待费")
                                Text("¥${String.format("%.2f", fee)}")
                            }
                        }
                        
                        // 其他费用
                        expense.otherFee?.let { fee ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("其他费用")
                                Text("¥${String.format("%.2f", fee)}")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "合计",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "¥${String.format("%.2f", expense.calculateTotal())}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                // 附件
                if (attachments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "附件 (${attachments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // 按类型分组
                            val groupedAttachments = attachments.groupBy { it.fileType }
                            
                            groupedAttachments.forEach { (type, files) ->
                                val typeName = when (type) {
                                    AttachmentType.INVOICE.value -> "发票文件"
                                    AttachmentType.MILEAGE.value -> "里程照片"
                                    AttachmentType.SCREENSHOT.value -> "其他截图"
                                    else -> "其他文件"
                                }
                                
                                Text(
                                    text = "$typeName (${files.size})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                
                                files.forEach { attachment ->
                                    AttachmentItem(attachment = attachment)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
        } ?: run {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

/**
 * 附件项
 */
@Composable
private fun AttachmentItem(attachment: AttachmentEntity) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (attachment.isPdf) {
                // PDF 图标
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Red),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            } else {
                // 图片缩略图
                AsyncImage(
                    model = attachment.filePath,
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(48.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.originalName,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = "${attachment.fileSize / 1024} KB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            if (attachment.isPdf) {
                Text(
                    text = "PDF",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .background(Color.Red, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}