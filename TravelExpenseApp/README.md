# 差旅报销记账 App

一个功能完整的Android差旅报销管理应用，使用Kotlin + Jetpack Compose开发。

## 功能特性

### 📝 今日记账
- 添加多条报销记录
- 支持多种报销类型（火车/高铁、打车、住宿、差旅补助、招待、其他、自驾）
- 智能表单，根据类型动态显示字段
- 支持上传发票文件、里程照片、其他截图
- MLKit智能识别火车票和打车票信息

### 📅 日历视图
- 垂直滚动的月份网格
- 有记录日期显示绿色圆点标记
- 点击日期查看当天所有记录
- 支持在底部弹窗中编辑记录

### 📸 发票/照片管理
- 按日期+类型分组瀑布流展示
- 支持多选批量导出
- 图片自动压缩
- PDF文件保留原名
- 红色图标标识PDF文件

### 📊 数据导出
- 生成与河南乔坤报销模板格式一致的Excel文件
- 自动汇总金额
- 打包发票文件为zip格式
- 按「月份/日期_类型」子目录组织
- 图片文件命名规则：yyyy-MM-dd_HH-mm-ss_原名

### ☁️ 云端备份
- Google Drive集成
- 每月自动备份数据库和导出文件
- 支持手动同步
- 备份失败本地通知提醒

### ⚙️ 应用设置
- 每日21:00提醒填写
- 图片/PDF压缩设置
- 微信分享选项
- 深色模式支持

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **数据库**: Room
- **构建工具**: Gradle 8.2 + AGP 8.1
- **JDK**: 17

### 主要依赖

- **Compose BOM**: Jetpack Compose UI组件
- **Room**: 本地数据库
- **MLKit TextRecognition**: 文字识别
- **Google Drive API**: 云端备份
- **Apache POI**: Excel文件生成
- **Coil**: 图片加载
- **Accompanist**: Compose扩展库

## 项目结构

```
app/src/main/java/com/example/travelexpense/
├── MainActivity.kt              # 主活动
├── TravelExpenseApplication.kt   # 应用入口
├── data/                         # 数据层
│   ├── database/                 # 数据库
│   │   ├── ExpenseDatabase.kt
│   │   ├── dao/                  # 数据访问对象
│   │   │   ├── ExpenseDao.kt
│   │   │   └── AttachmentDao.kt
│   │   └── entity/               # 数据库实体
│   │       ├── ExpenseEntity.kt
│   │       └── AttachmentEntity.kt
│   ├── model/                    # 数据模型
│   │   └── ExpenseType.kt
│   └── repository/               # 数据仓库
│       └── ExpenseRepository.kt
├── ui/                           # UI层
│   ├── navigation/               # 导航
│   │   └── AppNavigation.kt
│   ├── screens/                  # 页面
│   │   ├── TodayScreen.kt
│   │   ├── CalendarScreen.kt
│   │   ├── DocumentsScreen.kt
│   │   ├── ExportScreen.kt
│   │   ├── SettingsScreen.kt
│   │   ├── AddExpenseScreen.kt
│   │   ├── EditExpenseScreen.kt
│   │   ├── ExpenseDetailScreen.kt
│   │   └── DateRecordsScreen.kt
│   ├── components/               # 组件
│   │   └── ExpenseForm.kt
│   └── theme/                    # 主题
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── utils/                        # 工具类
    ├── DateTimeHelper.kt
    ├── FileHelper.kt
    ├── MLKitHelper.kt
    ├── ExcelGenerator.kt
    ├── FileExporter.kt
    ├── NotificationHelper.kt
    └── GoogleDriveHelper.kt
```

## 数据库设计

### ExpenseEntity (报销记录)
- `id`: 主键
- `date`: 日期 (yyyy-MM-dd)
- `type`: 报销类型
- `amount`: 金额
- `startLocation/endLocation`: 起止地点
- `transport`: 交通工具
- `accommodationDays/fee`: 住宿信息
- `entertainmentFee/otherFee`: 其他费用
- `remark`: 备注

### AttachmentEntity (附件)
- `id`: 主键
- `expenseId`: 外键关联报销记录
- `fileType`: 文件类型 (发票/里程/截图)
- `filePath`: 文件路径
- `originalName`: 原始文件名
- `isPdf`: 是否为PDF文件

## 使用说明

### 开发环境配置
1. 安装 Android Studio (推荐最新版本)
2. 配置 JDK 17
3. 打开项目，等待Gradle同步完成

### 首次运行
1. 连接Android设备或启动模拟器
2. 点击运行按钮
3. 应用将自动安装并启动

### 主要功能使用

#### 添加报销记录
1. 点击底部导航"今日记账"
2. 点击右下角的"+"按钮
3. 填写表单信息
4. 选择上传相关附件
5. 点击保存

#### 使用MLKit识别
1. 在添加记录页面点击相机图标
2. 选择或拍摄票据照片
3. 系统自动识别金额、日期、起止地
4. 识别结果自动填充到表单中

#### 导出报销单
1. 点击底部导航"导出"
2. 选择要导出的月份
3. 点击"生成Excel"或"打包发票文件"
4. 文件将保存到Documents/Expense目录

#### Google Drive备份
1. 进入设置页面
2. 点击Google Drive登录
3. 授权应用访问Google Drive
4. 系统将在每月1日自动备份

## 文件导出路径

- **Excel文件**: `/Documents/Expense/差旅费报销单_YYYY-MM.xlsx`
- **发票打包**: `/Documents/ExpenseExport/YYYY-MM_ExpenseExport.zip`
- **应用数据**: `/Documents/Expense/`

## 权限说明

应用需要以下权限：
- **存储权限**: 保存和读取发票文件
- **相机权限**: 拍照上传发票
- **通知权限**: 发送每日提醒和备份失败通知
- **网络权限**: Google Drive备份功能

## 开发注意事项

1. **MLKit配置**: 需要在Firebase控制台配置项目
2. **Google Drive**: 需要配置Google Cloud项目并启用Drive API
3. **文件权限**: Android 11+需要特殊处理文件访问权限
4. **深色模式**: 所有UI组件都已适配深色模式

## 版本信息

- **版本**: 1.0.0
- **最小SDK**: 24 (Android 7.0)
- **目标SDK**: 34 (Android 14)
- **架构**: arm64-v8a, armeabi-v7a, x86, x86_64

## 更新日志

### v1.0.0 (2024-01-04)
- 初始版本发布
- 实现基础报销记录功能
- 集成MLKit文字识别
- 支持日历视图和发票管理
- 实现Excel导出和云端备份

## 许可证

本项目仅供学习和内部使用，请勿用于商业用途。

## 联系方式

如有问题或建议，请通过以下方式联系：
- Email: support@example.com
- GitHub: https://github.com/example/travelexpense

---

**注意**: 使用前请确保已配置好Google Drive API和Firebase项目。