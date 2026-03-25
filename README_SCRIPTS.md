# 脚本使用说明

本项目提供了几个便捷脚本来帮助您快速启动和运行Android应用。

## 脚本列表

### 1. `open_android_studio.bat` (Windows批处理脚本)
**最简单的方式** - 双击运行即可

- 自动检测Android Studio安装路径
- 自动打开项目
- 适用于Windows系统

**使用方法:**
1. 双击 `open_android_studio.bat` 文件
2. 等待Android Studio启动
3. 等待Gradle同步完成

### 2. `open_android_studio.ps1` (PowerShell脚本)
**功能更强大** - 右键选择"使用PowerShell运行"

- 自动检测Android Studio安装路径
- 彩色输出，更友好的提示
- 错误处理更完善

**使用方法:**
1. 右键点击 `open_android_studio.ps1`
2. 选择"使用PowerShell运行"
3. 如果遇到执行策略限制，运行:
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```

### 3. `setup_and_run.ps1` (完整设置脚本)
**最完整的流程** - 包含后续操作选项

- 打开Android Studio
- 等待Gradle同步
- 提供设备连接、模拟器启动等选项

**使用方法:**
1. 右键点击 `setup_and_run.ps1`
2. 选择"使用PowerShell运行"
3. 按照提示操作

## 常见问题

### Q: 脚本找不到Android Studio？
**A:** 请确保Android Studio已正确安装，或手动指定路径:
- 编辑脚本文件
- 修改 `AS_PATH` 变量为您的Android Studio安装路径

### Q: PowerShell脚本无法运行？
**A:** 可能是执行策略限制，运行以下命令:
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

### Q: Gradle同步失败？
**A:** 
1. 检查网络连接（需要下载依赖）
2. 确认Android SDK已正确配置
3. 在Android Studio中手动点击"Sync Project with Gradle Files"

### Q: 如何连接Android设备？
**A:**
1. 用USB连接设备
2. 在设备上启用"开发者选项"和"USB调试"
3. 运行 `adb devices` 确认设备已连接

## 手动操作步骤

如果脚本无法使用，可以手动操作:

1. **打开Android Studio**
   - 启动Android Studio
   - 选择 "Open" 或 "Open an Existing Project"
   - 选择项目根目录: `E:\Project\Cigarette Money Recorder`

2. **等待Gradle同步**
   - Android Studio会自动开始同步
   - 首次打开可能需要几分钟下载依赖
   - 等待底部状态栏显示 "Gradle sync finished"

3. **连接设备或启动模拟器**
   - 连接Android设备（USB调试）
   - 或创建/启动AVD模拟器

4. **运行应用**
   - 点击工具栏的绿色运行按钮
   - 或使用快捷键 `Shift+F10`

## 推荐工作流程

1. 首次使用: 运行 `open_android_studio.bat` 或 `open_android_studio.ps1`
2. 等待Gradle同步完成
3. 连接设备或启动模拟器
4. 点击运行按钮启动应用

## 注意事项

- 首次打开项目时，Gradle同步可能需要较长时间
- 确保已安装Android SDK（API 24及以上）
- 建议使用Android Studio最新版本
- 如果遇到问题，查看Android Studio的"Build"输出窗口获取详细错误信息

