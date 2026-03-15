#!/bin/bash
# ============================================
# 毕业生闲置物品循环交易平台 - API联调测试脚本
# ============================================
# 用法: chmod +x test-api.sh && ./test-api.sh
# 前提: 后端服务已在 localhost:8086 运行，数据库已导入 init.sql + data.sql

BASE_URL="http://localhost:8086/api"
PASS=0
FAIL=0
TOTAL=0
SKIP=0

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color
BOLD='\033[1m'

# ---- 工具函数 ----
test_api() {
  local method="$1"
  local url="$2"
  local token="$3"
  local data="$4"
  local description="$5"
  local expect_code="${6:-200}"

  TOTAL=$((TOTAL + 1))

  # 构建 curl 命令
  local curl_args=(-s -w "\n%{http_code}" -X "$method" --globoff)
  curl_args+=(-H "Content-Type: application/json")

  if [ -n "$token" ]; then
    curl_args+=(-H "Authorization: Bearer $token")
  fi

  if [ -n "$data" ]; then
    curl_args+=(-d "$data")
  fi

  curl_args+=("${BASE_URL}${url}")

  # 执行请求
  local response
  response=$(curl "${curl_args[@]}" 2>/dev/null)
  local http_code
  http_code=$(echo "$response" | tail -1)
  local body
  body=$(echo "$response" | sed '$d')

  # 提取业务码
  local biz_code
  biz_code=$(echo "$body" | grep -o '"code":[0-9]*' | head -1 | cut -d: -f2)

  # 判断结果
  local status="FAIL"
  if [ "$http_code" = "200" ] && [ "$biz_code" = "200" ]; then
    status="PASS"
    PASS=$((PASS + 1))
    printf "  ${GREEN}✅ PASS${NC} [%s %s] %s\n" "$method" "$url" "$description"
  else
    FAIL=$((FAIL + 1))
    printf "  ${RED}❌ FAIL${NC} [%s %s] %s ${RED}(HTTP:%s BIZ:%s)${NC}\n" "$method" "$url" "$description" "$http_code" "$biz_code"
    # 打印错误详情（截取前200字符）
    echo "$body" | head -c 200
    echo ""
  fi

  # 返回 body 供后续使用
  echo "$body" > /tmp/api_test_last_response.json
}

skip_api() {
  local description="$1"
  SKIP=$((SKIP + 1))
  printf "  ${YELLOW}⏭️  SKIP${NC} %s\n" "$description"
}

extract_field() {
  local field="$1"
  grep -o "\"$field\":\"[^\"]*\"" /tmp/api_test_last_response.json | head -1 | cut -d'"' -f4
}

extract_number() {
  local field="$1"
  grep -o "\"$field\":[0-9]*" /tmp/api_test_last_response.json | head -1 | cut -d: -f2
}

print_section() {
  echo ""
  printf "${BOLD}${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"
  printf "${BOLD}${CYAN}  📦 %s${NC}\n" "$1"
  printf "${BOLD}${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"
}

# ============================================
# 开始测试
# ============================================
echo ""
printf "${BOLD}${CYAN}╔══════════════════════════════════════════════════╗${NC}\n"
printf "${BOLD}${CYAN}║  毕业生闲置物品循环交易平台 - API联调测试         ║${NC}\n"
printf "${BOLD}${CYAN}║  Backend: ${BASE_URL}                             ║${NC}\n"
printf "${BOLD}${CYAN}╚══════════════════════════════════════════════════╝${NC}\n"

# 检查后端服务是否在线
echo ""
printf "${YELLOW}⏳ 检查后端服务...${NC}\n"
if ! curl -s --connect-timeout 3 "$BASE_URL/categories" > /dev/null 2>&1; then
  printf "${RED}❌ 后端服务未启动！请先启动后端 (端口 8086)${NC}\n"
  exit 1
fi
printf "${GREEN}✅ 后端服务在线${NC}\n"

# ==============================
# 1. 认证模块
# ==============================
print_section "1. 认证模块 (Auth)"

# 1.1 管理员登录
test_api "POST" "/auth/login" "" '{"username":"admin","password":"123456"}' "管理员登录"
ADMIN_TOKEN=$(extract_field "token")
if [ -z "$ADMIN_TOKEN" ]; then
  printf "${RED}💀 无法获取管理员Token，后续测试将失败！${NC}\n"
fi

# 1.2 普通用户登录
test_api "POST" "/auth/login" "" '{"username":"student1","password":"123456"}' "普通用户登录 (student1)"
USER_TOKEN=$(extract_field "token")
if [ -z "$USER_TOKEN" ]; then
  printf "${RED}💀 无法获取用户Token，后续测试将失败！${NC}\n"
fi

