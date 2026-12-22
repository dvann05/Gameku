import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithRedirect,
  getRedirectResult,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  onAuthStateChanged,
  signOut
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import {
  getFirestore,
  doc,
  getDoc,
  setDoc,
  updateDoc,
  serverTimestamp
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

// ============================================================================
// 1. FIREBASE CONFIG (Loaded at runtime from untracked ./firebase-config.json)
// ============================================================================
const cfgResp = await fetch("./firebase-config.json", { cache: "no-store" });
if (!cfgResp.ok) throw new Error("Gagal memuat konfigurasi Firebase.");
const FIREBASE_CONFIG = await cfgResp.json();
const FIRESTORE_DB_ID = FIREBASE_CONFIG.firestoreDatabaseId || "ai-studio-android-lembahag-21c6e4ad-6bc4-476c-9401-f9f7e7e8b1f1";
const WS_URL = (location.protocol === "https:" ? "wss://" : "ws://") + location.host + "/ws";

const fbApp = initializeApp(FIREBASE_CONFIG);
const auth = getAuth(fbApp);
const db = getFirestore(fbApp, FIRESTORE_DB_ID);
const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: "select_account" });

// ============================================================================
// 2. GAME CATALOGS (Weapons, Items, Monsters, Biomes, Teleports)
// ============================================================================
const WEAPONS = [
  { id: "sword_01", name: "Pedang Kayu Latihan", atk: 12, price: 0, tier: 1 },
  { id: "sword_02", name: "Belati Tembaga", atk: 18, price: 180, tier: 1 },
  { id: "sword_03", name: "Pedang Besi Desa", atk: 26, price: 420, tier: 1 },
  { id: "sword_05", name: "Golok Rimba", atk: 38, price: 950, tier: 2 },
  { id: "sword_08", name: "Pedang Baja Ksatria", atk: 55, price: 2100, tier: 2 },
  { id: "sword_12", name: "Keris Zamrud", atk: 78, price: 4800, tier: 3 },
  { id: "sword_16", name: "Pedang Kristal Aether", atk: 112, price: 9500, tier: 3 },
  { id: "sword_20", name: "Bilah Api Ignis", atk: 158, price: 18000, tier: 4 },
  { id: "sword_25", name: "Pedang Cahaya Fajar", atk: 220, price: 35000, tier: 4 },
  { id: "sword_30", name: "Excalibur Lembah Agung", atk: 320, price: 75000, tier: 5 }
];

const ITEMS_META = {
  health_potion: { name: "Potion HP", desc: "Pulihkan +65% HP secara instan", price: 35, icon: "ico_hero_elixir" },
  bread: { name: "Roti Hangat", desc: "Pulihkan +45 STA & +20 HP", price: 22, icon: "ico_bread" },
  wood: { name: "Kayu Rimba", desc: "Bahan bangunan & kerajinan", price: 12, icon: "spr_tree_oak" },
  stone: { name: "Batu Granit", desc: "Bahan pondasi & tempa", price: 16, icon: "spr_rock_stone" },
  iron_ore: { name: "Bijih Besi", desc: "Mineral tempa senjata", price: 34, icon: "spr_rock_ore" },
  crystal: { name: "Kristal Aether", desc: "Kristal langka energi tinggi", price: 85, icon: "ico_crystal" },
  slime_gel: { name: "Gel Slime", desc: "Drop Slime Rimba", price: 15, icon: "ico_drop_slime_gel" },
  goblin_fang: { name: "Taring Goblin", desc: "Drop Goblin Penjarah", price: 28, icon: "ico_drop_goblin_fang" },
  shadow_pelt: { name: "Kulit Bayangan", desc: "Drop Serigala Bayangan", price: 46, icon: "ico_drop_shadow_pelt" },
  ancient_bone: { name: "Tulang Purba", desc: "Drop Tengkorak Penjaga", price: 65, icon: "ico_drop_ancient_bone" },
  golem_core: { name: "Inti Golem", desc: "Drop Golem Kristal", price: 120, icon: "ico_drop_golem_core" },
  dragon_scale: { name: "Sisik Naga", desc: "Drop Wyvern & Raja Naga", price: 240, icon: "ico_drop_dragon_scale" },
  boss_relic: { name: "Relik Bos Agung", desc: "Harta legendaris Bos Raid", price: 600, icon: "ico_drop_boss_relic" }
};

const OX = 3200;
const OY = 2400;
const WORLD_W = 14000;
const WORLD_H = 9600;

const TELEPORTS = [
  { id: "plaza", name: "Alun-Alun Desa", desc: "Zona aman, Kios & NPC", x: OX + 1020, y: OY + 760, icon: "🏡" },
  { id: "pier", name: "Dermaga Danau Zamrud", desc: "Danau jernih & sumber air", x: OX + 1620, y: OY + 990, icon: "🌊" },
  { id: "goblin", name: "Rimba Goblin (Lv.1–5)", desc: "Slime, Goblin & Serigala", x: OX + 2450, y: OY + 780, icon: "🌲" },
  { id: "ruins", name: "Reruntuhan Purba (Lv.6–10)", desc: "Tengkorak & Golem Kristal", x: OX + 4250, y: OY + 1450, icon: "🏛️" },
  { id: "titan", name: "Dataran Kristal — Titan (Bos T1)", desc: "Arena Bos Titan Kristal", x: 9280, y: 4280, icon: "💎" },
  { id: "dragon", name: "Kawah Naga — Ignis (Bos T2)", desc: "Arena Bos Raja Naga Ignis", x: OX + 8850, y: OY + 5950, icon: "🐉" }
];

const LOADING_TIPS = [
  "Mesin WebGL GPU aktif — seluruh sprite & bioma diproses di GPU agar berjalan mulus hingga 60 FPS!",
  "Tekan tombol Fullscreen di pojok kanan atas untuk layar penuh, dan Minimize untuk mengembalikan ukuran.",
  "Akun Google kamu langsung tersinkron ke Cloud Save Android — semua level, koin, dan tas tetap sama!",
  "Gunakan WASD / Joystick untuk bergerak, Spasi / Tombol SERANG untuk menebas, dan E / Aksi untuk menebang & menambang.",
  "Buka Peta (M) kapan saja untuk Teleport cepat ke Rimba Goblin, Dataran Kristal, atau Kawah Naga Ignis."
];

// ============================================================================
// 3. DOM HELPERS
// ============================================================================
const $ = (id) => document.getElementById(id);
const screens = {
  auth: $("auth-screen"),
  loading: $("loading-screen"),
  game: $("game-screen")
};

function showScreen(name) {
  Object.entries(screens).forEach(([k, el]) => {
    el.classList.toggle("active", k === name);
  });
}

function showToast(msg, duration = 2500) {
  const wrap = $("toast-container");
  const el = document.createElement("div");
  el.className = "toast-item";
  el.textContent = msg;
  wrap.appendChild(el);
  setTimeout(() => {
    el.style.opacity = "0";
    el.style.transform = "translateY(-8px)";
    el.style.transition = "all 0.22s ease";
    setTimeout(() => el.remove(), 240);
  }, duration);
}

// ============================================================================
// 4. AUTH SCREEN PARTICLES & SERVER HEALTH CHECK
// ============================================================================
let authParticlesRunning = true;
let authParticlesBound = false;
let authParticlesFrameFn = null;

function initAuthParticles() {
  const canvas = $("auth-particles");
  if (!canvas) return;
  if (authParticlesBound) {
    if (authParticlesFrameFn) requestAnimationFrame(authParticlesFrameFn);
    return;
  }
  authParticlesBound = true;
  const ctx = canvas.getContext("2d");
  const dots = Array.from({ length: 28 }, () => ({
    x: Math.random(),
    y: Math.random(),
    r: 1.2 + Math.random() * 2,
    vx: (Math.random() - 0.5) * 0.00022,
    vy: -0.00016 - Math.random() * 0.00028,
    a: 0.25 + Math.random() * 0.5,
    p: Math.random() * Math.PI * 2
  }));

  function resize() {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
  }
  resize();
  window.addEventListener("resize", resize);

  authParticlesFrameFn = function frame(t) {
    if (!authParticlesRunning) return;
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    for (const d of dots) {
      d.x = (d.x + d.vx + 1) % 1;
      d.y = (d.y + d.vy + 1) % 1;
      const glow = 0.55 + 0.45 * Math.sin(t * 0.002 + d.p);
      ctx.fillStyle = `rgba(255, 226, 145, ${(d.a * glow).toFixed(2)})`;
      ctx.beginPath();
      ctx.arc(d.x * canvas.width, d.y * canvas.height, d.r, 0, Math.PI * 2);
      ctx.fill();
    }
    requestAnimationFrame(authParticlesFrameFn);
  };
  requestAnimationFrame(authParticlesFrameFn);
}

async function checkServerHealth() {
  try {
    const res = await fetch("/health", { cache: "no-store" });
    if (!res.ok) throw new Error("offline");
    const data = await res.json();
    $("auth-server-text").textContent = `Server Online • ${data.online ?? 0} Petualang Aktif (${data.broadcastHz ?? 12}Hz)`;
  } catch {
    $("auth-server-text").textContent = "Server Lembah Agung Siap • Mode Cloud & Lokal";
  }
}

initAuthParticles();
checkServerHealth();

// ============================================================================
// 5. AUTHENTICATION FLOW (Google + Email/Password + Guest)
// ============================================================================
let authMode = "login";
let currentAuthUser = null;
let bootStarted = false;

function setAuthError(msg) {
  const el = $("auth-error");
  if (!msg) {
    el.classList.add("hidden");
    el.textContent = "";
    return;
  }
  el.textContent = msg;
  el.classList.remove("hidden");
}

function mapFirebaseAuthError(err) {
  const code = err?.code || "";
  if (code === "auth/popup-closed-by-user") return "Jendela login Google ditutup sebelum selesai.";
  if (code === "auth/unauthorized-domain") return "Domain belum terdaftar di Firebase Authorized Domains.";
  if (code === "auth/invalid-email") return "Format alamat email tidak valid.";
  if (code === "auth/user-not-found" || code === "auth/invalid-credential") return "Email atau kata sandi salah.";
  if (code === "auth/wrong-password") return "Kata sandi salah. Silakan coba lagi.";
  if (code === "auth/email-already-in-use") return "Email ini sudah terdaftar. Silakan masuk di tab Masuk.";
  if (code === "auth/weak-password") return "Kata sandi terlalu lemah (minimal 6 karakter).";
  if (code === "auth/operation-not-allowed") return "Login Email belum aktif di Firebase Console. Gunakan Google atau Mode Tamu.";
  if (code === "auth/network-request-failed") return "Koneksi internet bermasalah. Periksa jaringan kamu.";
  return err?.message || "Gagal masuk. Silakan coba lagi.";
}

document.querySelectorAll(".auth-tab").forEach((btn) => {
  btn.addEventListener("click", () => {
    authMode = btn.dataset.tab;
    document.querySelectorAll(".auth-tab").forEach((b) => b.classList.toggle("active", b === btn));
    $("field-name-wrap").classList.toggle("hidden", authMode !== "register");
    $("btn-email-submit").querySelector(".btn-label").textContent =
      authMode === "register" ? "Daftar & Mulai Petualangan" : "Masuk ke Lembah";
    setAuthError(null);
  });
});

$("btn-toggle-pw").addEventListener("click", () => {
  const inp = $("input-password");
  inp.type = inp.type === "password" ? "text" : "password";
});

$("btn-google-login").addEventListener("click", async () => {
  setAuthError(null);
  const btn = $("btn-google-login");
  btn.disabled = true;
  try {
    const cred = await signInWithPopup(auth, googleProvider);
    if (cred?.user) {
      beginAuthenticatedSession({
        uid: cred.user.uid,
        displayName: cred.user.displayName || "Perintis Lembah",
        email: cred.user.email || "",
        isGuest: false,
        firebaseUser: cred.user
      });
    }
  } catch (err) {
    if (err?.code === "auth/popup-blocked") {
      try {
        await signInWithRedirect(auth, googleProvider);
        return;
      } catch (redirErr) {
        setAuthError(mapFirebaseAuthError(redirErr));
      }
    } else {
      setAuthError(mapFirebaseAuthError(err));
    }
  } finally {
    btn.disabled = false;
  }
});

$("email-auth-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  setAuthError(null);
  const email = $("input-email").value.trim();
  const password = $("input-password").value;
  const charName = $("input-name").value.trim();

  if (!email || !password) return setAuthError("Mohon isi email dan kata sandi terlebih dahulu.");
  if (password.length < 6) return setAuthError("Kata sandi minimal 6 karakter.");

  const btn = $("btn-email-submit");
  btn.disabled = true;
  try {
    let cred;
    if (authMode === "register") {
      cred = await createUserWithEmailAndPassword(auth, email, password);
      const finalName = charName || email.split("@")[0].slice(0, 20) || "Perintis";
      await updateProfile(cred.user, { displayName: finalName }).catch(() => {});
    } else {
      cred = await signInWithEmailAndPassword(auth, email, password);
    }
    beginAuthenticatedSession({
      uid: cred.user.uid,
      displayName: cred.user.displayName || charName || email.split("@")[0] || "Perintis",
      email: cred.user.email || email,
      isGuest: false,
      firebaseUser: cred.user
    });
  } catch (err) {
    setAuthError(mapFirebaseAuthError(err));
  } finally {
    btn.disabled = false;
  }
});

$("btn-guest-login").addEventListener("click", () => {
  setAuthError(null);
  let guestUid = localStorage.getItem("la_web_guest_uid");
  if (!guestUid) {
    guestUid = "webguest_" + Math.random().toString(36).slice(2, 10);
    localStorage.setItem("la_web_guest_uid", guestUid);
  }
  beginAuthenticatedSession({
    uid: guestUid,
    displayName: localStorage.getItem("la_web_guest_name") || "Petualang Web",
    email: "",
    isGuest: true,
    firebaseUser: null
  });
});

