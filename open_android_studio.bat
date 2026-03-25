@echo off
chcp 65001 >nul
echo ========================================
echo   烟消费记录应用 - Android Studio启动脚本
echo ========================================
echo.

REM 让IDE使用Android Studio自带JBR（更稳定，避免IDE运行时告警）
REM Gradle使用的JDK仍由gradle.properties中的org.gradle.java.home控制
echo [0/4] IDE运行时使用Android Studio bundled JBR
echo.

REM 获取当前脚本所在目录（项目根目录）
set "PROJECT_DIR=%~dp0"
REM 移除末尾反斜杠（如果存在）
if "%PROJECT_DIR:~-1%"=="\" set "PROJECT_DIR=%PROJECT_DIR:~0,-1%"
echo [1/4] 项目目录: "%PROJECT_DIR%"
echo.

REM 检查Android Studio是否已安装
echo [2/4] 检查Android Studio安装路径...
set "AS_PATH="

REM 常见的Android Studio安装路径（优先检查D盘）
if exist "D:\Program Files\Android\Android Studio\bin\studio64.exe" (
    set "AS_PATH=D:\Program Files\Android\Android Studio\bin\studio64.exe"
    echo 找到Android Studio: "%AS_PATH%"
) else if exist "C:\Program Files\Android\Android Studio\bin\studio64.exe" (
    set "AS_PATH=C:\Program Files\Android\Android Studio\bin\studio64.exe"
    echo 找到Android Studio: "%AS_PATH%"
) else if exist "C:\Program Files (x86)\Android\Android Studio\bin\studio64.exe" (
    set "AS_PATH=C:\Program Files (x86)\Android\Android Studio\bin\studio64.exe"
    echo 找到Android Studio: "%AS_PATH%"
) else if exist "%LOCALAPPDATA%\Programs\Android\Android Studio\bin\studio64.exe" (
    set "AS_PATH=%LOCALAPPDATA%\Programs\Android\Android Studio\bin\studio64.exe"
    echo 找到Android Studio: "%AS_PATH%"
) else (
    echo [警告] 未找到Android Studio，请手动指定路径
    echo 或者将Android Studio添加到系统PATH环境变量中
    echo.
    echo 请手动打开Android Studio，然后选择项目目录:
    echo %PROJECT_DIR%
    pause
    exit /b 1
)

echo.
echo [3/4] 检查项目文件...
if not exist "%PROJECT_DIR%\settings.gradle.kts" (
    echo [错误] 未找到settings.gradle.kts，请确认当前目录是否正确
    pause
    exit /b 1
)
echo 项目文件检查通过
echo.

echo [4/4] 启动Android Studio并打开项目...
echo.
echo 提示: 
echo   - Android Studio启动后，请等待Gradle同步完成
echo   - 首次打开可能需要下载依赖，请耐心等待
echo   - 同步完成后，可以连接设备或启动模拟器运行应用
echo.

REM 启动Android Studio并打开项目（使用引号确保路径被正确处理）
start "" "%AS_PATH%" "%PROJECT_DIR%"

echo.
echo Android Studio正在启动...
echo 如果Android Studio没有自动打开项目，请手动选择:
echo %PROJECT_DIR%
echo.
echo 脚本执行完成！
timeout /t 3 >nul

