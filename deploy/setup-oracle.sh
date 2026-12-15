#!/usr/bin/env bash
# =============================================================================
# Prepara uma VM Ubuntu (Oracle Cloud, Ampere A1 / ARM ou x86) para rodar o PetDoc.
# Rode UMA vez, logado na VM como o usuário "ubuntu":
#
#   curl -fsSL https://raw.githubusercontent.com/Joaomagh/petdoc/main/deploy/setup-oracle.sh | bash
#
# O script: instala Docker, libera as portas 80/443 no firewall do Ubuntu,
# cria swap, clona o repositório em ~/petdoc e cria o .env.production.
# =============================================================================
set -euo pipefail

REPO_URL="${REPO_URL:-https://github.com/Joaomagh/petdoc.git}"
APP_DIR="${APP_DIR:-$HOME/petdoc}"

echo "==> Atualizando pacotes"
sudo apt-get update -y
sudo apt-get install -y ca-certificates curl git iptables-persistent

echo "==> Instalando Docker (script oficial)"
if ! command -v docker >/dev/null 2>&1; then
  curl -fsSL https://get.docker.com | sudo sh
fi
sudo usermod -aG docker "$USER"

echo "==> Liberando portas 80 e 443 no iptables (as imagens Ubuntu da Oracle bloqueiam por padrão)"
for porta in 80 443; do
  if ! sudo iptables -C INPUT -p tcp --dport "$porta" -j ACCEPT 2>/dev/null; then
    sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport "$porta" -j ACCEPT
  fi
done
sudo iptables -C INPUT -p udp --dport 443 -j ACCEPT 2>/dev/null || sudo iptables -I INPUT 6 -p udp --dport 443 -j ACCEPT
sudo netfilter-persistent save

echo "==> Criando 2 GB de swap (evita falta de memória durante o build)"
if ! swapon --show | grep -q '/swapfile'; then
  sudo fallocate -l 2G /swapfile
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile
  sudo swapon /swapfile
  echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab >/dev/null
fi

echo "==> Clonando o repositório em $APP_DIR"
if [ ! -d "$APP_DIR/.git" ]; then
  git clone "$REPO_URL" "$APP_DIR"
fi

cd "$APP_DIR"
if [ ! -f .env.production ]; then
  cp .env.production.example .env.production
  senha="$(openssl rand -base64 24 | tr -d '/+=' | cut -c1-28)"
  sed -i "s|^POSTGRES_PASSWORD=.*|POSTGRES_PASSWORD=${senha}|" .env.production
  ip="$(curl -fsS https://ifconfig.me || true)"
  if [ -n "$ip" ]; then
    sed -i "s|^DOMAIN=.*|DOMAIN=${ip//./-}.sslip.io|" .env.production
  fi
  chmod 600 .env.production
fi

cat <<MSG

Pronto! Próximos passos:
  1. Saia e entre de novo na VM (para o grupo "docker" valer).
  2. Revise ~/petdoc/.env.production (DOMAIN já veio como <ip>.sslip.io e a senha do banco foi gerada).
  3. Suba tudo:
       cd ~/petdoc && docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build
  4. Acesse https://\$(grep ^DOMAIN= .env.production | cut -d= -f2)
MSG