$("auth-checking").classList.remove("hidden");
$("auth-forms-wrap").classList.add("hidden");

const authCheckFallbackTimer = setTimeout(() => {
  if (!bootStarted) {
    $("auth-checking").classList.add("hidden");
    $("auth-forms-wrap").classList.remove("hidden");
  }
}, 4000);

getRedirectResult(auth).catch((err) => {
  if (err) setAuthError(mapFirebaseAuthError(err));
});

onAuthStateChanged(auth, (user) => {
  clearTimeout(authCheckFallbackTimer);
  if (bootStarted) return;
  if (user) {
    beginAuthenticatedSession({
      uid: user.uid,
      displayName: user.displayName || user.email?.split("@")[0] || "Perintis Lembah",
      email: user.email || "",
      isGuest: false,
      firebaseUser: user
    });
  } else {
    $("auth-checking").classList.add("hidden");
    $("auth-forms-wrap").classList.remove("hidden");
  }
});

// ============================================================================
// 6. LOADING SCREEN CONTROLLER
// ============================================================================
let tipInterval = null;

function setLoadingProgress(percent, statusText, stageId, stageState) {
  const clamped = Math.max(0, Math.min(100, Math.round(percent)));
  $("loading-bar-fill").style.width = clamped + "%";
  $("loading-percent").textContent = clamped + "%";
  if (statusText) $("loading-status-text").textContent = statusText;
  if (stageId && stageState) {
    const el = $(stageId);
    if (el) {
      el.classList.remove("active", "done");
      el.classList.add(stageState);
    }
  }
}

function startLoadingTips() {
  let idx = 0;
  $("loading-tip-text").textContent = LOADING_TIPS[0];
  clearInterval(tipInterval);
  tipInterval = setInterval(() => {
    idx = (idx + 1) % LOADING_TIPS.length;
    $("loading-tip-text").textContent = LOADING_TIPS[idx];
  }, 3600);
}

// ============================================================================
// 7. PIXI.JS GPU TEXTURE PRELOADER
// ============================================================================
const TEX = {};

const ASSET_MANIFEST = [
  ["tex_grass_meadow", "./assets/tex/tex_grass_meadow.webp"],
  ["tex_cobblestone_path", "./assets/tex/tex_cobblestone_path.webp"],
  ["tex_water_lake", "./assets/tex/tex_water_lake.webp"],
  ["tex_volcanic_ruin", "./assets/tex/tex_volcanic_ruin.webp"],
  ["tex_forest_moss", "./assets/tex/tex_forest_moss.webp"],
  ["tex_savanna_sand", "./assets/tex/tex_savanna_sand.webp"],
  ["tex_ancient_ruins", "./assets/tex/tex_ancient_ruins.webp"],
  ["tex_crystal_slate", "./assets/tex/tex_crystal_slate.webp"],
  ["tex_snow_tundra", "./assets/tex/tex_snow_tundra.webp"],

  ...["down", "up", "left", "right"].flatMap((dir) =>
    [0, 1, 2, 3].map((i) => [`spr_hero_${dir}_${i}`, `./assets/sprites/spr_hero_${dir}_${i}.webp`])
  ),
  ...["d", "l", "r"].flatMap((dir) =>
    [0, 1, 2, 3].map((i) => [`spr_hero_slash_${dir}_${i}`, `./assets/sprites/spr_hero_slash_${dir}_${i}.webp`])
  ),
  ["spr_hero_idle", "./assets/sprites/spr_hero_idle.webp"],

  ["spr_mon_slime", "./assets/sprites/spr_mon_slime.webp"],
  ["spr_mon_slime_1", "./assets/sprites/spr_mon_slime_1.webp"],
  ["spr_mon_goblin", "./assets/sprites/spr_mon_goblin.webp"],
  ["spr_mon_goblin_1", "./assets/sprites/spr_mon_goblin_1.webp"],
  ["spr_mon_wolf", "./assets/sprites/spr_mon_wolf.webp"],
  ["spr_mon_skeleton", "./assets/sprites/spr_mon_skeleton.webp"],
  ["spr_mon_golem", "./assets/sprites/spr_mon_golem.webp"],
  ["spr_mon_golem_1", "./assets/sprites/spr_mon_golem_1.webp"],
  ["spr_mon_wyvern", "./assets/sprites/spr_mon_wyvern.webp"],
  ["spr_boss_titan", "./assets/sprites/spr_boss_titan.webp"],
  ["spr_boss_dragon", "./assets/sprites/spr_boss_dragon.webp"],

  ...Array.from({ length: 12 }, (_, i) => [`spr_house_lv${i + 1}`, `./assets/sprites/spr_house_lv${i + 1}.webp`]),

  ["spr_tree_oak", "./assets/sprites/spr_tree_oak.webp"],
  ["spr_tree_pine", "./assets/sprites/spr_tree_pine.webp"],
  ["spr_tree_banyan", "./assets/sprites/spr_tree_banyan.webp"],
  ["spr_rock_stone", "./assets/sprites/spr_rock_stone.webp"],
  ["spr_rock_ore", "./assets/sprites/spr_rock_ore.webp"],
  ["spr_rock_gold", "./assets/sprites/spr_rock_gold.webp"],
  ["spr_rock_crystal", "./assets/sprites/spr_rock_crystal.webp"],
  ["spr_rock_crystal_cyan", "./assets/sprites/spr_rock_crystal_cyan.webp"],
  ["spr_npc_elder", "./assets/sprites/spr_npc_elder.webp"],
  ["spr_npc_smith", "./assets/sprites/spr_npc_smith.webp"],
  ["spr_npc_merchant", "./assets/sprites/spr_npc_merchant.webp"],
  ["spr_stall_weapon", "./assets/sprites/spr_stall_weapon.webp"],
  ["spr_stall_produce", "./assets/sprites/spr_stall_produce.webp"],
  ["spr_stall_magic", "./assets/sprites/spr_stall_magic.webp"],
  ["spr_prop_notice_board", "./assets/sprites/spr_prop_notice_board.webp"],
  ["spr_prop_well", "./assets/sprites/spr_prop_well.webp"],
  ["spr_prop_lantern", "./assets/sprites/spr_prop_lantern.webp"],
  ["spr_prop_chest", "./assets/sprites/spr_prop_chest.webp"],
  ["spr_candi_altar", "./assets/sprites/spr_candi_altar.webp"],
  ["spr_bldg_windmill_f0", "./assets/sprites/spr_bldg_windmill_f0.webp"],
  ["spr_bldg_forge_f0", "./assets/sprites/spr_bldg_forge_f0.webp"],
  ["spr_bldg_watchtower_f0", "./assets/sprites/spr_bldg_watchtower_f0.webp"],
  ["spr_animal_chicken", "./assets/sprites/spr_animal_chicken.webp"],
  ["spr_animal_sheep", "./assets/sprites/spr_animal_sheep.webp"],
  ["spr_animal_cow", "./assets/sprites/spr_animal_cow.webp"],

  ...WEAPONS.map((w) => [`ico_${w.id}`, `./assets/sprites/ico_${w.id}.webp`])
];

function waitForPixi() {
  return new Promise((resolve) => {
    if (window.PIXI) return resolve();
    const t = setInterval(() => {
      if (window.PIXI) {
        clearInterval(t);
        resolve();
      }
    }, 30);
  });
}

function preloadPixiTextures(onProgress) {
  return new Promise((resolve) => {
    const total = ASSET_MANIFEST.length;
    let done = 0;

    function tick() {
      done++;
      onProgress(done, total);
      if (done >= total) resolve();
    }

    for (const [key, src] of ASSET_MANIFEST) {
      if (TEX[key]) {
        tick();
        continue;
      }
      const img = new Image();
      img.decoding = "async";
      img.onload = () => {
        TEX[key] = window.PIXI.Texture.from(img);
        tick();
      };
      img.onerror = () => tick();
      img.src = src;
    }
  });
}

// ============================================================================
// 8. CLOUD SAVE (100% COMPATIBLE WITH ANDROID FIRESTORE RULES)
// ============================================================================
function createDefaultSave(uid, displayName) {
  return {
    userId: uid,
    displayName: (displayName || "Perintis Lembah").trim().slice(0, 30) || "Perintis Lembah",
    gold: 1000,
    xp: 0,
    level: 1,
    energy: 100,
    houseLevel: 1,
    powerScore: 145,
    axeLevel: 1,
    pickaxeLevel: 1,
    rodLevel: 1,
    swordLevel: 1,
    inventory: {
      sword_01: 1,
      wood: 8,
      stone: 4,
      wheat_seed: 5,
      carrot_seed: 2,
      bread: 20,
      health_potion: 20
    },
    structures: [],
    placedStructures: [],
    estateUnlocked: false,
    pasturePens: [],
    farmPlots: [],
    animals: [],
    questProgress: {},
    claimedQuests: [],
    npcAffinity: { elder_arya: 10 },
    appearance: {
      outfitId: "tunic_emerald",
      hatId: "hat_explorer",
      equippedWeaponId: "sword_01"
    },
    ownedCosmetics: ["tunic_emerald", "hat_explorer"],
    statPoints: 0,
    statStr: 0,
    statInt: 0,
    statVit: 0,
    statAgi: 0,
    statLuk: 0,
    statSta: 0,
    dailyRaidCount: 0,
    dailyRaidDate: ""
  };
}

function localSaveKey(uid) {
  return `la_web_save_v1_${uid}`;
}

function sanitizeSaveForFirestore(save) {
  const cleanInv = {};
  let count = 0;
  for (const [k, v] of Object.entries(save.inventory || {})) {
    if (count >= 295) break;
    const qty = Math.max(0, Math.floor(Number(v) || 0));
    if (qty > 0) { cleanInv[k] = qty; count++; }
  }
  const cleanQuests = {};
  let qCount = 0;
  for (const [k, v] of Object.entries(save.questProgress || {})) {
    if (qCount >= 38) break;
    cleanQuests[k] = Math.max(0, Math.floor(Number(v) || 0));
    qCount++;
  }
  const cleanAffinity = {};
  let aCount = 0;
  for (const [k, v] of Object.entries(save.npcAffinity || {})) {
    if (aCount >= 18) break;
    cleanAffinity[k] = Math.max(0, Math.floor(Number(v) || 0));
    aCount++;
  }
  const cleanAppearance = {};
  if (save.appearance && typeof save.appearance === "object") {
    let apCount = 0;
    for (const [k, v] of Object.entries(save.appearance)) {
      if (apCount >= 10) break;
      cleanAppearance[k] = v;
      apCount++;
    }
  } else {
    cleanAppearance.outfitId = "tunic_emerald";
    cleanAppearance.hatId = "hat_explorer";
  }

  return {
    displayName: String(save.displayName || "Perintis Lembah").trim().slice(0, 30) || "Perintis Lembah",
    gold: Math.max(0, Math.min(99999999, Math.floor(Number(save.gold) || 0))),
    xp: Math.max(0, Math.min(99999999, Math.floor(Number(save.xp) || 0))),
    level: Math.max(1, Math.min(999, Math.floor(Number(save.level) || 1))),
    energy: Math.max(0, Math.min(100, Math.floor(Number(save.energy) || 0))),
    houseLevel: Math.max(1, Math.min(12, Math.floor(Number(save.houseLevel) || 1))),
    powerScore: Math.max(0, Math.min(99999999, Math.floor(Number(save.powerScore) || 145))),
    axeLevel: Math.max(1, Math.min(5, Math.floor(Number(save.axeLevel) || 1))),
    pickaxeLevel: Math.max(1, Math.min(5, Math.floor(Number(save.pickaxeLevel) || 1))),
    rodLevel: Math.max(1, Math.min(5, Math.floor(Number(save.rodLevel) || 1))),
    swordLevel: Math.max(1, Math.min(5, Math.floor(Number(save.swordLevel) || 1))),
    inventory: cleanInv,
    structures: Array.isArray(save.structures) ? save.structures.slice(0, 10) : [],
    placedStructures: Array.isArray(save.placedStructures) ? save.placedStructures.slice(0, 10) : [],
    estateUnlocked: Boolean(save.estateUnlocked),
    pasturePens: Array.isArray(save.pasturePens) ? save.pasturePens.slice(0, 12) : [],
    farmPlots: Array.isArray(save.farmPlots) ? save.farmPlots.slice(0, 32) : [],
    animals: Array.isArray(save.animals) ? save.animals.slice(0, 100) : [],
    questProgress: cleanQuests,
    claimedQuests: Array.isArray(save.claimedQuests) ? save.claimedQuests.slice(0, 40) : [],
    npcAffinity: cleanAffinity,
    appearance: cleanAppearance,
    ownedCosmetics: Array.isArray(save.ownedCosmetics) ? save.ownedCosmetics.slice(0, 40) : ["tunic_emerald", "hat_explorer"],
    statPoints: Math.max(0, Math.min(9999, Math.floor(Number(save.statPoints) || 0))),
    statStr: Math.max(0, Math.min(9999, Math.floor(Number(save.statStr) || 0))),
    statInt: Math.max(0, Math.min(9999, Math.floor(Number(save.statInt) || 0))),
    statVit: Math.max(0, Math.min(9999, Math.floor(Number(save.statVit) || 0))),
    statAgi: Math.max(0, Math.min(9999, Math.floor(Number(save.statAgi) || 0))),
    statLuk: Math.max(0, Math.min(9999, Math.floor(Number(save.statLuk) || 0))),
    statSta: Math.max(0, Math.min(9999, Math.floor(Number(save.statSta) || 0))),
    dailyRaidCount: Math.max(0, Math.min(50, Math.floor(Number(save.dailyRaidCount) || 0))),
    dailyRaidDate: String(save.dailyRaidDate || "").slice(0, 16),
    updatedAt: serverTimestamp()
  };
}

