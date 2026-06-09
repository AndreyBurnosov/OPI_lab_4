#!/bin/sh
set -eu

HOST="$1"
PORT="$2"

if nc -z "$HOST" "$PORT" >/dev/null 2>&1; then
    echo "TCP connection is available: $HOST:$PORT"
else
    echo "Cannot connect to $HOST:$PORT." >&2
    echo "Start SSH tunnel first:" >&2
    echo "ssh -p 2222 -l s408332 -L${PORT}:pg:5432 helios.cs.ifmo.ru" >&2
    exit 1
fi
