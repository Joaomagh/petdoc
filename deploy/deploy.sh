#!/usr/bin/env bash
# Atualiza o PetDoc na VM: baixa a main e recria os containers.
# Usado pelo GitHub Actions (deploy.yml) e também pode ser rodado à mão na VM.
set -euo pipefail
cd "${APP_DIR:-/opt/petdoc}"

git fetch --prune origin main
git checkout main
git pull --ff-only origin main

docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build --remove-orphans
docker image prune -f >/dev/null
# O cache de build (Node + Maven) cresce a cada deploy; mantém só a última semana.
docker builder prune -f --filter until=168h >/dev/null

echo "Deploy concluído: $(git log -1 --pretty='%h %s')"
