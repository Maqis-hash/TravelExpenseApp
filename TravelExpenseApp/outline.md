# 差旅报销记账 App - 项目大纲

## 项目信息
- **应用名称**: 差旅报销记账
- **包名**: com.example.travelexpense
- **最小 SDK**: 24 (Android 7.0)
- **目标 SDK**: 34 (Android 14)
- **语言**: Kotlin
- **UI 框架**: Jetpack Compose
- **构建工具**: Gradle 8.2 + AGP 8.1
- **JDK**: 17

## 功能模块

### 1. 主界面 (MainActivity)
- 底部导航栏 (4个标签页)
- 导航路由管理

### 2. 今日记账页面 (TodayScreen)
- 添加多条报销记录
- 表单字段：日期、类型、金额、备注、发票文件、里程照片、其他截图
- MLKit 智能识别火车票/打车票
- 数据保存到 Room 数据库

### 3. 日历视图页面 (CalendarScreen)
- 垂直滚动的月份网格
- 有记录日期显示绿色圆点
- 点击日期弹出 BottomSheet 显示当天记录
- 支持编辑已有记录

### 4. 发票/照片页面 (DocumentsScreen)
- 按日期+类型分组的瀑布流展示
- 支持多选批量导出
- 文件复制到指定目录

### 5. 导出页面 (ExportScreen)
- 选择月份生成 Excel (.xlsx)
- 表头与河南乔坤报销模板一致
- 自动汇总金额
- 打包发票文件为 zip

### 6. 设置页面 (SettingsScreen)
- Google Drive 登录和备份
- 每日提醒设置
- 图片/PDF 压缩设置
- 微信分享选项

## 技术栈

### 核心依赖
- Jetpack Compose BOM
- Room (数据库)
- Apache POI (Excel 处理)
- Coil (图片加载)
- MLKit TextRecognition
- Google Drive API

### 数据模型
- ExpenseEntity: 报销记录主表
- ExpenseType: 报销类型枚举
- AttachmentEntity: 附件文件表

### 文件结构
```
app/src/main/java/com/example/travelexpense/
├── MainActivity.kt
├── data/
│   ├── database/
│   │   ├── ExpenseDatabase.kt
│   │   ├── dao/
│   │   │   ├── ExpenseDao.kt
│   │   │   └── AttachmentDao.kt
│   │   └── entity/
│   │       ├── ExpenseEntity.kt
│   │       └── AttachmentEntity.kt
│   ├── model/
│   │   ├── ExpenseType.kt
│   │   └── ExpenseSummary.kt
│   └── repository/
│       └── ExpenseRepository.kt
├── ui/
│   ├── navigation/
│   │   └── AppNavigation.kt
│   ├── screens/
│   │   ├── TodayScreen.kt
│   │   ├── CalendarScreen.kt
│   │   ├── DocumentsScreen.kt
│   │   ├── ExportScreen.kt
│   │   └── SettingsScreen.kt
│   ├── components/
│   │   ├── ExpenseForm.kt
│   │   ├── CalendarGrid.kt
│   │   └── FilePicker.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── utils/
│   ├── MLKitHelper.kt
│   ├── ExcelGenerator.kt
│   ├── FileExporter.kt
│   └── NotificationHelper.kt
└── res/
    ├── values/
    │   ├── strings.xml
    │   ├── colors.xml
    │   └── themes.xml
    └── values-night/
        ├── colors.xml
        └── themes.xml
```

## 数据库设计

### ExpenseEntity
- id: Long (主键)
- date: String (yyyy-MM-dd)
- type: String (报销类型)
- amount: Double (金额)
- startLocation: String? (出发地)
- endLocation: String? (目的地)
- transport: String? (交通工具)
- accommodationDays: Int? (住宿天数)
- accommodationFee: Double? (住宿费)
- entertainmentFee: Double? (招待费)
- otherFee: Double? (其他费用)
- remark: String? (备注)
- createdAt: Long (创建时间)
- updatedAt: Long (更新时间)

### AttachmentEntity
- id: Long (主键)
- expenseId: Long (外键)
- fileType: String (发票/里程/截图)
- filePath: String (文件路径)
- originalName: String (原始文件名)
- createdAt: Long (创建时间)

## 导出格式

### Excel 表头
- 起止日期 (出发/到达)
- 起止地点 (出发地/目的地)
- 交通工具
- 金额
- 核准金额
- 住宿天数
- 住宿费
- 招待费
- 其他
- 合计
- 备注

### 文件命名规则
- 图片: yyyy-MM-dd_HH-mm-ss_原名
- PDF: 保留原名
- 导出 zip: 月份_ExpenseExport.zip