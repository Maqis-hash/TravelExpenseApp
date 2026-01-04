package com.example.travelexpense.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.travelexpense.data.database.dao.ExpenseDao
import com.example.travelexpense.data.database.dao.AttachmentDao
import com.example.travelexpense.data.database.entity.ExpenseEntity
import com.example.travelexpense.data.database.entity.AttachmentEntity

/**
 * 报销数据库
 * 存储报销记录和附件文件信息
 */
@Database(
    entities = [ExpenseEntity::class, AttachmentEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ExpenseDatabase : RoomDatabase() {
    
    /**
     * 获取报销记录 DAO
     */
    abstract fun expenseDao(): ExpenseDao
    
    /**
     * 获取附件 DAO
     */
    abstract fun attachmentDao(): AttachmentDao
    
    companion object {
        // 数据库名称
        private const val DATABASE_NAME = "expense_database"
        
        // 单例实例
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null
        
        /**
         * 获取数据库实例
         */
        fun getDatabase(context: Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration() // 开发阶段使用，生产环境应使用迁移策略
                    .build()
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * 获取数据库实例（带回调）
         */
        fun getDatabaseWithCallback(
            context: Context,
            callback: RoomDatabase.Callback
        ): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(callback)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}