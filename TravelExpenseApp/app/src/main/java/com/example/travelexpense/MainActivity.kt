package com.example.travelexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.travelexpense.ui.navigation.*
import com.example.travelexpense.ui.screens.*
import com.example.travelexpense.ui.theme.TravelExpenseTheme
import com.example.travelexpense.data.repository.ExpenseRepository

/**
 * 主活动
 * 应用入口，负责导航和主题管理
 */
class MainActivity : ComponentActivity() {
    
    // 数据仓库（通过应用获取）
    private val repository by lazy {
        val app = application as TravelExpenseApplication
        ExpenseRepository(
            expenseDao = app.database.expenseDao(),
            attachmentDao = app.database.attachmentDao(),
            context = applicationContext
        )
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            TravelExpenseTheme {
                val navController = rememberNavController()
                
                // 观察当前路由
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                // 判断是否为底部导航页面
                val isBottomNavScreen = isBottomNavRoute(currentRoute)
                
                Scaffold(
                    bottomBar = {
                        if (isBottomNavScreen) {
                            BottomNavigationBar(
                                navController = navController,
                                currentRoute = currentRoute
                            )
                        }
                    }
                ) { innerPadding ->
                    NavigationHost(
                        navController = navController,
                        repository = repository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/**
 * 底部导航栏
 */
@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route
            
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // 弹出到起始目的地，避免堆叠
                            launchSingleTop = true
                            restoreState = true
                            
                            // 弹出到第一个底部导航页面
                            popUpTo(Screen.Today.route) {
                                saveState = true
                            }
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                        contentDescription = null
                    )
                },
                label = {
                    Text(text = stringResource(id = item.labelResId))
                },
                alwaysShowLabel = true
            )
        }
    }
}

/**
 * 导航宿主
 */
@Composable
fun NavigationHost(
    navController: NavHostController,
    repository: ExpenseRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Today.route,
        modifier = modifier
    ) {
        // 今日记账页面
        composable(Screen.Today.route) {
            TodayScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 日历视图页面
        composable(Screen.Calendar.route) {
            CalendarScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 发票照片页面
        composable(Screen.Documents.route) {
            DocumentsScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 导出页面
        composable(Screen.Export.route) {
            ExportScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 设置页面
        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 添加报销记录页面
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                navController = navController,
                repository = repository
            )
        }
        
        // 编辑报销记录页面
        composable(Screen.EditExpense.route) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId")?.toLongOrNull()
            if (expenseId != null) {
                EditExpenseScreen(
                    navController = navController,
                    repository = repository,
                    expenseId = expenseId
                )
            }
        }
        
        // 报销记录详情页面
        composable(Screen.ExpenseDetail.route) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId")?.toLongOrNull()
            if (expenseId != null) {
                ExpenseDetailScreen(
                    navController = navController,
                    repository = repository,
                    expenseId = expenseId
                )
            }
        }
        
        // 指定日期的记录列表页面
        composable(Screen.DateRecords.route) { backStackEntry ->
            val date = backStackEntry.arguments?.getString("date") ?: ""
            DateRecordsScreen(
                navController = navController,
                repository = repository,
                date = date
            )
        }
    }
}