# 1.3 第二个普通用户登录（用于买家操作）
test_api "POST" "/auth/login" "" '{"username":"student3","password":"123456"}' "普通用户登录 (student3)"
BUYER_TOKEN=$(extract_field "token")

# 1.4 注册新用户
TIMESTAMP=$(date +%s)
test_api "POST" "/auth/register" "" "{\"username\":\"testuser_${TIMESTAMP}\",\"password\":\"123456\",\"nickname\":\"测试用户\",\"phone\":\"13800000000\",\"email\":\"test@campus.edu\",\"studentId\":\"2025999001\",\"school\":\"郑州西亚斯学院\"}" "注册新用户"

# 1.5 获取当前用户信息
test_api "GET" "/auth/info" "$USER_TOKEN" "" "获取当前登录用户信息"

# ==============================
# 2. 用户模块
# ==============================
print_section "2. 用户模块 (User)"

test_api "GET" "/user/profile" "$USER_TOKEN" "" "获取个人资料"
test_api "PUT" "/user/profile" "$USER_TOKEN" '{"nickname":"张明远(已更新)","phone":"13912345601"}' "更新个人资料"
test_api "GET" "/user/2" "$USER_TOKEN" "" "按ID查询用户 (id=2)"

# ==============================
# 3. 分类模块（公共）
# ==============================
print_section "3. 分类模块 (Category - 公共)"

test_api "GET" "/categories" "" "" "获取所有分类"
test_api "GET" "/categories/1" "" "" "获取分类详情 (id=1 教材教辅)"

# ==============================
# 4. 公告模块（公共）
# ==============================
print_section "4. 公告模块 (Announcement - 公共)"

test_api "GET" "/announcements" "" "" "获取已发布公告列表"
test_api "GET" "/announcements/1" "" "" "获取公告详情 (id=1)"

# ==============================
# 5. 物品模块
# ==============================
print_section "5. 物品模块 (Item)"

test_api "GET" "/items" "" "" "获取物品列表（默认分页）"
test_api "GET" "/items?page=1&size=5&categoryId=1" "" "" "按分类筛选物品 (教材教辅)"
test_api "GET" "/items?keyword=MacBook" "" "" "按关键字搜索物品"
test_api "GET" "/items?status=1" "" "" "按状态筛选物品 (在售)"
test_api "GET" "/items/1" "" "" "获取物品详情 (id=1 高等数学)"
test_api "GET" "/items/3" "" "" "获取物品详情 (id=3 MacBook)"
test_api "GET" "/items/my" "$USER_TOKEN" "" "获取我的物品列表"
test_api "GET" "/items/my?status=1" "$USER_TOKEN" "" "获取我的在售物品"

# 5.2 发布物品
test_api "POST" "/items" "$USER_TOKEN" '{"title":"测试物品-Python编程教材","description":"Python编程从入门到实践第三版，全新未拆封","price":30.00,"originalPrice":79.00,"categoryId":1,"quality":9,"campusArea":"新郑校区","imageUrls":["/images/test.jpg"]}' "发布新物品"
NEW_ITEM_ID=$(extract_number "id")

# 5.3 更新物品
if [ -n "$NEW_ITEM_ID" ]; then
  test_api "PUT" "/items/$NEW_ITEM_ID" "$USER_TOKEN" '{"title":"测试物品-Python编程教材(已更新)","description":"Python编程从入门到实践第三版，全新未拆封，包邮","price":25.00,"originalPrice":79.00,"categoryId":1,"quality":9,"campusArea":"新郑校区"}' "更新物品"
  test_api "PUT" "/items/$NEW_ITEM_ID/off-shelf" "$USER_TOKEN" "" "下架物品"
  test_api "PUT" "/items/$NEW_ITEM_ID/re-list" "$USER_TOKEN" "" "重新上架物品"
else
  skip_api "更新/下架/上架物品 (发布失败，无物品ID)"
fi

# ==============================
# 6. 收藏模块
# ==============================
print_section "6. 收藏模块 (Favorite)"

test_api "POST" "/favorites/4" "$USER_TOKEN" "" "添加收藏 (物品4 iPad)"
test_api "GET" "/favorites/check/4" "$USER_TOKEN" "" "检查是否已收藏 (物品4)"
test_api "GET" "/favorites" "$USER_TOKEN" "" "获取我的收藏列表"
test_api "DELETE" "/favorites/4" "$USER_TOKEN" "" "取消收藏 (物品4)"
test_api "GET" "/favorites/check/4" "$USER_TOKEN" "" "再次检查是否已收藏（应为false）"

# ==============================
# 7. 订单模块
# ==============================
print_section "7. 订单模块 (Order)"

