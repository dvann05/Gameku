import 'dotenv/config';
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { URL } from 'node:url';
import { WebSocketServer, WebSocket } from 'ws';
import admin from 'firebase-admin';

// =============================================================================
// Configuration
// =============================================================================
const HOST = process.env.HOST || '127.0.0.1';
const PORT = Number(process.env.PORT || 3001);
const BROADCAST_HZ = Math.max(5, Math.min(20, Number(process.env.BROADCAST_HZ || 12)));
const TICK_INTERVAL_MS = Math.round(1000 / BROADCAST_HZ);
const MAX_PLAYERS_PER_ROOM = Math.max(10, Number(process.env.MAX_PLAYERS_PER_ROOM || 200));
const ALLOW_DEV_GUEST = String(process.env.ALLOW_DEV_GUEST || 'false').toLowerCase() === 'true';
const SERVICE_ACCOUNT_PATH = process.env.FIREBASE_SERVICE_ACCOUNT || './firebase-service-account.json';

const MAX_NAME_LEN = 24;
const MAX_CHAT_LEN = 180;
const MOVE_RATE_LIMIT_MS = 50; // max ~20 move updates/sec per client
const CHAT_RATE_LIMIT_MS = 1200; // max 1 chat / 1.2s per client
const HEARTBEAT_INTERVAL_MS = 30000;
const AUTH_TIMEOUT_MS = 10000;

// =============================================================================
// Firebase Admin Initialization
// =============================================================================
let firebaseReady = false;

function initFirebase() {
  const resolved = path.resolve(SERVICE_ACCOUNT_PATH);
  if (fs.existsSync(resolved)) {
    const raw = fs.readFileSync(resolved, 'utf8');
    const credentialJson = JSON.parse(raw);
    admin.initializeApp({
      credential: admin.credential.cert(credentialJson),
    });
    firebaseReady = true;
    console.log(`[firebase] Initialized with service account: ${resolved}`);
    return;
  }

  if (ALLOW_DEV_GUEST) {
    console.warn('[firebase] WARNING: service account not found, running with ALLOW_DEV_GUEST=true');
    return;
  }

  console.error(`[firebase] ERROR: Service account file not found at ${resolved}`);
  console.error('[firebase] Unduh dari Firebase Console -> Project Settings -> Service accounts -> Generate new private key');
  console.error('[firebase] Simpan ke file tersebut, atau set ALLOW_DEV_GUEST=true sementara hanya untuk uji lokal.');
  process.exit(1);
}

initFirebase();

// =============================================================================
// State (Rooms & Connected Clients)
// =============================================================================
/**
 * roomId -> Map<uid, PlayerSession>
 * Example roomIds: "valley", "estate:<ownerUid>", "raid:<raidId>"
 */
const rooms = new Map();
/** uid -> PlayerSession (enforce 1 active socket per Firebase UID) */
const clientsByUid = new Map();
/** roomId -> Set<uid> whose position/state changed since last tick */
const dirtyRooms = new Map();
/** tradeId -> { id, aUid, bUid, aName, bName, offers, ready } */
const activeTrades = new Map();
/** partyId -> { id, leaderUid, members: Map<uid, { uid, name, level }> } */
const activeParties = new Map();

const startedAt = Date.now();

function sanitizeItemsMap(raw, maxEntries = 30) {
  const out = {};
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) return out;
  let count = 0;
  for (const [k, v] of Object.entries(raw)) {
    if (count >= maxEntries) break;
    const key = sanitizeText(k, 40);
    const qty = Math.floor(Number(v) || 0);
    if (key && qty > 0 && qty <= 9999) {
      out[key] = qty;
      count++;
    }
  }
  return out;
}

function broadcastPartyUpdate(party) {
  const membersList = Array.from(party.members.values());
  const payload = {
    type: 'party_updated',
    partyId: party.id,
    leaderUid: party.leaderUid,
    members: membersList,
  };
  for (const uid of party.members.keys()) {
    const s = clientsByUid.get(uid);
    if (s) safeSend(s.ws, payload);
  }
}

