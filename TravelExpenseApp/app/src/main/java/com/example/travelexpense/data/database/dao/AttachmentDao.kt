package com.example.travelexpense.data.database.dao

import androidx.room.*
import com.example.travelexpense.data.database.entity.AttachmentEntity
import com.example.travelexpense.data.database.entity.AttachmentType
import kotlinx.coroutines.flow.Flow

/**
 * 附件数据访问对象
 * 提供对附件文件的增删改查操作
 */
@Dao
interface AttachmentDao {
    
    /**
     * 插入附件
     */
    @Insert
    suspend fun insert(attachment: AttachmentEntity): Long
    
    /**
     * 批量插入附件
     */
    @Insert
    suspend fun insertAll(attachments: List<AttachmentEntity>): List<Long>
    
    /**
     * 更新附件
     */
    @Update
    suspend fun update(attachment: AttachmentEntity): Int
    
    /**
     * 删除附件
     */
    @Delete
    suspend fun delete(attachment: AttachmentEntity): Int
    
    /**
     * 根据ID删除附件
     */
    @Query("DELETE FROM attachments WHERE id = :id")
    suspend fun deleteById(id: Long): Int
    
    /**
     * 根据报销记录ID删除附件
     */
    @Query("DELETE FROM attachments WHERE expenseId = :expenseId")
    suspend fun deleteByExpenseId(expenseId: Long): Int
    
    /**
     * 获取所有附件
     */
    @Query("SELECT * FROM attachments ORDER BY createdAt DESC")
    fun getAllAttachments(): Flow<List<AttachmentEntity>>
    
    /**
     * 根据ID获取附件
     */
    @Query("SELECT * FROM attachments WHERE id = :id")
    suspend fun getAttachmentById(id: Long): AttachmentEntity?
    
    /**
     * 获取指定报销记录的所有附件
     */
    @Query("SELECT * FROM attachments WHERE expenseId = :expenseId ORDER BY createdAt DESC")
    fun getAttachmentsByExpenseId(expenseId: Long): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定报销记录的指定类型附件
     */
    @Query("SELECT * FROM attachments WHERE expenseId = :expenseId AND fileType = :fileType ORDER BY createdAt DESC")
    fun getAttachmentsByExpenseIdAndType(expenseId: Long, fileType: String): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定类型的所有附件
     */
    @Query("SELECT * FROM attachments WHERE fileType = :fileType ORDER BY createdAt DESC")
    fun getAttachmentsByType(fileType: String): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定报销记录的发票附件
     */
    @Query("SELECT * FROM attachments WHERE expenseId = :expenseId AND fileType = 'invoice' ORDER BY createdAt DESC")
    fun getInvoiceAttachments(expenseId: Long): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定报销记录的里程附件
     */
    @Query("SELECT * FROM attachments WHERE expenseId = :expenseId AND fileType = 'mileage' ORDER BY createdAt DESC")
    fun getMileageAttachments(expenseId: Long): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定报销记录的截图附件
     */
    @Query("SELECT * FROM attachments WHERE expenseId = :expenseId AND fileType = 'screenshot' ORDER BY createdAt DESC")
    fun getScreenshotAttachments(expenseId: Long): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定日期的所有附件（通过关联报销记录）
     */
    @Query("""
        SELECT a.* FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date = :date 
        ORDER BY a.createdAt DESC
    """)
    fun getAttachmentsByDate(date: String): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定月份的所有附件（通过关联报销记录）
     */
    @Query("""
        SELECT a.* FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date LIKE :yearMonth || '%'
        ORDER BY a.createdAt DESC
    """)
    fun getAttachmentsByMonth(yearMonth: String): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定月份指定类型的附件
     */
    @Query("""
        SELECT a.* FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date LIKE :yearMonth || '%' AND a.fileType = :fileType
        ORDER BY a.createdAt DESC
    """)
    fun getAttachmentsByMonthAndType(yearMonth: String, fileType: String): Flow<List<AttachmentEntity>>
    
    /**
     * 获取有附件的报销记录ID列表
     */
    @Query("SELECT DISTINCT expenseId FROM attachments ORDER BY expenseId DESC")
    fun getExpenseIdsWithAttachments(): Flow<List<Long>>
    
    /**
     * 统计指定报销记录的附件数量
     */
    @Query("SELECT COUNT(*) FROM attachments WHERE expenseId = :expenseId")
    suspend fun getCountByExpenseId(expenseId: Long): Int
    
    /**
     * 统计指定报销记录指定类型的附件数量
     */
    @Query("SELECT COUNT(*) FROM attachments WHERE expenseId = :expenseId AND fileType = :fileType")
    suspend fun getCountByExpenseIdAndType(expenseId: Long, fileType: String): Int
    
    /**
     * 统计指定日期的附件数量
     */
    @Query("""
        SELECT COUNT(*) FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date = :date
    """)
    suspend fun getCountByDate(date: String): Int
    
    /**
     * 统计指定月份的附件数量
     */
    @Query("""
        SELECT COUNT(*) FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date LIKE :yearMonth || '%'
    """)
    suspend function getCountByMonth(yearMonth: String): Int
    
    /**
     * 统计指定月份指定类型的附件数量
     */
    @Query("""
        SELECT COUNT(*) FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date LIKE :yearMonth || '%' AND a.fileType = :fileType
    """)
    suspend fun getCountByMonthAndType(yearMonth: String, fileType: String): Int
    
    /**
     * 获取所有PDF文件
     */
    @Query("SELECT * FROM attachments WHERE isPdf = 1 ORDER BY createdAt DESC")
    fun getAllPdfAttachments(): Flow<List<AttachmentEntity>>
    
    /**
     * 获取指定月份的PDF文件
     */
    @Query("""
        SELECT a.* FROM attachments a 
        INNER JOIN expenses e ON a.expenseId = e.id 
        WHERE e.date LIKE :yearMonth || '%' AND a.isPdf = 1
        ORDER BY a.createdAt DESC
    """)
    fun getPdfAttachmentsByMonth(yearMonth: String): Flow<List<AttachmentEntity>>
    
    /**
     * 删除所有附件
     */
    @Query("DELETE FROM attachments")
    suspend fun deleteAll(): Int
}