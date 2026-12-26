#!/usr/bin/env bash
# Сквозная проверка запущенного приложения. Можно запускать повторно.
# Использование: bash scripts/smoke-test.sh [http://localhost:8080]
set -euo pipefail

BASE="${1:-http://localhost:8080}/api"
RUN="$(date +%s)-$RANDOM"
BODY_FILE="$(mktemp)"
trap 'rm -f "$BODY_FILE"' EXIT

echo "Жду запуска приложения..."
for _ in $(seq 1 60); do
  curl -sf "$BASE/courses" >/dev/null 2>&1 && break
  sleep 2
done

# call ОЖИДАЕМЫЙ_КОД МЕТОД ПУТЬ [JSON]
call() {
  local expected=$1 method=$2 path=$3 json=${4:-}
  local args=(-s -o "$BODY_FILE" -w '%{http_code}' -X "$method" "$BASE$path")
  if [[ -n "$json" ]]; then
    args+=(-H 'Content-Type: application/json' --data-binary "$json")
  fi
  local code
  code=$(curl "${args[@]}")
  if [[ "$code" != "$expected" ]]; then
    echo "FAIL $method $path: ожидался $expected, получен $code" >&2
    cat "$BODY_FILE" >&2
    exit 1
  fi
  echo "OK   $code $method $path"
}

# первый "id" из последнего ответа
id() { grep -o '"id":[0-9]*' "$BODY_FILE" | head -1 | cut -d: -f2; }

call 201 POST /users "{\"name\":\"Teacher\",\"email\":\"t-$RUN@test.local\",\"role\":\"TEACHER\"}"; TEACHER=$(id)
call 201 POST /users "{\"name\":\"Student\",\"email\":\"s-$RUN@test.local\",\"role\":\"STUDENT\"}"; STUDENT=$(id)
call 201 POST /categories "{\"name\":\"Smoke $RUN\"}"; CATEGORY=$(id)
call 201 POST /courses "{\"title\":\"Smoke course\",\"categoryId\":$CATEGORY,\"teacherId\":$TEACHER}"; COURSE=$(id)
call 201 POST "/courses/$COURSE/modules" '{"title":"Module","orderIndex":1}'; MODULE=$(id)
call 201 POST "/modules/$MODULE/lessons" '{"title":"Lesson","orderIndex":1}'; LESSON=$(id)
call 201 POST "/lessons/$LESSON/assignments" '{"title":"Homework","maxScore":100}'; ASSIGNMENT=$(id)

call 201 POST "/courses/$COURSE/enroll?user=$STUDENT"
call 409 POST "/courses/$COURSE/enroll?user=$STUDENT"
call 201 POST "/assignments/$ASSIGNMENT/submit" "{\"studentId\":$STUDENT,\"content\":\"answer\"}"; SUBMISSION=$(id)
call 409 POST "/assignments/$ASSIGNMENT/submit" "{\"studentId\":$STUDENT,\"content\":\"again\"}"
call 200 PUT "/submissions/$SUBMISSION/grade" "{\"teacherId\":$TEACHER,\"score\":90}"

call 201 POST "/modules/$MODULE/quiz" '{"title":"Quiz","questions":[{"text":"2+2?","type":"SINGLE_CHOICE",
  "options":[{"text":"4","correct":true},{"text":"5","correct":false}]}]}'
QUIZ=$(id)
QUESTION=$(grep -o '"questions":\[{"id":[0-9]*' "$BODY_FILE" | grep -o '[0-9]*$')
OPTION=$(grep -o '"options":\[{"id":[0-9]*' "$BODY_FILE" | grep -o '[0-9]*$')
call 201 POST "/quizzes/$QUIZ/take" "{\"studentId\":$STUDENT,\"answers\":{\"$QUESTION\":[$OPTION]}}"
grep -q '"percent":100' "$BODY_FILE" || { echo "FAIL: ожидалось 100%" >&2; exit 1; }

call 201 POST "/courses/$COURSE/reviews" "{\"studentId\":$STUDENT,\"rating\":5}"
call 200 GET "/courses/$COURSE"
call 200 GET "/users/$STUDENT/progress"
call 409 DELETE "/courses/$COURSE"
call 404 GET /courses/999999999
call 400 POST /users '{"name":""}'

echo
echo "Все проверки пройдены."
