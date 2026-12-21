#!/usr/bin/env python3
"""Generate SEO-ready individual article pages, updates index, and sitemap.xml for lembahagung.my.id."""
import os, json, html

WEB_DIR = "/data/data/com.termux/files/home/Gameku/server/web"
UPDATES_DIR = os.path.join(WEB_DIR, "updates")
os.makedirs(UPDATES_DIR, exist_ok=True)

ARTICLES = [
    {
        "slug": "v1-31-0-bengkel-tempa-senjata-toko-teleport-chat-party-hp",
        "version": "v1.31.1",
        "badge": "v1.31.1 · Terbaru",
        "date": "2026-12-22",
        "date_label": "22 Desember 2026",
        "cat": "karakter",
        "cat_label": "Multiplayer & Crafting",
        "img": "/assets/ico_sword_30.webp",
        "title": "Bengkel Tempa 29 Senjata, Toko Efek Teleportasi, Chat Pribadi di Sosial, Bar HP Party & Aksi Real-Time",
        "lead": "Senjata kini ditempa dari bahan buruan + koin kelipatan 2, efek teleportasi hadir di toko mulai 10.000G, Chat Sosial & Chat Pribadi makin rapi, semua player tampil di Minimap, dan aksi mancing/mining/tebang/hunting serta HP teman Party terlihat langsung!",
        "intro": "Pembaruan v1.31.0 menyempurnakan ekonomi senjata, sosial multiplayer, dan detail visual antar pemain di Lembah Agung. Kini progres berburu dan mengumpulkan bahan terasa jauh lebih bermakna dengan Bengkel Tempa Senjata, Toko Efek Teleportasi, serta sinkronisasi aksi dan bar HP Party real-time.",
        "points": [
            ("Bengkel Tempa 29 Senjata (Bahan + Koin Kelipatan 2)", "Seluruh senjata dihapus dari toko beli langsung — Pedang Kayu Latihan tetap gratis untuk pemula, sementara 29 pedang berikutnya ditempa menggunakan bahan item bertingkat + koin mulai 10.000G (Biasa) → 20.000G (Langka) → 40.000G (Epik) → 80.000G (Legendaris) → 160.000G (Mitologi)."),
            ("Toko Efek Teleportasi (10.000G / 20.000G / 40.000G)", "Tersedia di menu Kostum, Kios Sihir, serta langsung di tab Tas → Toko & Ternak (menggantikan tab Senjata yang kini khusus di Kios Senjata), lengkap dengan pratinjau animasi 28-frame di atas karakter: Teleport Dasar (10.000G), Teleport Elit (20.000G), dan Teleport Master Sayap Emas (40.000G)."),
            ("Chat Sosial Anti-Hilang, Chat Pribadi di Sosial & Party HUD Rapi", "Bug chat sosial terpotong setelah 60 pesan sudah diperbaiki dan digabung WebSocket real-time. Tab Chat Pribadi kini hadir langsung di dalam tombol Sosial (klik nama player untuk chat 1-on-1), dan tombol Keluar Party dipindah ke HUD kiri atas agar tidak menutupi tombol Sosial."),
            ("Lokasi Semua Player di Minimap, Bar HP Party & Aksi Asli Antar Player", "Seluruh player online kini terlihat di Minimap & Peta Dunia, teman Party menampilkan bar HP real-time tepat di bawah nama & gelar, serta aksi mancing (joran + pelampung), mining (beliung), menebang pohon (kapak), dan hunting (pedang/jurus) terlihat persis seperti aslinya!")
        ],
        "featured": True
    },
    {
        "slug": "v1-30-0-bos-raid-raksasa-efek-teleportasi",
        "version": "v1.30.0",
        "badge": "v1.30.0",
        "date": "2026-12-22",
        "date_label": "22 Desember 2026",
        "cat": "dunia",
        "cat_label": "Bos Raid & Efek Visual",
        "img": "/assets/spr_boss_dragon.webp",
        "title": "Bos Raid Raksasa 4-Arah, 3 Lokasi Arena Summon Berbeda & Efek Teleportasi Karakter 3 Tingkat",
        "lead": "Ketiga Bos Raid kini bergerak aktif dalam 4 arah dengan ukuran raksasa dan arena summon terpisah di Dataran Kristal, Kawah Naga, serta Ngarai Obsidian — ditambah efek teleportasi sihir Dasar, Elit, hingga Master untuk karakter pemain.",
        "intro": "Pembaruan v1.30.0 merombak total pertarungan Bos Raid dan pengalaman berpindah wilayah di Lembah Agung. Setiap Bos Raid kini memiliki spritesheet lari dan serangan 4-arah baru, AI patroli & kejar yang hidup, ukuran kolosal 2,5x–3x karakter, lokasi altar summon berbeda, serta efek teleportasi bercahaya khusus karakter pemain.",
        "points": [
            ("Bos Raid Raksasa 4-Arah & AI Gerak Aktif", "Titan Kristal Aether (Tier I), Raja Naga Ignis (Tier II), dan Maharaja Abyssal Kronos (Tier III) kini menggunakan spritesheet lari 6-frame dan serangan 5–6 frame 4-arah baru, berpatroli di arena, mengejar pemain saat bertarung, dan melepaskan serangan AoE elemen dari posisi aktifnya."),
            ("Ukuran Kolosal 2,5x–3x Karakter Pemain", "Skala visual Bos Raid diperbesar drastis (Tier I 290px, Tier II 325px, Tier III 345px) lengkap dengan bayangan lebar, aura elemen, telegraph bahaya real-time, dan bar HP raksasa di atas kepala."),
            ("3 Lokasi Summon & Arena Berbeda", "Setiap bos kini memiliki Altar Candi & arena runic terpisah: Titan Kristal di Dataran Tinggi Kristal, Raja Naga Ignis di Kawah Naga Agung, dan Maharaja Abyssal Kronos di Ngarai Obsidian (Kuil Abyssal) — lengkap dengan penanda Peta Dunia, Minimap, dan tombol Teleport otomatis ke arena bos aktif."),
            ("Efek Teleportasi Karakter 3 Tingkat (Dasar, Elit, Master)", "Setiap kali karakter pemain berteleportasi via Peta Dunia, Raid, Party, masuk/keluar Wilayahku, atau pulih di Rumah, muncul animasi lingkaran sihir bercahaya 28-frame yang otomatis meningkat sesuai kostum/level: Dasar (Biru Aether), Elit (Ungu Arcane), hingga Master (Sayap Emas Maharaja).")
        ],
        "featured": False
    },
    {
        "slug": "v1-29-6-p2p-trade-party-peternakan-baru",
        "version": "v1.29.6",
        "badge": "v1.29.6",
        "date": "2026-12-21",
        "date_label": "21 Desember 2026",
        "cat": "karakter",
        "cat_label": "Multiplayer & Peternakan",
        "img": "/assets/icon.png",
        "title": "Sistem P2P Lengkap (Trade, Teman, Chat Pribadi, Party), 5 Kandang Peternakan & Optimasi Instalasi APK",
        "lead": "Interaksi antar pemain kini makin hidup lewat Direct Trade anti-scam, Chat Pribadi, Tambah Teman, Party berbagi EXP & drop, ditambah 5 kandang peternakan baru dan optimasi build APK untuk Play Protect.",
        "intro": "Pembaruan besar v1.29.0 hingga v1.29.6 membawa ekspansi multiplayer P2P penuh secara real-time, perombakan visual karakter pemain lain setara karakter utama, 5 kandang peternakan baru dengan rantai crafting zirah, paket starter lebih dermawan, serta optimasi build APK agar lebih ramah saat pemasangan di Android.",
        "points": [
            ("Sistem P2P Lengkap & Visual Player Asli", "Ketuk karakter pemain lain untuk membuka Profil Player, Tambah Teman, Direct Trade koin/senjata/item anti-scam, Chat Pribadi 1-on-1, dan Ajak Party dengan popup persetujuan real-time. Seluruh pemain lain kini tampil dengan kostum Tier 1–5 dan senjata asli."),
            ("Shared EXP & Identical Drop saat Party", "Berburu Monster, Bos Raid, Mining, Tebang Pohon, hingga Mancing bersama anggota Party otomatis membagikan EXP secara adil serta memberikan drop item yang sama ke seluruh anggota Party."),
            ("5 Kandang Peternakan Baru & Rantai Baju Zirah", "Tambahan Kandang Domba Putih/Hitam, Kelinci, Sapi, dan Merpati terbang bebas di Wilayahku, panen sekaligus dari atas atap kandang, pindah kandang grid 80×80, ekspansi luas Wilayahku Lv.1–12, serta rantai crafting Kain hingga Baju Zirah Agung Aether."),
            ("Paket Starter Baru & Optimasi Build APK Sideload", "Karakter baru langsung mendapat 1.000 koin, 20 Potion HP, 20 Roti Hangat, dan Pedang Kayu Latihan terpasang. Build APK kini menggunakan -dontobfuscate untuk membantu mengurangi false-positive Google Play Protect sambil tetap tersegel sertifikat rilis resmi.")
        ],
        "featured": False
    },
    {
        "slug": "v1-27-0-12-kayu-bioma-resep-misi-baru",
        "version": "v1.27.0",
        "badge": "v1.27.0",
        "date": "2026-12-21",
        "date_label": "21 Desember 2026",
        "cat": "dunia",
        "cat_label": "Dunia & Crafting",
        "img": "/assets/catalog/ico_wood_sakura.webp",
        "title": "12 Hasil Penebangan Pohon Bioma, 20 Resep Pengolahan Baru & Tombol Hide Misi Tegas",
        "lead": "Setiap pohon di 12 bioma Lembah Agung kini menjatuhkan kayu khasnya sendiri yang semuanya bisa diolah di Dapur Kerajaan, lengkap dengan misi bioma langka dan tombol hide misi yang jauh lebih jelas.",
        "intro": "Pembaruan v1.27.0 menyinkronkan seluruh 12 jenis pohon bioma dari tampilan peta hingga hasil penebangan, memastikan setiap item di tas memiliki fungsi nyata melalui 20 resep pengolahan baru, serta menyempurnakan tombol hide/show Misi Aktif di HUD.",
        "points": [
            ("12 Kayu Bioma Tersinkronisasi Penuh", "Menebang Pohon Ek, Apel, Pinus, Sakura, Maple, Lumut Rawa, Pinus Salju, Kristal Es, Palem, Kering, Jamur Raksasa Ungu, dan Bara Vulkanik kini menjatuhkan 12 jenis kayu unik dengan ikon baru yang tajam."),
            ("20 Resep Pengolahan Baru (Semua Item Berfungsi!)", "Seluruh 12 kayu bioma, hasil ternak (Wol, Tanduk Emas), ikan langka (Koi Emas, Belut Kilat, Karper Aether), hingga loot monster langka kini dapat diolah menjadi Kayu Lumut, Bijih Emas, Kristal Aether, Jamuan Raja, Eliksir, hingga Relik Raid."),
            ("30 Misi Harian & Mingguan + Penunjuk Arah Bioma", "Misi diperbarui menjadi 15 Harian & 15 Mingguan termasuk misi Pemburu Kayu Bioma dan Kolektor Kayu Langka dengan panah navigasi langsung ke pohon bioma langka terdekat."),
            ("Tombol Hide/Show Misi Aktif Lebih Tebal & Di Luar Kotak", "Tombol < kini dipindahkan ke luar sebelah kanan kotak Misi Aktif dengan bingkai emas tebal 1.6dp agar mudah dilihat dan ditekan di layar HP.")
        ],
        "featured": False
    },
    {
        "slug": "v1-26-1-domain-resmi-ssl-website",
        "version": "v1.26.1",
        "badge": "v1.26.1",
        "date": "2026-12-20",
        "date_label": "20 Desember 2026",
        "cat": "server",
        "cat_label": "Server & Website",
        "img": "/assets/icon.png",
        "title": "Peluncuran Domain Resmi lembahagung.my.id & Koneksi Multiplayer SSL (WSS)",
        "lead": "Lembah Agung kini resmi memiliki rumah sendiri di web dengan enkripsi penuh dari sisi website hingga server multiplayer di dalam aplikasi Android.",
        "intro": "Pembaruan v1.26.1 menandai tonggak baru bagi komunitas Lembah Agung. Seluruh koneksi multiplayer di dalam aplikasi Android kini resmi beralih ke domain terenkripsi SSL (wss://lembahagung.my.id/ws), disertai peluncuran website resmi dengan ensiklopedia 151 aset asli dan portal unduhan APK langsung.",
        "points": [
            ("Server Multiplayer Terenkripsi SSL", "Aplikasi Android kini terhubung ke wss://lembahagung.my.id/ws dengan sertifikat Let's Encrypt aktif dan cleartextTrafficPermitted dimatikan agar koneksi jauh lebih aman."),
            ("Website & Ensiklopedia 151 Aset Asli", "Portal resmi lembahagung.my.id menampilkan 5 video kostum karakter Tier 1–5, 12 Istana Wilayahku, 30 pedang, 32 buah & sayur, 28 monster, 3 Boss Raid, dan 13 resep Dapur Kerajaan."),
            ("Halaman Status Server Live & Privasi", "Pemain bisa memantau jumlah pemain online, tick rate 12 Hz, dan ping server secara real-time di halaman /status serta membaca Kebijakan Privasi resmi di /privacy."),
            ("Update Mudah Tanpa Uninstall", "Pemain lama cukup memasang LembahAgung-v1.26.1.apk di atas versi sebelumnya tanpa kehilangan progres akun Google.")
        ],
        "featured": False
    },
    {
        "slug": "v1-26-0-misi-penunjuk-arah-chat-4-detik",
        "version": "v1.26.0",
        "badge": "v1.26.0",
        "date": "2026-12-20",
        "date_label": "20 Desember 2026",
        "cat": "karakter",
        "cat_label": "Karakter & Sosial",
        "img": "/assets/catalog/ui_btn_misi.webp",
        "title": "Misi Aktif Hide/Show + Penunjuk Arah, Gelembung Chat 4 Detik & Video Kostum Tier 2–5",
        "lead": "Navigasi misi dan interaksi sosial antar pemain di dunia terbuka kini jauh lebih hidup dan praktis digunakan di layar HP.",
        "intro": "Pada pembaruan v1.26.0, kami memfokuskan peningkatan pada kemudahan navigasi misi serta interaksi sosial real-time agar setiap obrolan dan petualangan bersama pemain lain terasa makin seru.",
        "points": [
            ("Penunjuk Arah Misi Otomatis", "Ketuk ikon panah di kotak Misi Aktif untuk menyalakan penunjuk arah langsung ke lokasi misi baik di peta utama maupun Wilayahku, plus tombol < / > untuk menyembunyikan daftar misi."),
            ("Nama, Gelar & Gelembung Chat di Atas Kepala", "Pesan yang dikirim pemain di Chat Desa kini muncul selama 4 detik tepat di atas kepala karakter dengan bingkai Royal Parchment."),
            ("Chat Sosial Kiri/Kanan Berbeda Warna", "Panel Sosial menampilkan pesan sendiri di kiri (Hijau Zamrud) dan pesan pemain lain di kanan (Biru Safir) agar mudah dibaca."),
            ("Video Preview Animasi Tier 1–5 Lengkap", "Seluruh 5 Tier kostum di menu Kostum kini dilengkapi video pratinjau animasi penuh.")
        ],
        "featured": False
    },
    {
        "slug": "v1-25-hud-awan-batas-dunia-privasi",
        "version": "v1.25.0 – v1.25.2",
        "badge": "v1.25.0 – v1.25.2",
        "date": "2026-12-20",
        "date_label": "20 Desember 2026",
        "cat": "server",
        "cat_label": "Server & Sistem",
        "img": "/assets/catalog/ui_btn_peta.webp",
        "title": "Perapian HUD Kiri Atas, Awan Batas Dunia & Pembersihan Izin Aplikasi",
        "lead": "Tampilan layar utama dibuat lebih lapang, batas peta kini terasa menyatu dengan alam, dan izin Android dibersihkan agar lebih ramah privasi.",
        "intro": "Seri pembaruan v1.25 menyempurnakan antarmuka HUD utama agar tidak menutupi pandangan eksplorasi, memperindah tepian dunia dengan awan lembut, serta menghapus izin Android yang tidak diperlukan.",
        "points": [
            ("Layer Grid Misi Transparan", "Daftar 2 misi aktif teratas tampil rapi tepat di bawah kartu profil kiri lengkap dengan progress bar tipis yang bisa diketuk langsung."),
            ("Awan Batas Dunia Alami", "Area tepi daratan dan pantai selatan kini dihiasi hamparan awan semi-transparan dan ombak laut berombak."),
            ("Pembersihan Izin Galeri & Storage", "Menghapus permintaan izin foto/galeri karena cadangan lokal memakai penyimpanan internal privat aplikasi yang aman, hanya mempertahankan izin notifikasi opsional.")
        ],
        "featured": False
    },
    {
        "slug": "v1-21-kostum-tier-5-mancing-360",
        "version": "v1.21.0 – v1.23.0",
        "badge": "v1.21.0 – v1.23.0",
        "date": "2026-12-20",
        "date_label": "20 Desember 2026",
        "cat": "karakter",
        "cat_label": "Karakter & Sosial",
        "img": "/assets/catalog/ui_btn_kostum.webp",
        "title": "Hadirnya 5 Tier Kostum Karakter, 25 Animasi Aksi & Memancing 360 Derajat",
        "lead": "Kustomisasi karakter naik ke level berikutnya dengan 5 tingkat kostum dari Perintis hingga Maharaja Lembah, lengkap dengan animasi khusus untuk setiap aktivitas.",
        "intro": "Pembaruan besar v1.21 hingga v1.23 menghadirkan perombakan visual karakter secara menyeluruh, layar pembuatan karakter pertama kali, serta kebebasan memancing ke segala arah di tepian air.",
        "points": [
            ("5 Tier Kostum & Layar Buat Karakter", "Pemain baru memilih nama karakter dengan pratinjau animasi hidup, lalu membuka Tier 1–5 seiring naik level (Lv.1 hingga Lv.50) beserta bonus atribut adil."),
            ("25 Spritesheet Aksi Penuh", "Setiap Tier kostum punya animasi khusus saat menebang pohon, menambang batu, mencangkul tanah, menyiram tanaman, memancing, berlari, dan bertarung."),
            ("Memancing 360 Derajat di Mana Saja", "Karakter otomatis menghadap titik air terdekat saat memancing di tepi danau maupun pantai tanpa harus antre di dermaga.")
        ],
        "featured": False
    },
    {
        "slug": "v1-19-server-multiplayer-12hz-bangunan-animasi",
        "version": "v1.19.0 – v1.20.0",
        "badge": "v1.19.0 – v1.20.0",
        "date": "2026-12-20",
        "date_label": "20 Desember 2026",
        "cat": "server",
        "cat_label": "Server & Sistem",
        "img": "/assets/catalog/spr_bldg_windmill_f0.webp",
        "title": "Peluncuran Server Multiplayer Live 12 Hz & Bangunan Desa Bergerak",
        "lead": "Lembah Agung kini ditenagai server WebSocket khusus 24/7 yang membuat dunia desa terasa hidup bersama pemain lain.",
        "intro": "Dengan peluncuran server multiplayer dedicated, pemain Lembah Agung kini bisa melihat petualang lain secara real-time di Alun-Alun, berinteraksi lewat chat live, dan menjelajahi desa dengan bangunan animasi baru.",
        "points": [
            ("Multiplayer Real-Time 12 Hz", "Gerakan karakter, jumlah pemain online per room, chat desa anti-spam, dan aksi Boss Raid tersinkronisasi mulus setiap saat."),
            ("Bangunan Animasi & Burung Liar", "Penambahan Kincir Angin berputar, Pandai Besi menyala, Menara Penjaga, 12 pohon bioma baru, dan burung liar yang terbang menjauh saat didekati."),
            ("Menu Setengah Layar & Popup Detail", "Semua panel menu dibuat ringkas 58% lebar layar dengan popup detail item yang nyaman disentuh di HP.")
        ],
        "featured": False
    },
    {
        "slug": "v1-15-sistem-stat-rpg-anti-reset-cloud-save",
        "version": "v1.15.0 – v1.15.1",
        "badge": "v1.15.0 – v1.15.1",
        "date": "2026-12-19",
        "date_label": "19 Desember 2026",
        "cat": "karakter",
        "cat_label": "Karakter & Sosial",
        "img": "/assets/catalog/ico_sword_30.webp",
        "title": "Sistem Stat Karakter RPG (STR/INT/VIT/AGI/LUK) & Backup Anti-Reset Progres",
        "lead": "Bangun karakter sesuai gaya mainmu sendiri dan nikmati penyimpanan cloud + lokal yang menjaga progres tidak pernah hilang.",
        "intro": "Pembaruan v1.15 memperkenalkan sistem alokasi stat RPG klasik sekaligus merombak sistem penyimpanan data agar progres pemain tetap aman meski koneksi internet sedang tidak stabil.",
        "points": [
            ("+5 Poin Stat Tiap Naik Level", "Alokasikan poin ke STR (+ATK fisik), INT (+Max MP & Skill), VIT (+Max HP & DEF), AGI (+Kecepatan & Hindar), atau LUK (+Kritis & Bonus Emas)."),
            ("Local-First Backup + Cloud Sync", "Progres selalu tersimpan instan di perangkat sebelum disinkronkan ke akun Google Firestore, lalu memulihkan progres tertinggi secara otomatis saat login.")
        ],
        "featured": False
    },
    {
        "slug": "v1-14-wilayahku-istana-lv12-peternakan-ayam",
        "version": "v1.14.0 – v1.14.5",
        "badge": "v1.14.0 – v1.14.5",
        "date": "2026-12-18",
        "date_label": "18 Desember 2026",
        "cat": "dunia",
        "cat_label": "Wilayahku & Gameplay",
        "img": "/assets/catalog/spr_house_lv12.webp",
        "title": "Pembukaan Wilayahku Pribadi, 12 Tingkat Istana, Grid Ladang & Peternakan Ayam",
        "lead": "Pemain Level 10 ke atas kini bisa membeli hamparan wilayah pribadi sendiri yang luas untuk bertani, beternak, dan membangun istana megah.",
        "intro": "Wilayahku menjadi fitur favorit di Lembah Agung: ruang pribadi seluas 2200×1600 di mana kamu bebas menata ladang, memelihara hingga 100 ayam kampung, dan meningkatkan rumah hingga 12 tingkat.",
        "points": [
            ("12 Level Rumah hingga Istana Maharaja Agung", "Mulai dari Gubuk Perintis (Lv.1) sampai Istana Maharaja Agung (Lv.12) menggunakan hasil penebangan, tambang, dan material drop monster."),
            ("Bebas Tata Ladang Grid 80×80 & Kandang", "Beli tanah pertanian dan kandang dari Pengurus Nara, lalu susun rapi di mana saja dengan pratinjau bayangan hijau/merah."),
            ("Peternakan Hingga 100 Ayam Aktif", "Ayam berjalan 4 arah di dalam kandang berpagar kayu rapi dan bertelur rutin setiap 3 menit.")
        ],
        "featured": False
    },
    {
        "slug": "v1-12-dapur-kerajaan-buff-28-misi-30-pedang",
        "version": "v1.12.0 – v1.13.0",
        "badge": "v1.12.0 – v1.13.0",
        "date": "2026-12-17",
        "date_label": "17 Desember 2026",
        "cat": "dunia",
        "cat_label": "Wilayahku & Gameplay",
        "img": "/assets/catalog/ico_crop_starfruit.webp",
        "title": "Sistem 3 Bar (HP/MP/STA), Dapur Kerajaan 13 Resep Buff & 28 Misi Harian/Mingguan",
        "lead": "Strategi bertahan hidup dan ekonomi desa diperdalam melalui manajemen stamina, resep masakan buff, dan 30 pedang berefek elemen.",
        "intro": "Hasil kebun kini bukan sekadar untuk dijual: lewat Dapur Kerajaan, kamu bisa memasak berbagai hidangan buah dan sayur untuk mengaktifkan buff ATK, DEF, dan kecepatan gerak saat melawan monster maupun Boss Raid.",
        "points": [
            ("Dapur Kerajaan & Buff Tempur Live", "Olah 32 hasil panen buah & sayur menjadi masakan seperti Sup Labu, Sate Cabai, Semur Jamur, hingga Eliksir Buah Bintang (+35% ATK, +25% Speed, +30% DEF)."),
            ("28 Misi Harian & Mingguan", "14 Misi Harian dan 14 Misi Mingguan dengan reset otomatis serta hadiah emas, XP, dan item langka."),
            ("30 Pedang Berefek Elemen", "Seluruh 30 pedang dari Biasa hingga Mitologi memiliki efek tempur nyata dan percikan tebasan warna sesuai elemen.")
        ],
        "featured": False
    },
    {
        "slug": "v1-10-rebalance-28-monster-3-boss-raid",
        "version": "v1.10.0",
        "badge": "v1.10.0",
        "date": "2026-12-16",
        "date_label": "16 Desember 2026",
        "cat": "dunia",
        "cat_label": "Wilayahku & Gameplay",
        "img": "/assets/catalog/spr_boss_dragon.webp",
        "title": "Rebalance 28 Monster Zona & 3 Boss Raid Legendaris Kawah Naga",
        "lead": "Tantangan pertempuran RPG diseimbangkan agar setiap zona dan Boss Raid memberi rasa progres dan hadiah yang sepadan.",
        "intro": "Kurva XP naik level, kekuatan monster tiap zona, dan hadiah Boss Raid dirancang ulang agar petualangan menjelajah bioma terasa semakin menantang dan memuaskan.",
        "points": [
            ("3 Boss Raid Epik", "Tantang Titan Kristal Aether (9.500 HP), Raja Naga Ignis (22.000 HP), dan Maharaja Abyssal Kronos (48.000 HP) demi Relik Raid Agung."),
            ("28 Monster Zona (Lv.1–Lv.30)", "Tersebar di Rimba Goblin, Hutan Purba, Sabana Oasis, Reruntuhan Golem, Dataran Kristal, Gletser Utara, hingga Kawah Naga.")
        ],
        "featured": False
    }
]

