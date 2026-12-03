#!/bin/bash
# nginx 启停脚本（macOS）
#
# 用法：
#   ./nginx.sh start     启动
#   ./nginx.sh stop      停止（先优雅退出，15 秒不退再 SIGKILL）
#   ./nginx.sh restart   重启
#   ./nginx.sh status    查看状态
#   ./nginx.sh reload    重载配置（改完 conf/nginx.conf 后用）
#
# 先用 chmod +x nginx.sh 赋执行权限。
# 脚本固定使用本目录为 prefix、conf/nginx.conf 为配置，pid 与日志放在 logs/ 下。

set -u

cd "$(dirname "$0")" || exit 1
BASE="$PWD"
CONF="$BASE/conf/nginx.conf"
LOG_DIR="$BASE/logs"
PID_FILE="$LOG_DIR/nginx.pid"
PORT=80

NGINX_BIN=""

find_nginx() {
    [ -n "$NGINX_BIN" ] && return 0
    # 1) 目录内自带二进制（解压版） 2) PATH 3) brew 常见路径
    for c in "$BASE/nginx" "$BASE/sbin/nginx"; do
        [ -x "$c" ] && { NGINX_BIN="$c"; return 0; }
    done
    if command -v nginx >/dev/null 2>&1; then
        NGINX_BIN="$(command -v nginx)"
        return 0
    fi
    for c in /opt/homebrew/bin/nginx /usr/local/bin/nginx; do
        [ -x "$c" ] && { NGINX_BIN="$c"; return 0; }
    done
    return 1
}

# -g 里指定 pid 和日志位置，保证停止时能找到主进程，日志也留在项目内
ngx() {
    "$NGINX_BIN" -p "$BASE/" -c "$CONF" \
        -g "pid $PID_FILE; error_log $LOG_DIR/error.log warn;" "$@"
}

pid_of() {
    [ -f "$PID_FILE" ] || return 1
    local pid
    pid="$(tr -dc '0-9' < "$PID_FILE" 2>/dev/null)"
    [ -n "$pid" ] || return 1
    echo "$pid"
}

is_running() {
    local pid
    pid="$(pid_of)" || return 1
    kill -0 "$pid" 2>/dev/null
}

need_nginx() {
    find_nginx || {
        echo "[FAIL] 未找到 nginx。macOS 请先安装：brew install nginx"
        exit 1
    }
}

cmd_start() {
    need_nginx

    if is_running; then
        echo "[INFO] nginx 已在运行，master pid = $(pid_of)"
        return 0
    fi
    rm -f "$PID_FILE"
    mkdir -p "$LOG_DIR"

    if lsof -nP -iTCP:"$PORT" -sTCP:LISTEN >/dev/null 2>&1; then
        echo "[FAIL] 端口 $PORT 已被占用，nginx 无法监听："
        lsof -nP -iTCP:"$PORT" -sTCP:LISTEN | tail -n +2 | head -5
        echo "       先停掉占用进程，或修改 conf/nginx.conf 的 listen。"
        return 1
    fi

    if ! ngx -t >/tmp/nginx-conf-test.$$ 2>&1; then
        echo "[FAIL] 配置检查未通过："
        cat /tmp/nginx-conf-test.$$
        rm -f /tmp/nginx-conf-test.$$
        return 1
    fi
    rm -f /tmp/nginx-conf-test.$$

    if ! ngx 2>/tmp/nginx-start.$$; then
        echo "[FAIL] nginx 启动失败："
        cat /tmp/nginx-start.$$ 2>/dev/null
        tail -5 "$LOG_DIR/error.log" 2>/dev/null
        rm -f /tmp/nginx-start.$$
        echo "       若是 bind() to 0.0.0.0:$PORT failed (13: Permission denied)，用 sudo ./nginx.sh start"
        return 1
    fi
    rm -f /tmp/nginx-start.$$

    for _ in $(seq 1 50); do
        is_running && break
        sleep 0.1
    done

    if ! is_running; then
        echo "[FAIL] 进程未起来，日志："
        tail -10 "$LOG_DIR/error.log" 2>/dev/null
        return 1
    fi

    echo "[OK] nginx 已启动，master pid = $(pid_of)"
    local code
    code="$(curl -s -o /dev/null -m 3 -w '%{http_code}' "http://127.0.0.1:$PORT/" 2>/dev/null)"
    if [ "$code" = "200" ]; then
        echo "[OK] 首页 http://localhost:$PORT/ 返回 200"
    else
        echo "[WARN] 首页返回码 = ${code:-无响应}，检查 logs/error.log 与 html/sky 目录"
    fi
    echo "     停止：./nginx.sh stop"
}

cmd_stop() {
    need_nginx

    if ! is_running; then
        rm -f "$PID_FILE"
        echo "[INFO] nginx 未运行"
        return 0
    fi

    local pid
    pid="$(pid_of)"
    echo "正在停止 nginx (pid $pid) ..."
    ngx -s quit 2>/dev/null || kill -QUIT "$pid" 2>/dev/null

    for _ in $(seq 1 150); do
        kill -0 "$pid" 2>/dev/null || break
        sleep 0.1
    done

    if kill -0 "$pid" 2>/dev/null; then
        echo "优雅退出超时，发送 TERM ..."
        kill -TERM "$pid" 2>/dev/null
        sleep 1
    fi
    if kill -0 "$pid" 2>/dev/null; then
        echo "仍未退出，发送 KILL ..."
        kill -9 "$pid" 2>/dev/null
        sleep 1
    fi

    if kill -0 "$pid" 2>/dev/null; then
        echo "[FAIL] nginx 仍在运行，试试 sudo ./nginx.sh stop"
        return 1
    fi

    rm -f "$PID_FILE"
    echo "[OK] nginx 已停止，端口 $PORT 已释放"
}

cmd_status() {
    need_nginx
    if is_running; then
        echo "状态：运行中"
        echo "  master pid : $(pid_of)"
        echo "  二进制     : $NGINX_BIN"
        echo "  配置       : $CONF"
        echo "  首页       : http://localhost:$PORT/ (HTTP $(curl -s -o /dev/null -m 3 -w '%{http_code}' "http://127.0.0.1:$PORT/" 2>/dev/null))"
    else
        echo "状态：未运行"
    fi
    echo "  错误日志   : $LOG_DIR/error.log"
}

case "${1:-}" in
    start)   cmd_start ;;
    stop)    cmd_stop ;;
    restart) cmd_stop && cmd_start ;;
    status)  cmd_status ;;
    reload)  need_nginx; ngx -s reload && echo "[OK] 配置已重载" ;;
    *)
        echo "用法：$0 {start|stop|restart|status|reload}"
        exit 1
        ;;
esac
