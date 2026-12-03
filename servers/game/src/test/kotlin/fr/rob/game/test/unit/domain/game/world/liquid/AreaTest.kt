package fr.rob.game.test.unit.domain.game.world.liquid

import fr.rob.game.map.virtualmap.liquid.Area
import fr.rob.game.map.virtualmap.liquid.Point
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AreaTest {

    private val area = Area(Point(0f, 10f), Point(10f, 10f), Point(0f, 20f), 0f, 1f)

    @Test
    fun `As Area, a point inside my triangle should be inside`() {
        assertTrue(area.isInside(2f, 12f))
    }

    @Test
    fun `As Area, a point outside my triangle should not be inside`() {
        assertFalse(area.isInside(8f, 18f))
    }
}
