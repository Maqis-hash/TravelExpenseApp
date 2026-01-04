package com.example.travelexpense.utils

import android.content.Context
import com.example.travelexpense.data.repository.ExpenseRepository
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream
import java.io.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 文件导出帮助类
 * 处理发票文件的打包和导出
 */
object FileExporter {
    
    private const val TAG = "FileExporter"
    
    /**
     * 导出指定月份的所有附件
     */
    suspend fun exportMonthAttachments(
        context: Context,
        yearMonth: String,
        repository: ExpenseRepository
    ): File {
        // 获取该月的所有附件
        val attachments = repository.getAttachmentsByMonth(yearMonth).first()
        
        if (attachments.isEmpty()) {
            throw Exception("该月份暂无附件文件")
        }
        
        // 创建临时目录
        val tempDir = File(context.cacheDir, "export_$yearMonth")
        tempDir.mkdirs()
        
        // 按日期和类型组织文件
        attachments.forEach { attachment ->
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Date(attachment.createdAt))
            val type = when (attachment.fileType) {
                "invoice" -> "发票"
                "mileage" -> "里程"
                "screenshot" -> "截图"
                else -> "其他"
            }
            
            // 创建子目录
            val subDir = File(tempDir, "${date}_${type}")
            subDir.mkdirs()
            
            // 复制文件
            val sourceFile = File(attachment.filePath)
            if (sourceFile.exists()) {
                val targetName = if (attachment.isPdf) {
                    // PDF保留原名
                    attachment.originalName
                } else {
                    // 图片使用新命名规则
                    val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
                        .format(Date(attachment.createdAt))
                    "$timestamp_${attachment.originalName}"
                }
                
                val targetFile = File(subDir, targetName)
                sourceFile.copyTo(targetFile, overwrite = true)
            }
        }
        
        // 创建ZIP文件
        val zipFileName = "${yearMonth}_ExpenseExport.zip"
        val zipFile = File(FileHelper.getPublicExportDir(), zipFileName)
        
        createZipFile(tempDir, zipFile)
        
        // 清理临时目录
        tempDir.deleteRecursively()
        
        return zipFile
    }
    
    /**
     * 创建ZIP文件
     */
    private fun createZipFile(sourceDir: File, targetZip: File) {
        ZipArchiveOutputStream(FileOutputStream(targetZip)).use { zipOut ->
            sourceDir.walk().forEach { file ->
                if (file.isFile) {
                    val relativePath = file.relativeTo(sourceDir).path
                    val entry = ZipArchiveEntry(file, relativePath)
                    zipOut.putArchiveEntry(entry)
                    file.inputStream().use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeArchiveEntry()
                }
            }
        }
    }
    
    /**
     * 导出指定日期的附件
     */
    suspend fun exportDayAttachments(
        context: Context,
        date: String,
        repository: ExpenseRepository
    ): File {
        val attachments = repository.getAttachmentsByDate(date).first()
        
        if (attachments.isEmpty()) {
            throw Exception("该日期暂无附件文件")
        }
        
        val tempDir = File(context.cacheDir, "export_$date")
        tempDir.mkdirs()
        
        attachments.forEach { attachment ->
            val type = when (attachment.fileType) {
                "invoice" -> "发票"
                "mileage" -> "里程"
                "screenshot" -> "截图"
                else -> "其他"
            }
            
            val subDir = File(tempDir, type)
            subDir.mkdirs()
            
            val sourceFile = File(attachment.filePath)
            if (sourceFile.exists()) {
                val targetName = if (attachment.isPdf) {
                    attachment.originalName
                } else {
                    val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
                        .format(Date(attachment.createdAt))
                    "$timestamp_${attachment.originalName}"
                }
                
                val targetFile = File(subDir, targetName)
                sourceFile.copyTo(targetFile, overwrite = true)
            }
        }
        
        val zipFileName = "${date}_Expense.zip"
        val zipFile = File(FileHelper.getPublicExportDir(), zipFileName)
        
        createZipFile(tempDir, zipFile)
        tempDir.deleteRecursively()
        
        return zipFile
    }
    
    /**
     * 导出选中的附件
     */
    fun exportSelectedAttachments(
        context: Context,
        attachments: List<com.example.travelexpense.data.database.entity.AttachmentEntity>
    ): File {
        if (attachments.isEmpty()) {
            throw Exception("未选择任何附件")
        }
        
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date())
        val tempDir = File(context.cacheDir, "export_selected_$timestamp")
        tempDir.mkdirs()
        
        attachments.forEach { attachment ->
            val sourceFile = File(attachment.filePath)
            if (sourceFile.exists()) {
                val targetName = if (attachment.isPdf) {
                    attachment.originalName
                } else {
                    val timeStr = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault())
                        .format(Date(attachment.createdAt))
                    "$timeStr_${attachment.originalName}"
                }
                
                val targetFile = File(tempDir, targetName)
                sourceFile.copyTo(targetFile, overwrite = true)
            }
        }
        
        val zipFileName = "Selected_Expense_$timestamp.zip"
        val zipFile = File(FileHelper.getPublicExportDir(), zipFileName)
        
        createZipFile(tempDir, zipFile)
        tempDir.deleteRecursively()
        
        return zipFile
    }
    
    /**
     * 清理旧导出文件
     */
    fun cleanupOldExports(context: Context, keepDays: Int = 30) {
        val exportDir = FileHelper.getPublicExportDir()
        if (!exportDir.exists()) return
        
        val cutoffTime = System.currentTimeMillis() - (keepDays * 24 * 60 * 60 * 1000L)
        
        exportDir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
    
    /**
     * 获取导出文件列表
     */
    fun getExportFiles(): List<File> {
        val exportDir = FileHelper.getPublicExportDir()
        if (!exportDir.exists()) return emptyList()
        
        return exportDir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
    
    /**
     * 删除导出文件
     */
    fun deleteExportFile(fileName: String): Boolean {
        val file = File(FileHelper.getPublicExportDir(), fileName)
        return file.delete()
    }
    
    /**
     * 获取导出文件统计信息
     */
    fun getExportStats(): ExportStats {
        val files = getExportFiles()
        var totalSize = 0L
        var fileCount = 0
        
        files.forEach { file ->
            totalSize += file.length()
            fileCount++
        }
        
        return ExportStats(
            fileCount = fileCount,
            totalSize = totalSize,
            latestFile = files.firstOrNull()
        )
    }
}

/**
 * 导出统计信息
 */
data class ExportStats(
    val fileCount: Int,
    val totalSize: Long,
    val latestFile: File?
)