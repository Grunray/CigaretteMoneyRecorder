# 烟消费记录应用

一个用于记录买烟消费的Android原生应用，使用Kotlin + Jetpack Compose开发。

## 功能特性

- ✅ 记录烟名、金额、数量和日期
- ✅ 日期筛选功能（年/月/日）
- ✅ 消费统计（次数、总数量、总金额、平均值等）
- ✅ 历史记录列表展示
- ✅ 美观的UI设计（遵循60-30-10配色规则）

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构**: MVVM
- **数据库**: Room (SQLite)
- **异步处理**: Kotlin Coroutines + Flow

## 项目结构

```
app/src/main/java/com/cigarette/recorder/
├── data/                    # 数据层
│   ├── CigaretteRecord.kt  # 数据实体
│   ├── CigaretteRecordDao.kt # DAO接口
│   ├── AppDatabase.kt      # 数据库
│   └── StatsData.kt        # 统计数据模型
├── repository/             # 数据仓库
│   └── RecordRepository.kt
├── ui/
│   ├── components/         # UI组件
│   │   ├── DateFilterSection.kt
│   │   ├── StatsCard.kt
│   │   ├── RecordItem.kt
│   │   ├── AddRecordButton.kt
│   │   ├── AddRecordBottomSheet.kt
│   │   └── BottomArc.kt
│   ├── screen/             # 屏幕
│   │   └── MainScreen.kt
│   ├── theme/              # 主题配置
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodel/          # ViewModel
│       └── RecordViewModel.kt
├── util/                   # 工具类
│   └── DateUtils.kt
└── MainActivity.kt         # 主Activity
```

## 配色方案

- **主色 (60%)**: #FFE601 - 背景色
- **辅助色 (30%)**: #340A96 - 标题、边框、导航栏
- **强调色 (10%)**: #C90062 - 按钮、金额高亮

## 构建说明

1. 使用Android Studio打开项目
2. 同步Gradle依赖
3. 连接Android设备或启动模拟器
4. 运行应用

## 最低要求

- Android SDK: 24 (Android 7.0)
- 目标SDK: 34 (Android 14)
- Kotlin: 1.9.20
- Compose: 2023.10.01

