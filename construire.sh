#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
(cd frontend && npx ng build --configuration=production)
(cd backend && mvn -q -Pfrontend -DskipTests package)
echo "Archive prête : backend/target/gestion-ecole-0.1.0.jar"
