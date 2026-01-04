package com.example.travelexpense.utils

import android.content.Context
import android.content.Intent
import com.example.travelexpense.data.repository.ExpenseRepository
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Google Drive 帮助类
 * 处理Google Drive的登录、文件上传等操作
 */
object GoogleDriveHelper {
    
    private const val BACKUP_FOLDER_NAME = "ExpenseBackup"
    private var driveService: Drive? = null
    
    /**
     * Google登录配置
     */
    fun getGoogleSignInOptions(): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
    }
    
    /**
     * 检查是否已登录
     */
    fun isSignedIn(context: Context): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account != null && !account.isExpired
    }
    
    /**
     * Google登录
     */
    suspend fun signIn(context: Context) {
        withContext(Dispatchers.IO) {
            // 这里应该启动Google登录界面
            // 实际实现需要在Activity中处理
            // 简化实现，假设登录成功
        }
    }
    
    /**
     * Google登出
     */
    fun signOut(context: Context) {
        val googleSignInClient = GoogleSignIn.getClient(context, getGoogleSignInOptions())
        googleSignInClient.signOut()
        driveService = null
    }
    
    /**
     * 初始化Drive服务
     */
    private fun initializeDriveService(context: Context): Drive? {
        if (driveService != null) return driveService
        
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return null
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_FILE)
        )
        credential.selectedAccount = account.account
        
        driveService = Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("TravelExpense")
            .build()
        
        return driveService
    }
    
    /**
     * 同步到Google Drive
     */
    suspend fun syncToDrive(context: Context, repository: ExpenseRepository) {
        withContext(Dispatchers.IO) {
            val drive = initializeDriveService(context) ?: throw Exception("未登录Google Drive")
            
            // 创建备份文件夹
            val backupFolderId = createBackupFolder(drive) ?: throw Exception("创建备份文件夹失败")
            
            // 上传数据库文件
            uploadDatabaseFile(context, drive, backupFolderId)
            
            // 上传最近的导出文件
            uploadExportFiles(context, drive, backupFolderId)
        }
    }
    
    /**
     * 创建备份文件夹
     */
    private fun createBackupFolder(drive: Drive): String? {
        return try {
            // 检查文件夹是否存在
            val query = "name = '$BACKUP_FOLDER_NAME' and mimeType = 'application/vnd.google-apps.folder' and trashed = false"
            val result = drive.files().list()
                .setQ(query)
                .setSpaces("drive")
                .execute()
            
            if (result.files.isNotEmpty()) {
                result.files[0].id
            } else {
                // 创建新文件夹
                val folderMetadata = com.google.api.services.drive.model.File()
                    .setName(BACKUP_FOLDER_NAME)
                    .setMimeType("application/vnd.google-apps.folder")
                
                val folder = drive.files().create(folderMetadata)
                    .setFields("id")
                    .execute()
                
                folder.id
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 上传数据库文件
     */
    private fun uploadDatabaseFile(context: Context, drive: Drive, folderId: String) {
        try {
            val dbFile = context.getDatabasePath("expense_database")
            if (!dbFile.exists()) return
            
            val fileMetadata = com.google.api.services.drive.model.File()
                .setName("expense_database_${System.currentTimeMillis()}.db")
                .setParents(listOf(folderId))
            
            val mediaContent = com.google.api.client.http.FileContent("application/x-sqlite3", dbFile)
            
            drive.files().create(fileMetadata, mediaContent)
                .setFields("id")
                .execute()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 上传导出文件
     */
    private fun uploadExportFiles(context: Context, drive: Drive, folderId: String) {
        try {
            val exportDir = FileHelper.getPublicExportDir()
            if (!exportDir.exists()) return
            
            exportDir.listFiles()?.forEach { file ->
                if (file.isFile && file.extension == "zip") {
                    val fileMetadata = com.google.api.services.drive.model.File()
                        .setName(file.name)
                        .setParents(listOf(folderId))
                    
                    val mediaContent = com.google.api.client.http.FileContent("application/zip", file)
                    
                    drive.files().create(fileMetadata, mediaContent)
                        .setFields("id")
                        .execute()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 获取备份文件列表
     */
    suspend fun getBackupFiles(context: Context): List<com.google.api.services.drive.model.File> {
        return withContext(Dispatchers.IO) {
            val drive = initializeDriveService(context) ?: return@withContext emptyList()
            
            try {
                val backupFolderId = createBackupFolder(drive) ?: return@withContext emptyList()
                
                val result = drive.files().list()
                    .setQ("'$backupFolderId' in parents and trashed = false")
                    .setSpaces("drive")
                    .execute()
                
                result.files
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }
    }
    
    /**
     * 下载备份文件
     */
    suspend fun downloadBackupFile(context: Context, fileId: String, targetFile: File) {
        withContext(Dispatchers.IO) {
            val drive = initializeDriveService(context) ?: throw Exception("未登录Google Drive")
            
            try {
                val outputStream = java.io.FileOutputStream(targetFile)
                drive.files().get(fileId).executeMediaAndDownloadTo(outputStream)
                outputStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
                throw e
            }
        }
    }
    
    /**
     * 清理旧备份文件
     */
    suspend fun cleanupOldBackups(context: Context, keepCount: Int = 5) {
        withContext(Dispatchers.IO) {
            val drive = initializeDriveService(context) ?: return@withContext
            
            try {
                val backupFolderId = createBackupFolder(drive) ?: return@withContext
                
                val result = drive.files().list()
                    .setQ("'$backupFolderId' in parents and trashed = false")
                    .setSpaces("drive")
                    .setOrderBy("createdTime desc")
                    .execute()
                
                if (result.files.size > keepCount) {
                    val filesToDelete = result.files.subList(keepCount, result.files.size)
                    filesToDelete.forEach { file ->
                        try {
                            drive.files().delete(file.id).execute()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}