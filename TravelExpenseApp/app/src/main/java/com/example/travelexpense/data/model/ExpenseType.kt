package com.example.travelexpense.data.model

import androidx.annotation.StringRes
import com.example.travelexpense.R

/**
 * 报销类型枚举
 * 对应不同类型的差旅费用
 */
enum class ExpenseType(
    @StringRes val labelResId: Int,
    val hasLocation: Boolean = false,  // 是否有起止地点
    val hasTransport: Boolean = false, // 是否有交通工具
    val hasAccommodation: Boolean = false, // 是否有住宿信息
    val hasMileage: Boolean = false    // 是否有里程信息
) {
    TRAIN(
        labelResId = R.string.type_train,
        hasLocation = true,
        hasTransport = true
    ),
    
    TAXI(
        labelResId = R.string.type_taxi,
        hasLocation = true,
        hasTransport = true
    ),
    
    ACCOMMODATION(
        labelResId = R.string.type_accommodation,
        hasLocation = true,
        hasAccommodation = true
    ),
    
    ALLOWANCE(
        labelResId = R.string.type_allowance
    ),
    
    ENTERTAINMENT(
        labelResId = R.string.type_entertainment,
        hasLocation = true
    ),
    
    OTHER(
        labelResId = R.string.type_other
    ),
    
    SELF_DRIVE(
        labelResId = R.string.type_self_drive,
        hasLocation = true,
        hasMileage = true
    );
    
    companion object {
        /**
         * 获取所有类型
         */
        fun getAllTypes(): List<ExpenseType> = values().toList()
        
        /**
         * 根据名称获取类型
         */
        fun fromName(name: String): ExpenseType? {
            return try {
                valueOf(name)
            } catch (e: IllegalArgumentException) {
                null
            }
        }
    }
}