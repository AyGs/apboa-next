#!/bin/bash
# ============================================================
# 停止脚本（纯 Java 版，无 Docker）
# 用法:
#   bash stop.sh              # 停止全部
#   bash stop.sh console      # 只停止 console
#   bash stop.sh runtime     # 只停止 runtime
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PIDS_DIR="$SCRIPT_DIR/pids"

get_pidfile() {
    case "$1" in
        all)         echo console runtime proxy file websocket ;;
        console)     echo console ;;
        runtime)     echo runtime ;;
        proxy)       echo proxy ;;
        file)        echo file ;;
        websocket)   echo websocket ;;
        *) echo "用法: bash stop.sh [all|console|runtime|proxy|file|websocket]" >&2; exit 1 ;;
    esac
}

TARGET="${1:-all}"
NAMES=$(get_pidfile "$TARGET")

echo "=== 停止: $TARGET ==="

for name in $NAMES; do
    pidfile="$PIDS_DIR/${name}.pid"
    if [ -f "$pidfile" ]; then
        pid=$(cat "$pidfile")
        if kill -0 "$pid" 2>/dev/null; then
            echo "  → 停止 $name (PID $pid)"
            kill "$pid" 2>/dev/null || true
            sleep 2
            # 还没停掉就强制 kill
            kill -0 "$pid" 2>/dev/null && kill -9 "$pid" 2>/dev/null || true
            echo "  ✓ $name 已停止"
        else
            echo "  - $name 进程已不存在 (旧 PID $pid)"
        fi
        rm -f "$pidfile"
    else
        echo "  - $name 无 PID 文件（未运行？）"
    fi
done

echo ""
echo "=== 剩余 apboa Java 进程 ==="
ps aux | grep '[j]ava.*runner-' || echo "  (无)"
