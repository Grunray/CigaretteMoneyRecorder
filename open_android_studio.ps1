# 烟消费记录应用 - Android Studio启动脚本 (PowerShell版本)
# 使用方法: 右键点击此文件，选择"使用PowerShell运行"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  烟消费记录应用 - Android Studio启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 获取当前脚本所在目录（项目根目录）
$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Write-Host "[1/4] 项目目录: $projectDir" -ForegroundColor Green
Write-Host ""

# 检查Android Studio是否已安装
Write-Host "[2/4] 检查Android Studio安装路径..." -ForegroundColor Yellow

$asPaths = @(
    "D:\Program Files\Android\Android Studio\bin\studio64.exe",
    "C:\Program Files\Android\Android Studio\bin\studio64.exe",
    "C:\Program Files (x86)\Android\Android Studio\bin\studio64.exe",
    "$env:LOCALAPPDATA\Programs\Android\Android Studio\bin\studio64.exe"
)

$asPath = $null
foreach ($path in $asPaths) {
    if (Test-Path $path) {
        $asPath = $path
        Write-Host "找到Android Studio: $asPath" -ForegroundColor Green
        break
    }
}

if (-not $asPath) {
    # 尝试从环境变量中查找
    $asPath = Get-Command "studio64.exe" -ErrorAction SilentlyContinue
    if ($asPath) {
        $asPath = $asPath.Source
        Write-Host "从PATH中找到Android Studio: $asPath" -ForegroundColor Green
    } else {
        Write-Host "[警告] 未找到Android Studio，请手动指定路径" -ForegroundColor Red
        Write-Host "或者将Android Studio添加到系统PATH环境变量中" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "请手动打开Android Studio，然后选择项目目录:" -ForegroundColor Yellow
        Write-Host $projectDir -ForegroundColor Cyan
        Read-Host "按Enter键退出"
        exit 1
    }
}

Write-Host ""
Write-Host "[3/4] 检查项目文件..." -ForegroundColor Yellow
$settingsFile = Join-Path $projectDir "settings.gradle.kts"
if (-not (Test-Path $settingsFile)) {
    Write-Host "[错误] 未找到settings.gradle.kts，请确认当前目录是否正确" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}
Write-Host "项目文件检查通过" -ForegroundColor Green
Write-Host ""

Write-Host "[4/4] 启动Android Studio并打开项目..." -ForegroundColor Yellow
Write-Host ""
Write-Host "提示: " -ForegroundColor Cyan
Write-Host "  - Android Studio启动后，请等待Gradle同步完成" -ForegroundColor White
Write-Host "  - 首次打开可能需要下载依赖，请耐心等待" -ForegroundColor White
Write-Host "  - 同步完成后，可以连接设备或启动模拟器运行应用" -ForegroundColor White
Write-Host ""

# 启动Android Studio并打开项目（确保路径中的空格被正确处理）
try {
    # PowerShell会自动处理路径中的空格，但为了确保，我们显式添加引号
    $arguments = "`"$projectDir`""
    Start-Process -FilePath $asPath -ArgumentList $arguments
    Write-Host "Android Studio正在启动..." -ForegroundColor Green
    Write-Host ""
    Write-Host "如果Android Studio没有自动打开项目，请手动选择:" -ForegroundColor Yellow
    Write-Host $projectDir -ForegroundColor Cyan
    Write-Host ""
    Write-Host "脚本执行完成！" -ForegroundColor Green
} catch {
    Write-Host "[错误] 启动Android Studio失败: $_" -ForegroundColor Red
    Read-Host "按Enter键退出"
    exit 1
}

# 等待3秒后自动关闭（可选）
Start-Sleep -Seconds 3

