package com.example.travelexpense.utils

import android.content.Context
import com.example.travelexpense.data.database.entity.ExpenseEntity
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

/**
 * Excel 生成器
 * 生成与河南乔坤报销模板格式一致的Excel文件
 */
object ExcelGenerator {
    
    /**
     * 生成报销单Excel文件
     */
    fun generateExpenseExcel(
        context: Context,
        yearMonth: String,
        expenses: List<ExpenseEntity>
    ): File {
        // 创建工作簿
        val workbook = XSSFWorkbook()
        
        // 创建样式
        val headerStyle = createHeaderStyle(workbook)
        val dataStyle = createDataStyle(workbook)
        val dateStyle = createDateStyle(workbook)
        val amountStyle = createAmountStyle(workbook)
        
        // 创建工作表
        val sheet = workbook.createSheet("差旅费报销单")
        
        // 设置列宽
        setColumnWidths(sheet)
        
        // 创建标题行
        createTitleRow(sheet, workbook, yearMonth)
        
        // 创建表头行
        createHeaderRow(sheet, headerStyle)
        
        // 创建数据行
        createDataRows(sheet, expenses, dataStyle, dateStyle, amountStyle)
        
        // 创建合计行
        createTotalRow(sheet, expenses, headerStyle, amountStyle)
        
        // 保存文件
        val fileName = "差旅费报销单_${yearMonth}.xlsx"
        val exportDir = FileHelper.getPublicDocumentsDir()
        val file = File(exportDir, fileName)
        
        FileOutputStream(file).use { outputStream ->
            workbook.write(outputStream)
        }
        
        workbook.close()
        return file
    }
    
    /**
     * 设置列宽
     */
    private fun setColumnWidths(sheet: Sheet) {
        sheet.setColumnWidth(0, 12 * 256)  // 出发日期
        sheet.setColumnWidth(1, 12 * 256)  // 到达日期
        sheet.setColumnWidth(2, 12 * 256)  // 出发地
        sheet.setColumnWidth(3, 12 * 256)  // 目的地
        sheet.setColumnWidth(4, 10 * 256)  // 交通工具
        sheet.setColumnWidth(5, 10 * 256)  // 金额
        sheet.setColumnWidth(6, 10 * 256)  // 核准金额
        sheet.setColumnWidth(7, 10 * 256)  // 出发地里程数
        sheet.setColumnWidth(8, 10 * 256)  // 目的地里程数
        sheet.setColumnWidth(9, 10 * 256)  // 实际里程数
        sheet.setColumnWidth(10, 10 * 256) // 报销油费
        sheet.setColumnWidth(11, 8 * 256)  // 住宿天数
        sheet.setColumnWidth(12, 10 * 256) // 住宿费
        sheet.setColumnWidth(13, 10 * 256) // 住宿费核准
        sheet.setColumnWidth(14, 10 * 256) // 招待费
        sheet.setColumnWidth(15, 10 * 256) // 招待费核准
        sheet.setColumnWidth(16, 10 * 256) // 其他费用项目
        sheet.setColumnWidth(17, 10 * 256) // 其他金额
        sheet.setColumnWidth(18, 10 * 256) // 其他核准
        sheet.setColumnWidth(19, 12 * 256) // 合计
        sheet.setColumnWidth(20, 20 * 256) // 备注
        sheet.setColumnWidth(21, 10 * 256) // 反馈结果
    }
    
    /**
     * 创建标题行
     */
    private fun createTitleRow(sheet: Sheet, workbook: Workbook, yearMonth: String) {
        // 公司名称
        val titleRow = sheet.createRow(0)
        val titleCell = titleRow.createCell(0)
        titleCell.setCellValue("河南乔坤/程道/程胜生物技术有限公司")
        titleCell.cellStyle = createCompanyTitleStyle(workbook)
        sheet.addMergedRegion(org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 21))
        
