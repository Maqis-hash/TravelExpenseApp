package com.example.travelexpense.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.travelexpense.data.database.ExpenseDatabase
import com.example.travelexpense.data.database.dao.ExpenseDao
import com.example.travelexpense.data.database.dao.AttachmentDao
import com.example.travelexpense.data.database.entity.ExpenseEntity
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import com.example.travelexpense.data.database.entity.createAttachmentEntity
import com.example.travelexpense.data.database.entity.createExpenseEntity
import com.example.travelexpense.data.model.ExpenseType
import com.example.travelexpense.data.database.dao.TypeSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 报销数据仓库
 * 统一管理报销记录和附件数据的操作
 */
class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val attachmentDao: AttachmentDao,
    private val context: Context
) {
    
    // ==================== 报销记录操作 ====================
    
    /**
     * 插入报销记录
     */
    suspend fun insertExpense(expense: ExpenseEntity): Long {
        return expenseDao.insert(expense)
    }
    
    /**
     * 更新报销记录
     */
    suspend fun updateExpense(expense: ExpenseEntity): Int {
        return expenseDao.update(expense.copy(updatedAt = System.currentTimeMillis()))
    }
    
    /**
     * 删除报销记录（同时删除关联附件）
     */
    suspend fun deleteExpense(expense: ExpenseEntity): Boolean {
        // 先删除关联的附件文件
        val attachments = attachmentDao.getAttachmentsByExpenseId(expense.id).first()
        attachments.forEach { attachment ->
            deleteAttachmentFile(attachment.filePath)
        }
        
        // 删除数据库记录
        attachmentDao.deleteByExpenseId(expense.id)
        return expenseDao.delete(expense) > 0
    }
    
    /**
     * 根据ID删除报销记录
     */
    suspend fun deleteExpenseById(id: Long): Boolean {
        val expense = expenseDao.getExpenseById(id) ?: return false
        return deleteExpense(expense)
    }
    
    /**
     * 获取所有报销记录
     */
    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }
    
    /**
     * 根据ID获取报销记录
     */
    suspend fun getExpenseById(id: Long): ExpenseEntity? {
        return expenseDao.getExpenseById(id)
    }
    
    /**
     * 获取指定日期的报销记录
     */
    fun getExpensesByDate(date: String): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByDate(date)
    }
    
    /**
     * 获取今天的报销记录
     */
    fun getTodayExpenses(): Flow<List<ExpenseEntity>> {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        return expenseDao.getExpensesByDate(today)
    }
    
    /**
     * 获取指定月份的报销记录
     */
    fun getExpensesByMonth(yearMonth: String): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByMonth(yearMonth)
    }
    
    /**
     * 获取指定日期范围的报销记录
     */
    fun getExpensesByDateRange(startDate: String, endDate: String): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }
    
    /**
     * 获取指定类型的报销记录
     */
    fun getExpensesByType(type: ExpenseType): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByType(type.name)
    }
    
    /**
     * 获取有记录的日期列表
     */
    fun getDistinctDates(): Flow<List<String>> {
        return expenseDao.getDistinctDates()
    }
    
    /**
     * 获取指定月份有记录的日期
     */
    fun getDistinctDatesByMonth(yearMonth: String): Flow<List<String>> {
        return expenseDao.getDistinctDatesByMonth(yearMonth)
    }
    
    // ==================== 金额统计 ====================
    
    /**
     * 统计指定日期的总金额
     */
    suspend fun getTotalAmountByDate(date: String): Double {
        return expenseDao.getTotalAmountByDate(date) ?: 0.0
    }
    
    /**
     * 统计今天的总金额
     */
    suspend fun getTodayTotalAmount(): Double {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        return getTotalAmountByDate(today)
    }
    
    /**
     * 统计指定月份的总金额
     */
    suspend fun getTotalAmountByMonth(yearMonth: String): Double {
        return expenseDao.getTotalAmountByMonth(yearMonth) ?: 0.0
    }
    
    /**
     * 统计指定日期范围的总金额
     */
    suspend fun getTotalAmountByDateRange(startDate: String, endDate: String): Double {
        return expenseDao.getTotalAmountByDateRange(startDate, endDate) ?: 0.0
    }
    
    /**
     * 获取指定月份的类型统计
     */
    suspend fun getTypeSummaryByMonth(yearMonth: String): List<TypeSummary> {
        return expenseDao.getTypeSummaryByMonth(yearMonth)
    }
    
    // ==================== 附件操作 ====================
    
    /**
     * 插入附件
     */
    suspend fun insertAttachment(attachment: AttachmentEntity): Long {
        return attachmentDao.insert(attachment)
    }
    
    /**
     * 批量插入附件
     */
    suspend fun insertAttachments(attachments: List<AttachmentEntity>): List<Long> {
        return attachmentDao.insertAll(attachments)
    }
    
    /**
     * 更新附件
     */
    suspend fun updateAttachment(attachment: AttachmentEntity): Int {
        return attachmentDao.update(attachment)
    }
    
    /**
     * 删除附件（同时删除文件）
     */
    suspend fun deleteAttachment(attachment: AttachmentEntity): Boolean {
        deleteAttachmentFile(attachment.filePath)
        return attachmentDao.delete(attachment) > 0
    }
    
    /**
     * 根据ID删除附件
     */
    suspend fun deleteAttachmentById(id: Long): Boolean {
        val attachment = attachmentDao.getAttachmentById(id) ?: return false
        return deleteAttachment(attachment)
    }
    
    /**
     * 删除指定报销记录的所有附件
     */
    suspend fun deleteAttachmentsByExpenseId(expenseId: Long): Boolean {
        val attachments = attachmentDao.getAttachmentsByExpenseId(expenseId).first()
        attachments.forEach { attachment ->
            deleteAttachmentFile(attachment.filePath)
        }
        return attachmentDao.deleteByExpenseId(expenseId) > 0
    }
    
    /**
     * 获取所有附件
     */
    fun getAllAttachments(): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAllAttachments()
    }
    
    /**
     * 根据ID获取附件
     */
    suspend function getAttachmentById(id: Long): AttachmentEntity? {
        return attachmentDao.getAttachmentById(id)
    }
    
    /**
     * 获取指定报销记录的所有附件
     */
    fun getAttachmentsByExpenseId(expenseId: Long): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAttachmentsByExpenseId(expenseId)
    }
    
    /**
     * 获取指定报销记录指定类型的附件
     */
    fun getAttachmentsByExpenseIdAndType(expenseId: Long, type: AttachmentType): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAttachmentsByExpenseIdAndType(expenseId, type.value)
    }
    
    /**
     * 获取指定报销记录的发票附件
     */
    fun getInvoiceAttachments(expenseId: Long): Flow<List<AttachmentEntity>> {
        return attachmentDao.getInvoiceAttachments(expenseId)
    }
    
    /**
     * 获取指定报销记录的里程附件
     */
    fun getMileageAttachments(expenseId: Long): Flow<List<AttachmentEntity>> {
        return attachmentDao.getMileageAttachments(expenseId)
    }
    
    /**
     * 获取指定报销记录的截图附件
     */
    fun getScreenshotAttachments(expenseId: Long): Flow<List<AttachmentEntity>> {
        return attachmentDao.getScreenshotAttachments(expenseId)
    }
    
    /**
     * 获取指定日期的所有附件
     */
    fun getAttachmentsByDate(date: String): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAttachmentsByDate(date)
    }
    
    /**
     * 获取指定月份的所有附件
     */
    fun getAttachmentsByMonth(yearMonth: String): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAttachmentsByMonth(yearMonth)
    }
    
    /**
     * 获取指定月份指定类型的附件
     */
    fun getAttachmentsByMonthAndType(yearMonth: String, type: AttachmentType): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAttachmentsByMonthAndType(yearMonth, type.value)
    }
    
    /**
     * 获取所有PDF附件
     */
    fun getAllPdfAttachments(): Flow<List<AttachmentEntity>> {
        return attachmentDao.getAllPdfAttachments()
    }
    
    /**
     * 获取指定月份的PDF附件
     */
    fun getPdfAttachmentsByMonth(yearMonth: String): Flow<List<AttachmentEntity>> {
        return attachmentDao.getPdfAttachmentsByMonth(yearMonth)
    }
    
    /**
     * 统计指定报销记录的附件数量
     */
    suspend fun getAttachmentCountByExpenseId(expenseId: Long): Int {
        return attachmentDao.getCountByExpenseId(expenseId)
    }
    
    /**
     * 统计指定报销记录指定类型的附件数量
     */
    suspend fun getAttachmentCountByExpenseIdAndType(expenseId: Long, type: AttachmentType): Int {
        return attachmentDao.getCountByExpenseIdAndType(expenseId, type.value)
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 删除附件文件
     */
    private fun deleteAttachmentFile(filePath: String) {
        try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 创建新的报销记录
     */
    suspend fun createExpense(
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
    ): Long {
        val expense = createExpenseEntity(
            date = date,
            type = type,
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
        return insertExpense(expense)
    }
    
    /**
     * 创建附件
     */
    suspend fun createAttachment(
        expenseId: Long,
        fileType: AttachmentType,
        filePath: String,
        originalName: String,
        fileSize: Long = 0,
        isPdf: Boolean = false
    ): Long {
        val attachment = createAttachmentEntity(
            expenseId = expenseId,
            fileType = fileType,
            filePath = filePath,
            originalName = originalName,
            fileSize = fileSize,
            isPdf = isPdf
        )
        return insertAttachment(attachment)
    }
    
    /**
     * 获取带附件的报销记录
     */
    suspend fun getExpenseWithAttachments(id: Long): Pair<ExpenseEntity, List<AttachmentEntity>>? {
        val expense = getExpenseById(id) ?: return null
        val attachments = getAttachmentsByExpenseId(id).first()
        return Pair(expense, attachments)
    }
}