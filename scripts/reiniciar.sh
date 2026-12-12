#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
./scripts/parar.sh
mvn clean verify
exec java -jar target/ligas-futbol.war
