# PayNote — 支付通知自动记账

一个 Android Kotlin 应用，通过监听系统通知，自动识别并记录微信和支付宝的支付通知，实现自动化记账。

## 功能

- **自动监听**：实时监听微信/支付宝支付通知
- **金额提取**：自动识别通知中的金额、商户名称
- **来源区分**：标记每笔交易来自微信还是支付宝
- **统计概览**：今日/本周/本月交易统计
- **筛选查看**：按来源筛选交易记录
- **去重保护**：30秒内相同交易不重复记录

## 权限说明

### 通知读取权限

应用需要「通知读取权限」(Notification Listener Service) 才能读取支付通知。

**开启步骤：**

1. 打开系统 **设置**
2. 进入 **应用** → **特殊权限** → **通知读取权限**
3. 找到 **PayNote** 并开启开关

或直接在应用内点击「打开系统设置」按钮跳转。

> 注意：此权限仅用于读取通知内容，不会修改或删除任何通知。所有数据仅存储在本地设备上。

## 技术栈

| 技术 | 用途 |
|------|------|
| Kotlin | 开发语言 |
| Jetpack Compose | UI 框架 |
| Material 3 | UI 设计系统 |
| Room | 本地数据库 |
| Hilt | 依赖注入 |
| NotificationListenerService | 通知监听 |

## 构建

该项目配置了 **GitHub Actions** 自动构建，你不需要安装任何开发环境：

### 方案一：GitHub Actions 在线构建（推荐，无需本地环境）

1. 在 GitHub 上创建一个新仓库
2. 把项目文件推送到仓库的 `main` 分支
3. 进入 GitHub 仓库页面 → **Actions** → **Build APK** → **Run workflow**
4. 等待几分钟，构建完成后在 workflow 页面下载 **PayNote-Debug** 构件（APK 文件）
5. 把 APK 传到手机安装即可

```bash
# 推送项目到 GitHub
cd PayNote
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/你的用户名/PayNote.git
git push -u origin main
```

### 方案二：本地构建（需要 Android Studio 或 JDK + SDK）

```bash
./gradlew assembleDebug
# APK 路径: app/build/outputs/apk/debug/app-debug.apk
```

## 项目结构

```
app/src/main/java/com/paynote/app/
├── PayNoteApplication.kt        # Application 入口 (Hilt)
├── MainActivity.kt              # 主 Activity
├── data/
│   ├── model/
│   │   ├── Transaction.kt       # 枚举 + 通知原始数据类
│   │   └── TransactionEntity.kt # Room 实体
│   ├── db/
│   │   ├── AppDatabase.kt       # Room 数据库
│   │   └── TransactionDao.kt    # DAO 接口
│   └── repository/
│       └── TransactionRepository.kt  # 数据仓库
├── service/
│   ├── NotificationParser.kt    # 通知解析器 (金额/商户提取)
│   └── PaymentNotificationListener.kt  # 通知监听服务
├── ui/
│   ├── MainScreen.kt            # 主界面编排
│   ├── TransactionViewModel.kt  # ViewModel
│   ├── theme/
│   │   ├── Color.kt             # 颜色定义
│   │   └── Theme.kt             # Material3 主题
│   └── screen/
│       ├── TransactionListScreen.kt    # 交易列表
│       ├── PermissionGuideScreen.kt    # 权限引导
│       └── StatisticsCard.kt           # 统计卡片
└── di/
    └── AppModule.kt             # Hilt 依赖模块
```

## 典型通知格式

### 微信支付通知
```
收款方: xxx小店
¥25.00
```

### 支付宝通知
```
xxx向你付款
¥50.00
```