function removeSessionFromParty(session) {
  if (!session.partyId) return;
  const party = activeParties.get(session.partyId);
  session.partyId = null;
  if (!party) return;
  party.members.delete(session.uid);
  if (party.members.size === 0) {
    activeParties.delete(party.id);
    return;
  }
  if (party.leaderUid === session.uid) {
    party.leaderUid = party.members.keys().next().value;
  }
  if (party.members.size <= 1) {
    // Disband 1-person live party cleanly so remaining player knows
    const lastUid = party.members.keys().next().value;
    const lastSession = clientsByUid.get(lastUid);
    if (lastSession) {
      lastSession.partyId = null;
      safeSend(lastSession.ws, {
        type: 'party_updated',
        partyId: '',
        leaderUid: '',
        members: [],
        notice: `${session.name} keluar dari Party. Party dibubarkan.`,
      });
    }
    activeParties.delete(party.id);
    return;
  }
  broadcastPartyUpdate(party);
}

function cancelSessionTrade(session, reasonName) {
  if (!session.tradeId) return;
  const trade = activeTrades.get(session.tradeId);
  session.tradeId = null;
  if (!trade) return;
  activeTrades.delete(trade.id);
  const aSession = clientsByUid.get(trade.aUid);
  const bSession = clientsByUid.get(trade.bUid);
  if (aSession && aSession.tradeId === trade.id) aSession.tradeId = null;
  if (bSession && bSession.tradeId === trade.id) bSession.tradeId = null;
  const payload = {
    type: 'trade_cancelled',
    tradeId: trade.id,
    byName: reasonName || session.name,
  };
  if (aSession) safeSend(aSession.ws, payload);
  if (bSession) safeSend(bSession.ws, payload);
}

function sanitizeText(input, maxLen) {
  if (typeof input !== 'string') return '';
  return input
    .replace(/[\u0000-\u001f\u007f]/g, '')
    .trim()
    .slice(0, maxLen);
}

function sanitizeRoomId(raw) {
  const clean = sanitizeText(raw || 'valley', 64);
  if (/^(valley|mining_cave|estate:[a-zA-Z0-9_-]{4,48}|house:[a-zA-Z0-9_-]{4,48}|raid:[a-zA-Z0-9_-]{4,48})$/.test(clean)) {
    return clean;
  }
  return 'valley';
}

function sanitizeFacing(raw) {
  if (raw === 'up' || raw === 'down' || raw === 'left' || raw === 'right') return raw;
  return 'down';
}

function sanitizeClass(raw) {
  if (raw === 'MAGE' || raw === 'WARRIOR' || raw === 'FEMALE_SWORD') return raw;
  return 'WARRIOR';
}

function clampCoord(val, fallback = 0) {
  const n = Number(val);
  if (!Number.isFinite(n)) return fallback;
  return Math.max(-5000, Math.min(10000, Math.round(n * 10) / 10));
}

function getRoom(roomId) {
  let room = rooms.get(roomId);
  if (!room) {
    room = new Map();
    rooms.set(roomId, room);
  }
  return room;
}

function markDirty(roomId, uid) {
  let set = dirtyRooms.get(roomId);
  if (!set) {
    set = new Set();
    dirtyRooms.set(roomId, set);
  }
  set.add(uid);
}

function toPublicPlayer(p) {
  return {
    uid: p.uid,
    name: p.name,
    title: p.title || '',
    level: p.level,
    tier: p.tier || 1,
    heroClass: p.heroClass,
    weaponId: p.weaponId,
    x: p.x,
    y: p.y,
    facing: p.facing,
    action: p.action,
    roomId: p.roomId,
    hp: p.hp ?? 100,
    maxHp: p.maxHp ?? 100,
  };
}

function safeSend(ws, payloadObj) {
  if (ws.readyState !== WebSocket.OPEN) return;
  try {
    ws.send(JSON.stringify(payloadObj));
  } catch {
    // Ignore write errors; heartbeat will clean up broken sockets.
  }
}

