package com.example.travelexpense.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

/**
 * 附件文件实体
 * 存储报销记录关联的发票、里程照片、截图等文件
 */
@Entity(
    tableName = "attachments",
    foreignKeys = [ForeignKey(
        entity = ExpenseEntity::class,
        parentColumns = ["id"],
        childColumns = ["expenseId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class AttachmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // 关联的报销记录ID
    val expenseId: Long,
    
    // 文件类型 (invoice/mileage/screenshot)
    val fileType: String,
    
    // 文件路径
    val filePath: String,
    
    // 原始文件名
    val originalName: String,
    
    // 文件大小 (字节)
    val fileSize: Long = 0,
    
    // 是否为PDF文件
    val isPdf: Boolean = false,
    
    // 创建时间
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * 获取文件类型枚举
     */
    fun getAttachmentType(): AttachmentType {
        return AttachmentType.fromValue(fileType)
    }
    
    /**
     * 获取文件名（不含路径）
     */
    fun getFileName(): String {
        return filePath.substringAfterLast('/')
    }
    
    /**
     * 获取文件扩展名
     */
    fun getFileExtension(): String {
        return originalName.substringAfterLast('.', "")
    }
}

/**
 * 附件类型枚举
 */
enum class AttachmentType(val value: String) {
    INVOICE("invoice"),      // 发票文件
    MILEAGE("mileage"),      // 里程照片
    SCREENSHOT("screenshot"); // 其他截图
    
    companion object {
        fun fromValue(value: String): AttachmentType {
            return values().find { it.value == value } ?: SCREENSHOT
        }
    }
}

/**
 * 创建附件实体
 */
fun createAttachmentEntity(
    expenseId: Long,
    fileType: AttachmentType,
    filePath: String,
    originalName: String,
    fileSize: Long = 0,
    isPdf: Boolean = false
): AttachmentEntity {
    return AttachmentEntity(
        expenseId = expenseId,
        fileType = fileType.value,
        filePath = filePath,
        originalName = originalName,
        fileSize = fileSize,
        isPdf = isPdf
    )
}