let cloudDocExists = false;

async function loadPlayerSave(user) {
  cloudDocExists = false;
  let localBackup = null;
  try {
    const raw = localStorage.getItem(localSaveKey(user.uid));
    if (raw) localBackup = JSON.parse(raw);
  } catch {}

  if (user.isGuest) {
    const chosen = localBackup || createDefaultSave(user.uid, user.displayName);
    localStorage.setItem(localSaveKey(user.uid), JSON.stringify(chosen));
    return chosen;
  }

  try {
    const ref = doc(db, "users", user.uid, "game_saves", "primary");
    const snap = await getDoc(ref);
    if (snap.exists()) {
      cloudDocExists = true;
      const merged = { ...createDefaultSave(user.uid, user.displayName), ...snap.data(), userId: user.uid };
      localStorage.setItem(localSaveKey(user.uid), JSON.stringify(merged));
      return merged;
    } else {
      const initial = localBackup || createDefaultSave(user.uid, user.displayName);
      initial.userId = user.uid;
      await setDoc(ref, { ...sanitizeSaveForFirestore(initial), userId: user.uid, createdAt: serverTimestamp() })
        .then(() => { cloudDocExists = true; })
        .catch(() => {});
      localStorage.setItem(localSaveKey(user.uid), JSON.stringify(initial));
      return initial;
    }
  } catch (err) {
    console.warn("[CloudSave] Fallback to local save:", err);
    return localBackup || createDefaultSave(user.uid, user.displayName);
  }
}

let saveDebounceTimer = null;
async function savePlayerProgress(immediate = false) {
  if (!state.save || !currentAuthUser) return;
  try { localStorage.setItem(localSaveKey(currentAuthUser.uid), JSON.stringify(state.save)); } catch {}
  if (currentAuthUser.isGuest) {
    $("hud-save-text").textContent = "💾 Lokal Tersimpan";
    return;
  }

  const doCloudWrite = async () => {
    $("hud-save-text").textContent = "☁️ Menyimpan...";
    try {
      const ref = doc(db, "users", currentAuthUser.uid, "game_saves", "primary");
      const payload = sanitizeSaveForFirestore(state.save);
      if (cloudDocExists) {
        await updateDoc(ref, payload);
      } else {
        await setDoc(ref, { ...payload, userId: currentAuthUser.uid, createdAt: serverTimestamp() });
        cloudDocExists = true;
      }
      $("hud-save-text").textContent = "☁️ Tersimpan";
    } catch {
      $("hud-save-text").textContent = "💾 Backup Lokal";
    }
  };

  clearTimeout(saveDebounceTimer);
  if (immediate) {
    await doCloudWrite();
  } else {
    $("hud-save-text").textContent = "☁️ Sinkronisasi...";
    saveDebounceTimer = setTimeout(doCloudWrite, 1800);
  }
}

// ============================================================================
// 9. MULTIPLAYER WEBSOCKET CLIENT (Live 12Hz Sync with Android & Web)
// ============================================================================
let ws = null;
let mpConnected = false;
let lastMoveSentAt = 0;
let wsPingInterval = null;
let wsReconnectTimer = null;
const remotePlayers = new Map();

function appendChatMessage(sender, text, isSystem = false) {
  const box = $("chat-messages");
  const div = document.createElement("div");
  div.className = "chat-msg" + (isSystem ? " system" : "");
  if (isSystem) {
    div.textContent = text;
  } else {
    const strong = document.createElement("strong");
    strong.textContent = sender + ": ";
    div.appendChild(strong);
    div.appendChild(document.createTextNode(text));
  }
  box.appendChild(div);
  while (box.children.length > 35) box.firstChild.remove();
  box.scrollTop = box.scrollHeight;
}

function updateMpHud(onlineCount) {
  $("hud-mp-dot").classList.toggle("online", mpConnected);
  $("hud-mp-text").textContent = mpConnected ? `Online: ${onlineCount}` : "Mode Lokal";
}

function removeRemotePlayerNode(uid) {
  const rp = remotePlayers.get(uid);
  if (rp?.node && entityLayer) {
    entityLayer.removeChild(rp.node);
    rp.node.destroy({ children: true });
  }
  remotePlayers.delete(uid);
}

function connectMultiplayer(user) {
  return new Promise(async (resolve) => {
    if (user.isGuest || !user.firebaseUser) {
      mpConnected = false;
      updateMpHud(1);
      appendChatMessage("", "Mode Tamu aktif. Masuk dengan Google untuk bermain multiplayer real-time!", true);
      resolve(false);
      return;
    }

    let settled = false;
    const finish = (ok) => { if (!settled) { settled = true; resolve(ok); } };
    const timeout = setTimeout(() => finish(false), 3500);

    try {
      const idToken = await user.firebaseUser.getIdToken();
      ws = new WebSocket(WS_URL);

      ws.onopen = () => {
        ws.send(JSON.stringify({
          type: "auth",
          token: idToken,
          name: state.save.displayName,
          level: state.save.level,
          tier: Math.min(5, Math.max(1, Math.ceil(state.save.level / 10))),
          heroClass: "WARRIOR",
          weaponId: getEquippedWeapon().id,
          x: Math.round(state.player.x),
          y: Math.round(state.player.y),
          facing: state.player.facing,
          action: "idle",
          hp: Math.round(state.player.hp),
          maxHp: Math.round(state.player.maxHp),
          roomId: "valley"
        }));
      };

      ws.onmessage = (ev) => {
        let msg;
        try { msg = JSON.parse(ev.data); } catch { return; }

        if (msg.type === "auth_ok") {
          mpConnected = true;
          clearTimeout(timeout);
          appendChatMessage("", `Terhubung ke Server Lembah Agung (${msg.onlineTotal} pemain online).`, true);
          finish(true);
        } else if (msg.type === "room_joined") {
          for (const uid of Array.from(remotePlayers.keys())) removeRemotePlayerNode(uid);
          for (const p of msg.players || []) upsertRemotePlayer(p);
          updateMpHud(msg.online || remotePlayers.size + 1);
        } else if (msg.type === "player_joined" && msg.player) {
          upsertRemotePlayer(msg.player);
          updateMpHud(msg.online || remotePlayers.size + 1);
        } else if (msg.type === "player_left") {
          removeRemotePlayerNode(msg.uid);
          updateMpHud(msg.online || remotePlayers.size + 1);
        } else if (msg.type === "state_delta" && Array.isArray(msg.players)) {
          for (const p of msg.players) {
            if (p.uid !== currentAuthUser.uid) upsertRemotePlayer(p);
          }
        } else if (msg.type === "chat") {
          appendChatMessage(`[Lv.${msg.level || 1}] ${msg.name}`, msg.text);
        }
      };

      ws.onclose = () => {
        mpConnected = false;
        clearInterval(wsPingInterval);
        updateMpHud(1);
        clearTimeout(timeout);
        finish(false);
        if (state.running && currentAuthUser && !currentAuthUser.isGuest) {
          clearTimeout(wsReconnectTimer);
          wsReconnectTimer = setTimeout(() => {
            if (state.running && !mpConnected && currentAuthUser) connectMultiplayer(currentAuthUser);
          }, 5000);
        }
      };

      ws.onerror = () => { clearTimeout(timeout); finish(false); };

      clearInterval(wsPingInterval);
      wsPingInterval = setInterval(() => {
        if (ws && ws.readyState === WebSocket.OPEN) {
          ws.send(JSON.stringify({ type: "ping", ts: Date.now() }));
        }
      }, 25000);
    } catch {
      clearTimeout(timeout);
      finish(false);
    }
  });
}

function sendMpMove(force = false) {
  if (!mpConnected || !ws || ws.readyState !== WebSocket.OPEN) return;
  const now = performance.now();
  if (!force && now - lastMoveSentAt < 85) return;
  lastMoveSentAt = now;
  ws.send(JSON.stringify({
    type: "move",
    x: Math.round(state.player.x),
    y: Math.round(state.player.y),
    facing: state.player.facing,
    action: state.player.slashTimer > 0 ? "attack" : (state.player.moving ? "walk" : "idle"),
    weaponId: getEquippedWeapon().id,
    level: state.save.level,
    hp: Math.round(state.player.hp),
    maxHp: Math.round(state.player.maxHp)
  }));
}

// ============================================================================
// 10. CORE GAME STATE & WORLD DATA
// ============================================================================
const state = {
  save: null,
  player: {
    x: OX + 1020,
    y: OY + 760,
    facing: "down",
    moving: false,
    walkPhase: 0,
    hp: 120,
    maxHp: 120,
    mp: 100,
    maxMp: 100,
    slashTimer: 0,
    slashCooldown: 0,
    hurtTimer: 0,
    invulnTimer: 0
  },
  camera: {
    x: OX + 1020,
    y: OY + 760,
    shake: 0
  },
  landmarks: [],
  npcs: [],
  resources: [],
  monsters: [],
  animals: [],
  particles: [],
  floatingTexts: [],
  keys: new Set(),
  joystick: { active: false, dx: 0, dy: 0 },
  nearbyInteract: null,
  running: false,
  framesRendered: 0
};

function getEquippedWeapon() {
  const id = state.save?.appearance?.equippedWeaponId;
  const found = WEAPONS.find((w) => w.id === id && (state.save?.inventory?.[w.id] || 0) > 0);
  if (found) return found;
  for (let i = WEAPONS.length - 1; i >= 0; i--) {
    if ((state.save?.inventory?.[WEAPONS[i].id] || 0) > 0) return WEAPONS[i];
  }
  return WEAPONS[0];
}

function xpForNextLevel(lv) {
  return Math.floor(100 * Math.pow(lv, 1.38));
}

function recalcPlayerDerivedStats() {
  const s = state.save;
  const maxHp = 110 + (s.level - 1) * 18 + (s.statVit || 0) * 14;
  const maxMp = 80 + (s.level - 1) * 8 + (s.statInt || 0) * 10;
  state.player.maxHp = maxHp;
  state.player.maxMp = maxMp;
  if (state.player.hp > maxHp || state.player.hp <= 0) state.player.hp = maxHp;
  if (state.player.mp > maxMp || state.player.mp <= 0) state.player.mp = maxMp;
}

function computeAttackDamage() {
  const s = state.save;
  const weapon = getEquippedWeapon();
  const base = weapon.atk + s.level * 3 + (s.statStr || 0) * 4 + (s.swordLevel - 1) * 8;
  const critChance = Math.min(0.45, 0.1 + (s.statLuk || 0) * 0.012);
  const isCrit = Math.random() < critChance;
  const variance = 0.9 + Math.random() * 0.22;
  return { damage: Math.max(5, Math.round(base * variance * (isCrit ? 1.65 : 1))), isCrit };
}

function getBiomeAt(x, y) {
  if (Math.hypot(x - (OX + 9150), y - (OY + 5950)) < 1400) return { id: "volcanic", name: "Kawah Naga Agung", tex: "tex_volcanic_ruin" };
  if (Math.hypot(x - 9580, y - 4280) < 1200) return { id: "crystal", name: "Dataran Tinggi Kristal", tex: "tex_crystal_slate" };
  if (y < 2100 && x > 8200) return { id: "tundra", name: "Tundra Salju Utara", tex: "tex_snow_tundra" };
  if (x > OX + 3500 && y < OY + 2600) return { id: "ruins", name: "Reruntuhan Purba", tex: "tex_ancient_ruins" };
  if (x > OX + 1950 && y < OY + 2200) return { id: "forest", name: "Rimba Goblin", tex: "tex_forest_moss" };
  if (y > OY + 2500 && x > OX + 2200) return { id: "savanna", name: "Sabana Oasis Surya", tex: "tex_savanna_sand" };
  if (Math.hypot(x - (OX + 1020), y - (OY + 780)) < 980) return { id: "plaza", name: "Alun-Alun Desa", tex: "tex_grass_meadow" };
  return { id: "meadow", name: "Lembah Hijau", tex: "tex_grass_meadow" };
}

function seedRand(seed) {
  let s = seed % 2147483647;
  if (s <= 0) s += 2147483646;
  return () => {
    s = (s * 16807) % 2147483647;
    return (s - 1) / 2147483646;
  };
}