        // 报销单标题
        val formTitleRow = sheet.createRow(1)
        val formTitleCell = formTitleRow.createCell(0)
        formTitleCell.setCellValue("差旅费报销单")
        formTitleCell.cellStyle = createFormTitleStyle(workbook)
        sheet.addMergedRegion(org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, 21))
        
        // 部门信息
        val deptRow = sheet.createRow(4)
        deptRow.createCell(0).setCellValue("部门：")
        deptRow.createCell(1).setCellValue("市场售后部")
        deptRow.createCell(17).setCellValue("报销时间:")
        deptRow.createCell(18).setCellValue(yearMonth)
        
        // 出差人信息
        val personRow = sheet.createRow(7)
        personRow.createCell(0).setCellValue("出差人姓名：")
        personRow.createCell(1).setCellValue("请输入姓名")
        personRow.createCell(17).setCellValue("职务：")
        personRow.createCell(18).setCellValue("售前工程师")
    }
    
    /**
     * 创建表头行
     */
    private fun createHeaderRow(sheet: Sheet, headerStyle: CellStyle) {
        val headerRow = sheet.createRow(10)
        
        val headers = arrayOf(
            "起止日期", "", "起止地点", "", "交通工具", "金额", "核准金额",
            "自驾里程费用", "", "", "", "住宿费", "", "", "招待费", "", "其他", "", "", "合计", "备注（出差事由等）", "反馈结果"
        )
        
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }
        
        // 第二行表头
        val subHeaderRow = sheet.createRow(11)
        val subHeaders = arrayOf(
            "出发", "到达", "出发地", "目的地", "", "", "", "出发地里程数", "目的地里程数", "实际里程数", "报销油费",
            "天数", "金额", "核准金额", "金额", "核准金额", "费用项目", "金额", "核准金额", "", "", ""
        )
        
        subHeaders.forEachIndexed { index, header ->
            val cell = subHeaderRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }
    }
    
    /**
     * 创建数据行
     */
    private fun createDataRows(
        sheet: Sheet,
        expenses: List<ExpenseEntity>,
        dataStyle: CellStyle,
        dateStyle: CellStyle,
        amountStyle: CellStyle
    ) {
        var currentRow = 12
        
        expenses.forEach { expense ->
            val row = sheet.createRow(currentRow++)
            
            // 出发日期
            row.createCell(0).apply {
                setCellValue(expense.date)
                cellStyle = dateStyle
            }
            
            // 到达日期（同出发日期）
            row.createCell(1).apply {
                setCellValue(expense.date)
                cellStyle = dateStyle
            }
            
            // 出发地
            row.createCell(2).apply {
                setCellValue(expense.startLocation ?: "")
                cellStyle = dataStyle
            }
            
            // 目的地
            row.createCell(3).apply {
                setCellValue(expense.endLocation ?: "")
                cellStyle = dataStyle
            }
            
            // 交通工具
            row.createCell(4).apply {
                setCellValue(expense.transport ?: "")
                cellStyle = dataStyle
            }
            
            // 金额
            row.createCell(5).apply {
                setCellValue(expense.amount)
                cellStyle = amountStyle
            }
            
            // 核准金额（留空）
            row.createCell(6).setCellValue("")
            
            // 里程相关字段（根据类型填充）
            if (expense.type == "SELF_DRIVE") {
                // 这里需要根据实际情况填充里程数据
            }
            
            // 住宿费
            expense.accommodationFee?.let { fee ->
                row.createCell(12).apply {
                    setCellValue(fee)
                    cellStyle = amountStyle
                }
            }
            
            // 招待费
            expense.entertainmentFee?.let { fee ->
                row.createCell(14).apply {
                    setCellValue(fee)
                    cellStyle = amountStyle
                }
            }
            
            // 其他费用
            expense.otherFee?.let { fee ->
                row.createCell(17).apply {
                    setCellValue(fee)
                    cellStyle = amountStyle
                }
            }
            
            // 合计
            row.createCell(19).apply {
                setCellValue(expense.calculateTotal())
                cellStyle = amountStyle
            }
            
            // 备注
            var remark = expense.remark ?: ""
            if (expense.hasPdfAttachment()) {
                remark += "(含 PDF 发票)"
            }
            row.createCell(20).apply {
                setCellValue(remark)
                cellStyle = dataStyle
            }
            
            // 反馈结果（留空）
            row.createCell(21).setCellValue("")
        }
    }
    
    /**
     * 创建合计行
     */
    private fun createTotalRow(
        sheet: Sheet,
        expenses: List<ExpenseEntity>,
        headerStyle: CellStyle,
        amountStyle: CellStyle
    ) {
        val totalRow = sheet.createRow(sheet.lastRowNum + 2)
        
        // 合计标签
        totalRow.createCell(0).apply {
            setCellValue("合计")
            cellStyle = headerStyle
        }
        
        // 合并合计标签单元格
        sheet.addMergedRegion(org.apache.poi.ss.util.CellRangeAddress(totalRow.rowNum, totalRow.rowNum, 0, 4))
        
        // 计算各项合计
        val totalAmount = expenses.sumOf { it.amount }
        val totalAccommodation = expenses.sumOf { it.accommodationFee ?: 0.0 }
        val totalEntertainment = expenses.sumOf { it.entertainmentFee ?: 0.0 }
        val totalOther = expenses.sumOf { it.otherFee ?: 0.0 }
        val grandTotal = expenses.sumOf { it.calculateTotal() }
        
        // 金额合计
        totalRow.createCell(5).apply {
            setCellValue(totalAmount)
            cellStyle = amountStyle
        }
        
        // 住宿费合计
        totalRow.createCell(12).apply {
            setCellValue(totalAccommodation)
            cellStyle = amountStyle
        }
        
        // 招待费合计
        totalRow.createCell(14).apply {
            setCellValue(totalEntertainment)
            cellStyle = amountStyle
        }
        
        // 其他费用合计
        totalRow.createCell(17).apply {
            setCellValue(totalOther)
            cellStyle = amountStyle
        }
        
        // 总计
        totalRow.createCell(19).apply {
            setCellValue(grandTotal)
            cellStyle = amountStyle
        }
        
        // 大写金额行
        val capitalRow = sheet.createRow(totalRow.rowNum + 2)
        capitalRow.createCell(0).apply {
            setCellValue("总计支出人民币大写金额：")
            cellStyle = headerStyle
        }
        sheet.addMergedRegion(org.apache.poi.ss.util.CellRangeAddress(capitalRow.rowNum, capitalRow.rowNum, 0, 3))
    }
    
    /**
     * 创建表头样式
     */
    private fun createHeaderStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            
            setFont(workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 10
            })
        }
    }
    
    /**
     * 创建数据样式
     */
    private fun createDataStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
        }
    }
    
    /**
     * 创建日期样式
     */
    private fun createDateStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            dataFormat = workbook.createDataFormat().getFormat("yyyy.MM.dd")
        }
    }
    
    /**
     * 创建金额样式
     */
    private fun createAmountStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.RIGHT
            verticalAlignment = VerticalAlignment.CENTER
            borderTop = BorderStyle.THIN
            borderBottom = BorderStyle.THIN
            borderLeft = BorderStyle.THIN
            borderRight = BorderStyle.THIN
            dataFormat = workbook.createDataFormat().getFormat("#,##0.00")
        }
    }
    
    /**
     * 创建公司标题样式
     */
    private fun createCompanyTitleStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            setFont(workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 16
            })
        }
    }
    
    /**
     * 创建表单标题样式
     */
    private fun createFormTitleStyle(workbook: Workbook): CellStyle {
        return workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            setFont(workbook.createFont().apply {
                bold = true
                fontHeightInPoints = 14
            })
        }
    }
}

/**
 * 扩展函数：判断是否有PDF附件
 */
private fun ExpenseEntity.hasPdfAttachment(): Boolean {
    // 实际实现需要从数据库查询附件
    return false
}