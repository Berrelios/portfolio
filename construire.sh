#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
(cd ecole/frontend && npx ng build --configuration=production)
(cd ecole/backend && mvn -q -Pfrontend -DskipTests package)
echo "Archive prête : ecole/backend/target/gestion-ecole-0.1.0.jar"
