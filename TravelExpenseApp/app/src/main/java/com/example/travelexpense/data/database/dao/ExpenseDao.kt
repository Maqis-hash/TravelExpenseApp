package com.example.travelexpense.data.database.dao

import androidx.room.*
import com.example.travelexpense.data.database.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * 报销记录数据访问对象
 * 提供对报销记录的增删改查操作
 */
@Dao
interface ExpenseDao {
    
    /**
     * 插入报销记录
     */
    @Insert
    suspend fun insert(expense: ExpenseEntity): Long
    
    /**
     * 更新报销记录
     */
    @Update
    suspend fun update(expense: ExpenseEntity): Int
    
    /**
     * 删除报销记录
     */
    @Delete
    suspend fun delete(expense: ExpenseEntity): Int
    
    /**
     * 根据ID删除报销记录
     */
    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    /**
     * 获取所有报销记录（按日期降序）
     */
    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>
    
    /**
     * 根据ID获取报销记录
     */
    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): ExpenseEntity?
    
    /**
     * 获取指定日期的报销记录
     */
    @Query("SELECT * FROM expenses WHERE date = :date ORDER BY createdAt DESC")
    fun getExpensesByDate(date: String): Flow<List<ExpenseEntity>>
    
    /**
     * 获取指定月份的报销记录
     */
    @Query("SELECT * FROM expenses WHERE date LIKE :yearMonth || '%' ORDER BY date DESC, createdAt DESC")
    fun getExpensesByMonth(yearMonth: String): Flow<List<ExpenseEntity>>
    
    /**
     * 获取指定日期范围的报销记录
     */
    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, createdAt DESC")
    fun getExpensesByDateRange(startDate: String, endDate: String): Flow<List<ExpenseEntity>>
    
    /**
     * 获取指定类型的报销记录
     */
    @Query("SELECT * FROM expenses WHERE type = :type ORDER BY date DESC, createdAt DESC")
    fun getExpensesByType(type: String): Flow<List<ExpenseEntity>>
    
    /**
     * 获取有记录的日期列表
     */
    @Query("SELECT DISTINCT date FROM expenses ORDER BY date ASC")
    fun getDistinctDates(): Flow<List<String>>
    
    /**
     * 获取指定月份有记录的日期
     */
    @Query("SELECT DISTINCT date FROM expenses WHERE date LIKE :yearMonth || '%' ORDER BY date ASC")
    fun getDistinctDatesByMonth(yearMonth: String): Flow<List<String>>
    
    /**
     * 统计指定日期的总金额
     */
    @Query("SELECT SUM(amount + COALESCE(accommodationFee, 0) + COALESCE(entertainmentFee, 0) + COALESCE(otherFee, 0)) FROM expenses WHERE date = :date")
    suspend fun getTotalAmountByDate(date: String): Double?
    
    /**
     * 统计指定月份的总金额
     */
    @Query("""
        SELECT SUM(amount + COALESCE(accommodationFee, 0) + COALESCE(entertainmentFee, 0) + COALESCE(otherFee, 0)) 
        FROM expenses 
        WHERE date LIKE :yearMonth || '%'
    """)
    suspend fun getTotalAmountByMonth(yearMonth: String): Double?
    
    /**
     * 统计指定日期范围的总金额
     */
    @Query("""
        SELECT SUM(amount + COALESCE(accommodationFee, 0) + COALESCE(entertainmentFee, 0) + COALESCE(otherFee, 0)) 
        FROM expenses 
        WHERE date BETWEEN :startDate AND :endDate
    """)
    suspend fun getTotalAmountByDateRange(startDate: String, endDate: String): Double?
    
    /**
     * 统计各类型金额
     */
    @Query("""
        SELECT type, SUM(amount + COALESCE(accommodationFee, 0) + COALESCE(entertainmentFee, 0) + COALESCE(otherFee, 0)) as total
        FROM expenses 
        WHERE date LIKE :yearMonth || '%'
        GROUP BY type
    """)
    suspend fun getTypeSummaryByMonth(yearMonth: String): List<TypeSummary>
    
    /**
     * 获取记录数量
     */
    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getCount(): Int
    
    /**
     * 获取指定日期的记录数量
     */
    @Query("SELECT COUNT(*) FROM expenses WHERE date = :date")
    suspend fun getCountByDate(date: String): Int
    
    /**
     * 获取指定月份的记录数量
     */
    @Query("SELECT COUNT(*) FROM expenses WHERE date LIKE :yearMonth || '%'")
    suspend fun getCountByMonth(yearMonth: String): Int
    
    /**
     * 删除所有记录
     */
    @Query("DELETE FROM expenses")
    suspend fun deleteAll(): Int
}

/**
 * 类型统计结果
 */
data class TypeSummary(
    val type: String,
    val total: Double
)