function buildWorldData() {
  const rand = seedRand(20261222);
  const houseLv = Math.max(1, Math.min(12, state.save?.houseLevel || 1));

  state.landmarks = [
    { id: "house", sprite: `spr_house_lv${houseLv}`, x: OX + 1020, y: OY + 370, w: 290, h: 260, label: `Rumah Lv.${houseLv}` },
    { id: "windmill", sprite: "spr_bldg_windmill_f0", x: OX + 520, y: OY + 460, w: 185, h: 230, label: "Kincir Angin" },
    { id: "forge", sprite: "spr_bldg_forge_f0", x: OX + 1480, y: OY + 410, w: 180, h: 170, label: "Bengkel Tempa" },
    { id: "watchtower", sprite: "spr_bldg_watchtower_f0", x: OX + 1780, y: OY + 560, w: 145, h: 215, label: "Menara Penjaga" },
    { id: "quest_board", sprite: "spr_prop_notice_board", x: OX + 720, y: OY + 620, w: 96, h: 108, label: "Papan Misi" },
    { id: "weapon_stall", sprite: "spr_stall_weapon", x: OX + 1090, y: OY + 615, w: 165, h: 145, label: "Kios Senjata", interact: "shop" },
    { id: "produce_stall", sprite: "spr_stall_produce", x: OX + 1420, y: OY + 620, w: 160, h: 140, label: "Kios Hasil Bumi", interact: "shop" },
    { id: "magic_stall", sprite: "spr_stall_magic", x: OX + 1350, y: OY + 1060, w: 160, h: 145, label: "Kios Sihir & Ramuan", interact: "shop" },
    { id: "well", sprite: "spr_prop_well", x: OX + 1020, y: OY + 885, w: 92, h: 98, label: "Sumur Lembah" },
    { id: "lantern_1", sprite: "spr_prop_lantern", x: OX + 880, y: OY + 720, w: 48, h: 86, glow: true },
    { id: "lantern_2", sprite: "spr_prop_lantern", x: OX + 1230, y: OY + 720, w: 48, h: 86, glow: true },
    { id: "lantern_3", sprite: "spr_prop_lantern", x: OX + 880, y: OY + 1010, w: 48, h: 86, glow: true },
    { id: "lantern_4", sprite: "spr_prop_lantern", x: OX + 1230, y: OY + 1010, w: 48, h: 86, glow: true },
    { id: "altar_t1", sprite: "spr_candi_altar", x: 9080, y: 4280, w: 160, h: 175, label: "Altar Titan Kristal (T1)", glow: true },
    { id: "altar_t2", sprite: "spr_candi_altar", x: OX + 8620, y: OY + 5950, w: 168, h: 185, label: "Altar Raja Naga Ignis (T2)", glow: true }
  ];

  state.npcs = [
    {
      id: "elder_arya", name: "Tetua Arya", role: "Penjaga Lembah", sprite: "spr_npc_elder",
      x: OX + 840, y: OY + 685,
      dialog: "Selamat datang di Lembah Agung WebGL! Jelajahi Rimba Goblin di sebelah timur, kumpulkan koin & kristal, lalu tantang Titan Kristal atau Raja Naga Ignis!"
    },
    {
      id: "smith_bima", name: "Pandai Besi Bima", role: "Ahli Senjata", sprite: "spr_npc_smith",
      x: OX + 1155, y: OY + 675, action: "shop",
      dialog: "Butuh pedang lebih tajam? Kios Senjataku menyediakan 10 tingkatan senjata hingga Excalibur Lembah Agung!"
    },
    {
      id: "merchant_sari", name: "Pedagang Sari", role: "Ramuan & Bekal", sprite: "spr_npc_merchant",
      x: OX + 1410, y: OY + 1110, action: "shop",
      dialog: "Jangan lupa bawa Potion HP (Q) dan Roti Hangat (R) sebelum berburu monster atau Bos Raid!"
    }
  ];

  state.animals = [
    { sprite: "spr_animal_chicken", x: OX + 480, y: OY + 960, hx: OX + 480, hy: OY + 960, w: 42, h: 42, phase: 0.4 },
    { sprite: "spr_animal_chicken", x: OX + 560, y: OY + 1010, hx: OX + 560, hy: OY + 1010, w: 42, h: 42, phase: 2.1 },
    { sprite: "spr_animal_sheep", x: OX + 420, y: OY + 1070, hx: OX + 420, hy: OY + 1070, w: 60, h: 54, phase: 1.2 },
    { sprite: "spr_animal_cow", x: OX + 610, y: OY + 1120, hx: OX + 610, hy: OY + 1120, w: 78, h: 66, phase: 3.0 }
  ];

  state.resources = [];
  const treeTypes = ["spr_tree_oak", "spr_tree_pine", "spr_tree_banyan"];
  for (let i = 0; i < 95; i++) {
    const angle = rand() * Math.PI * 2;
    const dist = 680 + rand() * 4200;
    const tx = OX + 1020 + Math.cos(angle) * dist;
    const ty = OY + 800 + Math.sin(angle) * dist * 0.75;
    if (tx < 400 || tx > WORLD_W - 400 || ty < 400 || ty > WORLD_H - 400) continue;
    if (Math.hypot(tx - (OX + 1020), ty - (OY + 780)) < 560) continue;
    if (Math.hypot((tx - (OX + 1850)) / 360, (ty - (OY + 1090)) / 270) < 1.05) continue;
    state.resources.push({
      id: `tree_${i}`, kind: "tree", sprite: treeTypes[i % treeTypes.length],
      x: tx, y: ty, w: 132 + rand() * 30, h: 156 + rand() * 36,
      hp: 3, maxHp: 3, respawnAt: 0, dropId: "wood", dropName: "Kayu Rimba", xp: 12
    });
  }

  const rockDefs = [
    { sprite: "spr_rock_stone", dropId: "stone", dropName: "Batu Granit", xp: 14 },
    { sprite: "spr_rock_ore", dropId: "iron_ore", dropName: "Bijih Besi", xp: 24 },
    { sprite: "spr_rock_crystal", dropId: "crystal", dropName: "Kristal Aether", xp: 45 },
    { sprite: "spr_rock_crystal_cyan", dropId: "crystal", dropName: "Kristal Aether", xp: 48 }
  ];
  for (let i = 0; i < 48; i++) {
    const angle = rand() * Math.PI * 2;
    const dist = 850 + rand() * 5000;
    const rx = OX + 1400 + Math.cos(angle) * dist;
    const ry = OY + 950 + Math.sin(angle) * dist * 0.72;
    if (rx < 500 || rx > WORLD_W - 500 || ry < 500 || ry > WORLD_H - 500) continue;
    if (Math.hypot(rx - (OX + 1020), ry - (OY + 780)) < 680) continue;
    const def = rockDefs[i % rockDefs.length];
    state.resources.push({
      id: `rock_${i}`, kind: "rock", sprite: def.sprite,
      x: rx, y: ry, w: 82, h: 74, hp: 3, maxHp: 3, respawnAt: 0,
      dropId: def.dropId, dropName: def.dropName, xp: def.xp
    });
  }

  state.monsters = [];
  const spawnCluster = (spec, cx, cy, count, radius) => {
    for (let i = 0; i < count; i++) {
      const a = (Math.PI * 2 * i) / count + rand() * 0.6;
      const d = (0.35 + rand() * 0.65) * radius;
      const mx = cx + Math.cos(a) * d;
      const my = cy + Math.sin(a) * d;
      state.monsters.push({
        ...spec, uid: `${spec.id}_${cx}_${i}`,
        x: mx, y: my, homeX: mx, homeY: my, hp: spec.maxHp,
        alive: true, respawnAt: 0, atkTimer: 0, hitFlash: 0, animPhase: rand() * 10
      });
    }
  };

  spawnCluster({ id: "slime", name: "Slime Rimba", level: 1, maxHp: 110, atk: 8, speed: 62, aggro: 220, gold: 18, xp: 24, dropId: "slime_gel", sprite: "spr_mon_slime", spriteAlt: "spr_mon_slime_1", size: 78 }, OX + 2250, OY + 720, 7, 420);
  spawnCluster({ id: "goblin", name: "Goblin Penjarah", level: 3, maxHp: 210, atk: 15, speed: 84, aggro: 250, gold: 36, xp: 52, dropId: "goblin_fang", sprite: "spr_mon_goblin", spriteAlt: "spr_mon_goblin_1", size: 88 }, OX + 2850, OY + 950, 7, 480);
  spawnCluster({ id: "wolf", name: "Serigala Bayangan", level: 5, maxHp: 340, atk: 24, speed: 108, aggro: 280, gold: 62, xp: 92, dropId: "shadow_pelt", sprite: "spr_mon_wolf", spriteAlt: "spr_mon_wolf", size: 96 }, OX + 3350, OY + 1480, 6, 460);
  spawnCluster({ id: "skeleton", name: "Tengkorak Penjaga", level: 7, maxHp: 520, atk: 34, speed: 88, aggro: 270, gold: 95, xp: 145, dropId: "ancient_bone", sprite: "spr_mon_skeleton", spriteAlt: "spr_mon_skeleton", size: 98 }, OX + 4280, OY + 1380, 6, 520);
  spawnCluster({ id: "golem", name: "Golem Kristal", level: 10, maxHp: 880, atk: 48, speed: 68, aggro: 280, gold: 165, xp: 250, dropId: "golem_core", sprite: "spr_mon_golem", spriteAlt: "spr_mon_golem_1", size: 118 }, OX + 5120, OY + 1720, 5, 520);
  spawnCluster({ id: "wyvern", name: "Wyvern Api", level: 14, maxHp: 1450, atk: 68, speed: 118, aggro: 320, gold: 280, xp: 420, dropId: "dragon_scale", sprite: "spr_mon_wyvern", spriteAlt: "spr_mon_wyvern", size: 130 }, OX + 7850, OY + 5450, 4, 520);

  state.monsters.push({
    uid: "boss_titan_t1", id: "boss_titan", name: "Titan Kristal Aether [BOS]", isBoss: true,
    level: 15, maxHp: 2800, hp: 2800, atk: 76, speed: 78, aggro: 380, gold: 950, xp: 1200,
    dropId: "boss_relic", sprite: "spr_boss_titan", spriteAlt: "spr_boss_titan", size: 210,
    x: 9580, y: 4280, homeX: 9580, homeY: 4280, alive: true, respawnAt: 0, atkTimer: 0, hitFlash: 0, animPhase: 0
  });
  state.monsters.push({
    uid: "boss_dragon_t2", id: "boss_dragon", name: "Raja Naga Ignis [BOS]", isBoss: true,
    level: 25, maxHp: 5600, hp: 5600, atk: 118, speed: 92, aggro: 440, gold: 2200, xp: 2800,
    dropId: "dragon_scale", sprite: "spr_boss_dragon", spriteAlt: "spr_boss_dragon", size: 245,
    x: OX + 9150, y: OY + 5950, homeX: OX + 9150, homeY: OY + 5950, alive: true, respawnAt: 0, atkTimer: 0, hitFlash: 0, animPhase: 0
  });
}

// ============================================================================
// 11. PIXI.JS WEBGL2 GPU SCENE GRAPH (60 FPS HARDWARE ACCELERATED)
// ============================================================================
let pixiApp = null;
let worldContainer = null;
let groundTiling = null;
let groundDecoLayer = null;
let entityLayer = null;
let fxLayer = null;
let playerNode = null;
let slashGfx = null;
let shadowTex = null;
let glowTex = null;
let dotTex = null;

let viewW = window.innerWidth;
let viewH = window.innerHeight;
let camZoom = 1;
let currentGroundTexKey = "tex_grass_meadow";

function makeSharedGpuTextures() {
  const PIXI = window.PIXI;
  // Shared soft contact shadow texture
  if (!shadowTex) {
    const c = document.createElement("canvas");
    c.width = 64; c.height = 32;
    const g = c.getContext("2d");
    const rad = g.createRadialGradient(32, 16, 4, 32, 16, 30);
    rad.addColorStop(0, "rgba(0,0,0,0.46)");
    rad.addColorStop(1, "rgba(0,0,0,0)");
    g.fillStyle = rad;
    g.fillRect(0, 0, 64, 32);
    shadowTex = PIXI.Texture.from(c);
  }
  // Shared lantern glow texture
  if (!glowTex) {
    const c = document.createElement("canvas");
    c.width = 128; c.height = 128;
    const g = c.getContext("2d");
    const rad = g.createRadialGradient(64, 64, 4, 64, 64, 62);
    rad.addColorStop(0, "rgba(255,214,110,0.52)");
    rad.addColorStop(0.55, "rgba(255,198,86,0.16)");
    rad.addColorStop(1, "rgba(255,214,110,0)");
    g.fillStyle = rad;
    g.fillRect(0, 0, 128, 128);
    glowTex = PIXI.Texture.from(c);
  }
  // Shared particle dot texture
  if (!dotTex) {
    const c = document.createElement("canvas");
    c.width = 16; c.height = 16;
    const g = c.getContext("2d");
    g.fillStyle = "#FFFFFF";
    g.beginPath();
    g.arc(8, 8, 7, 0, Math.PI * 2);
    g.fill();
    dotTex = PIXI.Texture.from(c);
  }
}

function createNameplateSprite(text, colorHex = "#FFF7DF", borderHex = 0xF2C96B) {
  const PIXI = window.PIXI;
  const cont = new PIXI.Container();
  const label = new PIXI.Text(text, {
    fontFamily: "Plus Jakarta Sans, sans-serif",
    fontSize: 12,
    fontWeight: "700",
    fill: colorHex
  });
  label.anchor.set(0.5, 0.5);
  const pw = label.width + 16;
  const ph = 20;
  const bg = new PIXI.Graphics();
  bg.lineStyle(1.2, borderHex, 0.9);
  bg.beginFill(0x09150F, 0.82);
  bg.drawRoundedRect(-pw / 2, -ph / 2, pw, ph, 10);
  bg.endFill();
  cont.addChild(bg, label);
  cont._label = label;
  return cont;
}

function updateViewportZoom() {
  viewW = window.innerWidth;
  viewH = window.innerHeight;
  camZoom = Math.max(0.62, Math.min(1.25, Math.min(viewW / 960, viewH / 540)));
  if (pixiApp) {
    pixiApp.renderer.resize(viewW, viewH);
  }
  if (groundTiling) {
    groundTiling.width = Math.ceil(viewW / camZoom) + 512;
    groundTiling.height = Math.ceil(viewH / camZoom) + 512;
  }
}

