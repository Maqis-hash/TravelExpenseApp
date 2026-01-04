package com.example.travelexpense.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.travelexpense.R
import com.example.travelexpense.data.repository.ExpenseRepository
import com.example.travelexpense.utils.GoogleDriveHelper
import com.example.travelexpense.utils.NotificationHelper
import kotlinx.coroutines.launch

/**
 * 设置页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    repository: ExpenseRepository
) {
    val context = LocalContext.current
    var isGoogleDriveLoggedIn by remember { mutableStateOf(false) }
    var lastSyncTime by remember { mutableStateOf<String?>(null) }
    var dailyReminderEnabled by remember { mutableStateOf(true) }
    var dailyReminderTime by remember { mutableStateOf("21:00") }
    var imageCompressionEnabled by remember { mutableStateOf(true) }
    var pdfCompressionEnabled by remember { mutableStateOf(true) }
    var wechatShareEnabled by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) }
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
            // Google Drive 备份
            SettingsSection(title = stringResource(R.string.settings_backup)) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_google_drive),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isGoogleDriveLoggedIn) "已登录" else "未登录",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Button(
                                onClick = {
                                    if (isGoogleDriveLoggedIn) {
                                        // 登出
                                        GoogleDriveHelper.signOut(context)
                                        isGoogleDriveLoggedIn = false
                                    } else {
                                        // 登录
                                        scope.launch {
                                            try {
                                                GoogleDriveHelper.signIn(context)
                                                isGoogleDriveLoggedIn = true
                                                snackbarHostState.showSnackbar("Google Drive 登录成功")
                                            } catch (e: Exception) {
                                                snackbarHostState.showSnackbar("登录失败: ${e.message}")
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    text = if (isGoogleDriveLoggedIn) 
                                        stringResource(R.string.settings_google_drive_logout)
                                    else 
                                        stringResource(R.string.settings_google_drive_login)
                                )
                            }
                        }
                        
                        if (isGoogleDriveLoggedIn) {
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // 上次同步时间
                            Text(
                                text = lastSyncTime?.let {
                                    stringResource(R.string.settings_google_drive_last_sync, it)
                                } ?: stringResource(R.string.settings_google_drive_never_sync),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // 立即同步按钮
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        try {
                                            snackbarHostState.showSnackbar("开始同步...")
                                            GoogleDriveHelper.syncToDrive(context, repository)
                                            lastSyncTime = java.text.SimpleDateFormat(
                                                "yyyy-MM-dd HH:mm:ss",
                                                java.util.Locale.getDefault()
                                            ).format(java.util.Date())
                                            snackbarHostState.showSnackbar("同步完成")
                                        } catch (e: Exception) {
                                            snackbarHostState.showSnackbar("同步失败: ${e.message}")
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.settings_google_drive_sync_now))
                            }
                        }
                    }
                }
            }
            
            // 通知设置
            SettingsSection(title = stringResource(R.string.settings_notification)) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // 每日提醒
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_daily_reminder),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.settings_daily_reminder_desc, dailyReminderTime),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Switch(
                                checked = dailyReminderEnabled,
                                onCheckedChange = { enabled ->
                                    dailyReminderEnabled = enabled
                                    if (enabled) {
                                        NotificationHelper.scheduleDailyReminder(context, dailyReminderTime)
                                    } else {
                                        NotificationHelper.cancelDailyReminder(context)
                                    }
                                }
                            )
                        }
                        
                        if (dailyReminderEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // 提醒时间选择
                            TimePickerDialog(
                                currentTime = dailyReminderTime,
                                onTimeSelected = { time ->
                                    dailyReminderTime = time
                                    NotificationHelper.scheduleDailyReminder(context, time)
                                }
                            )
                        }
                    }
                }
            }
            
            // 文件压缩
            SettingsSection(title = stringResource(R.string.settings_compression)) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // 图片压缩
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_image_compression),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.settings_image_compression_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Switch(
                                checked = imageCompressionEnabled,
                                onCheckedChange = { imageCompressionEnabled = it }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // PDF压缩
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_pdf_compression),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.settings_pdf_compression_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Switch(
                                checked = pdfCompressionEnabled,
                                onCheckedChange = { pdfCompressionEnabled = it }
                            )
                        }
                    }
                }
            }
            
            // 分享设置
            SettingsSection(title = stringResource(R.string.settings_share)) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_wechat_share),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.settings_wechat_share_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            Switch(
                                checked = wechatShareEnabled,
                                onCheckedChange = { wechatShareEnabled = it }
                            )
                        }
                    }
                }
            }
            
            // 关于
            SettingsSection(title = stringResource(R.string.settings_about)) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AppRegistration,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Text(
                            text = stringResource(R.string.settings_version, "1.0.0"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "差旅报销记账应用\n支持发票识别、日历管理、自动备份等功能",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * 设置分组标题
 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        content()
    }
}

/**
 * 时间选择对话框
 */
@Composable
private fun TimePickerDialog(
    currentTime: String,
    onTimeSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box {
        OutlinedTextField(
            value = currentTime,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.AccessTime, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        
        // 这里应该实现真正的时间选择器
        // 简化实现，使用预设时间
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf("19:00", "20:00", "21:00", "22:00").forEach { time ->
                DropdownMenuItem(
                    text = { Text(time) },
                    onClick = {
                        onTimeSelected(time)
                        expanded = false
                    }
                )
            }
        }
    }
}