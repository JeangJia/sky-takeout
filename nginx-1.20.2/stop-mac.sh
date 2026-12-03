#!/bin/bash
# 兼容旧用法：停止 nginx。实际逻辑在 nginx.sh 里。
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
exec ./nginx.sh stop
