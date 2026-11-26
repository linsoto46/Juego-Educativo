package com.example

import com.example.data.MissionRepository
import com.example.engine3d.Math3D
import com.example.engine3d.OfficeSceneBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class GameLogicTest {

    @Test
    fun allFiveMissionsHaveValidThreeOptionQuizzes() {
        val missions = MissionRepository.missions
        assertEquals(5, missions.size)
        missions.forEachIndexed { idx, mission ->
            assertEquals(idx + 1, mission.id)
            assertEquals(3, mission.questions.size)
            mission.questions.forEach { q ->
                assertEquals(3, q.options.size)
                assertTrue(q.correctIndex in 0..2)
            }
        }
    }

    @Test
    fun playerCanReachInteractionZoneOfEveryStation() {
        val world = OfficeSceneBuilder.build()
        MissionRepository.missions.forEach { mission ->
            val dirX = -mission.worldX
            val dirZ = -mission.worldZ
            val len = hypot(dirX, dirZ).coerceAtLeast(0.01f)
            val approachX = mission.worldX + (dirX / len) * 2.25f
            val approachZ = mission.worldZ + (dirZ / len) * 2.25f

            val (resolvedX, resolvedZ) = Math3D.resolveCircleCollisions(
                approachX, approachZ, 0.42f, world.colliders, world.roomHalfW, world.roomHalfD
            )
            val dist = Math3D.dist2D(resolvedX, resolvedZ, mission.worldX, mission.worldZ)
            assertTrue(
                "Station ${mission.id} should be reachable within 3.0m, actual=$dist",
                dist <= 3.0f
            )
        }
    }
}
