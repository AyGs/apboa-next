#!/bin/bash
# ============================================================
# 纯 Java 启动脚本（无 Docker）
# 用法:
#   bash start.sh              # 启动全部
#   bash start.sh console      # 只启动/重启 console
#   bash start.sh runtime     # 只启动/重启 runtime
#
# 指定 Java 路径: 修改下面的 JAVA 变量
# ============================================================
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
JARS_DIR="$SCRIPT_DIR/jars"
LOGS_DIR="$SCRIPT_DIR/logs"
PIDS_DIR="$SCRIPT_DIR/pids"

mkdir -p "$LOGS_DIR" "$PIDS_DIR"

# ============================================================
# 指定 Java 路径（修改这里）
# ============================================================
JAVA="/usr/bin/java"
# 如果用特定版本，例如：
# JAVA="/usr/lib/jvm/java-21-openjdk/bin/java"

# ============================================================
# JVM 内存（可按需调整）
# ============================================================
CONSOLE_OPTS="-Xms512m -Xmx2g"
RUNTIME_OPTS="-Xms1g -Xmx4g"
PROXY_OPTS="-Xms256m -Xmx1g"
FILE_OPTS="-Xms256m -Xmx1g"
WEBSOCKET_OPTS="-Xms256m -Xmx1g"

# ============================================================
# 中间件地址（按实际修改）
# ============================================================
export MYSQL_HOST="192.168.0.35"
export MYSQL_PORT="3306"
export MYSQL_DATABASE="apboa_next"
export MYSQL_USER="yice"
export MYSQL_PASSWORD="CHANGE_ME"

export REDIS_HOST="192.168.0.36"
export REDIS_PORT="16379"
export REDIS_PASSWORD="CHANGE_ME"
export REDIS_DATABASE="7"

export PGVECTOR_HOST="192.168.0.36"
export PGVECTOR_PORT="25432"
export PGVECTOR_DATABASE="apboa_vector"
export PGVECTOR_USER="postgres"
export PGVECTOR_PASSWORD="CHANGE_ME"

# IMPORTANT: Generate a unique secret! Example: openssl rand -base64 32
export JWT_SECRET="CHANGE_ME_GENERATE_WITH_openssl_rand_base64_32"

# 各模块互相访问用本机 IP（直接跑在宿主机上）
export CONSOLE_HOST="127.0.0.1"
export RUNTIME_HOST="127.0.0.1"
export PROXY_HOST="127.0.0.1"
export WEBSOCKET_HOST="127.0.0.1"
export WEBSOCKET_PORT="23064"
export SHELL_PROXY_ENABLED="true"

# ============================================================
# 函数
# ============================================================

# 检查 Java 是否存在
check_java() {
    if [ ! -x "$JAVA" ]; then
        echo "✗ Java 不存在: $JAVA"
        echo "  请修改 start.sh 中的 JAVA 变量"
        exit 1
    fi
    echo "  Java: $($JAVA -version 2>&1 | head -1)"
}

# 检查 JAR 是否存在
check_jar() {
    local jar="$JARS_DIR/$1"
    if [ ! -f "$jar" ]; then
        echo "✗ JAR 不存在: $jar"
        echo "  请先编译并拷贝 JAR 到 jars/ 目录"
        exit 1
    fi
}

# 检查端口是否可达
probe() {
    local host=$1 port=$2
    timeout 3 bash -c "echo > /dev/tcp/$host/$port" 2>/dev/null
}

# 停止已有进程（按 PID 文件）
stop_pid() {
    local name=$1
    local pidfile="$PIDS_DIR/${name}.pid"
    if [ -f "$pidfile" ]; then
        local pid=$(cat "$pidfile")
        if kill -0 "$pid" 2>/dev/null; then
            echo "  → 停止旧进程 (PID $pid)"
            kill "$pid" 2>/dev/null || true
            sleep 2
            # 还没停掉就强制 kill
            kill -0 "$pid" 2>/dev/null && kill -9 "$pid" 2>/dev/null || true
        fi
        rm -f "$pidfile"
    fi
}

