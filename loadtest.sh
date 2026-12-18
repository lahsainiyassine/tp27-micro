#!/usr/bin/env bash
set -euo pipefail

BOOK_ID="${1:-1}"
REQUESTS="${2:-50}"
PORTS=(8081 8083 8084)

TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT

for i in $(seq 1 "$REQUESTS"); do
  PORT="${PORTS[$(( (i - 1) % ${#PORTS[@]} ))]}"
  (
    CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST "http://localhost:${PORT}/api/books/${BOOK_ID}/borrow")
    echo "$CODE" > "$TMP_DIR/req_${i}.code"
  ) &
done
wait

OK=$(grep -l '^200$' "$TMP_DIR"/*.code 2>/dev/null | wc -l)
CONFLICT=$(grep -l '^409$' "$TMP_DIR"/*.code 2>/dev/null | wc -l)
OTHER=$((REQUESTS - OK - CONFLICT))

echo "Total=$REQUESTS | 200=$OK | 409=$CONFLICT | Other=$OTHER"