function initPixiEngine() {
  const PIXI = window.PIXI;
  makeSharedGpuTextures();

  if (pixiApp) {
    pixiApp.destroy(true, { children: true });
    pixiApp = null;
  }

  const isTouch = window.matchMedia && window.matchMedia("(pointer: coarse)").matches;
  pixiApp = new PIXI.Application({
    width: window.innerWidth,
    height: window.innerHeight,
    backgroundColor: 0x264d2c,
    antialias: false,
    powerPreference: "high-performance",
    resolution: Math.min(window.devicePixelRatio || 1, isTouch ? 1.2 : 1.5),
    autoDensity: true
  });

  const mount = $("pixi-stage");
  mount.innerHTML = "";
  mount.appendChild(pixiApp.view);

  // Desktop left-click attack on WebGL canvas (ignore touch taps)
  pixiApp.view.addEventListener("pointerdown", (e) => {
    if (e.pointerType !== "touch" && e.button === 0 && state.running) performAttack();
  });

  worldContainer = new PIXI.Container();
  groundDecoLayer = new PIXI.Container();
  entityLayer = new PIXI.Container();
  entityLayer.sortableChildren = true;
  fxLayer = new PIXI.Container();

  // Tiled Biome Ground (1 GPU quad!)
  groundTiling = new PIXI.TilingSprite(TEX.tex_grass_meadow || PIXI.Texture.WHITE, 2000, 1400);
  worldContainer.addChild(groundTiling);
  worldContainer.addChild(groundDecoLayer);
  worldContainer.addChild(entityLayer);
  worldContainer.addChild(fxLayer);
  pixiApp.stage.addChild(worldContainer);

  // Build Static World Ground Decorations (Cobblestone Plaza, Roads, Emerald Lake, Pier, Arena Rings)
  if (TEX.tex_cobblestone_path) {
    const roadV = new PIXI.TilingSprite(TEX.tex_cobblestone_path, 150, 820);
    roadV.position.set(OX + 985, OY + 420);
    const roadH = new PIXI.TilingSprite(TEX.tex_cobblestone_path, 1180, 130);
    roadH.position.set(OX + 620, OY + 755);

    const plazaTile = new PIXI.TilingSprite(TEX.tex_cobblestone_path, 960, 640);
    plazaTile.position.set(OX + 580, OY + 500);
    const plazaMask = new PIXI.Graphics();
    plazaMask.beginFill(0xFFFFFF);
    plazaMask.drawEllipse(OX + 1060, OY + 820, 470, 310);
    plazaMask.endFill();
    plazaTile.mask = plazaMask;

    const plazaBorder = new PIXI.Graphics();
    plazaBorder.lineStyle(6, 0xDEBE80, 0.4);
    plazaBorder.drawEllipse(OX + 1060, OY + 820, 470, 310);

    groundDecoLayer.addChild(roadV, roadH, plazaMask, plazaTile, plazaBorder);
  }

  // Starter Emerald Lake + Wooden Pier
  if (TEX.tex_water_lake) {
    const lakeTile = new PIXI.TilingSprite(TEX.tex_water_lake, 660, 500);
    lakeTile.position.set(OX + 1850 - 330, OY + 1090 - 250);
    const lakeMask = new PIXI.Graphics();
    lakeMask.beginFill(0xFFFFFF);
    lakeMask.drawEllipse(OX + 1850, OY + 1090, 320, 240);
    lakeMask.endFill();
    lakeTile.mask = lakeMask;

    const lakeShore = new PIXI.Graphics();
    lakeShore.lineStyle(10, 0xECDEB2, 0.55);
    lakeShore.drawEllipse(OX + 1850, OY + 1090, 320, 240);

    const pier = new PIXI.Graphics();
    pier.lineStyle(3, 0x4A2E19, 1);
    pier.beginFill(0x7D5231);
    pier.drawRect(OX + 1500, OY + 965, 220, 44);
    pier.endFill();

    groundDecoLayer.addChild(lakeMask, lakeTile, lakeShore, pier);
  }

  // Boss Arena Rings
  const arenaGfx = new PIXI.Graphics();
  arenaGfx.lineStyle(5, 0x64E3FF, 0.55);
  arenaGfx.drawCircle(9580, 4280, 410);
  arenaGfx.lineStyle(5, 0xFF6E40, 0.6);
  arenaGfx.drawCircle(OX + 9150, OY + 5950, 460);
  groundDecoLayer.addChild(arenaGfx);

  // Build Landmark Sprites
  for (const lm of state.landmarks) {
    const c = new PIXI.Container();
    c.position.set(lm.x, lm.y);
    c.zIndex = lm.y;

    const sh = new PIXI.Sprite(shadowTex);
    sh.anchor.set(0.5);
    sh.width = lm.w * 0.72;
    sh.height = lm.w * 0.28;
    sh.position.set(0, 4);
    c.addChild(sh);

    if (lm.glow) {
      const gl = new PIXI.Sprite(glowTex);
      gl.anchor.set(0.5);
      gl.width = 148; gl.height = 148;
      gl.position.set(0, -lm.h * 0.45);
      c.addChild(gl);
    }

    const sp = new PIXI.Sprite(TEX[lm.sprite] || PIXI.Texture.WHITE);
    sp.anchor.set(0.5, 1);
    sp.width = lm.w; sp.height = lm.h;
    sp.position.set(0, 14);
    c.addChild(sp);

    if (lm.label) {
      const np = createNameplateSprite(lm.label, "#FFF7DF", 0xD49B35);
      np.position.set(0, -lm.h - 4);
      c.addChild(np);
    }
    lm.node = c;
    entityLayer.addChild(c);
  }

  // Resources (Trees & Rocks)
  for (const r of state.resources) {
    const c = new PIXI.Container();
    c.position.set(r.x, r.y);
    c.zIndex = r.y;

    const sh = new PIXI.Sprite(shadowTex);
    sh.anchor.set(0.5);
    sh.width = r.w * 0.62; sh.height = r.w * 0.24;
    sh.position.set(0, 4);

    const sp = new PIXI.Sprite(TEX[r.sprite] || PIXI.Texture.WHITE);
    sp.anchor.set(0.5, 1);
    sp.width = r.w; sp.height = r.h;
    sp.position.set(0, 14);

    c.addChild(sh, sp);
    r.node = c;
    entityLayer.addChild(c);
  }

  // Animals
  for (const a of state.animals) {
    const c = new PIXI.Container();
    c.position.set(a.x, a.y);
    c.zIndex = a.y;

    const sh = new PIXI.Sprite(shadowTex);
    sh.anchor.set(0.5);
    sh.width = a.w * 0.62; sh.height = 16;
    sh.position.set(0, 4);

    const sp = new PIXI.Sprite(TEX[a.sprite] || PIXI.Texture.WHITE);
    sp.anchor.set(0.5, 1);
    sp.width = a.w; sp.height = a.h;
    sp.position.set(0, 10);

    c.addChild(sh, sp);
    a.node = c;
    entityLayer.addChild(c);
  }

  // NPCs
  for (const npc of state.npcs) {
    const c = new PIXI.Container();
    c.position.set(npc.x, npc.y);
    c.zIndex = npc.y;

    const sh = new PIXI.Sprite(shadowTex);
    sh.anchor.set(0.5);
    sh.width = 48; sh.height = 18;
    sh.position.set(0, 4);

    const sp = new PIXI.Sprite(TEX[npc.sprite] || PIXI.Texture.WHITE);
    sp.anchor.set(0.5, 1);
    sp.width = 84; sp.height = 98;
    sp.position.set(0, 4);

    const np = createNameplateSprite(npc.name, "#FFF7DF", 0x6EE7B7);
    np.position.set(0, -104);

    c.addChild(sh, sp, np);
    npc.node = c;
    npc.spriteObj = sp;
    entityLayer.addChild(c);
  }

  // Monsters & Bosses
  for (const m of state.monsters) {
    const c = new PIXI.Container();
    c.position.set(m.x, m.y);
    c.zIndex = m.y;

    const sh = new PIXI.Sprite(shadowTex);
    sh.anchor.set(0.5);
    sh.width = m.size * 0.68; sh.height = m.size * 0.28;
    sh.position.set(0, 6);

    const sp = new PIXI.Sprite(TEX[m.sprite] || PIXI.Texture.WHITE);
    sp.anchor.set(0.5, 1);
    sp.width = m.size; sp.height = m.size;
    sp.position.set(0, 14);

    const bw = m.isBoss ? 120 : 62;
    const hpBg = new PIXI.Graphics();
    hpBg.beginFill(0x08100C, 0.85);
    hpBg.drawRect(-bw / 2, -m.size + 2, bw, 7);
    hpBg.endFill();

    const hpFill = new PIXI.Graphics();
    hpFill.beginFill(m.isBoss ? 0xFF5252 : 0xE74C3C);
    hpFill.drawRect(0, 0, bw - 2, 5);
    hpFill.endFill();
    hpFill.position.set(-bw / 2 + 1, -m.size + 3);

    const np = createNameplateSprite(`Lv.${m.level} ${m.name}`, "#FFF7DF", m.isBoss ? 0xFF6E40 : 0xF8A5A5);
    np.position.set(0, -m.size - 12);

    c.addChild(sh, sp, hpBg, hpFill, np);
    m.node = c;
    m.spriteObj = sp;
    m.hpFillObj = hpFill;
    entityLayer.addChild(c);
  }

  // Local Player Node
  playerNode = createHeroContainer(state.save.displayName, state.save.level, true);
  entityLayer.addChild(playerNode);

  // Slash Arc GPU Graphics
  slashGfx = new PIXI.Graphics();
  fxLayer.addChild(slashGfx);

  updateViewportZoom();
}

function createHeroContainer(name, level, isLocal) {
  const PIXI = window.PIXI;
  const c = new PIXI.Container();

  const sh = new PIXI.Sprite(shadowTex);
  sh.anchor.set(0.5);
  sh.width = 48; sh.height = 20;
  sh.position.set(0, 4);

  const body = new PIXI.Sprite(TEX.spr_hero_down_0 || PIXI.Texture.WHITE);
  body.anchor.set(0.5, 1);
  body.width = 88; body.height = 104;
  body.position.set(0, 12);

  const weapon = new PIXI.Sprite(TEX[`ico_${getEquippedWeapon().id}`] || TEX.ico_sword_01 || PIXI.Texture.WHITE);
  weapon.anchor.set(0.5);
  weapon.width = 38; weapon.height = 38;
  weapon.position.set(26, -34);

  const np = createNameplateSprite(`Lv.${level} ${name}`, "#FFF7DF", isLocal ? 0xF2C96B : 0x64E3FF);
  np.position.set(0, -104);

  c.addChild(sh, body, weapon, np);
  c._body = body;
  c._weapon = weapon;
  c._nameplate = np;
  return c;
}

function upsertRemotePlayer(p) {
  let existing = remotePlayers.get(p.uid);
  if (existing) {
    Object.assign(existing, p);
  } else {
    existing = { ...p, rx: p.x, ry: p.y, walkPhase: 0 };
    if (entityLayer && window.PIXI) {
      existing.node = createHeroContainer(p.name || "Petualang", p.level || 1, false);
      existing.node.position.set(p.x, p.y);
      entityLayer.addChild(existing.node);
    }
    remotePlayers.set(p.uid, existing);
  }
}

window.addEventListener("resize", updateViewportZoom);

// ============================================================================
// 12. GAMEPLAY ACTIONS & GPU PARTICLES
// ============================================================================
function spawnFloatingText(x, y, text, color = "#FFF7DF", scale = 1) {
  if (!fxLayer || !window.PIXI) return;
  const t = new window.PIXI.Text(text, {
    fontFamily: "Plus Jakarta Sans, sans-serif",
    fontSize: Math.round(15 * scale),
    fontWeight: "800",
    fill: color,
    stroke: "#09150F",
    strokeThickness: 3.5
  });
  t.anchor.set(0.5);
  t.position.set(x, y);
  fxLayer.addChild(t);
  state.floatingTexts.push({ node: t, y, vy: -46, life: 0.95 });
}

function spawnParticles(x, y, hexColor, count = 8, speed = 130) {
  if (!fxLayer || !window.PIXI || !dotTex) return;
  for (let i = 0; i < count; i++) {
    const a = Math.random() * Math.PI * 2;
    const sp = (0.35 + Math.random() * 0.65) * speed;
    const s = new window.PIXI.Sprite(dotTex);
    s.anchor.set(0.5);
    s.tint = hexColor;
    const sz = 4 + Math.random() * 5;
    s.width = sz; s.height = sz;
    s.position.set(x, y);
    fxLayer.addChild(s);
    state.particles.push({ node: s, x, y, vx: Math.cos(a) * sp, vy: Math.sin(a) * sp - 25, life: 0.45 + Math.random() * 0.25 });
  }
}

function grantRewards(goldGain, xpGain, dropId = null, dropQty = 1) {
  const s = state.save;
  if (goldGain > 0) s.gold += goldGain;
  if (xpGain > 0) s.xp += xpGain;
  if (dropId) s.inventory[dropId] = (s.inventory[dropId] || 0) + dropQty;

  let leveled = false;
  while (s.xp >= xpForNextLevel(s.level)) {
    s.xp -= xpForNextLevel(s.level);
    s.level += 1;
    s.statPoints = (s.statPoints || 0) + 5;
    s.energy = 100;
    recalcPlayerDerivedStats();
    state.player.hp = state.player.maxHp;
    state.player.mp = state.player.maxMp;
    leveled = true;
  }

  s.powerScore = Math.max(s.powerScore || 145, s.level * 45 + Math.floor(s.gold / 10) + (s.houseLevel || 1) * 120);

  if (leveled) {
    showToast(`🎉 NAIK LEVEL! Kamu sekarang Level ${s.level} (+5 Poin Atribut)`);
    spawnParticles(state.player.x, state.player.y - 25, 0xF5CA62, 18, 200);
    spawnFloatingText(state.player.x, state.player.y - 75, `LEVEL UP! Lv.${s.level}`, "#FFE074", 1.3);
    if (playerNode?._nameplate?._label) {
      playerNode._nameplate._label.text = `Lv.${s.level} ${s.displayName}`;
    }
  }
  updateHud();
  savePlayerProgress(false);
}

