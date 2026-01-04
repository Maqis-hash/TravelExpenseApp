package com.example.travelexpense.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import java.util.regex.Pattern
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * MLKit 文字识别帮助类
 * 用于识别火车票、打车票等票据中的关键信息
 */
object MLKitHelper {
    
    private const val TAG = "MLKitHelper"
    
    // 金额正则表达式
    private val AMOUNT_PATTERN = Pattern.compile("(\\d+\\.\\d{1,2})")
    private val AMOUNT_PATTERN_2 = Pattern.compile("(\\d+)")
    
    // 日期正则表达式
    private val DATE_PATTERN = Pattern.compile("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})")
    private val DATE_PATTERN_2 = Pattern.compile("(\\d{1,2})[-/](\\d{1,2})")
    
    // 地点正则表达式（简化版）
    private val LOCATION_PATTERN = Pattern.compile("([一-龥]{2,6}(?:市|县|区|站))")
    
    /**
     * 识别结果数据类
     */
    data class RecognitionResult(
        val amount: String? = null,
        val date: String? = null,
        val startLocation: String? = null,
        val endLocation: String? = null,
        val isSuccess: Boolean = amount != null || date != null
    )
    
    /**
     * 从图片URI识别文字
     */
    suspend fun recognizeFromUri(context: Context, imageUri: Uri): RecognitionResult {
        return try {
            val bitmap = getBitmapFromUri(context, imageUri)
            if (bitmap != null) {
                recognizeFromBitmap(bitmap)
            } else {
                RecognitionResult()
            }
        } catch (e: Exception) {
            Log.e(TAG, "识别失败", e)
            RecognitionResult()
        }
    }
    