BASE_CSS = """
    :root {
      --canopy: #11241B;
      --canopy-mid: #1B3729;
      --parchment: #F7EEDB;
      --parchment-bright: #FFFBF2;
      --parchment-shade: #EDE0C2;
      --gold: #D49B35;
      --gold-bright: #E8B857;
      --gold-deep: #966412;
      --oak: #C7A267;
      --ink: #2C1D11;
      --ink-muted: #5F4733;
      --cream-text: #F6EEDB;
      --cream-muted: rgba(246, 238, 219, 0.78);
    }
    *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: "Plus Jakarta Sans", -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
      background: var(--parchment);
      color: var(--ink);
      line-height: 1.72;
      -webkit-font-smoothing: antialiased;
    }
    h1, h2, h3 { font-family: "Cinzel", Georgia, serif; font-weight: 700; letter-spacing: -0.01em; }
    img { display: block; max-width: 100%; }
    a { color: inherit; text-decoration: none; }
    .container { width: 100%; max-width: 960px; margin: 0 auto; padding: 0 22px; }
    .site-header {
      position: sticky; top: 0; z-index: 40;
      background: rgba(17, 36, 27, 0.95); backdrop-filter: blur(10px);
      border-bottom: 1px solid rgba(212, 155, 53, 0.35); color: var(--cream-text);
    }
    .nav-bar { display: flex; align-items: center; justify-content: space-between; min-height: 66px; gap: 14px; }
    .brand { display: inline-flex; align-items: center; gap: 11px; font-family: "Cinzel", Georgia, serif; font-weight: 800; font-size: 1.1rem; }
    .brand img { width: 38px; height: 38px; border-radius: 9px; border: 1.5px solid var(--gold); }
    .nav-links { display: flex; align-items: center; gap: 20px; font-size: 0.9rem; font-weight: 600; }
    .nav-links a { color: var(--cream-muted); }
    .nav-links a:hover, .nav-links a.active { color: var(--gold-bright); }
    .nav-cta {
      display: inline-flex; align-items: center; gap: 7px; padding: 9px 16px; border-radius: 10px;
      background: linear-gradient(180deg, var(--gold-bright), var(--gold)); color: #1F1408 !important;
      font-weight: 800; font-size: 0.86rem; border: 1px solid #F2CE7A;
    }
    .site-footer {
      background: var(--canopy); color: var(--cream-muted); padding: 32px 0;
      border-top: 2px solid var(--gold); font-size: 0.9rem; margin-top: 48px;
    }
    .footer-inner { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 14px; }
    .footer-links { display: flex; flex-wrap: wrap; gap: 18px; font-weight: 600; }
    .footer-links a:hover { color: var(--gold-bright); }
    @media (max-width: 740px) { .nav-links a:not(.nav-cta) { display: none; } }
"""