function performAttack() {
  const p = state.player;
  if (p.slashCooldown > 0) return;
  p.slashTimer = 0.26;
  p.slashCooldown = 0.32;
  sendMpMove(true);

  const reach = 135;
  let hitAny = false;

  for (const m of state.monsters) {
    if (!m.alive) continue;
    const dist = Math.hypot(m.x - p.x, m.y - p.y);
    if (dist <= reach + (m.isBoss ? 65 : 22)) {
      const { damage, isCrit } = computeAttackDamage();
      m.hp -= damage;
      m.hitFlash = 0.14;
      hitAny = true;

      if (!m.isBoss && dist > 1) {
        m.x += ((m.x - p.x) / dist) * 20;
        m.y += ((m.y - p.y) / dist) * 20;
      }

      spawnFloatingText(
        m.x + (Math.random() - 0.5) * 24,
        m.y - m.size * 0.45,
        isCrit ? `CRIT ${damage}!` : `-${damage}`,
        isCrit ? "#FFE066" : "#FFFFFF",
        isCrit ? 1.25 : 1.0
      );
      spawnParticles(m.x, m.y - 20, isCrit ? 0xFFD54F : 0xFF7675, isCrit ? 10 : 6, 145);

      if (m.hp <= 0) {
        m.alive = false;
        m.respawnAt = performance.now() + (m.isBoss ? 35000 : 14000);
        if (m.node) m.node.visible = false;
        state.save.questProgress.monsters_slain = (state.save.questProgress.monsters_slain || 0) + 1;
        if (m.isBoss) state.save.questProgress.bosses_raided = (state.save.questProgress.bosses_raided || 0) + 1;
        spawnParticles(m.x, m.y - 25, 0xF2C96B, m.isBoss ? 22 : 12, 190);
        spawnFloatingText(m.x, m.y - 60, `+${m.gold}🪙 +${m.xp} XP`, "#80F2A7", 1.15);
        grantRewards(m.gold, m.xp, m.dropId, m.isBoss ? 2 : 1);
        if (m.isBoss) showToast(`🏆 ${m.name} berhasil ditumbangkan! (+${m.gold} Koin)`);
      } else if (m.hpFillObj) {
        m.hpFillObj.scale.x = Math.max(0, m.hp / m.maxHp);
      }
    }
  }
  if (hitAny) state.camera.shake = 5;
}

function performInteract() {
  const target = state.nearbyInteract;
  if (!target) {
    showToast("Dekati pohon, batu kristal, NPC, atau kios untuk berinteraksi.");
    return;
  }
  if (target.type === "npc") return openNpcModal(target.obj);
  if (target.type === "shop") return openShopModal();
  if (target.type === "resource") {
    const res = target.obj;
    if (state.save.energy < 3) return showToast("STA habis! Makan Roti Hangat (R) untuk memulihkan tenaga.");
    state.player.slashTimer = 0.2;
    state.save.energy = Math.max(0, state.save.energy - 3);
    res.hp -= 1;
    spawnParticles(res.x, res.y - 30, res.kind === "tree" ? 0x7ED957 : 0x64E3FF, 7, 120);
    spawnFloatingText(res.x, res.y - 55, res.kind === "tree" ? "🪓 Tebang!" : "⛏️ Tambang!", "#F2C96B", 0.95);
    if (res.hp <= 0) {
      res.respawnAt = performance.now() + 22000;
      if (res.node) res.node.visible = false;
      const qty = res.kind === "tree" ? 2 : 1;
      spawnFloatingText(res.x, res.y - 78, `+${qty} ${res.dropName} (+${res.xp} XP)`, "#80F2A7", 1.05);
      grantRewards(4, res.xp, res.dropId, qty);
    } else {
      updateHud();
    }
  }
}

function usePotion() {
  const s = state.save;
  if ((s.inventory.health_potion || 0) <= 0) return showToast("Potion HP habis! Beli di Toko Lembah (B).");
  if (state.player.hp >= state.player.maxHp) return showToast("HP kamu sudah penuh.");
  s.inventory.health_potion -= 1;
  const heal = Math.round(state.player.maxHp * 0.65);
  state.player.hp = Math.min(state.player.maxHp, state.player.hp + heal);
  spawnParticles(state.player.x, state.player.y - 24, 0x2ECC71, 12, 130);
  spawnFloatingText(state.player.x, state.player.y - 60, `+${heal} HP`, "#58F29C", 1.15);
  updateHud();
  savePlayerProgress(false);
}

function useBread() {
  const s = state.save;
  if ((s.inventory.bread || 0) <= 0) return showToast("Roti Hangat habis! Beli di Toko Lembah (B).");
  s.inventory.bread -= 1;
  s.energy = Math.min(100, s.energy + 45);
  state.player.hp = Math.min(state.player.maxHp, state.player.hp + 20);
  spawnParticles(state.player.x, state.player.y - 24, 0xF5B700, 10, 120);
  spawnFloatingText(state.player.x, state.player.y - 60, "+45 STA", "#FFE066", 1.1);
  updateHud();
  savePlayerProgress(false);
}

// ============================================================================
// 13. HUD & MODALS
// ============================================================================
let lastHudWeaponId = "";
let lastInteractLabel = "";
let lastBiomeLabel = "";
let lastPassiveHudUpdate = 0;

function updateHud() {
  const s = state.save;
  if (!s) return;
  const p = state.player;
  const nextXp = xpForNextLevel(s.level);

  $("hud-name").textContent = s.displayName;
  $("hud-level").textContent = s.level;
  $("hud-title").textContent = s.level >= 20 ? "Penguasa Lembah" : s.level >= 10 ? "Ksatria Nusantara" : "Perintis Lembah";

  $("hud-hp-fill").style.width = `${Math.max(0, Math.min(100, (p.hp / p.maxHp) * 100))}%`;
  $("hud-hp-text").textContent = `${Math.ceil(p.hp)}`;

  $("hud-mp-fill").style.width = `${Math.max(0, Math.min(100, (p.mp / p.maxMp) * 100))}%`;
  $("hud-mp-val").textContent = `${Math.ceil(p.mp)}`;

  $("hud-energy-fill").style.width = `${Math.max(0, Math.min(100, s.energy))}%`;
  $("hud-energy-text").textContent = `${Math.floor(s.energy)}`;

  $("hud-xp-fill").style.width = `${Math.max(0, Math.min(100, (s.xp / nextXp) * 100))}%`;
  $("hud-xp-text").textContent = `${s.xp}/${nextXp}`;

  $("hud-gold").textContent = Number(s.gold).toLocaleString("id-ID");
  $("hud-power").textContent = Number(s.powerScore || 145).toLocaleString("id-ID");
  $("qty-potion").textContent = s.inventory.health_potion || 0;
  $("qty-bread").textContent = s.inventory.bread || 0;

  const wpn = getEquippedWeapon();
  if (wpn.id !== lastHudWeaponId) {
    lastHudWeaponId = wpn.id;
    $("hud-weapon-img").src = `./assets/sprites/ico_${wpn.id}.webp`;
    if (playerNode?._weapon && TEX[`ico_${wpn.id}`]) {
      playerNode._weapon.texture = TEX[`ico_${wpn.id}`];
    }
  }

  const spBadge = $("badge-stat-points");
  if ((s.statPoints || 0) > 0) {
    spBadge.textContent = s.statPoints;
    spBadge.classList.remove("hidden");
  } else {
    spBadge.classList.add("hidden");
  }
}

function openModal(title, html) {
  state.keys.clear();
  $("modal-title").textContent = title;
  $("modal-body").innerHTML = html;
  $("modal-backdrop").classList.remove("hidden");
}

function closeModal() {
  $("modal-backdrop").classList.add("hidden");
}

function openInventoryModal() {
  const s = state.save;
  const equipped = getEquippedWeapon().id;
  const ownedWeapons = WEAPONS.filter((w) => (s.inventory[w.id] || 0) > 0);
  const otherItems = Object.entries(s.inventory).filter(([id, qty]) => qty > 0 && !id.startsWith("sword_"));

  let html = `<h4 style="color:#F2C96B;font-size:0.9rem">⚔️ Senjata Dimiliki (${ownedWeapons.length})</h4><div class="grid-cards">`;
  for (const w of ownedWeapons) {
    const isEq = w.id === equipped;
    html += `
      <div class="item-card ${isEq ? "equipped" : ""}">
        <div class="item-card-top">
          <img src="./assets/sprites/ico_${w.id}.webp" alt="${w.name}">
          <div><strong>${w.name}</strong><span>ATK +${w.atk} • Tier ${w.tier}</span></div>
        </div>
        <button class="btn-mini ${isEq ? "emerald" : ""}" data-equip="${w.id}">${isEq ? "✓ Sedang Dipakai" : "Pasang Senjata"}</button>
      </div>`;
  }
  html += `</div><h4 style="color:#F2C96B;font-size:0.9rem;margin-top:8px">🎒 Item &amp; Bahan (${otherItems.length})</h4><div class="grid-cards">`;
  for (const [id, qty] of otherItems) {
    const meta = ITEMS_META[id] || { name: id.replace(/_/g, " "), icon: "ico_crystal" };
    const isConsumable = id === "health_potion" || id === "bread";
    html += `
      <div class="item-card">
        <div class="item-card-top">
          <img src="./assets/sprites/${meta.icon}.webp" onerror="this.src='./assets/sprites/ico_crystal.webp'" alt="${meta.name}">
          <div><strong>${meta.name}</strong><span>Jumlah: ${qty}</span></div>
        </div>
        ${isConsumable ? `<button class="btn-mini emerald" data-use="${id}">Gunakan</button>` : ""}
      </div>`;
  }
  html += `</div>`;
  openModal("Tas & Perlengkapan", html);

  $("modal-body").querySelectorAll("[data-equip]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.save.appearance = { ...(state.save.appearance || {}), equippedWeaponId: btn.dataset.equip };
      updateHud();
      savePlayerProgress(false);
      showToast("⚔️ Senjata berhasil dipasang!");
      openInventoryModal();
    });
  });
  $("modal-body").querySelectorAll("[data-use]").forEach((btn) => {
    btn.addEventListener("click", () => {
      if (btn.dataset.use === "health_potion") usePotion();
      if (btn.dataset.use === "bread") useBread();
      openInventoryModal();
    });
  });
}

function openShopModal() {
  const s = state.save;
  let html = `<p style="font-size:0.84rem;color:rgba(246,238,219,0.78)">Koin kamu: <strong style="color:#F2C96B">🪙 ${Number(s.gold).toLocaleString("id-ID")}</strong></p>`;
  html += `<h4 style="color:#F2C96B;font-size:0.9rem">🧪 Bekal &amp; Ramuan</h4><div class="grid-cards">`;
  for (const id of ["health_potion", "bread"]) {
    const m = ITEMS_META[id];
    html += `
      <div class="item-card">
        <div class="item-card-top">
          <img src="./assets/sprites/${m.icon}.webp" alt="${m.name}">
          <div><strong>${m.name}</strong><span>${m.desc}</span></div>
        </div>
        <button class="btn-mini" data-buy-item="${id}" data-price="${m.price}">Beli 1 (🪙 ${m.price})</button>
      </div>`;
  }
  html += `</div><h4 style="color:#F2C96B;font-size:0.9rem;margin-top:8px">⚔️ Kios Senjata Lembah</h4><div class="grid-cards">`;
  for (const w of WEAPONS) {
    if (w.price === 0) continue;
    const owned = (s.inventory[w.id] || 0) > 0;
    html += `
      <div class="item-card ${owned ? "equipped" : ""}">
        <div class="item-card-top">
          <img src="./assets/sprites/ico_${w.id}.webp" alt="${w.name}">
          <div><strong>${w.name}</strong><span>ATK +${w.atk} • Tier ${w.tier}</span></div>
        </div>
        <button class="btn-mini ${owned ? "emerald" : ""}" ${owned ? "disabled" : ""} data-buy-wpn="${w.id}" data-price="${w.price}">
          ${owned ? "✓ Sudah Dimiliki" : `Beli (🪙 ${w.price.toLocaleString("id-ID")})`}
        </button>
      </div>`;
  }
  html += `</div>`;
  openModal("Toko Lembah Agung", html);

  $("modal-body").querySelectorAll("[data-buy-item]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = btn.dataset.buyItem;
      const price = Number(btn.dataset.price);
      if (state.save.gold < price) return showToast("Koin tidak cukup!");
      state.save.gold -= price;
      state.save.inventory[id] = (state.save.inventory[id] || 0) + 1;
      updateHud();
      savePlayerProgress(false);
      showToast(`Berhasil membeli ${ITEMS_META[id].name}!`);
      openShopModal();
    });
  });
  $("modal-body").querySelectorAll("[data-buy-wpn]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = btn.dataset.buyWpn;
      const price = Number(btn.dataset.price);
      if (state.save.gold < price) return showToast("Koin tidak cukup!");
      state.save.gold -= price;
      state.save.inventory[id] = 1;
      state.save.appearance = { ...(state.save.appearance || {}), equippedWeaponId: id };
      updateHud();
      savePlayerProgress(true);
      showToast("⚔️ Senjata baru dibeli & langsung dipasang!");
      openShopModal();
    });
  });
}

function openStatsModal() {
  const s = state.save;
  const rows = [
    ["statStr", "STR (Kekuatan)", "Menambah +4 ATK per poin", s.statStr || 0],
    ["statVit", "VIT (Vitalitas)", "Menambah +14 Max HP per poin", s.statVit || 0],
    ["statAgi", "AGI (Kelincahan)", "Menambah kecepatan gerak karakter", s.statAgi || 0],
    ["statLuk", "LUK (Keberuntungan)", "Menambah peluang serangan Critical", s.statLuk || 0],
    ["statInt", "INT (Kecerdasan)", "Menambah +10 Max MP & kekuatan sihir", s.statInt || 0],
    ["statSta", "STA (Stamina)", "Efisiensi konsumsi STA saat menebang/menambang", s.statSta || 0]
  ];
  let html = `
    <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 14px;border-radius:12px;background:rgba(212,155,53,0.14);border:1px solid rgba(212,155,53,0.4)">
      <span>Poin Atribut Tersedia</span>
      <strong style="color:#F2C96B;font-size:1.1rem">${s.statPoints || 0} Poin</strong>
    </div>`;
  for (const [key, label, desc, val] of rows) {
    html += `
      <div class="stat-row">
        <div><strong>${label}: ${val}</strong><small>${desc}</small></div>
        <button class="btn-mini" data-add-stat="${key}" ${(s.statPoints || 0) <= 0 ? "disabled" : ""}>+1</button>
      </div>`;
  }
  openModal("Status & Atribut RPG", html);

  $("modal-body").querySelectorAll("[data-add-stat]").forEach((btn) => {
    btn.addEventListener("click", () => {
      if ((state.save.statPoints || 0) <= 0) return;
      const k = btn.dataset.addStat;
      state.save.statPoints -= 1;
      state.save[k] = (state.save[k] || 0) + 1;
      recalcPlayerDerivedStats();
      updateHud();
      savePlayerProgress(false);
      openStatsModal();
    });
  });
}