function broadcastAll(payloadObj) {
  const serialized = JSON.stringify(payloadObj);
  for (const session of clientsByUid.values()) {
    if (session.ws.readyState === WebSocket.OPEN) {
      try {
        session.ws.send(serialized);
      } catch {
        // Handled by heartbeat cleanup.
      }
    }
  }
}

function broadcastOnlineTotal() {
  broadcastAll({
    type: 'online_count',
    onlineTotal: clientsByUid.size,
  });
}

function broadcastRoom(roomId, payloadObj, excludeUid = null) {
  const room = rooms.get(roomId);
  if (!room || room.size === 0) return;
  const serialized = JSON.stringify(payloadObj);
  for (const [uid, session] of room.entries()) {
    if (excludeUid && uid === excludeUid) continue;
    if (session.ws.readyState === WebSocket.OPEN) {
      try {
        session.ws.send(serialized);
      } catch {
        // Handled by heartbeat cleanup.
      }
    }
  }
}

function removeFromCurrentRoom(session) {
  if (!session.roomId) return;
  const room = rooms.get(session.roomId);
  if (!room) {
    session.roomId = null;
    return;
  }
  if (room.get(session.uid) === session) {
    room.delete(session.uid);
    broadcastRoom(session.roomId, {
      type: 'player_left',
      uid: session.uid,
      online: room.size,
      onlineTotal: clientsByUid.size,
    });
  }
  const dirty = dirtyRooms.get(session.roomId);
  if (dirty) dirty.delete(session.uid);
  if (room.size === 0) {
    rooms.delete(session.roomId);
    dirtyRooms.delete(session.roomId);
  }
  session.roomId = null;
}

function joinRoom(session, targetRoomId) {
  const roomId = sanitizeRoomId(targetRoomId);
  if (session.roomId === roomId) return true;

  const targetRoom = getRoom(roomId);
  if (targetRoom.size >= MAX_PLAYERS_PER_ROOM) {
    safeSend(session.ws, {
      type: 'error',
      code: 'ROOM_FULL',
      message: 'Room penuh, coba beberapa saat lagi.',
    });
    return false;
  }

  removeFromCurrentRoom(session);
  session.roomId = roomId;
  targetRoom.set(session.uid, session);

  const snapshot = [];
  for (const [uid, other] of targetRoom.entries()) {
    if (uid !== session.uid) snapshot.push(toPublicPlayer(other));
  }

  safeSend(session.ws, {
    type: 'room_joined',
    roomId,
    online: targetRoom.size,
    onlineTotal: clientsByUid.size,
    players: snapshot,
  });

  broadcastRoom(
    roomId,
    {
      type: 'player_joined',
      player: toPublicPlayer(session),
      online: targetRoom.size,
      onlineTotal: clientsByUid.size,
    },
    session.uid,
  );

  return true;
}

// =============================================================================
// Auth Helper
// =============================================================================
async function verifyToken(token, fallbackName) {
  if (firebaseReady) {
    if (typeof token !== 'string' || token.length < 20) {
      throw new Error('Token Firebase tidak valid');
    }
    const decoded = await admin.auth().verifyIdToken(token);
    return {
      uid: decoded.uid,
      name: sanitizeText(fallbackName || decoded.name || 'Petualang', MAX_NAME_LEN) || 'Petualang',
    };
  }

  if (ALLOW_DEV_GUEST) {
    const guestId = `guest_${Math.random().toString(36).slice(2, 10)}`;
    return {
      uid: guestId,
      name: sanitizeText(fallbackName || 'Tamu', MAX_NAME_LEN) || 'Tamu',
    };
  }

  throw new Error('Firebase Auth belum siap');
}

