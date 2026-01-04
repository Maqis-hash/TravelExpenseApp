package com.example.travelexpense

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.travelexpense.data.database.ExpenseDatabase
import com.example.travelexpense.utils.NotificationHelper

/**
 * 应用入口类
 * 负责初始化全局组件和通知渠道
 */
class TravelExpenseApplication : Application() {
    
    // 数据库实例
    val database: ExpenseDatabase by lazy {
        ExpenseDatabase.getDatabase(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化通知渠道
        createNotificationChannels()
        
        // 初始化数据库
        database
    }
    
    /**
     * 创建通知渠道
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            
            // 每日提醒通知渠道
            val dailyReminderChannel = NotificationChannel(
                NotificationHelper.CHANNEL_ID_DAILY_REMINDER,
                getString(R.string.settings_daily_reminder),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "每日报销填写提醒"
                enableVibration(true)
                enableLights(true)
            }
            
            // 备份失败通知渠道
            val backupErrorChannel = NotificationChannel(
                NotificationHelper.CHANNEL_ID_BACKUP_ERROR,
                "备份失败提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "云端备份失败提醒"
                enableVibration(true)
            }
            
            notificationManager.createNotificationChannels(
                listOf(dailyReminderChannel, backupErrorChannel)
            )
        }
    }
}