package com.example.travelexpense.utils

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.travelexpense.MainActivity
import com.example.travelexpense.R
import java.util.*

/**
 * 通知帮助类
 * 管理应用的各种通知
 */
object NotificationHelper {
    
    // 通知渠道ID
    const val CHANNEL_ID_DAILY_REMINDER = "daily_reminder"
    const val CHANNEL_ID_BACKUP_ERROR = "backup_error"
    
    // 通知ID
    private const val NOTIFICATION_ID_DAILY_REMINDER = 1001
    private const val NOTIFICATION_ID_BACKUP_ERROR = 1002
    
    /**
     * 调度每日提醒
     */
    fun scheduleDailyReminder(context: Context, time: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or mutableFlags()
        )
        
        // 解析时间
        val (hour, minute) = time.split(":").map { it.toInt() }
        
        // 设置首次提醒时间
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            
            // 如果当前时间已经过了设定的提醒时间，设置为明天
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        
        // 设置重复提醒
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
    
    /**
     * 取消每日提醒
     */
    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or mutableFlags()
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    /**
     * 显示每日提醒通知
     */
    fun showDailyReminderNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or mutableFlags()
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_DAILY_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("差旅报销提醒")
            .setContentText("记得填写今天的报销记录哦！")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setWhen(System.currentTimeMillis())
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_DAILY_REMINDER, notification)
        }
        
        // 重新调度下一次提醒
        scheduleDailyReminder(context, "21:00") // 默认21:00
    }
    
    /**
     * 显示备份失败通知
     */
    fun showBackupErrorNotification(context: Context, error: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or mutableFlags()
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID_BACKUP_ERROR)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("云端备份失败")
            .setContentText(error)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_BACKUP_ERROR, notification)
        }
    }
    
    /**
     * 获取可变的PendingIntent标志
     */
    private fun mutableFlags(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE
        } else {
            0
        }
    }
}

/**
 * 每日提醒广播接收器
 */
class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.showDailyReminderNotification(context)
    }
}