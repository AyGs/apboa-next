#!/bin/bash
# ============================================================
# 状态检查脚本（纯 Java 版）
# 用法: bash status.sh
# ============================================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PIDS_DIR="$SCRIPT_DIR/pids"
LOGS_DIR="$SCRIPT_DIR/logs"

# 端口映射
declare -A PORTS=( [console]=23060 [runtime]=23061 [proxy]=23062 [file]=23063 [websocket]=23064 )

# 检查端口
probe() {
    local host=$1 port=$2
    timeout 2 bash -c "echo > /dev/tcp/$host/$port" 2>/dev/null
}

echo "=== apboa-manual 状态 ==="
echo ""

printf "%-12s %-8s %-10s %-20s %s\n" "模块" "状态" "PID" "端口" "日志"
echo "---------------------------------------------------------------"

for name in console runtime proxy file websocket; do
    pidfile="$PIDS_DIR/${name}.pid"
    port=${PORTS[$name]}
    logfile="$LOGS_DIR/${name}.log"

    # 读取 PID
    pid=""
    if [ -f "$pidfile" ]; then
        pid=$(cat "$pidfile")
    fi

    # 判断进程状态
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
        status="运行中"
        pid_display="$pid"
    elif [ -f "$pidfile" ]; then
        status="已停止"
        pid_display="(旧 $pid)"
    else
        status="未启动"
        pid_display="-"
    fi

    # 判断端口
    if probe 127.0.0.1 "$port" 2>/dev/null; then
        port_display=":$port ✓"
    else
        port_display=":$port ✗"
    fi

    # 日志大小
    if [ -f "$logfile" ]; then
        log_size=$(du -h "$logfile" 2>/dev/null | cut -f1)
        log_info="logs/${name}.log ($log_size)"
    else
        log_info="-"
    fi

    printf "%-12s %-10s %-12s %-18s %s\n" "$name" "$status" "$pid_display" "$port_display" "$log_info"
done

echo ""
echo "=== 所有 apboa Java 进程 ==="
ps aux | grep '[j]ava.*runner-' | awk '{printf "  PID=%-6s %s\n", $2, $NF}' || echo "  (无)"
