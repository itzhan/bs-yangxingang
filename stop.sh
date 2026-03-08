#!/bin/bash
# 停止所有服务
PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "正在停止所有服务..."

for pidfile in .pid_backend .pid_frontend .pid_admin; do
  if [ -f "$PROJECT_DIR/$pidfile" ]; then
    PID=$(cat "$PROJECT_DIR/$pidfile")
    if kill -0 "$PID" 2>/dev/null; then
      kill "$PID" 2>/dev/null
      echo "已停止 $pidfile (PID: $PID)"
    fi
    rm -f "$PROJECT_DIR/$pidfile"
  fi
done

# 额外清理可能的残留进程
pkill -f "spring-boot:run.*graduate-secondhand" 2>/dev/null || true
pkill -f "vite.*frontend" 2>/dev/null || true
pkill -f "vite.*admin" 2>/dev/null || true

echo "✅ 所有服务已停止"