# 启动单个模块
start_module() {
    local name=$1 jarfile=$2 opts=$3 extra_env=$4
    local pidfile="$PIDS_DIR/${name}.pid"
    local logfile="$LOGS_DIR/${name}.log"

    stop_pid "$name"

    # 设置额外环境变量（若有）
    if [ -n "$extra_env" ]; then
        eval "export $extra_env"
    fi

    echo "  → 启动 $name (port $5)"
    nohup "$JAVA" $opts \
        -Dspring.profiles.active=docker \
        -Dserver.port=$5 \
        -jar "$JARS_DIR/$jarfile" \
        > "$logfile" 2>&1 &

    local pid=$!
    echo "$pid" > "$pidfile"
    echo "  PID: $pid  日志: $logfile"
}

# 等待端口就绪
wait_for_port() {
    local port=$1 name=$2
    local i=0
    while ! probe 127.0.0.1 "$port" 2>/dev/null; do
        sleep 1
        i=$((i+1))
        if [ $i -gt 30 ]; then
            echo "  ✗ $name 端口 $port 超时未就绪"
            return 1
        fi
    done
    echo "  ✓ $name 端口 $port 已就绪"
}

# ============================================================
# 各模块启动函数
# ============================================================

start_console() {
    check_jar runner-console.jar
    start_module "console" "runner-console.jar" "$CONSOLE_OPTS" "" 23060
    wait_for_port 23060 "console"
}

start_runtime() {
    check_jar runner-runtime.jar
    start_module "runtime" "runner-runtime.jar" "$RUNTIME_OPTS" "" 23061
    wait_for_port 23061 "runtime"
}

start_proxy() {
    check_jar runner-proxy.jar
    start_module "proxy" "runner-proxy.jar" "$PROXY_OPTS" "" 23062
    wait_for_port 23062 "proxy"
}

start_file() {
    check_jar runner-file.jar
    # file 模块需要知道自己端口（用于心跳上报）和 console 地址
    local env="SERVER_PORT=23063"
    start_module "file" "runner-file.jar" "$FILE_OPTS" "$env" 23063
    wait_for_port 23063 "file"
}

start_websocket() {
    check_jar runner-websocket.jar
    local env="SERVER_PORT=23064"
    start_module "websocket" "runner-websocket.jar" "$WEBSOCKET_OPTS" "$env" 23064
    wait_for_port 23064 "websocket"
}

# ============================================================
# 主逻辑
# ============================================================

TARGET="${1:-all}"

# 检查 Java
check_java

# 检查 JAR 文件（按需）
case "$TARGET" in
    all)
        for j in runner-console.jar runner-runtime.jar runner-proxy.jar runner-file.jar runner-websocket.jar; do
            check_jar "$j"
        done
        ;;
    console)    check_jar runner-console.jar ;;
    runtime)    check_jar runner-runtime.jar ;;
    proxy)      check_jar runner-proxy.jar ;;
    file)       check_jar runner-file.jar ;;
    websocket)  check_jar runner-websocket.jar ;;
esac

# 中间件连通性检查（all 时才检查）
if [ "$TARGET" = "all" ]; then
    echo "=== 检查中间件 ==="
    for p in "$MYSQL_HOST:$MYSQL_PORT" "$REDIS_HOST:$REDIS_PORT"; do
        H="${p%%:*}"; P="${p##*:}"
        if probe "$H" "$P"; then
            echo "  ✓ $H:$P"
        else
            echo "  ✗ $H:$P 不可达"
            exit 1
        fi
    done
    echo ""
fi

echo "=== 启动: $TARGET ==="
case "$TARGET" in
    all)
        # 启动顺序: console → runtime → proxy → file → websocket
        start_console
        start_runtime
        start_proxy
        start_file
        start_websocket
        ;;
    console)    start_console ;;
    runtime)    start_runtime ;;
    proxy)      start_proxy ;;
    file)       start_file ;;
    websocket)  start_websocket ;;
    *)
        echo "用法: bash start.sh [all|console|runtime|proxy|file|websocket]"
        exit 1
        ;;
esac

echo ""
echo "=== 状态 ==="
bash "$SCRIPT_DIR/status.sh"
