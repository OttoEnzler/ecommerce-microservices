#!/usr/bin/env bash
# Full-stack smoke test: exercises the purchase flow through the API gateway (:8080).
# Validates JWT auth, Feign sync stock reservation, and persistence across services.
set -uo pipefail
GW="http://localhost:8080"
PY=python; command -v python >/dev/null 2>&1 || PY=python3

jget() { "$PY" -c "import sys,json; d=json.load(sys.stdin); print(eval(sys.argv[1]))" "$1"; }

echo "== 0. Wait for gateway health =="
for i in $(seq 1 30); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "$GW/actuator/health" || true)
  [ "$code" = "200" ] && { echo "gateway UP"; break; }
  sleep 3
done

echo "== 1. Admin login =="
ADMIN_TOKEN=$(curl -s -X POST "$GW/api/v1/auth/login" -H 'Content-Type: application/json' \
  -d '{"email":"admin@ecommerce.com","password":"Admin123!"}' | jget "d['token']")
echo "admin token: ${ADMIN_TOKEN:0:20}... (len ${#ADMIN_TOKEN})"
[ -n "$ADMIN_TOKEN" ] || { echo "FAIL: no admin token"; exit 1; }

echo "== 2. List products (public) =="
PRODUCTS=$(curl -s "$GW/api/v1/products?size=50")
read PID PCUR PSTOCK < <(echo "$PRODUCTS" | "$PY" -c "
import sys,json
d=json.load(sys.stdin)
items=d.get('content',d if isinstance(d,list) else [])
for p in items:
    if p.get('stock',0) >= 2:
        print(p['id'], p.get('currency','USD'), p['stock']); break
")
echo "picked product: id=$PID currency=$PCUR stock=$PSTOCK"
[ -n "${PID:-}" ] || { echo "FAIL: no product with stock>=2"; echo "$PRODUCTS" | head -c 500; exit 1; }

echo "== 3. Customer login =="
CUST_TOKEN=$(curl -s -X POST "$GW/api/v1/auth/login" -H 'Content-Type: application/json' \
  -d '{"email":"john@ecommerce.com","password":"Customer123!"}' | jget "d['token']")
echo "customer token: ${CUST_TOKEN:0:20}... (len ${#CUST_TOKEN})"
[ -n "$CUST_TOKEN" ] || { echo "FAIL: no customer token"; exit 1; }

echo "== 4. Create order (customer) =="
ORDER=$(curl -s -X POST "$GW/api/v1/orders" -H "Authorization: Bearer $CUST_TOKEN" \
  -H 'Content-Type: application/json' -d "{
    \"shippingAddress\":{\"street\":\"123 Main\",\"city\":\"Asuncion\",\"state\":\"Central\",\"zipCode\":\"1010\",\"country\":\"PY\"},
    \"currency\":\"$PCUR\",
    \"items\":[{\"productId\":\"$PID\",\"quantity\":2}]
  }")
OID=$(echo "$ORDER" | jget "d['id']")
OSTATUS=$(echo "$ORDER" | jget "d['status']")
echo "order id=$OID status=$OSTATUS"
[ -n "${OID:-}" ] || { echo "FAIL: order not created"; echo "$ORDER" | head -c 600; exit 1; }

echo "== 5. Confirm order (sync Feign reserve + publish OrderPlaced) =="
CONF=$(curl -s -w '\n%{http_code}' -X PUT "$GW/api/v1/orders/$OID/confirm" -H "Authorization: Bearer $CUST_TOKEN")
CODE=$(echo "$CONF" | tail -1); BODY=$(echo "$CONF" | sed '$d')
echo "confirm http=$CODE status=$(echo "$BODY" | jget "d['status']" 2>/dev/null)"
[ "$CODE" = "200" ] || { echo "FAIL: confirm http $CODE"; echo "$BODY" | head -c 600; exit 1; }

echo "== 6. Verify stock decremented by 2 =="
NEWSTOCK=$(curl -s "$GW/api/v1/products/$PID/stock" | jget "d['availableStock']" | tr -cd '0-9')
PSTOCK=$(echo "$PSTOCK" | tr -cd '0-9')
EXPECTED=$((PSTOCK-2))
echo "stock before=$PSTOCK after=$NEWSTOCK (expected $EXPECTED)"
if [ "$NEWSTOCK" = "$EXPECTED" ]; then
  echo "SMOKE_TEST_PASS"
else
  echo "FAIL: stock not decremented correctly"; exit 1
fi
