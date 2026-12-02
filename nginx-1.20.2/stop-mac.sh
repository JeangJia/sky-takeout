#!/bin/bash
# Stop nginx gracefully; fall back to SIGKILL if it refuses to exit.
#
# Usage:
#   chmod +x stop-mac.sh
#   ./stop-mac.sh
#   sudo ./stop-mac.sh          # nginx 是用 sudo 启动时必须加 sudo
#
# Note: if nginx was started by "brew services start nginx", use
#       "brew services stop nginx" instead, launchd will restart it otherwise.

set -u

cd "$(dirname "$0")" || exit 1

if ! pgrep -x nginx >/dev/null 2>&1; then
    echo "[INFO] nginx is not running."
    exit 0
fi

echo "Stopping nginx gracefully ..."

# 当前目录有解压版 nginx 就用它，否则用 PATH 里的（brew 安装）
if [ -x ./nginx ]; then
    ./nginx -s stop 2>/dev/null
else
    nginx -s stop 2>/dev/null
fi

sleep 2

if pgrep -x nginx >/dev/null 2>&1; then
    echo "Graceful stop failed, sending SIGKILL ..."
    pkill -9 -x nginx 2>/dev/null
    sleep 1
fi

if pgrep -x nginx >/dev/null 2>&1; then
    echo "[FAIL] nginx is still running. Try: sudo ./stop-mac.sh"
    exit 1
fi

echo "[OK] nginx stopped."
exit 0