# 用 student3 (BUYER_TOKEN) 下单 student1 的在售物品
# 物品5 (小米台灯Pro, seller=student3/id=4, 在售) — 不能自己买自己的
# 物品8 (优衣库羽绒服, seller=student2/id=3, 在售) — student3可以买
test_api "POST" "/orders" "$BUYER_TOKEN" '{"itemId":8,"remark":"测试下单-羽绒服","address":"测试宿舍楼101"}' "创建订单 (student3购买物品8)"
NEW_ORDER_ID=$(extract_number "id")

if [ -n "$NEW_ORDER_ID" ]; then
  test_api "GET" "/orders/$NEW_ORDER_ID" "$BUYER_TOKEN" "" "查看订单详情"
  test_api "PUT" "/orders/$NEW_ORDER_ID/pay" "$BUYER_TOKEN" "" "支付订单"

  # 用卖家(student2, 需要登录) 发货
  test_api "POST" "/auth/login" "" '{"username":"student2","password":"123456"}' "卖家登录 (student2)"
  SELLER_TOKEN=$(extract_field "token")
  test_api "PUT" "/orders/$NEW_ORDER_ID/ship" "$SELLER_TOKEN" "" "卖家发货"

  # 买家确认收货
  test_api "PUT" "/orders/$NEW_ORDER_ID/confirm" "$BUYER_TOKEN" "" "买家确认收货"
else
  skip_api "订单流程测试 (创建订单失败，无订单ID)"
fi

# 再创建一笔用于取消测试
test_api "POST" "/orders" "$BUYER_TOKEN" '{"itemId":23,"remark":"测试取消订单","address":"测试地点"}' "创建第二笔订单 (用于取消)"
CANCEL_ORDER_ID=$(extract_number "id")
if [ -n "$CANCEL_ORDER_ID" ]; then
  test_api "PUT" "/orders/$CANCEL_ORDER_ID/cancel?reason=$(python3 -c 'import urllib.parse; print(urllib.parse.quote("测试取消"))')" "$BUYER_TOKEN" "" "取消订单"
else
  skip_api "取消订单测试 (创建失败)"
fi

# 查看我的订单
test_api "GET" "/orders/my" "$BUYER_TOKEN" "" "获取我的订单列表"
test_api "GET" "/orders/my?role=buyer" "$BUYER_TOKEN" "" "获取我的订单 (买家身份)"
test_api "GET" "/orders/my?role=seller" "$BUYER_TOKEN" "" "获取我的订单 (卖家身份)"
test_api "GET" "/orders/my?status=3" "$BUYER_TOKEN" "" "获取已完成订单"

# ==============================
# 8. 评价模块
# ==============================
print_section "8. 评价模块 (Review)"

# 使用已完成的新订单评价
if [ -n "$NEW_ORDER_ID" ]; then
  test_api "POST" "/reviews" "$BUYER_TOKEN" "{\"orderId\":$NEW_ORDER_ID,\"rating\":5,\"content\":\"测试评价，卖家发货很快，东西很好！\"}" "创建评价"
else
  skip_api "创建评价 (无已完成订单)"
fi

test_api "GET" "/reviews/user/2" "$USER_TOKEN" "" "查看用户评价 (user_id=2)"
test_api "GET" "/reviews/my" "$USER_TOKEN" "" "获取我的评价列表"

# ==============================
# 9. 交易历史模块
# ==============================
print_section "9. 交易历史模块 (TradeHistory)"

test_api "GET" "/trade-history/item/3" "" "" "查看物品流转链 (MacBook Air, 有交易记录)"
test_api "GET" "/trade-history/item/18" "" "" "查看物品流转链 (AirPods Pro, 两手交易)"

# ==============================
# 10. 管理员模块
# ==============================
print_section "10. 管理员模块 (Admin)"

# 10.1 统计
test_api "GET" "/admin/stats" "$ADMIN_TOKEN" "" "获取平台统计数据"

# 10.2 用户管理
test_api "GET" "/admin/users" "$ADMIN_TOKEN" "" "获取用户列表"
test_api "GET" "/admin/users?keyword=$(python3 -c 'import urllib.parse; print(urllib.parse.quote("张"))')" "$ADMIN_TOKEN" "" "搜索用户 (关键字=张)"
test_api "GET" "/admin/users?status=1" "$ADMIN_TOKEN" "" "筛选正常用户"

# 10.3 物品管理
test_api "GET" "/admin/items" "$ADMIN_TOKEN" "" "获取所有物品列表"
test_api "GET" "/admin/items?status=0" "$ADMIN_TOKEN" "" "获取待审核物品"
test_api "GET" "/admin/items?keyword=MacBook" "$ADMIN_TOKEN" "" "搜索物品 (MacBook)"
test_api "GET" "/admin/items?categoryId=1" "$ADMIN_TOKEN" "" "按分类筛选 (教材教辅)"