// =============================================================================
// HTTP Server (Health Check + WebSocket Upgrade)
// =============================================================================
const server = http.createServer((req, res) => {
  const url = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);

  if (url.pathname === '/health' || url.pathname === '/') {
    const roomSummary = {};
    for (const [roomId, room] of rooms.entries()) {
      roomSummary[roomId] = room.size;
    }
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(
      JSON.stringify({
        ok: true,
        service: 'lembahagung-multiplayer',
        online: clientsByUid.size,
        rooms: rooms.size,
        roomSummary,
        broadcastHz: BROADCAST_HZ,
        uptimeSec: Math.floor((Date.now() - startedAt) / 1000),
      }),
    );
    return;
  }

  res.writeHead(404, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify({ ok: false, error: 'Not Found' }));
});

const wss = new WebSocketServer({
  server,
  path: '/ws',
  maxPayload: 8 * 1024, // 8 KB max per message
});

// =============================================================================
// WebSocket Message Handling
// =============================================================================
wss.on('connection', (ws, req) => {
  ws.isAlive = true;
  let session = null;
  let authInProgress = false;

  const authTimer = setTimeout(() => {
    if (!session) {
      safeSend(ws, { type: 'error', code: 'AUTH_TIMEOUT', message: 'Autentikasi habis waktu.' });
      ws.close(4001, 'Auth timeout');
    }
  }, AUTH_TIMEOUT_MS);

  ws.on('pong', () => {
    ws.isAlive = true;
  });

  ws.on('message', async (rawData) => {
    let msg;
    try {
      msg = JSON.parse(rawData.toString('utf8'));
    } catch {
      safeSend(ws, { type: 'error', code: 'BAD_JSON', message: 'Format JSON tidak valid.' });
      return;
    }

    if (!msg || typeof msg !== 'object' || typeof msg.type !== 'string') return;

    // 1. Handshake Auth
    if (!session) {
      if (msg.type !== 'auth' || authInProgress) {
        safeSend(ws, { type: 'error', code: 'UNAUTHENTICATED', message: 'Harus kirim auth terlebih dahulu.' });
        return;
      }
      authInProgress = true;
      try {
        const user = await verifyToken(msg.token, msg.name);

        // Kick old duplicate socket for same UID
        const existing = clientsByUid.get(user.uid);
        if (existing && existing.ws !== ws) {
          safeSend(existing.ws, {
            type: 'error',
            code: 'REPLACED',
            message: 'Akun login dari perangkat lain.',
          });
          removeFromCurrentRoom(existing);
          existing.ws.close(4002, 'Replaced by new connection');
        }

        session = {
          uid: user.uid,
          name: user.name,
          title: sanitizeText(msg.title || '', 32),
          level: Math.max(1, Math.min(999, Math.floor(Number(msg.level) || 1))),
          tier: Math.max(1, Math.min(5, Math.floor(Number(msg.tier) || 1))),
          heroClass: sanitizeClass(msg.heroClass),
          weaponId: sanitizeText(msg.weaponId || '', 32),
          x: clampCoord(msg.x, 1200),
          y: clampCoord(msg.y, 850),
          facing: sanitizeFacing(msg.facing),
          action: sanitizeText(msg.action || 'idle', 20),
          hp: Math.max(0, Math.min(999999, Math.floor(Number(msg.hp) || 100))),
          maxHp: Math.max(1, Math.min(999999, Math.floor(Number(msg.maxHp) || 100))),
          roomId: null,
          partyId: null,
          tradeId: null,
          ws,
          lastMoveAt: 0,
          lastChatAt: 0,
          ip: req.headers['x-real-ip'] || req.socket.remoteAddress || '',
        };

        clientsByUid.set(user.uid, session);
        clearTimeout(authTimer);

        safeSend(ws, {
          type: 'auth_ok',
          uid: session.uid,
          name: session.name,
          onlineTotal: clientsByUid.size,
          broadcastHz: BROADCAST_HZ,
        });

        joinRoom(session, msg.roomId || 'valley');
        broadcastOnlineTotal();
      } catch (err) {
        clearTimeout(authTimer);
        safeSend(ws, {
          type: 'error',
          code: 'AUTH_FAILED',
          message: err instanceof Error ? err.message : 'Gagal verifikasi token',
        });
        ws.close(4003, 'Auth failed');
      }
      return;
    }

    // 2. Authenticated Messages
    const now = Date.now();
    switch (msg.type) {
      case 'ping': {
        safeSend(ws, { type: 'pong', ts: msg.ts || now, serverTs: now });
        break;
      }

      case 'join_room': {
        joinRoom(session, msg.roomId);
        break;
      }

      case 'move': {
        if (now - session.lastMoveAt < MOVE_RATE_LIMIT_MS) return;
        session.lastMoveAt = now;

        session.x = clampCoord(msg.x, session.x);
        session.y = clampCoord(msg.y, session.y);
        session.facing = sanitizeFacing(msg.facing);
        session.action = sanitizeText(msg.action || 'idle', 20);
        if (msg.heroClass) session.heroClass = sanitizeClass(msg.heroClass);
        if (typeof msg.name === 'string') {
          const cleanName = sanitizeText(msg.name, MAX_NAME_LEN);
          if (cleanName) session.name = cleanName;
        }
        if (typeof msg.weaponId === 'string') session.weaponId = sanitizeText(msg.weaponId, 32);
        if (typeof msg.title === 'string') session.title = sanitizeText(msg.title, 32);
        if (msg.level !== undefined) {
          session.level = Math.max(1, Math.min(999, Math.floor(Number(msg.level) || session.level)));
        }
        if (msg.maxHp !== undefined) {
          session.maxHp = Math.max(1, Math.min(999999, Math.floor(Number(msg.maxHp) || session.maxHp || 100)));
        }
        if (msg.hp !== undefined) {
          session.hp = Math.max(0, Math.min(session.maxHp || 999999, Math.floor(Number(msg.hp) || 0)));
        }
        if (msg.tier !== undefined) {
          session.tier = Math.max(1, Math.min(5, Math.floor(Number(msg.tier) || session.tier || 1)));
        }

        if (session.roomId) markDirty(session.roomId, session.uid);
        break;
      }

      case 'chat': {
        if (now - session.lastChatAt < CHAT_RATE_LIMIT_MS) {
          safeSend(ws, { type: 'error', code: 'CHAT_COOLDOWN', message: 'Tunggu sebentar sebelum kirim pesan lagi.' });
          return;
        }
        const text = sanitizeText(msg.text, MAX_CHAT_LEN);
        if (!text || !session.roomId) return;
        session.lastChatAt = now;

        broadcastRoom(session.roomId, {
          type: 'chat',
          uid: session.uid,
          name: session.name,
          level: session.level,
          text,
          ts: now,
        });
        break;
      }

      case 'raid_hit': {
        if (!session.roomId) return;
        const damage = Math.max(0, Math.min(500000, Math.floor(Number(msg.damage) || 0)));
        const raidId = sanitizeText(msg.raidId || '', 64);
        if (!raidId || damage <= 0) return;

        broadcastRoom(session.roomId, {
          type: 'raid_hit',
          raidId,
          uid: session.uid,
          name: session.name,
          damage,
          ts: now,
        });
        break;
      }

      case 'emote': {
        if (!session.roomId) return;
        const emote = sanitizeText(msg.emote || '', 36);
        if (!emote) return;
        broadcastRoom(
          session.roomId,
          {
            type: 'emote',
            uid: session.uid,
            name: session.name,
            emote,
            ts: now,
          },
          session.uid,
        );
        break;
      }

      case 'private_chat': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        const text = sanitizeText(msg.text || '', MAX_CHAT_LEN);
        if (!toUid || !text || toUid === session.uid) return;
        const target = clientsByUid.get(toUid);
        if (!target) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pemain sedang offline.' });
          return;
        }
        const dmPayload = {
          type: 'private_chat',
          fromUid: session.uid,
          fromName: session.name,
          toUid: target.uid,
          toName: target.name,
          text,
          ts: now,
        };
        safeSend(target.ws, dmPayload);
        safeSend(ws, dmPayload);
        break;
      }

      case 'friend_request': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        if (!toUid || toUid === session.uid) return;
        const target = clientsByUid.get(toUid);
        if (!target) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pemain sedang offline.' });
          return;
        }
        safeSend(target.ws, {
          type: 'friend_request',
          fromUid: session.uid,
          fromName: session.name,
          fromLevel: session.level,
        });
        safeSend(ws, { type: 'p2p_notice', message: `Permintaan teman dikirim ke ${target.name}.` });
        break;
      }

      case 'friend_response': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        const accept = Boolean(msg.accept);
        if (!toUid || toUid === session.uid) return;
        const requester = clientsByUid.get(toUid);
        if (requester) {
          safeSend(requester.ws, {
            type: 'friend_response',
            fromUid: session.uid,
            fromName: session.name,
            accept,
          });
        }
        if (accept) {
          safeSend(ws, {
            type: 'friend_response',
            fromUid: toUid,
            fromName: requester ? requester.name : sanitizeText(msg.toName || 'Petualang', MAX_NAME_LEN),
            accept: true,
          });
        }
        break;
      }

      case 'trade_request': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        if (!toUid || toUid === session.uid) return;
        if (session.tradeId) {
          safeSend(ws, { type: 'p2p_notice', message: 'Kamu sedang dalam sesi Trade.' });
          return;
        }
        const target = clientsByUid.get(toUid);
        if (!target) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pemain sedang offline.' });
          return;
        }
        if (target.tradeId) {
          safeSend(ws, { type: 'p2p_notice', message: `${target.name} sedang melakukan Trade dengan pemain lain.` });
          return;
        }
        safeSend(target.ws, {
          type: 'trade_request',
          fromUid: session.uid,
          fromName: session.name,
          fromLevel: session.level,
        });
        safeSend(ws, { type: 'p2p_notice', message: `Permintaan Trade dikirim ke ${target.name}...` });
        break;
      }

      case 'trade_response': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        const accept = Boolean(msg.accept);
        if (!toUid || toUid === session.uid) return;
        const requester = clientsByUid.get(toUid);
        if (!requester) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pemain sudah offline.' });
          return;
        }
        if (!accept) {
          safeSend(requester.ws, {
            type: 'trade_declined',
            byUid: session.uid,
            byName: session.name,
          });
          return;
        }
        if (session.tradeId || requester.tradeId) {
          safeSend(ws, { type: 'p2p_notice', message: 'Salah satu pemain sedang dalam sesi Trade lain.' });
          return;
        }
        const tradeId = `tr_${now}_${Math.random().toString(36).slice(2, 7)}`;
        const trade = {
          id: tradeId,
          aUid: requester.uid,
          bUid: session.uid,
          aName: requester.name,
          bName: session.name,
          offers: {
            [requester.uid]: { gold: 0, items: {} },
            [session.uid]: { gold: 0, items: {} },
          },
          ready: {
            [requester.uid]: false,
            [session.uid]: false,
          },
        };
        activeTrades.set(tradeId, trade);
        requester.tradeId = tradeId;
        session.tradeId = tradeId;

        safeSend(requester.ws, {
          type: 'trade_started',
          tradeId,
          partnerUid: session.uid,
          partnerName: session.name,
        });
        safeSend(ws, {
          type: 'trade_started',
          tradeId,
          partnerUid: requester.uid,
          partnerName: requester.name,
        });
        break;
      }

      case 'trade_offer': {
        const tradeId = sanitizeText(msg.tradeId || session.tradeId || '', 64);
        const trade = activeTrades.get(tradeId);
        if (!trade || (trade.aUid !== session.uid && trade.bUid !== session.uid)) return;
        const gold = Math.max(0, Math.min(99999999, Math.floor(Number(msg.gold) || 0)));
        const items = sanitizeItemsMap(msg.items, 30);
        trade.offers[session.uid] = { gold, items };
        // Anti-scam: changing an offer resets both ready flags
        trade.ready[trade.aUid] = false;
        trade.ready[trade.bUid] = false;

        const statePayload = {
          type: 'trade_state',
          tradeId: trade.id,
          offers: trade.offers,
          ready: trade.ready,
        };
        const aS = clientsByUid.get(trade.aUid);
        const bS = clientsByUid.get(trade.bUid);
        if (aS) safeSend(aS.ws, statePayload);
        if (bS) safeSend(bS.ws, statePayload);
        break;
      }

      case 'trade_ready': {
        const tradeId = sanitizeText(msg.tradeId || session.tradeId || '', 64);
        const trade = activeTrades.get(tradeId);
        if (!trade || (trade.aUid !== session.uid && trade.bUid !== session.uid)) return;
        trade.ready[session.uid] = Boolean(msg.ready);

        const aS = clientsByUid.get(trade.aUid);
        const bS = clientsByUid.get(trade.bUid);
        if (trade.ready[trade.aUid] && trade.ready[trade.bUid]) {
          activeTrades.delete(trade.id);
          if (aS && aS.tradeId === trade.id) aS.tradeId = null;
          if (bS && bS.tradeId === trade.id) bS.tradeId = null;
          const completePayload = {
            type: 'trade_complete',
            tradeId: trade.id,
            aUid: trade.aUid,
            bUid: trade.bUid,
            aName: trade.aName,
            bName: trade.bName,
            offers: trade.offers,
          };
          if (aS) safeSend(aS.ws, completePayload);
          if (bS) safeSend(bS.ws, completePayload);
        } else {
          const statePayload = {
            type: 'trade_state',
            tradeId: trade.id,
            offers: trade.offers,
            ready: trade.ready,
          };
          if (aS) safeSend(aS.ws, statePayload);
          if (bS) safeSend(bS.ws, statePayload);
        }
        break;
      }

      case 'trade_cancel': {
        cancelSessionTrade(session, session.name);
        break;
      }

      case 'party_invite': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        if (!toUid || toUid === session.uid) return;
        const target = clientsByUid.get(toUid);
        if (!target) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pemain sedang offline.' });
          return;
        }
        if (session.partyId) {
          const existingParty = activeParties.get(session.partyId);
          if (existingParty && existingParty.members.size >= 4) {
            safeSend(ws, { type: 'p2p_notice', message: 'Party sudah penuh (maks 4 pemain).' });
            return;
          }
          if (existingParty && existingParty.members.has(target.uid)) {
            safeSend(ws, { type: 'p2p_notice', message: `${target.name} sudah berada di Party kamu.` });
            return;
          }
        }
        safeSend(target.ws, {
          type: 'party_invite',
          fromUid: session.uid,
          fromName: session.name,
          fromLevel: session.level,
        });
        safeSend(ws, { type: 'p2p_notice', message: `Undangan Party dikirim ke ${target.name}...` });
        break;
      }

      case 'party_response': {
        const toUid = sanitizeText(msg.toUid || '', 128);
        const accept = Boolean(msg.accept);
        if (!toUid || toUid === session.uid) return;
        const inviter = clientsByUid.get(toUid);
        if (!inviter) {
          safeSend(ws, { type: 'p2p_notice', message: 'Pengundang Party sudah offline.' });
          return;
        }
        if (!accept) {
          safeSend(inviter.ws, {
            type: 'party_declined',
            byUid: session.uid,
            byName: session.name,
          });
          return;
        }
        let party = inviter.partyId ? activeParties.get(inviter.partyId) : null;
        if (!party) {
          const partyId = `pt_${now}_${Math.random().toString(36).slice(2, 7)}`;
          party = {
            id: partyId,
            leaderUid: inviter.uid,
            members: new Map(),
          };
          party.members.set(inviter.uid, { uid: inviter.uid, name: inviter.name, level: inviter.level });
          activeParties.set(partyId, party);
          inviter.partyId = partyId;
        }
        if (party.members.size >= 4 && !party.members.has(session.uid)) {
          safeSend(ws, { type: 'p2p_notice', message: 'Party sudah penuh (maks 4 pemain).' });
          return;
        }
        if (session.partyId && session.partyId !== party.id) {
          removeSessionFromParty(session);
        }
        party.members.set(session.uid, { uid: session.uid, name: session.name, level: session.level });
        session.partyId = party.id;
        broadcastPartyUpdate(party);
        break;
      }

      case 'party_leave': {
        removeSessionFromParty(session);
        safeSend(ws, { type: 'party_updated', partyId: '', leaderUid: '', members: [] });
        break;
      }

      case 'party_reward': {
        if (!session.partyId) return;
        const party = activeParties.get(session.partyId);
        if (!party || party.members.size <= 1) return;
        const source = sanitizeText(msg.source || 'activity', 24);
        const xp = Math.max(0, Math.min(50000, Math.floor(Number(msg.xp) || 0)));
        const items = sanitizeItemsMap(msg.items, 15);
        if (xp <= 0 && Object.keys(items).length === 0) return;

        const rewardPayload = {
          type: 'party_reward',
          fromUid: session.uid,
          fromName: session.name,
          source,
          xp,
          items,
          ts: now,
        };
        for (const uid of party.members.keys()) {
          if (uid === session.uid) continue;
          const mate = clientsByUid.get(uid);
          if (mate) safeSend(mate.ws, rewardPayload);
        }
        break;
      }

      default:
        break;
    }
  });

  ws.on('close', () => {
    clearTimeout(authTimer);
    if (session) {
      cancelSessionTrade(session, session.name);
      removeSessionFromParty(session);
      if (clientsByUid.get(session.uid) === session) {
        clientsByUid.delete(session.uid);
      }
      removeFromCurrentRoom(session);
      broadcastOnlineTotal();
    }
  });

  ws.on('error', () => {
    clearTimeout(authTimer);
  });
});

