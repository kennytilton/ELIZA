#!/bin/sh
# Run the app and recompile on each save.
#   ./run.sh macos
#   ./run.sh <device id from `flutter devices`>
# Supabase is used only when supa.env exists.
set -e
cd "$(dirname "$0")"

if [ -f supa.env ]; then
  exec clj -M:cljd flutter -d "${1:-macos}" --dart-define-from-file=supa.env
else
  exec clj -M:cljd flutter -d "${1:-macos}"
fi
