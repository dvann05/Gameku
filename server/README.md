# Server Multiplayer Lembah Agung (Pendamping Firebase)

Server WebSocket ringan untuk **Gameku (Lembah Agung)** menggunakan **Node.js 22 + `ws` + `firebase-admin`**, dirancang untuk VPS **2 vCPU / 4 GB RAM / 60 GB** dengan **IP Dedicated**.

## Pembagian Tugas
- **Firebase (Tetap Dipakai):** Auth Google, Cloud Save (`PlayerSave`), Leaderboard, Trade Listing.
- **VPS (Server Ini):**
  - Posisi & animasi pemain lain live (`12 Hz` tick)
  - Presence / jumlah pemain online per room (`valley`, `estate:<uid>`, `raid:<raidId>`)
  - Chat desa real-time (dengan cooldown anti-spam)
  - Broadcast event Boss Raid (`raid_hit`) & emote

---

## Cara Pasang di VPS (IP Dedicated)

### 1. Upload folder `server/` ke VPS (dari Termux)
```bash
scp -r /data/data/com.termux/files/home/Gameku/server root@IP_VPS:/opt/lembahagung-server
```

### 2. Jalankan script setup otomatis di VPS
```bash
ssh root@IP_VPS
cd /opt/lembahagung-server
chmod +x deploy/setup-vps.sh
./deploy/setup-vps.sh
```

Script di atas otomatis memasang:
- Node.js 22 LTS & PM2
- Swap 1 GB
- Nginx reverse proxy (`http://IP_VPS/health` & `ws://IP_VPS/ws`)
- Firewall UFW (`OpenSSH`, `80`, `443`)

### 3. Pasang Kunci Firebase Admin (Wajib untuk Production)
1. Buka **Firebase Console** → **Project Settings** → **Service accounts** → **Generate new private key**.
2. Upload file JSON ke VPS sebagai `/opt/lembahagung-server/firebase-service-account.json`:
   ```bash
   scp ~/Downloads/nama-file-firebase-adminsdk.json root@IP_VPS:/opt/lembahagung-server/firebase-service-account.json
   ```
3. Amankan izin filenya di VPS:
   ```bash
   chmod 600 /opt/lembahagung-server/firebase-service-account.json
   ```

### 4. Start Server 24/7 dengan PM2
```bash
cd /opt/lembahagung-server
pm2 start ecosystem.config.cjs
pm2 save
pm2 startup
```

### 5. Cek Status
- Dari VPS: `pm2 status` dan `pm2 logs lembahagung-mp`
- Dari browser HP: buka `http://IP_VPS/health` (harus muncul `{"ok":true,"service":"lembahagung-multiplayer",...}`)
- Alamat WebSocket untuk Android: `ws://IP_VPS/ws`

---

## Catatan Penting Android (IP Dedicated tanpa Domain / HTTPS)
Karena memakai `ws://` (tanpa SSL), di aplikasi Android nanti perlu izin cleartext khusus untuk IP VPS tersebut (`network_security_config.xml`). Kalau nanti sudah beli domain, tinggal pasang **Certbot SSL** di Nginx agar otomatis naik ke `wss://domainmu.com/ws`.