ARTICLE_CSS = """
    .crumb {
      padding: 20px 0 8px;
      font-size: 0.86rem;
      color: var(--ink-muted);
      font-weight: 600;
    }
    .crumb a { color: var(--gold-deep); }
    .crumb a:hover { text-decoration: underline; }
    .article-shell {
      background: var(--parchment-bright);
      border: 1.5px solid var(--oak);
      border-radius: 20px;
      overflow: hidden;
      margin-top: 10px;
      box-shadow: 0 12px 30px rgba(44, 29, 17, 0.08);
    }
    .article-hero {
      background: radial-gradient(circle at 75% 40%, rgba(212, 155, 53, 0.2), transparent 60%), linear-gradient(160deg, #0E1F17, var(--canopy));
      color: var(--cream-text);
      padding: 36px 34px;
      display: grid;
      grid-template-columns: minmax(0, 1fr) 160px;
      gap: 24px;
      align-items: center;
      border-bottom: 2px solid var(--gold);
    }
    .article-hero img {
      max-height: 145px;
      margin: 0 auto;
      object-fit: contain;
      filter: drop-shadow(0 10px 18px rgba(0, 0, 0, 0.36));
    }
    .meta-row {
      display: flex; flex-wrap: wrap; align-items: center; gap: 10px;
      margin-bottom: 12px; font-size: 0.84rem; color: var(--cream-muted);
    }
    .ver-pill {
      padding: 4px 12px; border-radius: 999px; font-weight: 800; font-size: 0.8rem;
      background: linear-gradient(180deg, var(--gold-bright), var(--gold)); color: #1F1306;
    }
    .article-hero h1 {
      font-size: clamp(1.55rem, 3.2vw, 2.25rem);
      color: #FFF9EB;
      line-height: 1.22;
      margin-bottom: 10px;
    }
    .article-hero p { color: var(--cream-muted); font-size: 0.98rem; }
    .article-content { padding: 34px; }
    .article-content p.intro { font-size: 1.02rem; color: var(--ink); margin-bottom: 22px; }
    .article-content h2 { font-size: 1.28rem; color: var(--canopy); margin-bottom: 14px; }
    .detail-list {
      list-style: none; display: grid; gap: 14px; margin-bottom: 28px;
    }
    .detail-list li {
      padding: 16px 18px; border-radius: 12px;
      background: var(--parchment); border-left: 4px solid var(--gold);
      font-size: 0.95rem;
    }
    .detail-list strong { color: var(--canopy); }
    .cta-box {
      background: var(--canopy); color: var(--cream-text);
      border-radius: 14px; padding: 22px 24px; border: 1.5px solid var(--gold);
      display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 16px;
    }
    .cta-box strong { display: block; font-family: "Cinzel", Georgia, serif; font-size: 1.1rem; color: var(--gold-bright); }
    .cta-box span { font-size: 0.9rem; color: var(--cream-muted); }
    .btn-dl {
      display: inline-flex; align-items: center; gap: 8px; padding: 12px 20px; border-radius: 11px;
      background: linear-gradient(180deg, var(--gold-bright), var(--gold)); color: #1F1306;
      font-weight: 800; font-size: 0.94rem;
    }
    .pager {
      display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
      gap: 14px; margin-top: 24px;
    }
    .pager-link {
      background: var(--parchment-bright); border: 1.5px solid var(--oak);
      border-radius: 14px; padding: 16px 18px; display: block;
    }
    .pager-link:hover { border-color: var(--gold-deep); }
    .pager-link small { display: block; color: var(--gold-deep); font-weight: 700; margin-bottom: 4px; }
    .pager-link strong { color: var(--canopy); font-size: 0.94rem; }
    .pager-link.right { text-align: right; }
    @media (max-width: 680px) {
      .article-hero { grid-template-columns: 1fr; padding: 24px 20px; }
      .article-content { padding: 22px 20px; }
    }
"""

