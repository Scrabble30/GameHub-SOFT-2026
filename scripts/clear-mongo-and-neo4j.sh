#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
run_mongo() {
    ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=clear-mongo "$@" </dev/null
}
run_neo4j() {
    ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=clear-neo4j "$@" </dev/null
}

run_mongo
run_neo4j
printf 'Type CLEAR to delete the listed MongoDB documents and Neo4j data: '
IFS= read -r answer || exit 0
if [ "$answer" = CLEAR ]; then
    run_mongo -Dspring-boot.run.arguments=--confirm-clear
    run_neo4j -Dspring-boot.run.arguments=--confirm-clear
else
    echo 'Cancelled.'
fi
