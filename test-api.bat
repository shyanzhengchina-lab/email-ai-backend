@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM Email AI Backend API 测试脚本 (Windows)

set BASE_URL=http://localhost:8080

echo ==========================================
echo Email AI Backend API 测试
echo ==========================================
echo.

REM 检查 curl 是否可用
where curl >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误: curl 未安装，请先安装 curl
    exit /b 1
)

echo 检查服务状态...
curl -s %BASE_URL%/actuator/health >nul 2>nul
if %errorlevel% neq 0 (
    echo 错误: 服务未运行，请先启动应用
    echo 启动命令: cd email-ai-backend ^&^& mvn spring-boot:run
    exit /b 1
)
echo ✓ 服务正在运行
echo.

REM 1. 邮箱账号管理测试
echo ==========================================
echo 1. 邮箱账号管理测试
echo ==========================================
echo.

echo 测试: 获取所有账号
curl -X GET "%BASE_URL%/api/accounts" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 添加邮箱账号 (需要修改为真实邮箱和授权码)
echo 请手动执行以下命令:
echo curl -X POST "%BASE_URL%/api/accounts" -H "Content-Type: application/json" -d "{\"email\":\"your-email@qq.com\",\"authCode\":\"your-auth-code\"}"
echo.

REM 2. 邮件管理测试
echo ==========================================
echo 2. 邮件管理测试
echo ==========================================
echo.

echo 测试: 获取邮件列表
curl -X GET "%BASE_URL%/api/emails?accountId=1&page=0&size=10" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 获取未读邮件数
curl -X GET "%BASE_URL%/api/emails/unread-count?accountId=1" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 获取邮件详情 (ID=1)
curl -X GET "%BASE_URL%/api/emails/1" -H "Content-Type: application/json"
echo.
echo.

REM 3. AI 功能测试
echo ==========================================
echo 3. AI 功能测试
echo ==========================================
echo.

echo 测试: 获取AI统计信息
curl -X GET "%BASE_URL%/api/ai/stats/1" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 分析单封邮件 (ID=1)
curl -X POST "%BASE_URL%/api/ai/analyze/1" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 批量分析未处理邮件
curl -X POST "%BASE_URL%/api/ai/batch-analyze?accountId=1" -H "Content-Type: application/json"
echo.
echo.

REM 4. 分类和优先级测试
echo ==========================================
echo 4. 分类和优先级测试
echo ==========================================
echo.

echo 测试: 获取工作类邮件
curl -X GET "%BASE_URL%/api/emails/by-category?accountId=1&category=工作" -H "Content-Type: application/json"
echo.
echo.

echo 测试: 获取高优先级邮件
curl -X GET "%BASE_URL%/api/emails/by-priority?accountId=1&minPriority=4" -H "Content-Type: application/json"
echo.
echo.

REM 5. 同步功能测试
echo ==========================================
echo 5. 同步功能测试
echo ==========================================
echo.

echo 测试: 手动同步邮件
curl -X POST "%BASE_URL%/api/accounts/1/sync" -H "Content-Type: application/json"
echo.
echo.

echo ==========================================
echo 测试完成！
echo ==========================================

pause