# 1. Generate individual article pages: /updates/<slug>.html
for idx, a in enumerate(ARTICLES):
    url = f"https://lembahagung.my.id/updates/{a['slug']}"
    prev_a = ARTICLES[idx - 1] if idx > 0 else None
    next_a = ARTICLES[idx + 1] if idx < len(ARTICLES) - 1 else None
    points_html = "\n".join(
        f"        <li><strong>{html.escape(k)}:</strong> {html.escape(v)}</li>"
        for k, v in a["points"]
    )
    nav_cards = []
    if prev_a:
        nav_cards.append(f'<a class="pager-link" href="/updates/{prev_a["slug"]}"><small>&larr; Artikel Lebih Baru</small><strong>{html.escape(prev_a["version"] + " — " + prev_a["title"])}</strong></a>')
    if next_a:
        nav_cards.append(f'<a class="pager-link right" href="/updates/{next_a["slug"]}"><small>Artikel Sebelumnya &rarr;</small><strong>{html.escape(next_a["version"] + " — " + next_a["title"])}</strong></a>')

    ld_article = json.dumps({
        "@context": "https://schema.org",
        "@type": "Article",
        "headline": a["title"],
        "description": a["lead"],
        "image": f"https://lembahagung.my.id{a['img']}",
        "datePublished": a["date"],
        "dateModified": a["date"],
        "inLanguage": "id",
        "mainEntityOfPage": {"@type": "WebPage", "@id": url},
        "author": {"@type": "Organization", "name": "Lembah Agung"},
        "publisher": {
            "@type": "Organization",
            "name": "Lembah Agung",
            "logo": {"@type": "ImageObject", "url": "https://lembahagung.my.id/assets/icon.png"}
        }
    }, ensure_ascii=False)

    ld_bc = json.dumps({
        "@context": "https://schema.org",
        "@type": "BreadcrumbList",
        "itemListElement": [
            {"@type": "ListItem", "position": 1, "name": "Beranda", "item": "https://lembahagung.my.id/"},
            {"@type": "ListItem", "position": 2, "name": "Apa yang Baru?", "item": "https://lembahagung.my.id/updates"},
            {"@type": "ListItem", "position": 3, "name": a["version"], "item": url}
        ]
    }, ensure_ascii=False)

    page_html = f"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>{html.escape(a['version'])} — {html.escape(a['title'])} | Lembah Agung</title>
  <meta name="description" content="{html.escape(a['lead'])}">
  <meta name="robots" content="index, follow">
  <link rel="canonical" href="{url}">
  <meta property="og:title" content="{html.escape(a['version'] + ' — ' + a['title'])}">
  <meta property="og:description" content="{html.escape(a['lead'])}">
  <meta property="og:image" content="https://lembahagung.my.id{a['img']}">
  <meta property="og:type" content="article">
  <meta property="og:url" content="{url}">
  <meta name="twitter:card" content="summary_large_image">
  <meta name="theme-color" content="#11241B">
  <link rel="icon" type="image/png" href="/assets/icon.png">
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cinzel:wght@600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <script type="application/ld+json">{ld_article}</script>
  <script type="application/ld+json">{ld_bc}</script>
  <style>
{BASE_CSS}
{ARTICLE_CSS}
  </style>
