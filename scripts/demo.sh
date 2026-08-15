#!/usr/bin/env sh
set -eu
BASE_URL="${BASE_URL:-http://localhost:8080}"
json_field(){ python3 -c 'import json,sys; print(json.load(sys.stdin)[sys.argv[1]])' "$1"; }
START="$(date -d 'next Monday 10:00' '+%Y-%m-%dT%H:%M:00')"
END="$(date -d 'next Monday 11:30' '+%Y-%m-%dT%H:%M:00')"
DAY="${START%%T*}"

echo "1/6 Autenticando aluno"
STUDENT_TOKEN="$(curl -fsS "$BASE_URL/api/v1/auth/login" -H 'Content-Type: application/json' -d '{"email":"aluno@campus.demo","password":"Campus123!"}' | json_field token)"

echo "2/6 Consultando disponibilidade"
curl -fsS -G "$BASE_URL/api/v1/availability" -H "Authorization: Bearer $STUDENT_TOKEN" --data-urlencode "startsAt=$START" --data-urlencode "endsAt=$END" --data-urlencode "capacity=20" --data-urlencode "resource=PROJECTOR"
echo

echo "3/6 Solicitando reserva"
RESERVATION_ID="$(curl -fsS "$BASE_URL/api/v1/reservations" -H "Authorization: Bearer $STUDENT_TOKEN" -H 'Content-Type: application/json' -d "{\"roomId\":1,\"startsAt\":\"$START\",\"endsAt\":\"$END\",\"purpose\":\"Demonstração da Campus Booking API\"}" | json_field id)"

echo "4/6 Autenticando professor e aprovando a reserva $RESERVATION_ID"
PROFESSOR_TOKEN="$(curl -fsS "$BASE_URL/api/v1/auth/login" -H 'Content-Type: application/json' -d '{"email":"professor@campus.demo","password":"Campus123!"}' | json_field token)"
curl -fsS "$BASE_URL/api/v1/reservations/$RESERVATION_ID/approve" -H "Authorization: Bearer $PROFESSOR_TOKEN" -H 'Content-Type: application/json' -d '{"reason":"Atividade acadêmica validada pelo script de demonstração"}'
echo

echo "5/6 Consultando relatório JSON"
curl -fsS -G "$BASE_URL/api/v1/reports/utilization" -H "Authorization: Bearer $PROFESSOR_TOKEN" --data-urlencode "start=$DAY" --data-urlencode "end=$DAY"
echo

echo "6/6 Cancelando para permitir nova execução"
curl -fsS "$BASE_URL/api/v1/reservations/$RESERVATION_ID/cancel" -H "Authorization: Bearer $STUDENT_TOKEN" -H 'Content-Type: application/json' -d '{"reason":"Limpeza após demonstração"}'
echo "\nDemonstração concluída."
