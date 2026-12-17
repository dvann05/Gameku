const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ruler_1";
const BOB_UID = "bob_trader_2";
const CHARLIE_UID = "charlie_raider_3";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validGameSave(uid, ts) {
  return {
    userId: uid,
    displayName: "Arya Nusantara",
    gold: 150,
    xp: 25,
    level: 1,
    energy: 100,
    houseLevel: 1,
    powerScore: 120,
    axeLevel: 1,
    pickaxeLevel: 1,
    rodLevel: 1,
    swordLevel: 1,
    inventory: { wood: 10, stone: 5, wheat_seed: 4 },
    structures: [],
    farmPlots: [{ plotIndex: 0, cropId: "", stage: 0, watered: false, plantedAtMs: 0 }],
    animals: [{ animalId: "a1", animalType: "chicken", name: "Kiki", readyAtMs: 0 }],
    questProgress: { trees_chopped: 2, monsters_slain: 1 },
    claimedQuests: [],
    npcAffinity: { elder_arya: 10 },
    appearance: {
      skinId: "skin_warm",
      hairStyle: "pendek",
      hairColor: "hair_ebony",
      outfitId: "tunic_emerald",
      hatId: "hat_explorer",
      capeId: "cape_none",
      auraId: "aura_none",
    },
    ownedCosmetics: ["tunic_emerald", "hat_explorer", "cape_none", "aura_none"],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRealmProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Arya Nusantara",
    title: "Perintis Lembah",
    houseLevel: 1,
    powerScore: 120,
    gold: 150,
    level: 1,
    structuresCount: 0,
    outfitId: "tunic_emerald",
    hatId: "hat_explorer",
    visibility: "public",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validListing(sellerId, ts) {
  return {
    sellerId,
    sellerName: "Arya Nusantara",
    itemId: "wood",
    quantity: 10,
    priceGold: 45,
    status: "OPEN",
    sellerClaimed: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validParty(leaderId, ts) {
  return {
    leaderId,
    leaderName: "Arya Nusantara",
    partyName: "Pemburu Naga",
    targetActivity: "RAID",
    status: "OPEN",
    memberUids: [leaderId],
    members: {
      [leaderId]: {
        displayName: "Arya Nusantara",
        level: 5,
        powerScore: 840,
        outfitId: "tunic_emerald",
        hatId: "hat_explorer",
        zone: "Kawah Naga",
        posX: 2800,
        posY: 1800,
      },
    },
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBossRaid(creatorId, ts) {
  return {
    bossId: "ignis_dragon",
    bossName: "Raja Naga Ignis",
    tier: 2,
    maxHp: 5500,
    currentHp: 5500,
    status: "ACTIVE",
    visibility: "public",
    creatorId,
    creatorName: "Arya Nusantara",
    participantUids: [creatorId],
    contributions: {
      [creatorId]: { displayName: "Arya Nusantara", damage: 0 },
    },
    claimedUids: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").set(validGameSave(ALICE_UID, ts))
  );
  await assertFails(
    unauthDb.collection("realm_profiles").where("visibility", "==", "public").get()
  );
  await assertFails(
    unauthDb.collection("trade_listings").where("status", "==", "OPEN").get()
  );
  await assertFails(
    unauthDb.collection("village_messages").where("channel", "==", "valley_plaza").get()
  );
  await assertFails(
    unauthDb.collection("parties").where("status", "==", "OPEN").get()
  );
  await assertFails(
    unauthDb.collection("boss_raids").where("visibility", "==", "public").get()
  );
});

test("Private game_saves: owner create/update/list succeeds; cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").set(validGameSave(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_saves").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").update({
      gold: 300,
      houseLevel: 2,
      swordLevel: 3,
      powerScore: 450,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write blocked
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").update({
      gold: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update / ghost field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Out-of-bounds swordLevel blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_saves").doc("primary").update({
      swordLevel: 99,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Public realm_profiles: filtered leaderboard query succeeds; unfiltered query & spoofing fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("realm_profiles").doc(ALICE_UID).set(validRealmProfile(ALICE_UID, created))
  );
  await assertSucceeds(
    bobDb.collection("realm_profiles").where("visibility", "==", "public").get()
  );
  await assertFails(bobDb.collection("realm_profiles").get());
  await assertFails(
    bobDb.collection("realm_profiles").doc(ALICE_UID).update({
      powerScore: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Trade listings: full lifecycle (create -> buy -> claim) & security boundaries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("trade_1").set(validListing(ALICE_UID, created))
  );
  await assertSucceeds(bobDb.collection("trade_listings").where("status", "==", "OPEN").get());
  await assertFails(bobDb.collection("trade_listings").get());

  await assertSucceeds(
    bobDb.collection("trade_listings").doc("trade_1").update({
      status: "SOLD",
      buyerId: BOB_UID,
      buyerName: "Budi Pedagang",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("trade_listings").doc("trade_1").update({
      sellerClaimed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("trade_listings").doc("trade_1").update({
      sellerClaimed: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Village messages: filtered chat query & author-only create/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("village_messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "Arya Nusantara",
      senderTitle: "Perintis Lembah",
      channel: "valley_plaza",
      text: "Ayo party Raid Naga!",
      createdAt: created,
    })
  );
  await assertSucceeds(
    bobDb.collection("village_messages").where("channel", "==", "valley_plaza").get()
  );
  await assertFails(bobDb.collection("village_messages").get());
  await assertFails(bobDb.collection("village_messages").doc("msg_1").delete());
  await assertSucceeds(aliceDb.collection("village_messages").doc("msg_1").delete());
});

test("Multiplayer parties: create, join, live position sync, leave, close & security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates OPEN party
  await assertSucceeds(
    aliceDb.collection("parties").doc("party_1").set(validParty(ALICE_UID, created))
  );

  // Filtered queries matching Kotlin repository succeed
  await assertSucceeds(bobDb.collection("parties").where("status", "==", "OPEN").get());
  await assertSucceeds(aliceDb.collection("parties").where("memberUids", "array-contains", ALICE_UID).get());
  // Unfiltered query blocked
  await assertFails(bobDb.collection("parties").get());

  // Bob joins Alice's party
  const membersWithBob = {
    ...validParty(ALICE_UID, created).members,
    [BOB_UID]: {
      displayName: "Budi Ksatria",
      level: 6,
      powerScore: 1100,
      outfitId: "knight_royal",
      hatId: "hat_crown",
      zone: "Rimba Goblin",
      posX: 2500,
      posY: 600,
    },
  };
  await assertSucceeds(
    bobDb.collection("parties").doc("party_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      members: membersWithBob,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Non-member Charlie cannot sync positions inside Alice's party
  await assertFails(
    charlieDb.collection("parties").doc("party_1").update({
      members: membersWithBob,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob (member) can sync his live position
  await assertSucceeds(
    bobDb.collection("parties").doc("party_1").update({
      members: {
        ...membersWithBob,
        [BOB_UID]: { ...membersWithBob[BOB_UID], posX: 2820, posY: 1790 },
      },
      updatedAt: new Date(Date.now() - 1200),
    })
  );

  // Non-leader Bob cannot close or delete Alice's party
  await assertFails(
    bobDb.collection("parties").doc("party_1").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("parties").doc("party_1").delete());

  // Bob leaves party cleanly
  await assertSucceeds(
    bobDb.collection("parties").doc("party_1").update({
      memberUids: [ALICE_UID],
      members: validParty(ALICE_UID, created).members,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Alice closes party (terminal)
  await assertSucceeds(
    aliceDb.collection("parties").doc("party_1").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Cannot reopen or join CLOSED party
  await assertFails(
    charlieDb.collection("parties").doc("party_1").update({
      memberUids: [ALICE_UID, CHARLIE_UID],
      members: {
        ...validParty(ALICE_UID, created).members,
        [CHARLIE_UID]: { displayName: "Charlie", level: 4, powerScore: 500, outfitId: "tunic_emerald", hatId: "hat_none", zone: "Desa", posX: 1000, posY: 700 },
      },
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Co-op Boss Raids: summon, deal co-op damage, defeat, claim loot once & security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice summons Raid Boss
  await assertSucceeds(
    aliceDb.collection("boss_raids").doc("raid_1").set(validBossRaid(ALICE_UID, created))
  );

  // Filtered query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("boss_raids").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("boss_raids").get());

  // Cannot heal boss or claim before defeated
  await assertFails(
    bobDb.collection("boss_raids").doc("raid_1").update({
      claimedUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Bob deals co-op damage (5500 -> 2000)
  await assertSucceeds(
    bobDb.collection("boss_raids").doc("raid_1").update({
      currentHp: 2000,
      status: "ACTIVE",
      participantUids: [ALICE_UID, BOB_UID],
      contributions: {
        [ALICE_UID]: { displayName: "Arya Nusantara", damage: 0 },
        [BOB_UID]: { displayName: "Budi Ksatria", damage: 3500 },
      },
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Alice lands finishing blow (2000 -> 0, DEFEATED)
  await assertSucceeds(
    aliceDb.collection("boss_raids").doc("raid_1").update({
      currentHp: 0,
      status: "DEFEATED",
      participantUids: [ALICE_UID, BOB_UID],
      contributions: {
        [ALICE_UID]: { displayName: "Arya Nusantara", damage: 2000 },
        [BOB_UID]: { displayName: "Budi Ksatria", damage: 3500 },
      },
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Non-participant Charlie cannot claim raid reward
  await assertFails(
    charlieDb.collection("boss_raids").doc("raid_1").update({
      claimedUids: [CHARLIE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Participant Bob claims raid reward once
  await assertSucceeds(
    bobDb.collection("boss_raids").doc("raid_1").update({
      claimedUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Bob cannot double-claim
  await assertFails(
    bobDb.collection("boss_raids").doc("raid_1").update({
      claimedUids: [BOB_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Participant Alice claims raid reward
  await assertSucceeds(
    aliceDb.collection("boss_raids").doc("raid_1").update({
      claimedUids: [BOB_UID, ALICE_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