</head>
<body>
  <header class="site-header">
    <div class="container nav-bar">
      <a href="/" class="brand">
        <img src="/assets/icon.png" alt="Logo Lembah Agung">
        <span>Lembah Agung</span>
      </a>
      <nav class="nav-links" aria-label="Navigasi utama">
        <a href="/">Beranda</a>
        <a href="/updates" class="active">Apa yang Baru?</a>
        <a href="/status">Status Server</a>
        <a href="/privacy">Privasi</a>
        <a href="/download/LembahAgung-v1.31.1.apk" download class="nav-cta">Unduh v1.31.1</a>
      </nav>
    </div>
  </header>

  <main class="container">
    <nav class="crumb" aria-label="Breadcrumb">
      <a href="/">Beranda</a> &rsaquo; <a href="/updates">Apa yang Baru?</a> &rsaquo; <span>{html.escape(a['version'])}</span>
    </nav>

    <article class="article-shell">
      <div class="article-hero">
        <div>
          <div class="meta-row">
            <span class="ver-pill">{html.escape(a['badge'])}</span>
            <span>{html.escape(a['cat_label'])}</span>
            <span>&middot;</span>
            <time datetime="{a['date']}">{html.escape(a['date_label'])}</time>
          </div>
          <h1>{html.escape(a['title'])}</h1>
          <p>{html.escape(a['lead'])}</p>
        </div>
        <img src="{a['img']}" alt="{html.escape(a['title'])}">
      </div>

      <div class="article-content">
        <p class="intro">{html.escape(a['intro'])}</p>
        <h2>Rincian Perubahan &amp; Fitur Baru</h2>
        <ul class="detail-list">
{points_html}
        </ul>

        <div class="cta-box">
          <div>
            <strong>Mainkan Versi Terbaru Lembah Agung (v1.31.1)</strong>
            <span>Unduh langsung APK resmi Android (33,8 MB) — gratis &amp; aman via HTTPS.</span>
          </div>
          <a href="/download/LembahAgung-v1.31.1.apk" download class="btn-dl">Unduh APK v1.31.1</a>
        </div>
      </div>
    </article>

    <nav class="pager" aria-label="Navigasi artikel lainnya">
      {"".join(nav_cards)}
    </nav>
  </main>

  <footer class="site-footer">
    <div class="container footer-inner">
      <div>&copy; 2026 Lembah Agung (lembahagung.my.id). Seluruh hak cipta dilindungi.</div>
      <div class="footer-links">
        <a href="/">Beranda</a>
        <a href="/updates">Semua Artikel</a>
        <a href="/download/LembahAgung-v1.31.1.apk" download>Unduh APK</a>
        <a href="/status">Status Server</a>
        <a href="/privacy">Privasi</a>
      </div>
    </div>
  </footer>