    /**
     * 从Bitmap识别文字
     */
    suspend fun recognizeFromBitmap(bitmap: Bitmap): RecognitionResult {
        return suspendCoroutine { continuation ->
            try {
                val image = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        val result = parseRecognitionResult(visionText.text)
                        continuation.resume(result)
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "识别失败", e)
                        continuation.resume(RecognitionResult())
                    }
            } catch (e: Exception) {
                Log.e(TAG, "识别异常", e)
                continuation.resume(RecognitionResult())
            }
        }
    }
    
    /**
     * 从图片路径识别文字
     */
    suspend fun recognizeFromPath(imagePath: String): RecognitionResult {
        return try {
            val bitmap = BitmapFactory.decodeFile(imagePath)
            if (bitmap != null) {
                recognizeFromBitmap(bitmap)
            } else {
                RecognitionResult()
            }
        } catch (e: Exception) {
            Log.e(TAG, "识别失败", e)
            RecognitionResult()
        }
    }
    
    /**
     * 从URI获取Bitmap
     */
    private fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } catch (e: Exception) {
            Log.e(TAG, "获取图片失败", e)
            null
        }
    }
    
    /**
     * 解析识别结果
     */
    private fun parseRecognitionResult(text: String): RecognitionResult {
        val lines = text.split("\n")
        
        var amount: String? = null
        var date: String? = null
        var startLocation: String? = null
        var endLocation: String? = null
        
        // 解析金额
        for (line in lines) {
            val amountMatch = AMOUNT_PATTERN.matcher(line)
            if (amountMatch.find()) {
                amount = amountMatch.group(1)
                break
            }
        }
        
        // 如果没找到带小数的金额，尝试找整数金额
        if (amount == null) {
            for (line in lines) {
                if (line.contains("金额") || line.contains("¥") || line.contains("元")) {
                    val amountMatch2 = AMOUNT_PATTERN_2.matcher(line.replace("[^\\d]".toRegex(), ""))
                    if (amountMatch2.find()) {
                        amount = amountMatch2.group(1)
                        break
                    }
                }
            }
        }
        
        // 解析日期
        for (line in lines) {
            val dateMatch = DATE_PATTERN.matcher(line)
            if (dateMatch.find()) {
                val year = dateMatch.group(1)
                val month = dateMatch.group(2).padStart(2, '0')
                val day = dateMatch.group(3).padStart(2, '0')
                date = "$year-$month-$day"
                break
            }
        }
        
        // 如果没找到完整日期，尝试找月-日格式
        if (date == null) {
            for (line in lines) {
                val dateMatch2 = DATE_PATTERN_2.matcher(line)
                if (dateMatch2.find()) {
                    val month = dateMatch2.group(1).padStart(2, '0')
                    val day = dateMatch2.group(2).padStart(2, '0')
                    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                    date = "$currentYear-$month-$day"
                    break
                }
            }
        }
        
        // 解析起止地点
        val locations = mutableListOf<String>()
        for (line in lines) {
            val locationMatch = LOCATION_PATTERN.matcher(line)
            while (locationMatch.find()) {
                locations.add(locationMatch.group(1))
            }
        }
        
        // 根据上下文判断起止地点
        if (locations.size >= 2) {
            startLocation = locations[0]
            endLocation = locations[1]
        } else if (locations.size == 1) {
            // 如果只找到一个地点，可能是目的地
            endLocation = locations[0]
        }
        
        // 特殊处理火车票格式
        if (text.contains("火车票") || text.contains("高铁票")) {
            parseTrainTicket(lines, amount, date, startLocation, endLocation)
        }
        
        // 特殊处理打车票格式
        if (text.contains("出租车") || text.contains("打车") || text.contains("滴滴")) {
            parseTaxiReceipt(lines, amount, date, startLocation, endLocation)
        }
        
        return RecognitionResult(
            amount = amount,
            date = date,
            startLocation = startLocation,
            endLocation = endLocation
        )
    }
    
    /**
     * 解析火车票格式
     */
    private fun parseTrainTicket(
        lines: List<String>,
        amount: String?,
        date: String?,
        startLocation: String?,
        endLocation: String?
    ): RecognitionResult {
        // 火车票通常有明确的起点和终点格式
        var resultAmount = amount
        var resultDate = date
        var resultStart = startLocation
        var resultEnd = endLocation
        
        for ((index, line) in lines.withIndex()) {
            // 查找"始发改签"等关键字后的地点
            if (line.contains("始发") || line.contains("出发")) {
                val nextLine = lines.getOrNull(index + 1)
                if (nextLine != null) {
                    val locationMatch = LOCATION_PATTERN.matcher(nextLine)
                    if (locationMatch.find()) {
                        resultStart = locationMatch.group(1)
                    }
                }
            }
            
            // 查找"到达"等关键字后的地点
            if (line.contains("到达") || line.contains("终点")) {
                val nextLine = lines.getOrNull(index + 1)
                if (nextLine != null) {
                    val locationMatch = LOCATION_PATTERN.matcher(nextLine)
                    if (locationMatch.find()) {
                        resultEnd = locationMatch.group(1)
                    }
                }
            }
            
            // 查找票价
            if (line.contains("票价") || line.contains("¥")) {
                val amountMatch = AMOUNT_PATTERN.matcher(line)
                if (amountMatch.find()) {
                    resultAmount = amountMatch.group(1)
                }
            }
        }
        
        return RecognitionResult(
            amount = resultAmount,
            date = resultDate,
            startLocation = resultStart,
            endLocation = resultEnd
        )
    }
    
    /**
     * 解析打车票格式
     */
    private fun parseTaxiReceipt(
        lines: List<String>,
        amount: String?,
        date: String?,
        startLocation: String?,
        endLocation: String?
    ): RecognitionResult {
        var resultAmount = amount
        var resultDate = date
        var resultStart = startLocation
        var resultEnd = endLocation
        
        for (line in lines) {
            // 打车票通常有明确的金额标识
            if (line.contains("总金额") || line.contains("合计") || line.contains("金额")) {
                val amountMatch = AMOUNT_PATTERN.matcher(line)
                if (amountMatch.find()) {
                    resultAmount = amountMatch.group(1)
                }
            }
            
            // 查找上车、下车地点
            if (line.contains("上车") || line.contains("起点")) {
                val locationMatch = LOCATION_PATTERN.matcher(line)
                if (locationMatch.find()) {
                    resultStart = locationMatch.group(1)
                }
            }
            
            if (line.contains("下车") || line.contains("终点")) {
                val locationMatch = LOCATION_PATTERN.matcher(line)
                if (locationMatch.find()) {
                    resultEnd = locationMatch.group(1)
                }
            }
        }
        
        return RecognitionResult(
            amount = resultAmount,
            date = resultDate,
            startLocation = resultStart,
            endLocation = resultEnd
        )
    }
    
    /**
     * 智能识别票据类型
     */
    fun detectDocumentType(text: String): DocumentType {
        return when {
            text.contains("火车票") || text.contains("高铁票") || 
            text.contains("乘车") || text.contains("车次") -> DocumentType.TRAIN_TICKET
            
            text.contains("出租车") || text.contains("打车") || 
            text.contains("滴滴") || text.contains("优步") -> DocumentType.TAXI_RECEIPT
            
            text.contains("酒店") || text.contains("住宿") || 
            text.contains("宾馆") || text.contains("房费") -> DocumentType.HOTEL_RECEIPT
            
            text.contains("餐饮") || text.contains("餐费") || 
            text.contains("招待") || text.contains("宴请") -> DocumentType.DINING_RECEIPT
            
            else -> DocumentType.OTHER
        }
    }
}

/**
 * 文档类型枚举
 */
enum class DocumentType {
    TRAIN_TICKET,      // 火车票
    TAXI_RECEIPT,      // 打车票
    HOTEL_RECEIPT,     // 酒店发票
    DINING_RECEIPT,    // 餐饮发票
    OTHER              // 其他
}