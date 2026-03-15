#!/bin/bash
# ============================================================
# 毕业生闲置物品循环交易平台 — 一键启动脚本 (Mac/Linux)
# ============================================================
set -e

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; BLUE='\033[0;34m'; NC='\033[0m'
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  闲置物品循环交易平台 — 一键启动${NC}"
echo -e "${GREEN}============================================${NC}"

# 1. 环境检查
echo -e "\n${BLUE}[1/5] 检查环境...${NC}"
command -v java >/dev/null 2>&1 || { echo -e "${RED}✗ 未找到 Java，请先安装 JDK 17+${NC}"; exit 1; }
command -v node >/dev/null 2>&1 || { echo -e "${RED}✗ 未找到 Node.js，请先安装 Node.js 18+${NC}"; exit 1; }
command -v pnpm >/dev/null 2>&1 || { echo -e "${YELLOW}⚠ 未找到 pnpm，正在安装...${NC}"; npm install -g pnpm; }
echo -e "${GREEN}✓ Java / Node.js / pnpm 就绪${NC}"

# 2. 检查 MySQL 数据库
echo -e "\n${BLUE}[2/5] 检查数据库...${NC}"
if command -v mysql >/dev/null 2>&1; then
  DB_EXISTS=$(mysql -u root -pab123168 -e "SHOW DATABASES LIKE 'graduate_secondhand';" 2>/dev/null | grep graduate_secondhand || true)
  if [ -z "$DB_EXISTS" ]; then
    echo -e "${YELLOW}⚠ 数据库不存在，正在导入...${NC}"
    mysql -u root -pab123168 --default-character-set=utf8mb4 < "$PROJECT_DIR/sql/init.sql"
    mysql -u root -pab123168 --default-character-set=utf8mb4 graduate_secondhand < "$PROJECT_DIR/sql/data.sql"
    echo -e "${GREEN}✓ 数据库导入完成${NC}"
  else
    echo -e "${GREEN}✓ 数据库已存在${NC}"
  fi
else
  echo -e "${YELLOW}⚠ 未找到 mysql 命令行，请手动导入 sql/init.sql 和 sql/data.sql${NC}"
fi

# 3. 安装依赖
echo -e "\n${BLUE}[3/5] 检查依赖...${NC}"
if [ ! -d "$PROJECT_DIR/frontend/node_modules" ]; then
  echo "安装前端依赖..."
  cd "$PROJECT_DIR/frontend" && npm install
fi
if [ ! -d "$PROJECT_DIR/admin/node_modules" ]; then
  echo "安装管理端依赖..."
  cd "$PROJECT_DIR/admin" && pnpm install
fi
echo -e "${GREEN}✓ 依赖就绪${NC}"

# 4. 启动服务
echo -e "\n${BLUE}[4/5] 启动服务...${NC}"

# 后端
cd "$PROJECT_DIR/backend"
echo -e "${YELLOW}启动后端 (端口 8086)...${NC}"
./mvnw spring-boot:run > "$PROJECT_DIR/logs/backend.log" 2>&1 &
echo $! > "$PROJECT_DIR/.pid_backend"

# 前端
cd "$PROJECT_DIR/frontend"
echo -e "${YELLOW}启动用户端前端 (端口 5173)...${NC}"
npm run dev > "$PROJECT_DIR/logs/frontend.log" 2>&1 &
echo $! > "$PROJECT_DIR/.pid_frontend"

# 管理端
cd "$PROJECT_DIR/admin"
echo -e "${YELLOW}启动管理端 (端口 8848)...${NC}"
pnpm run dev > "$PROJECT_DIR/logs/admin.log" 2>&1 &
echo $! > "$PROJECT_DIR/.pid_admin"

# 5. 等待就绪
echo -e "\n${BLUE}[5/5] 等待服务就绪...${NC}"
sleep 8

echo -e "\n${GREEN}============================================${NC}"
echo -e "${GREEN}  ✅ 所有服务已启动！${NC}"
echo -e "${GREEN}============================================${NC}"
echo -e ""
echo -e "  📦 后端 API:    ${BLUE}http://localhost:8086${NC}"
echo -e "  🌐 用户端前端:  ${BLUE}http://localhost:5173${NC}"
echo -e "  🔧 管理端后台:  ${BLUE}http://localhost:8848${NC}"
echo -e ""
echo -e "  测试账号:"
echo -e "    管理员: admin / 123456"
echo -e "    用户:   student1 ~ student20 / 123456"
echo -e ""
echo -e "  日志文件: logs/ 目录"
echo -e "  停止服务: ./stop.sh"
echo -e "  停止日志: Ctrl + C"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "${YELLOW}📋 实时日志输出 (Ctrl+C 停止查看日志，服务继续运行)${NC}"
echo ""
tail -f "$PROJECT_DIR/logs/backend.log" "$PROJECT_DIR/logs/frontend.log" "$PROJECT_DIR/logs/admin.log" 2>/dev/null