</body>
</html>
"""
    with open(os.path.join(UPDATES_DIR, f"{a['slug']}.html"), "w", encoding="utf-8") as f:
        f.write(page_html)

# 2. Regenerate /updates.html so EVERY card links to /updates/<slug>
cards_html = []
for a in ARTICLES:
    feat_cls = " featured" if a["featured"] else ""
    pts = "\n".join(
        f"            <li><strong>{html.escape(k)}:</strong> {html.escape(v)}</li>"
        for k, v in a["points"][:3]
    )
    cards_html.append(f"""      <article class="article-card{feat_cls}" data-cat="{a['cat']}">
        <a class="article-thumb" href="/updates/{a['slug']}">
          <img src="{a['img']}" alt="{html.escape(a['title'])}" loading="lazy">
          <span class="ver-pill">{html.escape(a['badge'])}</span>
        </a>
        <div class="article-body">
          <div class="article-meta">
            <span class="tag">{html.escape(a['cat_label'])}</span>
            <time datetime="{a['date']}">{html.escape(a['date_label'])}</time>
          </div>
          <h2><a href="/updates/{a['slug']}">{html.escape(a['title'])}</a></h2>
          <p class="article-lead">{html.escape(a['lead'])}</p>
          <ul class="article-points">
{pts}
          </ul>
          <div class="article-footer">
            <a href="/updates/{a['slug']}" class="read-link">Baca Artikel Lengkap &rarr;</a>
            <a href="/download/LembahAgung-v1.31.1.apk" download class="dl-mini">Unduh v1.31.1</a>
          </div>
        </div>
      </article>""")

updates_index_html = f"""<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Apa yang Baru? — Artikel Update Terbaru Lembah Agung</title>
  <meta name="description" content="Kumpulan artikel pembaruan, patch notes, fitur baru, kostum Tier 1–5, Wilayahku Lv.12, Boss Raid, dan server multiplayer Lembah Agung.">
  <meta name="robots" content="index, follow">
  <link rel="canonical" href="https://lembahagung.my.id/updates">
  <meta property="og:title" content="Apa yang Baru? — Update Terbaru Lembah Agung">
  <meta property="og:description" content="Baca semua catatan pembaruan dan artikel fitur baru game RPG Android Lembah Agung.">
  <meta property="og:image" content="https://lembahagung.my.id/assets/icon.png">
  <meta property="og:type" content="website">
  <meta property="og:url" content="https://lembahagung.my.id/updates">
  <meta name="theme-color" content="#11241B">
  <link rel="icon" type="image/png" href="/assets/icon.png">
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cinzel:wght@600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <script type="application/ld+json">
  {{
    "@context": "https://schema.org",
    "@type": "Blog",
    "name": "Apa yang Baru? — Berita & Update Lembah Agung",
    "url": "https://lembahagung.my.id/updates",
    "description": "Kumpulan artikel pembaruan dan patch notes resmi game RPG Android Lembah Agung.",
    "inLanguage": "id"
  }}
  </script>
  <style>
{BASE_CSS}
    .container {{ max-width: 1040px; }}
    .hero {{
      background: radial-gradient(ellipse 70% 60% at 80% 30%, rgba(212, 155, 53, 0.18), transparent 65%), linear-gradient(180deg, #0D1D15 0%, var(--canopy) 100%);
      color: var(--cream-text); padding: 50px 0 46px; border-bottom: 3px solid var(--gold);
    }}
    .hero h1 {{ font-size: clamp(1.9rem, 3.8vw, 2.75rem); color: #FFF9EB; margin-bottom: 10px; }}
    .hero p {{ color: var(--cream-muted); max-width: 62ch; font-size: 1rem; margin-bottom: 22px; }}
    .filter-row {{ display: flex; flex-wrap: wrap; gap: 10px; }}
    .filter-btn {{
      font-family: inherit; padding: 9px 16px; border-radius: 999px;
      border: 1px solid rgba(212, 155, 53, 0.45); background: rgba(255, 251, 242, 0.06);
      color: var(--cream-text); font-weight: 700; font-size: 0.86rem; cursor: pointer;
    }}
    .filter-btn:hover {{ border-color: var(--gold-bright); }}
    .filter-btn[aria-pressed="true"] {{
      background: linear-gradient(180deg, var(--gold-bright), var(--gold));
      color: #1F1306; border-color: #F7DA94;
    }}
    .articles-wrap {{ padding: 44px 0 40px; }}
    .articles-list {{ display: grid; gap: 22px; }}
    .article-card {{
      background: var(--parchment-bright); border: 1.5px solid var(--oak); border-radius: 18px;
      overflow: hidden; display: grid; grid-template-columns: 220px minmax(0, 1fr);
      box-shadow: 0 8px 22px rgba(44, 29, 17, 0.06);
    }}
    .article-card.featured {{ border: 2px solid var(--gold); box-shadow: 0 12px 30px rgba(150, 100, 18, 0.14); }}
    .article-thumb {{
      background: radial-gradient(circle at center, rgba(212, 155, 53, 0.18), rgba(17, 36, 27, 0.92));
      padding: 24px; display: flex; flex-direction: column; align-items: center; justify-content: center;
      gap: 10px; border-right: 1px solid rgba(199, 162, 103, 0.5);
    }}
    .article-thumb img {{ max-height: 118px; max-width: 140px; object-fit: contain; filter: drop-shadow(0 8px 14px rgba(0, 0, 0, 0.32)); }}
    .ver-pill {{
      display: inline-block; padding: 4px 11px; border-radius: 999px; font-size: 0.78rem;
      font-weight: 800; background: linear-gradient(180deg, var(--gold-bright), var(--gold)); color: #1F1306;
    }}
    .article-body {{ padding: 24px 28px; }}
    .article-meta {{ display: flex; flex-wrap: wrap; align-items: center; gap: 10px; font-size: 0.82rem; color: var(--ink-muted); font-weight: 600; margin-bottom: 8px; }}
    .tag {{ padding: 2px 9px; border-radius: 999px; background: var(--parchment-shade); color: var(--gold-deep); font-weight: 800; font-size: 0.75rem; }}
    .article-body h2 {{ font-size: 1.28rem; color: var(--canopy); line-height: 1.28; margin-bottom: 10px; }}
    .article-body h2 a:hover {{ color: var(--gold-deep); text-decoration: underline; }}
    .article-lead {{ font-size: 0.95rem; color: var(--ink-muted); margin-bottom: 14px; }}
    .article-points {{ padding-left: 19px; display: grid; gap: 7px; font-size: 0.91rem; color: var(--ink); }}
    .article-points strong {{ color: var(--canopy); }}
    .article-footer {{
      margin-top: 16px; padding-top: 12px; border-top: 1px dashed rgba(199, 162, 103, 0.65);
      display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 10px;
    }}
    .read-link {{ font-weight: 800; font-size: 0.9rem; color: var(--gold-deep); }}
    .read-link:hover {{ text-decoration: underline; }}
    .dl-mini {{
      display: inline-flex; align-items: center; gap: 6px; padding: 7px 14px; border-radius: 9px;
      background: var(--canopy); color: var(--gold-bright); font-weight: 700; font-size: 0.84rem;
    }}
    @media (max-width: 740px) {{
      .article-card {{ grid-template-columns: 1fr; }}
      .article-thumb {{ border-right: none; border-bottom: 1px solid rgba(199, 162, 103, 0.5); flex-direction: row; justify-content: flex-start; padding: 18px 20px; }}
      .article-thumb img {{ max-height: 76px; }}
      .article-body {{ padding: 20px; }}
    }}
  </style>
</head>
<body>
  <header class="site-header">
    <div class="container nav-bar">
      <a href="/" class="brand">
        <img src="/assets/icon.png" alt="Logo Lembah Agung">
        <span>Lembah Agung</span>
      </a>
      <nav class="nav-links" aria-label="Navigasi utama">
        <a href="/">Beranda</a>
        <a href="/updates" class="active">Apa yang Baru?</a>
        <a href="/status">Status Server</a>
        <a href="/privacy">Privasi</a>
        <a href="/download/LembahAgung-v1.31.1.apk" download class="nav-cta">Unduh v1.31.1</a>
      </nav>
    </div>
  </header>

  <section class="hero">
    <div class="container">
      <h1>Apa yang Baru di Lembah Agung?</h1>
      <p>Kumpulan artikel pembaruan resmi, catatan rilis, fitur gameplay baru, kostum karakter, hingga peningkatan server multiplayer Lembah Agung.</p>
      <div class="filter-row" role="group" aria-label="Filter kategori artikel">
        <button type="button" class="filter-btn" aria-pressed="true" data-filter="all">Semua Artikel ({len(ARTICLES)})</button>
        <button type="button" class="filter-btn" aria-pressed="false" data-filter="server">Server &amp; Sistem</button>
        <button type="button" class="filter-btn" aria-pressed="false" data-filter="karakter">Karakter &amp; Sosial</button>
        <button type="button" class="filter-btn" aria-pressed="false" data-filter="dunia">Wilayahku &amp; Gameplay</button>
      </div>
    </div>
  </section>

  <main class="container articles-wrap">
    <div class="articles-list">
{chr(10).join(cards_html)}
    </div>
  </main>

  <footer class="site-footer">
    <div class="container footer-inner">
      <div>&copy; 2026 Lembah Agung (lembahagung.my.id). Seluruh hak cipta dilindungi.</div>
      <div class="footer-links">
        <a href="/">Beranda</a>
        <a href="/updates">Apa yang Baru?</a>
        <a href="/download/LembahAgung-v1.31.1.apk" download>Unduh APK</a>
        <a href="/status">Status Server</a>
        <a href="/privacy">Kebijakan Privasi</a>
      </div>
    </div>
  </footer>

  <script>
    (function setupFilters() {{
      const buttons = document.querySelectorAll('.filter-btn');
      const cards = document.querySelectorAll('.article-card');
      buttons.forEach((btn) => {{
        btn.addEventListener('click', () => {{
          const f = btn.getAttribute('data-filter');
          buttons.forEach((b) => b.setAttribute('aria-pressed', b === btn ? 'true' : 'false'));
          cards.forEach((c) => {{
            c.style.display = (f === 'all' || c.getAttribute('data-cat') === f) ? '' : 'none';
          }});
        }});
      }});
    }})();
  </script>
</body>
</html>
"""

with open(os.path.join(WEB_DIR, "updates.html"), "w", encoding="utf-8") as f:
    f.write(updates_index_html)

# 3. Regenerate sitemap.xml with ALL 13 canonical URLs
sitemap_urls = [
    ("https://lembahagung.my.id/", "2026-12-20", "weekly", "1.0"),
    ("https://lembahagung.my.id/updates", "2026-12-20", "weekly", "0.9"),
]
for a in ARTICLES:
    sitemap_urls.append((f"https://lembahagung.my.id/updates/{a['slug']}", a["date"], "monthly", "0.8"))
sitemap_urls.extend([
    ("https://lembahagung.my.id/status", "2026-12-20", "daily", "0.7"),
    ("https://lembahagung.my.id/privacy", "2026-12-20", "monthly", "0.5"),
])

sitemap_xml = '<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'
for loc, lastmod, freq, prio in sitemap_urls:
    sitemap_xml += f"  <url>\n    <loc>{loc}</loc>\n    <lastmod>{lastmod}</lastmod>\n    <changefreq>{freq}</changefreq>\n    <priority>{prio}</priority>\n  </url>\n"
sitemap_xml += "</urlset>\n"

with open(os.path.join(WEB_DIR, "sitemap.xml"), "w", encoding="utf-8") as f:
    f.write(sitemap_xml)

print(f"Generated {len(ARTICLES)} article pages, updated updates.html, and wrote {len(sitemap_urls)} URLs to sitemap.xml!")
