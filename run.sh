#!/bin/sh
# Run the app and recompile on each save.
#   ./run.sh macos
#   ./run.sh <device id from `flutter devices`>
set -e
cd "$(dirname "$0")"

exec clj -M:cljd flutter -d "${1:-macos}"
