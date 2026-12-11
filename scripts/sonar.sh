# run script : bash scripts/sonar.sh to set your sonar token and run sonar analysis

#!/usr/bin/env bash
set -e

# Gå til projektmappen, uanset hvor scriptet startes fra.
cd "$(dirname "$0")/.."

# Hent tokenen fra den lokale .env-fil.
if [ ! -f .env ]; then
  echo "Filen .env blev ikke fundet."
  exit 1
fi

export SONAR_TOKEN="$(sed -n 's/^SONAR_TOKEN=//p' .env)"

if [ -z "$SONAR_TOKEN" ]; then
  echo "SONAR_TOKEN mangler i .env."
  exit 1
fi

# Byg projektet, kør tests, og start SonarQube-analysen.
./mvnw clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
  -Dsonar.projectKey=SOFT-Gamehub \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.sources=src/main/java,src/main/resources/static \
  -Dsonar.coverage.exclusions="src/main/resources/static/**"