package com.example.travelexpense.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.travelexpense.data.model.ExpenseType
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 报销记录实体
 * 存储每笔差旅费用的详细信息
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 日期 (yyyy-MM-dd)
    val date: String,
    
    // 报销类型
    val type: String,
    
    // 金额（主要费用）
    val amount: Double,
    
    // 出发地
    val startLocation: String? = null,
    
    // 目的地
    val endLocation: String? = null,
    
    // 交通工具
    val transport: String? = null,
    
    // 住宿天数
    val accommodationDays: Int? = null,
    
    // 住宿费
    val accommodationFee: Double? = null,
    
    // 招待费
    val entertainmentFee: Double? = null,
    
    // 其他费用
    val otherFee: Double? = null,
    
    // 备注
    val remark: String? = null,
    
    // 创建时间
    val createdAt: Long = System.currentTimeMillis(),
    
    // 更新时间
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * 获取报销类型枚举
     */
    fun getExpenseType(): ExpenseType? {
        return ExpenseType.fromName(type)
    }
    
    /**
     * 计算总费用
     */
    fun calculateTotal(): Double {
        var total = amount
        accommodationFee?.let { total += it }
        entertainmentFee?.let { total += it }
        otherFee?.let { total += it }
        return total
    }
    
    /**
     * 获取显示用的类型名称
     */
    fun getTypeDisplayName(): String {
        return try {
            ExpenseType.valueOf(type).name
        } catch (e: IllegalArgumentException) {
            type
        }
    }
    
    /**
     * 判断是否为同一天
     */
    fun isSameDay(otherDate: String): Boolean {
        return date == otherDate
    }
    
    /**
     * 判断是否为同一月
     */
    fun isSameMonth(yearMonth: String): Boolean {
        return date.startsWith(yearMonth)
    }
}

/**
 * 报销记录扩展函数
 */
fun ExpenseEntity.getLocalDate(): LocalDate {
    return LocalDate.parse(date)
}

/**
 * 创建新的报销记录
 */
fun createExpenseEntity(
    date: String,
    type: ExpenseType,
    amount: Double,
    startLocation: String? = null,
    endLocation: String? = null,
    transport: String? = null,
    accommodationDays: Int? = null,
    accommodationFee: Double? = null,
    entertainmentFee: Double? = null,
    otherFee: Double? = null,
    remark: String? = null
): ExpenseEntity {
    return ExpenseEntity(
        date = date,
        type = type.name,
        amount = amount,
        startLocation = startLocation,
        endLocation = endLocation,
        transport = transport,
        accommodationDays = accommodationDays,
        accommodationFee = accommodationFee,
        entertainmentFee = entertainmentFee,
        otherFee = otherFee,
        remark = remark
    )
}