// =============================================================================
// Periodic Position Broadcast Loop (Tick)
// =============================================================================
const tickTimer = setInterval(() => {
  if (dirtyRooms.size === 0) return;

  for (const [roomId, uidSet] of dirtyRooms.entries()) {
    const room = rooms.get(roomId);
    if (!room || uidSet.size === 0) continue;

    const updates = [];
    for (const uid of uidSet) {
      const p = room.get(uid);
      if (p) updates.push(toPublicPlayer(p));
    }

    if (updates.length > 0) {
      broadcastRoom(roomId, {
        type: 'state_tick',
        roomId,
        players: updates,
        ts: Date.now(),
      });
    }
  }

  dirtyRooms.clear();
}, TICK_INTERVAL_MS);

// =============================================================================
// Heartbeat (drop dead/ghost connections)
// =============================================================================
const heartbeatTimer = setInterval(() => {
  for (const ws of wss.clients) {
    if (!ws.isAlive) {
      ws.terminate();
      continue;
    }
    ws.isAlive = false;
    ws.ping();
  }
}, HEARTBEAT_INTERVAL_MS);

// =============================================================================
// Graceful Shutdown
// =============================================================================
function shutdown(signal) {
  console.log(`[server] Received ${signal}, shutting down...`);
  clearInterval(tickTimer);
  clearInterval(heartbeatTimer);
  wss.close(() => {
    server.close(() => {
      process.exit(0);
    });
  });
  setTimeout(() => process.exit(1), 5000).unref();
}

process.on('SIGINT', () => shutdown('SIGINT'));
process.on('SIGTERM', () => shutdown('SIGTERM'));

server.listen(PORT, HOST, () => {
  console.log(`[server] Lembah Agung Multiplayer listening on http://${HOST}:${PORT}`);
  console.log(`[server] WebSocket endpoint: ws://${HOST}:${PORT}/ws (${BROADCAST_HZ} Hz tick)`);
});
