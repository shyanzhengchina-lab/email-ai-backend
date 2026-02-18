#!/bin/bash

# Email AI Backend API 测试脚本

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "Email AI Backend API 测试"
echo "=========================================="
echo ""

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local name=$1
    local method=$2
    local endpoint=$3
    local data=$4

    echo -e "${YELLOW}测试: ${name}${NC}"
    echo "请求: ${method} ${endpoint}"

    if [ -z "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X ${method} "${BASE_URL}${endpoint}" -H "Content-Type: application/json")
    else
        response=$(curl -s -w "\n%{http_code}" -X ${method} "${BASE_URL}${endpoint}" -H "Content-Type: application/json" -d "${data}")
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "${GREEN}✓ 成功 (HTTP ${http_code})${NC}"
        echo "响应: ${body}" | jq '.' 2>/dev/null || echo "${body}"
    else
        echo -e "${RED}✗ 失败 (HTTP ${http_code})${NC}"
        echo "响应: ${body}"
    fi
    echo ""
}

# 检查服务是否运行
echo "检查服务状态..."
if ! curl -s "${BASE_URL}/actuator/health" > /dev/null 2>&1; then
    echo -e "${RED}错误: 服务未运行，请先启动应用${NC}"
    echo "启动命令: cd email-ai-backend && mvn spring-boot:run"
    exit 1
fi
echo -e "${GREEN}✓ 服务正在运行${NC}"
echo ""

# 1. 测试添加邮箱账号
echo "=========================================="
echo "1. 邮箱账号管理测试"
echo "=========================================="
echo ""

# 注意：这里需要替换为真实的邮箱和授权码
test_api "添加QQ邮箱账号" "POST" "/api/accounts" '{
  "email": "test@qq.com",
  "authCode": "your-auth-code-here"
}'

# 2. 获取所有账号
test_api "获取所有账号" "GET" "/api/accounts"

# 3. 获取单个账号（假设ID为1）
test_api "获取账号详情" "GET" "/api/accounts/1"

# 4. 测试邮件列表
echo "=========================================="
echo "2. 邮件管理测试"
echo "=========================================="
echo ""

test_api "获取邮件列表" "GET" "/api/emails?accountId=1&page=0&size=10"

test_api "获取未读邮件数" "GET" "/api/emails/unread-count?accountId=1"

# 5. 测试邮件详情（假设ID为1）
test_api "获取邮件详情" "GET" "/api/emails/1"

# 6. 标记为已读
test_api "标记邮件为已读" "PUT" "/api/emails/1/read"

# 7. AI 功能测试
echo "=========================================="
echo "3. AI 功能测试"
echo "=========================================="
echo ""

test_api "分析单封邮件" "POST" "/api/ai/analyze/1"

test_api "获取AI统计信息" "GET" "/api/ai/stats/1"

test_api "批量分析未处理邮件" "POST" "/api/ai/batch-analyze?accountId=1"

# 8. 按分类查询
echo "=========================================="
echo "4. 分类和优先级测试"
echo "=========================================="
echo ""

test_api "获取工作类邮件" "GET" "/api/emails/by-category?accountId=1&category=工作"

test_api "获取高优先级邮件" "GET" "/api/emails/by-priority?accountId=1&minPriority=4"

# 9. 手动同步
echo "=========================================="
echo "5. 同步功能测试"
echo "=========================================="
echo ""

test_api "手动同步邮件" "POST" "/api/accounts/1/sync"

echo "=========================================="
echo "测试完成！"
echo "=========================================="
