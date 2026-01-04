package com.example.travelexpense.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.travelexpense.R

/**
 * 导航路由定义
 */
sealed class Screen(val route: String) {
    // 主界面路由
    object Today : Screen("today")
    object Calendar : Screen("calendar")
    object Documents : Screen("documents")
    object Export : Screen("export")
    object Settings : Screen("settings")
    
    // 子界面路由
    object AddExpense : Screen("add_expense")
    object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(expenseId: Long) = "edit_expense/$expenseId"
    }
    
    object ExpenseDetail : Screen("expense_detail/{expenseId}") {
        fun createRoute(expenseId: Long) = "expense_detail/$expenseId"
    }
    
    object DateRecords : Screen("date_records/{date}") {
        fun createRoute(date: String) = "date_records/$date"
    }
}

/**
 * 底部导航项数据类
 */
data class BottomNavItem(
    val route: String,
    @StringRes val labelResId: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

/**
 * 底部导航项配置
 */
val bottomNavItems = listOf(
    BottomNavItem(
        route = Screen.Today.route,
        labelResId = R.string.nav_today,
        icon = Icons.Default.EditNote,
        selectedIcon = Icons.Default.EditNote
    ),
    BottomNavItem(
        route = Screen.Calendar.route,
        labelResId = R.string.nav_calendar,
        icon = Icons.Default.CalendarMonth,
        selectedIcon = Icons.Default.CalendarMonth
    ),
    BottomNavItem(
        route = Screen.Documents.route,
        labelResId = R.string.nav_documents,
        icon = Icons.Default.PhotoLibrary,
        selectedIcon = Icons.Default.PhotoLibrary
    ),
    BottomNavItem(
        route = Screen.Export.route,
        labelResId = R.string.nav_export,
        icon = Icons.Default.FileDownload,
        selectedIcon = Icons.Default.FileDownload
    )
)

/**
 * 获取路由对应的导航项索引
 */
fun getBottomNavIndex(route: String?): Int {
    return bottomNavItems.indexOfFirst { it.route == route }
}

/**
 * 检查路由是否为底部导航项
 */
fun isBottomNavRoute(route: String?): Boolean {
    return bottomNavItems.any { it.route == route }
}