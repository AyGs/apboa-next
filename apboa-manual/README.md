# apboa-manual — 纯 Java 手动部署

不用 Docker，直接用 `java -jar` 启动各模块。

## 目录结构

```
apboa-manual/
├── start.sh          # 启动脚本（纯 Java）
├── stop.sh           # 停止脚本
├── status.sh         # 状态检查
├── jars/             # 放入编译好的 JAR
├── logs/             # 运行日志（自动创建）
├── pids/             # PID 文件（自动创建）
├── conf/             # 配置参考（不需要复制到服务器）
└── web/              # 前端 dist（可选，用 nginx 托管）
```

## 编译（在本地 Mac 执行）

```bash
# JAR
cd /Users/st/work/git/apboa-next
mvn clean package -DskipTests
cp runner-console/target/runner-console.jar apboa-manual/jars/
cp runner-runtime/target/runner-runtime.jar apboa-manual/jars/
cp runner-proxy/target/runner-proxy.jar   apboa-manual/jars/
cp runner-file/target/runner-file.jar     apboa-manual/jars/
cp runner-websocket/target/runner-websocket.jar apboa-manual/jars/

# 前端
cd ui && pnpm install && pnpm run build:main
cp -r dist-main/* ../apboa-manual/web/
```

## 修改配置（在 start.sh 中）

| 变量 | 位置 | 说明 |
|------|------|------|
| `JAVA` | start.sh 第 12 行 | 指定 Java 路径 |
| `CONSOLE_OPTS` 等 | start.sh 第 17~21 行 | JVM 内存参数 |
| `MYSQL_HOST/PORT` | start.sh 第 27~28 行 | MySQL 地址 |
| `REDIS_HOST/PORT` | start.sh 第 32~33 行 | Redis 地址 |

## 服务器上执行

```bash
# 1. 把整个 apboa-manual/ 目录 scp 到服务器
scp -r apboa-manual/ root@192.168.0.36:/usr/local/apboa-manual/

# 2. 修改 start.sh 中的 JAVA 路径（服务器上的 Java 路径）
#    例如 JAVA="/usr/lib/jvm/java-21/bin/java"

# 3. 启动
cd /usr/local/apboa-manual
bash start.sh              # 全部
bash start.sh console     # 单模块重启

# 4. 查看状态
bash status.sh

# 5. 停止
bash stop.sh
```

## 前端访问

前端静态文件放在 `web/` 目录，用 nginx 托管：

```nginx
server {
    listen 23080;
    root /usr/local/apboa-manual/web;
    location / { try_files $uri $uri/ /index.html; }
    location /api/ { proxy_pass http://127.0.0.1:23060/; }
}
```

或直接用项目里的 `nginx.conf`：

```bash
nginx -c /usr/local/apboa-manual/nginx.conf
```

## 注意

- `start.sh` 只写不执行，由用户自己在服务器上跑
- `conf/` 目录是配置参考，不需要复制到服务器
- 各模块通过环境变量互相发现，都指向 `127.0.0.1`