function openMapModal() {
  let html = `<p style="font-size:0.84rem;color:rgba(246,238,219,0.78)">Pilih destinasi untuk Teleportasi Cepat melintasi benua Lembah Agung:</p><div class="grid-cards">`;
  for (const tp of TELEPORTS) {
    html += `
      <div class="item-card">
        <div class="item-card-top">
          <span style="font-size:1.6rem">${tp.icon}</span>
          <div><strong>${tp.name}</strong><span>${tp.desc}</span></div>
        </div>
        <button class="btn-mini" data-tp="${tp.id}">✨ Teleport ke Sini</button>
      </div>`;
  }
  html += `</div>`;
  openModal("Peta Dunia & Teleport Cepat", html);

  $("modal-body").querySelectorAll("[data-tp]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const tp = TELEPORTS.find((t) => t.id === btn.dataset.tp);
      if (!tp) return;
      state.player.x = tp.x;
      state.player.y = tp.y;
      state.camera.x = tp.x;
      state.camera.y = tp.y;
      spawnParticles(tp.x, tp.y - 20, 0x64E3FF, 18, 175);
      showToast(`✨ Teleportasi ke ${tp.name}!`);
      sendMpMove(true);
      closeModal();
    });
  });
}

function openNpcModal(npc) {
  const html = `
    <div style="display:flex;gap:16px;align-items:center">
      <img src="./assets/sprites/${npc.sprite}.webp" style="width:82px;height:82px;object-fit:contain;background:rgba(255,255,255,0.06);border-radius:14px;padding:6px;border:1px solid rgba(212,155,53,0.45)">
      <div>
        <strong style="color:#F2C96B;font-size:1.05rem">${npc.name}</strong>
        <div style="font-size:0.78rem;color:#9AE6B4;margin-bottom:8px">${npc.role}</div>
        <p style="font-size:0.88rem;line-height:1.55;color:#F6EEDB">${npc.dialog}</p>
      </div>
    </div>
    ${npc.action === "shop" ? `<button class="btn-primary-gold" id="npc-open-shop" style="margin-top:8px">Buka Toko Lembah</button>` : ""}`;
  openModal(npc.name, html);
  const shopBtn = $("npc-open-shop");
  if (shopBtn) shopBtn.addEventListener("click", openShopModal);
}

// ============================================================================
// 14. MAIN 60 FPS PIXI.JS TICKER LOOP
// ============================================================================
let fpsFrames = 0;
let fpsLastTime = performance.now();

function stepGame(dt, now) {
  const p = state.player;
  const s = state.save;

  // Movement input
  let dx = 0;
  let dy = 0;
  if (state.keys.has("KeyW") || state.keys.has("ArrowUp")) dy -= 1;
  if (state.keys.has("KeyS") || state.keys.has("ArrowDown")) dy += 1;
  if (state.keys.has("KeyA") || state.keys.has("ArrowLeft")) dx -= 1;
  if (state.keys.has("KeyD") || state.keys.has("ArrowRight")) dx += 1;
  if (state.joystick.active) { dx += state.joystick.dx; dy += state.joystick.dy; }

  const mag = Math.hypot(dx, dy);
  p.moving = mag > 0.08;
  if (p.moving) {
    const speed = 260 + Math.min(90, (s.statAgi || 0) * 3.5);
    const nx = dx / Math.max(1, mag);
    const ny = dy / Math.max(1, mag);
    p.x = Math.max(180, Math.min(WORLD_W - 180, p.x + nx * speed * dt));
    p.y = Math.max(180, Math.min(WORLD_H - 180, p.y + ny * speed * dt));

    const onPier = p.x >= OX + 1490 && p.x <= OX + 1730 && p.y >= OY + 955 && p.y <= OY + 1015;
    if (!onPier) {
      const ldx = (p.x - (OX + 1850)) / 305;
      const ldy = (p.y - (OY + 1090)) / 225;
      const lDist = Math.hypot(ldx, ldy);
      if (lDist < 1 && lDist > 0.001) {
        p.x = OX + 1850 + (ldx / lDist) * 305;
        p.y = OY + 1090 + (ldy / lDist) * 225;
      }
    }

    p.facing = Math.abs(nx) > Math.abs(ny) ? (nx > 0 ? "right" : "left") : (ny > 0 ? "down" : "up");
    p.walkPhase += dt * 10.5;
    sendMpMove(false);
  } else {
    p.walkPhase = 0;
  }

  if (p.slashTimer > 0) p.slashTimer = Math.max(0, p.slashTimer - dt);
  if (p.slashCooldown > 0) p.slashCooldown = Math.max(0, p.slashCooldown - dt);
  if (p.hurtTimer > 0) p.hurtTimer = Math.max(0, p.hurtTimer - dt);
  if (p.invulnTimer > 0) p.invulnTimer = Math.max(0, p.invulnTimer - dt);

  const inPlaza = Math.hypot(p.x - (OX + 1020), p.y - (OY + 780)) < 900;
  let passiveChanged = false;
  if (inPlaza && p.hp < p.maxHp) { p.hp = Math.min(p.maxHp, p.hp + dt * 8); passiveChanged = true; }
  if (s.energy < 100) { s.energy = Math.min(100, s.energy + dt * (inPlaza ? 3.5 : 1.1)); passiveChanged = true; }
  if (passiveChanged && now - lastPassiveHudUpdate > 280) { lastPassiveHudUpdate = now; updateHud(); }

  // Smooth Camera
  const camLerp = 1 - Math.exp(-9 * dt);
  state.camera.x += (p.x - state.camera.x) * camLerp;
  state.camera.y += (p.y - state.camera.y) * camLerp;
  if (state.camera.shake > 0) state.camera.shake = Math.max(0, state.camera.shake - dt * 28);

  const shakeX = state.camera.shake > 0 ? (Math.random() - 0.5) * state.camera.shake * 2 : 0;
  const shakeY = state.camera.shake > 0 ? (Math.random() - 0.5) * state.camera.shake * 2 : 0;
  const visW = viewW / camZoom;
  const visH = viewH / camZoom;
  const camLeft = state.camera.x - visW / 2;
  const camTop = state.camera.y - visH / 2;

  worldContainer.scale.set(camZoom);
  worldContainer.position.set(viewW / 2 - (state.camera.x + shakeX) * camZoom, viewH / 2 - (state.camera.y + shakeY) * camZoom);

  // Update Biome Ground Tiling (1 GPU quad)
  const biome = getBiomeAt(p.x, p.y);
  if (biome.name !== lastBiomeLabel) {
    lastBiomeLabel = biome.name;
    $("hud-biome-name").textContent = biome.name;
  }
  if (biome.tex !== currentGroundTexKey && TEX[biome.tex]) {
    currentGroundTexKey = biome.tex;
    groundTiling.texture = TEX[biome.tex];
  }
  const tileSnapX = Math.floor(camLeft / 512) * 512 - 256;
  const tileSnapY = Math.floor(camTop / 512) * 512 - 256;
  groundTiling.position.set(tileSnapX, tileSnapY);

  // Viewport culling bounds
  const minX = camLeft - 260, maxX = camLeft + visW + 260;
  const minY = camTop - 260, maxY = camTop + visH + 260;

  // Update Local Player GPU Sprite
  playerNode.position.set(p.x, p.y);
  playerNode.zIndex = p.y;
  let heroKey = `spr_hero_${p.facing}_${Math.floor(p.walkPhase) % 4}`;
  if (p.slashTimer > 0) {
    const sDir = p.facing === "left" ? "l" : p.facing === "right" ? "r" : "d";
    heroKey = `spr_hero_slash_${sDir}_${Math.min(3, Math.floor((1 - p.slashTimer / 0.26) * 4))}`;
  }
  if (TEX[heroKey]) playerNode._body.texture = TEX[heroKey];
  playerNode._body.alpha = p.hurtTimer > 0 ? 0.6 : 1;
  playerNode._weapon.position.set(p.facing === "left" ? -26 : 26, -34);
  playerNode._weapon.rotation = p.slashTimer > 0
    ? (p.facing === "left" ? -1.8 : 1.8) * (1 - p.slashTimer / 0.26)
    : (p.facing === "left" ? -0.35 : 0.35);

  // Slash Arc GPU Graphics
  slashGfx.clear();
  if (p.slashTimer > 0) {
    const prog = 1 - p.slashTimer / 0.26;
    const baseAngle = p.facing === "right" ? 0 : p.facing === "left" ? Math.PI : p.facing === "up" ? -Math.PI / 2 : Math.PI / 2;
    slashGfx.lineStyle(9 * (1 - prog * 0.4), 0xFFE074, (1 - prog) * 0.9);
    slashGfx.arc(p.x, p.y - 36, 56 + prog * 18, baseAngle - 1.15, baseAngle + 1.15);
  }

  // Cull Landmarks & Resources
  for (const lm of state.landmarks) {
    if (lm.node) lm.node.visible = lm.x > minX && lm.x < maxX && lm.y > minY && lm.y < maxY;
  }
  for (const r of state.resources) {
    if (r.hp <= 0 && now >= r.respawnAt) r.hp = r.maxHp;
    if (r.node) r.node.visible = r.hp > 0 && r.x > minX && r.x < maxX && r.y > minY && r.y < maxY;
  }

  // Animals
  for (const a of state.animals) {
    a.phase += dt * 0.9;
    a.x = a.hx + Math.sin(a.phase) * 34;
    a.y = a.hy + Math.cos(a.phase * 0.7) * 20;
    if (a.node) {
      const vis = a.x > minX && a.x < maxX && a.y > minY && a.y < maxY;
      a.node.visible = vis;
      if (vis) { a.node.position.set(a.x, a.y); a.node.zIndex = a.y; }
    }
  }

  // NPCs
  for (const npc of state.npcs) {
    if (npc.node) {
      const vis = npc.x > minX && npc.x < maxX && npc.y > minY && npc.y < maxY;
      npc.node.visible = vis;
      if (vis && npc.spriteObj) npc.spriteObj.position.y = 4 + Math.sin(now * 0.003 + npc.x) * 2;
    }
  }

  // Remote Players
  for (const rp of remotePlayers.values()) {
    const prevX = rp.rx, prevY = rp.ry;
    rp.rx += (rp.x - rp.rx) * (1 - Math.exp(-12 * dt));
    rp.ry += (rp.y - rp.ry) * (1 - Math.exp(-12 * dt));
    if (Math.hypot(rp.rx - prevX, rp.ry - prevY) > 0.5) rp.walkPhase = (rp.walkPhase || 0) + dt * 10;
    if (rp.node) {
      const vis = rp.rx > minX && rp.rx < maxX && rp.ry > minY && rp.ry < maxY;
      rp.node.visible = vis;
      if (vis) {
        rp.node.position.set(rp.rx, rp.ry);
        rp.node.zIndex = rp.ry;
        const rk = `spr_hero_${rp.facing || "down"}_${Math.floor(rp.walkPhase || 0) % 4}`;
        if (TEX[rk]) rp.node._body.texture = TEX[rk];
      }
    }
  }

  // Monsters AI & GPU Sync
  for (const m of state.monsters) {
    if (!m.alive) {
      if (now >= m.respawnAt) {
        m.alive = true; m.hp = m.maxHp; m.x = m.homeX; m.y = m.homeY;
        if (m.hpFillObj) m.hpFillObj.scale.x = 1;
      }
      continue;
    }
    m.animPhase += dt * 4.5;
    if (m.hitFlash > 0) m.hitFlash = Math.max(0, m.hitFlash - dt);
    if (m.atkTimer > 0) m.atkTimer = Math.max(0, m.atkTimer - dt);

    const distPlayer = Math.hypot(p.x - m.x, p.y - m.y);
    const distHome = Math.hypot(m.x - m.homeX, m.y - m.homeY);

    if (distPlayer < m.aggro && distHome < 760) {
      const stopDist = m.isBoss ? 86 : 52;
      if (distPlayer > stopDist) {
        m.x += ((p.x - m.x) / distPlayer) * m.speed * dt;
        m.y += ((p.y - m.y) / distPlayer) * m.speed * dt;
      } else if (m.atkTimer <= 0 && p.invulnTimer <= 0) {
        m.atkTimer = m.isBoss ? 1.45 : 1.35;
        p.hp -= m.atk;
        p.hurtTimer = 0.22;
        p.invulnTimer = 0.55;
        state.camera.shake = 5;
        spawnFloatingText(p.x, p.y - 68, `-${m.atk}`, "#FF6B6B", 1.05);
        if (p.hp <= 0) {
          p.hp = p.maxHp; p.x = OX + 1020; p.y = OY + 760;
          state.camera.x = p.x; state.camera.y = p.y;
          showToast("💫 Kamu tumbang dan dipulihkan kembali ke Alun-Alun Desa!");
        }
        updateHud();
      }
    } else if (distHome > 18) {
      m.x += ((m.homeX - m.x) / distHome) * m.speed * 0.65 * dt;
      m.y += ((m.homeY - m.y) / distHome) * m.speed * 0.65 * dt;
    }

    if (m.node) {
      const vis = m.x > minX && m.x < maxX && m.y > minY && m.y < maxY;
      m.node.visible = vis;
      if (vis) {
        m.node.position.set(m.x, m.y);
        m.node.zIndex = m.y;
        const fk = Math.floor(m.animPhase) % 2 === 0 ? m.sprite : m.spriteAlt;
        if (TEX[fk]) m.spriteObj.texture = TEX[fk];
        m.spriteObj.position.y = 14 + Math.sin(m.animPhase) * (m.isBoss ? 5 : 3);
        m.spriteObj.alpha = m.hitFlash > 0 ? 0.55 : 1;
      }
    }
  }

  // Nearby interaction detection (cached DOM write)
  let best = null;
  let bestDist = 115;
  for (const npc of state.npcs) {
    const d = Math.hypot(npc.x - p.x, npc.y - p.y);
    if (d < bestDist) { bestDist = d; best = { type: "npc", obj: npc, label: `Bicara dengan ${npc.name}` }; }
  }
  for (const lm of state.landmarks) {
    if (!lm.interact) continue;
    const d = Math.hypot(lm.x - p.x, lm.y - p.y);
    if (d < 145 && d < bestDist + 30) { bestDist = d; best = { type: "shop", obj: lm, label: `Buka ${lm.label}` }; }
  }
  if (!best) {
    for (const r of state.resources) {
      if (r.hp <= 0) continue;
      const d = Math.hypot(r.x - p.x, r.y - p.y);
      if (d < 108 && d < bestDist) { bestDist = d; best = { type: "resource", obj: r, label: r.kind === "tree" ? "Tebang Pohon" : `Tambang ${r.dropName}` }; }
    }
  }
  state.nearbyInteract = best;
  const nextLabel = best ? best.label : "";
  if (nextLabel !== lastInteractLabel) {
    lastInteractLabel = nextLabel;
    const banner = $("interact-banner");
    if (best) { $("interact-banner-text").textContent = best.label; banner.classList.remove("hidden"); }
    else { banner.classList.add("hidden"); }
  }

  // Update GPU Particles & Floating Texts
  for (let i = state.particles.length - 1; i >= 0; i--) {
    const pt = state.particles[i];
    pt.x += pt.vx * dt; pt.y += pt.vy * dt; pt.vy += 260 * dt; pt.life -= dt;
    pt.node.position.set(pt.x, pt.y);
    pt.node.alpha = Math.max(0, pt.life * 2);
    if (pt.life <= 0) {
      fxLayer.removeChild(pt.node);
      pt.node.destroy();
      state.particles.splice(i, 1);
    }
  }
  for (let i = state.floatingTexts.length - 1; i >= 0; i--) {
    const ft = state.floatingTexts[i];
    ft.y += ft.vy * dt; ft.life -= dt;
    ft.node.position.y = ft.y;
    ft.node.alpha = Math.max(0, ft.life * 1.4);
    if (ft.life <= 0) {
      fxLayer.removeChild(ft.node);
      ft.node.destroy();
      state.floatingTexts.splice(i, 1);
    }
  }

  // Live FPS Counter (2Hz update)
  fpsFrames++;
  if (now - fpsLastTime >= 500) {
    const fps = Math.round((fpsFrames * 1000) / (now - fpsLastTime));
    $("hud-fps").textContent = `${fps} FPS`;
    fpsFrames = 0;
    fpsLastTime = now;
  }

  state.framesRendered++;
}

