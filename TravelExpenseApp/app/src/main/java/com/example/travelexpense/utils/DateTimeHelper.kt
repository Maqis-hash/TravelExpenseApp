package com.example.travelexpense.utils

import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * 日期时间帮助类
 * 提供日期时间相关的工具方法
 */
object DateTimeHelper {
    
    // 日期格式
    private const val DATE_PATTERN = "yyyy-MM-dd"
    private const val TIME_PATTERN = "HH:mm:ss"
    private const val DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss"
    private const val FILE_NAME_PATTERN = "yyyy-MM-dd_HH-mm-ss"
    
    // 格式化器
    private val dateFormatter = DateTimeFormatter.ofPattern(DATE_PATTERN)
    private val timeFormatter = DateTimeFormatter.ofPattern(TIME_PATTERN)
    private val dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)
    private val fileNameFormatter = DateTimeFormatter.ofPattern(FILE_NAME_PATTERN)
    
    /**
     * 获取当前日期字符串
     */
    fun getCurrentDate(): String {
        return LocalDate.now().format(dateFormatter)
    }
    
    /**
     * 获取当前时间字符串
     */
    fun getCurrentTime(): String {
        return LocalTime.now().format(timeFormatter)
    }
    
    /**
     * 获取当前日期时间字符串
     */
    fun getCurrentDateTime(): String {
        return LocalDateTime.now().format(dateTimeFormatter)
    }
    
    /**
     * 获取文件名用的时间戳
     */
    fun getFileNameTimestamp(): String {
        return LocalDateTime.now().format(fileNameFormatter)
    }
    
    /**
     * 解析日期字符串
     */
    fun parseDate(dateString: String): LocalDate? {
        return try {
            LocalDate.parse(dateString, dateFormatter)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 解析时间字符串
     */
    fun parseTime(timeString: String): LocalTime? {
        return try {
            LocalTime.parse(timeString, timeFormatter)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 解析日期时间字符串
     */
    fun parseDateTime(dateTimeString: String): LocalDateTime? {
        return try {
            LocalDateTime.parse(dateTimeString, dateTimeFormatter)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 格式化日期
     */
    fun formatDate(date: LocalDate): String {
        return date.format(dateFormatter)
    }
    
    /**
     * 格式化时间
     */
    fun formatTime(time: LocalTime): String {
        return time.format(timeFormatter)
    }
    
    /**
     * 格式化日期时间
     */
    fun formatDateTime(dateTime: LocalDateTime): String {
        return dateTime.format(dateTimeFormatter)
    }
    
    /**
     * 转换为毫秒时间戳
     */
    fun toMillis(localDate: LocalDate): Long {
        return localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    
    /**
     * 从毫秒时间戳转换
     */
    fun fromMillis(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    }
    
    /**
     * 获取月份的第一天
     */
    fun getFirstDayOfMonth(yearMonth: String): LocalDate? {
        return try {
            val year = yearMonth.substring(0, 4).toInt()
            val month = yearMonth.substring(5, 7).toInt()
            LocalDate.of(year, month, 1)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 获取月份的最后一天
     */
    fun getLastDayOfMonth(yearMonth: String): LocalDate? {
        return getFirstDayOfMonth(yearMonth)?.let { firstDay ->
            firstDay.withDayOfMonth(firstDay.lengthOfMonth())
        }
    }
    
    /**
     * 获取月份的所有日期
     */
    fun getAllDaysOfMonth(yearMonth: String): List<LocalDate> {
        val firstDay = getFirstDayOfMonth(yearMonth) ?: return emptyList()
        val lastDay = getLastDayOfMonth(yearMonth) ?: return emptyList()
        
        val days = mutableListOf<LocalDate>()
        var current = firstDay
        while (!current.isAfter(lastDay)) {
            days.add(current)
            current = current.plusDays(1)
        }
        return days
    }
    
    /**
     * 获取星期几的中文名称
     */
    fun getWeekdayName(date: LocalDate): String {
        return when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "周一"
            DayOfWeek.TUESDAY -> "周二"
            DayOfWeek.WEDNESDAY -> "周三"
            DayOfWeek.THURSDAY -> "周四"
            DayOfWeek.FRIDAY -> "周五"
            DayOfWeek.SATURDAY -> "周六"
            DayOfWeek.SUNDAY -> "周日"
        }
    }
    
    /**
     * 获取月份名称
     */
    fun getMonthName(month: Int): String {
        return when (month) {
            1 -> "一月"
            2 -> "二月"
            3 -> "三月"
            4 -> "四月"
            5 -> "五月"
            6 -> "六月"
            7 -> "七月"
            8 -> "八月"
            9 -> "九月"
            10 -> "十月"
            11 -> "十一月"
            12 -> "十二月"
            else -> ""
        }
    }
    
    /**
     * 判断是否为周末
     */
    fun isWeekend(date: LocalDate): Boolean {
        return date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
    }
    
    /**
     * 计算两个日期之间的天数
     */
    fun daysBetween(startDate: String, endDate: String): Long? {
        val start = parseDate(startDate) ?: return null
        val end = parseDate(endDate) ?: return null
        return java.time.temporal.ChronoUnit.DAYS.between(start, end)
    }
    
    /**
     * 添加天数
     */
    fun addDays(date: String, days: Long): String? {
        val localDate = parseDate(date) ?: return null
        return formatDate(localDate.plusDays(days))
    }
    
    /**
     * 获取当前月份字符串 (yyyy-MM)
     */
    fun getCurrentYearMonth(): String {
        val now = LocalDate.now()
        return "${now.year}-${now.monthValue.toString().padStart(2, '0')}"
    }
    
    /**
     * 获取所有月份（从指定年开始到当前）
     */
    fun getAllMonthsFromYear(startYear: Int): List<String> {
        val currentYear = LocalDate.now().year
        val currentMonth = LocalDate.now().monthValue
        
        val months = mutableListOf<String>()
        for (year in startYear..currentYear) {
            val endMonth = if (year == currentYear) currentMonth else 12
            for (month in 1..endMonth) {
                months.add("$year-${month.toString().padStart(2, '0')}")
            }
        }
        return months.sortedDescending()
    }
    
    /**
     * 格式化月份显示
     */
    fun formatYearMonth(yearMonth: String): String {
        return try {
            val year = yearMonth.substring(0, 4).toInt()
            val month = yearMonth.substring(5, 7).toInt()
            "${year}年${month}月"
        } catch (e: Exception) {
            yearMonth
        }
    }
    
    /**
     * 获取相对时间描述
     */
    fun getRelativeTimeDescription(date: String): String {
        val targetDate = parseDate(date) ?: return date
        val today = LocalDate.now()
        
        return when {
            targetDate.isEqual(today) -> "今天"
            targetDate.isEqual(today.minusDays(1)) -> "昨天"
            targetDate.isEqual(today.plusDays(1)) -> "明天"
            targetDate.isBefore(today) -> {
                val days = java.time.temporal.ChronoUnit.DAYS.between(targetDate, today)
                "${days}天前"
            }
            else -> {
                val days = java.time.temporal.ChronoUnit.DAYS.between(today, targetDate)
                "${days}天后"
            }
        }
    }
}