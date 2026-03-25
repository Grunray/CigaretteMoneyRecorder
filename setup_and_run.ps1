# 烟消费记录应用 - 完整设置和运行脚本 (PowerShell版本)
# 功能: 打开Android Studio -> 等待Gradle同步 -> 提供运行选项

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  烟消费记录应用 - 完整设置脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# 步骤1: 打开Android Studio
Write-Host "[步骤 1/3] 打开Android Studio..." -ForegroundColor Yellow
& "$PSScriptRoot\open_android_studio.ps1"
Write-Host ""

# 等待用户确认Gradle同步完成
Write-Host "[步骤 2/3] 等待Gradle同步..." -ForegroundColor Yellow
Write-Host "请在Android Studio中等待Gradle同步完成" -ForegroundColor White
Write-Host ""
$syncComplete = Read-Host "Gradle同步是否已完成? (Y/N)"

if ($syncComplete -ne "Y" -and $syncComplete -ne "y") {
    Write-Host "请等待Gradle同步完成后再继续" -ForegroundColor Yellow
    exit 0
}

Write-Host ""
Write-Host "[步骤 3/3] 运行选项" -ForegroundColor Yellow
Write-Host ""
Write-Host "请选择操作:" -ForegroundColor Cyan
Write-Host "  1. 连接Android设备" -ForegroundColor White
Write-Host "  2. 启动Android模拟器" -ForegroundColor White
Write-Host "  3. 直接运行应用（如果已连接设备）" -ForegroundColor White
Write-Host "  4. 仅打开Android Studio（已完成）" -ForegroundColor White
Write-Host ""

$choice = Read-Host "请输入选项 (1-4)"

switch ($choice) {
    "1" {
        Write-Host "正在检查已连接的设备..." -ForegroundColor Yellow
        $devices = adb devices
        Write-Host $devices
        Write-Host ""
        Write-Host "如果没有设备，请:" -ForegroundColor Yellow
        Write-Host "  1. 用USB连接Android设备" -ForegroundColor White
        Write-Host "  2. 在设备上启用USB调试" -ForegroundColor White
        Write-Host "  3. 运行 'adb devices' 确认设备已连接" -ForegroundColor White
    }
    "2" {
        Write-Host "正在查找可用的模拟器..." -ForegroundColor Yellow
        $emulators = & "$env:ANDROID_HOME\emulator\emulator" -list-avds 2>$null
        if ($emulators) {
            Write-Host "可用的模拟器:" -ForegroundColor Green
            Write-Host $emulators
            Write-Host ""
            $emulatorName = Read-Host "请输入要启动的模拟器名称"
            Write-Host "正在启动模拟器: $emulatorName" -ForegroundColor Yellow
            Start-Process -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", $emulatorName
        } else {
            Write-Host "[警告] 未找到模拟器，请在Android Studio中创建AVD" -ForegroundColor Red
        }
    }
    "3" {
        Write-Host "正在检查设备连接..." -ForegroundColor Yellow
        $devices = adb devices | Select-String "device$"
        if ($devices) {
            Write-Host "设备已连接，可以在Android Studio中点击运行按钮" -ForegroundColor Green
            Write-Host "或者运行: ./gradlew installDebug" -ForegroundColor Yellow
        } else {
            Write-Host "[错误] 未检测到已连接的设备" -ForegroundColor Red
            Write-Host "请先连接设备或启动模拟器" -ForegroundColor Yellow
        }
    }
    "4" {
        Write-Host "Android Studio已打开，可以开始开发了！" -ForegroundColor Green
    }
    default {
        Write-Host "无效选项" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "脚本执行完成！" -ForegroundColor Green