// ============================================================================
// 15. INPUT BINDINGS & FULLSCREEN / MINIMIZE
// ============================================================================
function bindControls() {
  window.addEventListener("keydown", (e) => {
    if (document.activeElement && (document.activeElement.tagName === "INPUT" || document.activeElement.tagName === "TEXTAREA")) {
      if (e.key === "Escape") document.activeElement.blur();
      return;
    }
    if (!state.running) return;
    state.keys.add(e.code);
    if (e.code === "Space") { e.preventDefault(); performAttack(); }
    if (e.code === "KeyE") performInteract();
    if (e.code === "KeyQ") usePotion();
    if (e.code === "KeyR") useBread();
    if (e.code === "KeyI") openInventoryModal();
    if (e.code === "KeyB") openShopModal();
    if (e.code === "KeyC") openStatsModal();
    if (e.code === "KeyM") openMapModal();
    if (e.code === "KeyF") toggleFullscreen();
    if (e.code === "Enter") { e.preventDefault(); $("chat-input").focus(); }
    if (e.code === "Escape") closeModal();
  });

  window.addEventListener("keyup", (e) => state.keys.delete(e.code));
  window.addEventListener("blur", () => state.keys.clear());
  document.addEventListener("visibilitychange", () => {
    if (document.hidden && state.running) { state.keys.clear(); savePlayerProgress(true); }
  });
  window.addEventListener("pagehide", () => {
    if (state.save && currentAuthUser) {
      try { localStorage.setItem(localSaveKey(currentAuthUser.uid), JSON.stringify(state.save)); } catch {}
    }
  });

  $("chat-input").addEventListener("focus", () => state.keys.clear());
  $("btn-attack").addEventListener("click", performAttack);
  $("btn-interact").addEventListener("click", performInteract);
  $("interact-banner").addEventListener("click", performInteract);
  $("btn-potion").addEventListener("click", usePotion);
  $("btn-bread").addEventListener("click", useBread);

  $("btn-profile-card").addEventListener("click", openStatsModal);
  $("btn-zone-pill").addEventListener("click", openMapModal);
  $("btn-inventory").addEventListener("click", openInventoryModal);
  $("btn-shop").addEventListener("click", openShopModal);
  $("btn-stats").addEventListener("click", openStatsModal);
  $("btn-map").addEventListener("click", openMapModal);

  function isFullscreenActive() {
    return Boolean(document.fullscreenElement || document.webkitFullscreenElement);
  }

  function syncFullscreenButton() {
    const active = isFullscreenActive();
    const btn = $("btn-fullscreen");
    const ico = $("fs-icon");
    const lbl = $("fs-label");
    if (!btn || !ico || !lbl) return;
    btn.classList.toggle("is-fullscreen", active);
    ico.textContent = active ? "🗗" : "⛶";
    lbl.textContent = active ? "Minimize" : "Fullscreen";
    btn.title = active ? "Keluar Layar Penuh / Minimize (F)" : "Layar Penuh / Fullscreen (F)";
    setTimeout(updateViewportZoom, 80);
  }

  function toggleFullscreen() {
    if (!isFullscreenActive()) {
      const el = document.documentElement;
      const req = el.requestFullscreen || el.webkitRequestFullscreen;
      if (req) Promise.resolve(req.call(el)).catch(() => showToast("Browser tidak mendukung layar penuh otomatis."));
    } else {
      const exit = document.exitFullscreen || document.webkitExitFullscreen;
      if (exit) Promise.resolve(exit.call(document)).catch(() => {});
    }
  }

  $("btn-fullscreen").addEventListener("click", toggleFullscreen);
  document.addEventListener("fullscreenchange", syncFullscreenButton);
  document.addEventListener("webkitfullscreenchange", syncFullscreenButton);
  syncFullscreenButton();

  if (window.innerWidth <= 920 || window.innerHeight <= 520) {
    $("chat-panel").classList.add("collapsed");
    $("btn-toggle-chat").textContent = "+";
  }

  $("btn-save-now").addEventListener("click", async () => {
    await savePlayerProgress(true);
    showToast("☁️ Progres karakter berhasil disimpan!");
  });

  $("btn-modal-close").addEventListener("click", closeModal);
  $("modal-backdrop").addEventListener("click", (e) => { if (e.target === $("modal-backdrop")) closeModal(); });

  $("btn-toggle-chat").addEventListener("click", () => {
    const panel = $("chat-panel");
    panel.classList.toggle("collapsed");
    $("btn-toggle-chat").textContent = panel.classList.contains("collapsed") ? "+" : "−";
  });

  $("chat-form").addEventListener("submit", (e) => {
    e.preventDefault();
    const inp = $("chat-input");
    const text = inp.value.trim();
    if (!text) return;
    inp.value = "";
    inp.blur();
    if (mpConnected && ws && ws.readyState === WebSocket.OPEN) {
      ws.send(JSON.stringify({ type: "chat", text }));
    } else {
      appendChatMessage(`[Lv.${state.save.level}] ${state.save.displayName}`, text);
    }
  });

  $("btn-logout").addEventListener("click", async () => {
    await savePlayerProgress(true);
    state.running = false;
    state.keys.clear();
    bootStarted = false;
    clearInterval(wsPingInterval);
    clearTimeout(wsReconnectTimer);
    if (ws) { try { ws.close(); } catch {} ws = null; }
    mpConnected = false;
    remotePlayers.clear();
    if (pixiApp) { pixiApp.destroy(true, { children: true }); pixiApp = null; }
    if (!currentAuthUser?.isGuest) await signOut(auth).catch(() => {});
    currentAuthUser = null;
    authParticlesRunning = true;
    initAuthParticles();
    $("auth-checking").classList.add("hidden");
    $("auth-forms-wrap").classList.remove("hidden");
    showScreen("auth");
  });

  // Virtual Touch Joystick
  const joyZone = $("joystick-zone");
  const joyKnob = $("joystick-knob");
  let joyTouchId = null;

  const updateJoy = (clientX, clientY) => {
    const rect = joyZone.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    const maxR = rect.width * 0.36;
    let dx = clientX - cx;
    let dy = clientY - cy;
    const dist = Math.hypot(dx, dy);
    if (dist > maxR) { dx = (dx / dist) * maxR; dy = (dy / dist) * maxR; }
    joyKnob.style.transform = `translate(calc(-50% + ${dx}px), calc(-50% + ${dy}px))`;
    state.joystick.dx = dx / maxR;
    state.joystick.dy = dy / maxR;
  };

  joyZone.addEventListener("touchstart", (e) => {
    e.preventDefault();
    const t = e.changedTouches[0];
    joyTouchId = t.identifier;
    state.joystick.active = true;
    updateJoy(t.clientX, t.clientY);
  }, { passive: false });

  joyZone.addEventListener("touchmove", (e) => {
    e.preventDefault();
    for (const t of e.changedTouches) { if (t.identifier === joyTouchId) updateJoy(t.clientX, t.clientY); }
  }, { passive: false });

  const endJoy = (e) => {
    for (const t of e.changedTouches) {
      if (t.identifier === joyTouchId) {
        joyTouchId = null;
        state.joystick.active = false;
        state.joystick.dx = 0; state.joystick.dy = 0;
        joyKnob.style.transform = "translate(-50%, -50%)";
      }
    }
  };
  joyZone.addEventListener("touchend", endJoy);
  joyZone.addEventListener("touchcancel", endJoy);
}

bindControls();

// ============================================================================
// 16. POST-LOGIN BOOT SEQUENCE (Login -> Cinematic Loading -> Open WebGL Game)
// ============================================================================
async function beginAuthenticatedSession(user) {
  if (bootStarted) return;
  bootStarted = true;
  currentAuthUser = user;
  authParticlesRunning = false;

  for (const sid of ["stage-auth", "stage-cloud", "stage-assets", "stage-world"]) {
    $(sid)?.classList.remove("active", "done");
  }
  setLoadingProgress(5, "Memverifikasi sesi petualang...", "stage-auth", "active");
  showScreen("loading");
  startLoadingTips();
  $("loading-welcome").textContent = `Selamat datang, ${user.displayName}!`;

  setLoadingProgress(14, "Sesi petualang terverifikasi...", "stage-auth", "done");
  await waitForPixi();

  setLoadingProgress(22, "Mengambil data karakter dari Cloud Firestore...", "stage-cloud", "active");
  state.save = await loadPlayerSave(user);
  recalcPlayerDerivedStats();
  $("loading-welcome").textContent = `Selamat datang kembali, ${state.save.displayName} (Lv.${state.save.level})!`;
  setLoadingProgress(32, "Data karakter & inventaris siap!", "stage-cloud", "done");

  setLoadingProgress(35, "Memuat tekstur WebGL GPU Lembah Agung...", "stage-assets", "active");
  await preloadPixiTextures((loaded, total) => {
    const pct = 35 + Math.round((loaded / total) * 48);
    setLoadingProgress(pct, `Mengunggah tekstur ke GPU WebGL (${loaded}/${total})...`);
  });
  setLoadingProgress(84, "Seluruh aset WebGL GPU siap!", "stage-assets", "done");

  setLoadingProgress(88, "Membangun dunia & menghubungkan server multiplayer...", "stage-world", "active");
  buildWorldData();
  state.player.x = OX + 1020;
  state.player.y = OY + 760;
  state.camera.x = state.player.x;
  state.camera.y = state.player.y;
  initPixiEngine();
  updateHud();

  await connectMultiplayer(user);
  setLoadingProgress(96, "Menyalakan mesin render WebGL 60 FPS...", "stage-world", "active");

  state.framesRendered = 0;
  state.running = true;
  fpsFrames = 0;
  fpsLastTime = performance.now();

  pixiApp.ticker.add(() => {
    if (!state.running) return;
    const dt = Math.min(0.05, pixiApp.ticker.deltaMS / 1000 || 0.016);
    stepGame(dt, performance.now());
  });

  await new Promise((resolve) => {
    const check = () => {
      if (state.framesRendered >= 3) resolve();
      else requestAnimationFrame(check);
    };
    requestAnimationFrame(check);
  });

  setLoadingProgress(100, "Gerbang Lembah Agung terbuka!", "stage-world", "done");
  await new Promise((r) => setTimeout(r, 340));

  clearInterval(tipInterval);
  showScreen("game");
  showToast(`✨ WebGL Aktif — Selamat datang, ${state.save.displayName}!`, 3000);
}
