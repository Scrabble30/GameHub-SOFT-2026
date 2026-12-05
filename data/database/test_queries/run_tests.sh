#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../../.."
for file in data/database/test_queries/*.sql; do
    echo "$file"
    docker compose exec -T gamehub_db sh -c '
        export MYSQL_PWD="$MYSQL_PASSWORD"
        exec mysql --user="$MYSQL_USER" --database=gameHub --table
    ' < "$file"
done
