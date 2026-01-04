package com.example.travelexpense.utils

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import java.io.*
import java.util.*

/**
 * 文件帮助类
 * 提供文件操作的工具方法
 */
object FileHelper {
    
    // 应用根目录名称
    private const val APP_ROOT_DIR = "TravelExpense"
    
    // 子目录名称
    private const val INVOICE_DIR = "invoices"
    private const val MILEAGE_DIR = "mileage"
    private const val SCREENSHOT_DIR = "screenshots"
    private const val EXPORT_DIR = "export"
    private const val BACKUP_DIR = "backup"
    
    /**
     * 获取应用根目录
     */
    fun getAppRootDir(context: Context): File {
        val rootDir = File(context.getExternalFilesDir(null), APP_ROOT_DIR)
        if (!rootDir.exists()) {
            rootDir.mkdirs()
        }
        return rootDir
    }
    
    /**
     * 获取发票目录
     */
    fun getInvoiceDir(context: Context): File {
        val dir = File(getAppRootDir(context), INVOICE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取里程照片目录
     */
    fun getMileageDir(context: Context): File {
        val dir = File(getAppRootDir(context), MILEAGE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取截图目录
     */
    fun getScreenshotDir(context: Context): File {
        val dir = File(getAppRootDir(context), SCREENSHOT_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取导出目录
     */
    fun getExportDir(context: Context): File {
        val dir = File(getAppRootDir(context), EXPORT_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取备份目录
     */
    fun getBackupDir(context: Context): File {
        val dir = File(getAppRootDir(context), BACKUP_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取公共文档目录（用于导出）
     */
    fun getPublicDocumentsDir(): File {
        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "Expense")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 获取公共导出目录
     */
    fun getPublicExportDir(): File {
        val dir = File(getPublicDocumentsDir(), "ExpenseExport")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 复制文件到应用存储
     * @return Pair<文件路径, 原始文件名>
     */
    fun copyFileToAppStorage(context: Context, uri: Uri): Pair<String, String>? {
        return try {
            val contentResolver = context.contentResolver
            val originalName = getFileName(contentResolver, uri)
            val mimeType = getMimeType(contentResolver, uri)
            val extension = getFileExtension(originalName)
            
            // 生成目标文件名
            val timestamp = DateTimeHelper.getFileNameTimestamp()
            val targetName = if (extension.isNotEmpty()) {
                "${timestamp}_$originalName"
            } else {
                timestamp
            }
            
            // 确定目标目录
            val targetDir = when {
                mimeType?.startsWith("image/") == true -> getScreenshotDir(context)
                extension.equals("pdf", ignoreCase = true) -> getInvoiceDir(context)
                else -> getScreenshotDir(context)
            }
            
            val targetFile = File(targetDir, targetName)
            
            // 复制文件
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(targetFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            
            Pair(targetFile.absolutePath, originalName)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 从URI获取文件名
     */
    private fun getFileName(contentResolver: ContentResolver, uri: Uri): String {
        var name = "unknown_file"
        
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex)
                }
            }
        }
        
        return name
    }
    
    /**
     * 获取MIME类型
     */
    private fun getMimeType(contentResolver: ContentResolver, uri: Uri): String? {
        return contentResolver.getType(uri)
    }
    
    /**
     * 获取文件扩展名
     */
    fun getFileExtension(fileName: String): String {
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex != -1 && lastDotIndex < fileName.length - 1) {
            fileName.substring(lastDotIndex + 1)
        } else {
            ""
        }
    }
    
    /**
     * 获取不带扩展名的文件名
     */
    fun getFileNameWithoutExtension(fileName: String): String {
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex != -1) {
            fileName.substring(0, lastDotIndex)
        } else {
            fileName
        }
    }
    
    /**
     * 生成导出文件名
     */
    fun generateExportFileName(prefix: String, extension: String): String {
        val timestamp = DateTimeHelper.getFileNameTimestamp()
        return "${prefix}_${timestamp}.${extension}"
    }
    
    /**
     * 压缩图片文件
     * @param maxSizeMB 最大文件大小（MB）
     */
    fun compressImageFile(filePath: String, maxSizeMB: Double = 1.0): Boolean {
        return try {
            // 这里实现图片压缩逻辑
            // 由于需要Bitmap处理，实际实现应该在Android特定代码中完成
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 压缩PDF文件
     * @param maxSizeMB 最大文件大小（MB）
     */
    fun compressPdfFile(filePath: String, maxSizeMB: Double = 2.0): Boolean {
        return try {
            // 这里实现PDF压缩逻辑
            // 由于需要PDF处理库，实际实现应该在特定代码中完成
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 删除文件
     */
    fun deleteFile(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 删除目录及其内容
     */
    fun deleteDirectory(directory: File): Boolean {
        return try {
            if (directory.exists()) {
                directory.listFiles()?.forEach { file ->
                    if (file.isDirectory) {
                        deleteDirectory(file)
                    } else {
                        file.delete()
                    }
                }
            }
            directory.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 获取文件大小
     */
    fun getFileSize(filePath: String): Long {
        return try {
            File(filePath).length()
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * 格式化文件大小
     */
    fun formatFileSize(sizeBytes: Long): String {
        return when {
            sizeBytes < 1024 -> "${sizeBytes} B"
            sizeBytes < 1024 * 1024 -> "${sizeBytes / 1024} KB"
            sizeBytes < 1024 * 1024 * 1024 -> "${sizeBytes / (1024 * 1024)} MB"
            else -> "${sizeBytes / (1024 * 1024 * 1024)} GB"
        }
    }
    
    /**
     * 检查文件是否存在
     */
    fun fileExists(filePath: String): Boolean {
        return File(filePath).exists()
    }
    
    /**
     * 创建临时文件
     */
    fun createTempFile(context: Context, prefix: String, extension: String): File {
        val tempDir = context.cacheDir
        return File.createTempFile(prefix, ".$extension", tempDir)
    }
    
    /**
     * 获取文件URI
     */
    fun getFileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
    
    /**
     * 复制文件
     */
    fun copyFile(sourcePath: String, targetPath: String): Boolean {
        return try {
            FileInputStream(sourcePath).use { input ->
                FileOutputStream(targetPath).use { output ->
                    input.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 移动文件
     */
    fun moveFile(sourcePath: String, targetPath: String): Boolean {
        return try {
            val sourceFile = File(sourcePath)
            val targetFile = File(targetPath)
            
            if (sourceFile.renameTo(targetFile)) {
                true
            } else {
                // 如果重命名失败，尝试复制后删除
                if (copyFile(sourcePath, targetPath)) {
                    sourceFile.delete()
                    true
                } else {
                    false
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 获取目录下的所有文件
     */
    fun getFilesInDirectory(directory: File): List<File> {
        return if (directory.exists() && directory.isDirectory) {
            directory.listFiles()?.toList() ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    /**
     * 获取目录下的特定类型文件
     */
    fun getFilesByExtension(directory: File, extension: String): List<File> {
        return getFilesInDirectory(directory).filter { file ->
            file.extension.equals(extension, ignoreCase = true)
        }
    }
    
    /**
     * 清理缓存目录
     */
    fun clearCache(context: Context) {
        try {
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isDirectory) {
                    deleteDirectory(file)
                } else {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}