# 审核物品（审核测试新发布的物品）
if [ -n "$NEW_ITEM_ID" ]; then
  test_api "PUT" "/admin/items/$NEW_ITEM_ID/audit?status=1" "$ADMIN_TOKEN" "" "审核通过物品"
else
  skip_api "审核物品 (无测试物品ID)"
fi

# 10.4 订单管理
test_api "GET" "/admin/orders" "$ADMIN_TOKEN" "" "获取所有订单列表"
test_api "GET" "/admin/orders?status=3" "$ADMIN_TOKEN" "" "获取已完成订单"

# 10.5 评价管理
test_api "GET" "/admin/reviews" "$ADMIN_TOKEN" "" "获取所有评价列表"

# 10.6 公告管理
test_api "GET" "/admin/announcements" "$ADMIN_TOKEN" "" "获取公告管理列表"
test_api "POST" "/admin/announcements" "$ADMIN_TOKEN" '{"title":"测试公告-API联调","content":"这是一条通过API测试创建的公告，用于验证公告创建功能。","type":0,"isTop":0,"status":1}' "创建公告"
NEW_ANN_ID=$(extract_number "id")
if [ -n "$NEW_ANN_ID" ]; then
  test_api "PUT" "/admin/announcements/$NEW_ANN_ID" "$ADMIN_TOKEN" '{"title":"测试公告-API联调(已更新)","content":"公告内容已更新。","type":0,"isTop":1,"status":1}' "更新公告"
  test_api "DELETE" "/admin/announcements/$NEW_ANN_ID" "$ADMIN_TOKEN" "" "删除公告"
else
  skip_api "更新/删除公告 (创建失败)"
fi

# 10.7 分类管理
test_api "POST" "/admin/categories" "$ADMIN_TOKEN" '{"name":"测试分类-乐器","icon":"music","sortOrder":99}' "创建分类"
NEW_CAT_ID=$(extract_number "id")
if [ -n "$NEW_CAT_ID" ]; then
  test_api "PUT" "/admin/categories/$NEW_CAT_ID" "$ADMIN_TOKEN" '{"name":"测试分类-乐器(更新)","icon":"music-note","sortOrder":99}' "更新分类"
  test_api "DELETE" "/admin/categories/$NEW_CAT_ID" "$ADMIN_TOKEN" "" "删除分类"
else
  skip_api "更新/删除分类 (创建失败)"
fi

# 10.8 文件上传 (需要 multipart，仅做结构测试)
print_section "11. 文件上传 (Upload)"
skip_api "文件上传接口 (需要 multipart/form-data，跳过自动测试)"

# 10.9 清理测试数据
print_section "12. 清理测试数据"
# 测试物品有关联订单/评价，直接删除会报外键约束错误
# 每次测试前重新导入 init.sql + data.sql 即可
skip_api "清理测试数据 (测试物品有关联订单，重新导入数据库即可清理)"

# ============================================
# 测试汇总
# ============================================
echo ""
printf "${BOLD}${CYAN}╔══════════════════════════════════════════════════╗${NC}\n"
printf "${BOLD}${CYAN}║                  测试结果汇总                     ║${NC}\n"
printf "${BOLD}${CYAN}╠══════════════════════════════════════════════════╣${NC}\n"
printf "${BOLD}${CYAN}║${NC}  ${GREEN}✅ 通过: %-5s${NC}  ${RED}❌ 失败: %-5s${NC}  ${YELLOW}⏭️  跳过: %-5s${NC}${BOLD}${CYAN}║${NC}\n" "$PASS" "$FAIL" "$SKIP"
printf "${BOLD}${CYAN}║${NC}  📊 总计: %-5s                               ${BOLD}${CYAN}║${NC}\n" "$TOTAL"
printf "${BOLD}${CYAN}║${NC}  🎯 通过率: " 
if [ $TOTAL -gt 0 ]; then
  RATE=$((PASS * 100 / TOTAL))
  if [ $RATE -ge 90 ]; then
    printf "${GREEN}%s%%${NC}" "$RATE"
  elif [ $RATE -ge 70 ]; then
    printf "${YELLOW}%s%%${NC}" "$RATE"
  else
    printf "${RED}%s%%${NC}" "$RATE"
  fi
else
  printf "N/A"
fi
printf "                                    ${BOLD}${CYAN}║${NC}\n"
printf "${BOLD}${CYAN}╚══════════════════════════════════════════════════╝${NC}\n"
echo ""

# 退出码
if [ $FAIL -gt 0 ]; then
  exit 1
else
  exit 0
fi
