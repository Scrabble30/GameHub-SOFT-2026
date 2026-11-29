#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
run_clear() {
    ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=clear-mongo "$@" </dev/null
}

run_clear
printf 'Type CLEAR to delete all documents from the listed MongoDB database: '
IFS= read -r answer || exit 0
if [ "$answer" = CLEAR ]; then
    run_clear -Dspring-boot.run.arguments=--confirm-clear
else
    echo 'Cancelled.'
fi
