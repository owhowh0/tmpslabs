#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [ ! -f "out/production/lab3.jar" ]; then
    bash "$SCRIPT_DIR/build.sh"
fi

java -cp out/production/lab3.jar com.tmps.lab3.client.MainKt "$@"
