#!/usr/bin/env bash
set -euo pipefail

# Setup otomatis VPS Ubuntu 22.04/24.04 untuk server multiplayer Lembah Agung
# Jalankan sebagai root di VPS:
#   chmod +x deploy/setup-vps.sh && sudo ./deploy/setup-vps.sh

APP_DIR="/opt/lembahagung-server"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_SERVER_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

echo "==> [1/6] Update paket & install tools dasar..."
export DEBIAN_FRONTEND=noninteractive
apt-get update -y
apt-get install -y curl git ufw nginx rsync

echo "==> [2/6] Install Node.js 22 LTS & PM2..."
if ! command -v node >/dev/null 2>&1 || [[ "$(node -v | cut -d. -f1 | tr -d v)" -lt 20 ]]; then
  curl -fsSL https://deb.nodesource.com/setup_22.x | bash -
  apt-get install -y nodejs
fi
npm install -g pm2

echo "==> [3/6] Siapkan swap 1GB jika belum ada..."
if ! swapon --show | grep -q '/swapfile'; then
  fallocate -l 1G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  grep -q '/swapfile' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

echo "==> [4/6] Salin file server ke ${APP_DIR}..."
mkdir -p "${APP_DIR}/logs"
if [[ "${REPO_SERVER_DIR}" != "${APP_DIR}" ]]; then
  rsync -av --exclude 'node_modules' --exclude '.env' --exclude 'firebase-service-account.json' --exclude 'logs' \
    "${REPO_SERVER_DIR}/" "${APP_DIR}/"
fi

cd "${APP_DIR}"
if [[ ! -f "${APP_DIR}/.env" ]]; then
  cp "${APP_DIR}/.env.example" "${APP_DIR}/.env"
  echo "    Dibuat ${APP_DIR}/.env dari .env.example"
fi

npm install --omit=dev

echo "==> [5/6] Pasang konfigurasi Nginx (IP dedicated, port 80)..."
cp "${APP_DIR}/deploy/nginx-gameku.conf" /etc/nginx/sites-available/lembahagung
rm -f /etc/nginx/sites-enabled/default
ln -sf /etc/nginx/sites-available/lembahagung /etc/nginx/sites-enabled/lembahagung
nginx -t
systemctl enable nginx
systemctl reload nginx

echo "==> [6/6] Aktifkan Firewall UFW (SSH, HTTP, HTTPS)..."
ufw allow OpenSSH
ufw allow 80/tcp
ufw allow 443/tcp
ufw --force enable

echo ""
echo "============================================================"
echo " Setup VPS selesai!"
echo "============================================================"
echo "Langkah terakhir sebelum start:"
echo "1. Upload Firebase Service Account JSON ke:"
echo "   ${APP_DIR}/firebase-service-account.json"
echo "   (chmod 600 ${APP_DIR}/firebase-service-account.json)"
echo ""
echo "2. Jalankan server dengan PM2:"
echo "   cd ${APP_DIR}"
echo "   pm2 start ecosystem.config.cjs"
echo "   pm2 save"
echo "   pm2 startup"
echo ""
echo "3. Tes health check dari HP/browser:"
echo "   http://IP_VPS_KAMU/health"
echo "   WebSocket URL: ws://IP_VPS_KAMU/ws"
echo "============================================================"
