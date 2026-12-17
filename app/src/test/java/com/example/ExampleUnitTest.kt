package com.example

import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.GameCatalog
import com.example.data.MonsterSpecies
import com.example.data.PartyGroup
import com.example.data.PlayerSave
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allLandmarksAreInsideWorldAndNotBlockedByLake() {
        assertTrue(CombatCatalog.landmarks.isNotEmpty())
        for (lm in CombatCatalog.landmarks) {
            assertTrue("Landmark ${lm.id} X out of bounds", lm.worldX in 90f..(WorldBounds.WIDTH - 90f))
            assertTrue("Landmark ${lm.id} Y out of bounds", lm.worldY in 100f..(WorldBounds.HEIGHT - 90f))
            assertFalse("Landmark ${lm.id} blocked by lake", WorldLayout.isBlockedByLake(lm.worldX, lm.worldY))
        }
    }

    @Test
    fun allMonstersSpawnInsideCombatZonesAndHaveValidDrops() {
        val monsters = WorldLayout.createInitialMonsters()
        assertTrue(monsters.size >= 16)
        for (m in monsters) {
            assertTrue("Monster ${m.id} must be inside combat zone", WorldLayout.isCombatZone(m.homeX, m.homeY))
            assertFalse("Monster ${m.id} cannot spawn inside lake", WorldLayout.isBlockedByLake(m.homeX, m.homeY))
            assertNotNull("Missing primary drop ${m.species.primaryDropId}", GameCatalog.itemById[m.species.primaryDropId])
            m.species.bonusDropId?.let { bonus ->
                assertNotNull("Missing bonus drop $bonus", GameCatalog.itemById[bonus])
            }
        }
        assertEquals(6, MonsterSpecies.entries.size)
    }

    @Test
    fun allRaidBossesAndRecipesReferenceValidCatalogItems() {
        for (boss in CombatCatalog.raidBosses) {
            assertTrue(boss.maxHp in 500L..50000L)
            for ((itemId, qty) in boss.rewardItems) {
                assertNotNull("Raid boss ${boss.id} references unknown item $itemId", GameCatalog.itemById[itemId])
                assertTrue(qty > 0)
            }
        }
        for (recipe in GameCatalog.craftRecipes) {
            assertNotNull("Unknown recipe output ${recipe.outputItemId}", GameCatalog.itemById[recipe.outputItemId])
            for ((ingId, req) in recipe.ingredients) {
                assertNotNull("Unknown recipe ingredient $ingId", GameCatalog.itemById[ingId])
                assertTrue(req > 0)
            }
        }
        for (q in GameCatalog.quests) {
            q.itemReward?.let { (itemId, _) ->
                assertNotNull("Unknown quest reward item $itemId", GameCatalog.itemById[itemId])
            }
        }
    }

    @Test
    fun partySynergyAndCombatScalingAreBounded() {
        val solo = PartyGroup(memberUids = listOf("u1"))
        val full = PartyGroup(memberUids = listOf("u1", "u2", "u3", "u4"))
        assertEquals(10, solo.damageBonusPercent)
        assertEquals(55, full.damageBonusPercent)

        val saveLv1 = PlayerSave(level = 1L, swordLevel = 1L)
        val saveLv5 = PlayerSave(level = 10L, swordLevel = 5L)
        assertTrue(saveLv5.computePowerScore() > saveLv1.computePowerScore())
        assertTrue(
            CombatCatalog.basePlayerAttack(10L, 5L, saveLv5.computePowerScore()) >
                CombatCatalog.basePlayerAttack(1L, 1L, saveLv1.computePowerScore())
        )
        assertTrue(CombatCatalog.maxPlayerHp(10L, 5L) > CombatCatalog.maxPlayerHp(1L, 1L))

        val halfRaid = BossRaidSession(maxHp = 2000L, currentHp = 1000L)
        assertEquals(0.5f, halfRaid.hpFraction, 0.001f)
    }
}
