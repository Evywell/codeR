package fr.rob.game.test.unit.domain.combat.table

import fr.rob.game.combat.HitTableRoll
import fr.rob.game.combat.MeleeHitTableResult
import fr.rob.game.combat.hittable.CrushingBlowStep
import fr.rob.game.test.unit.tools.DummyWorldObjectBuilder
import fr.rob.game.test.unit.tools.HitTableStepTester
import fr.rob.game.test.unit.tools.TestCaseWithContainer
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.koin.test.inject
import kotlin.test.assertEquals

class CrushingBlowStepTest : TestCaseWithContainer() {
    private val worldObjectBuilder: DummyWorldObjectBuilder by inject()

    @Test
    fun `Crushing blow can happen when roll is within its 10 percent chance`() {
        // Arrange
        val hitRoll = HitTableRoll(worldObjectBuilder.createUnit(), worldObjectBuilder.createUnit(), 1000)

        // Act
        val result = CrushingBlowStep().execute(hitRoll, HitTableStepTester())

        // Assert
        assertEquals(MeleeHitTableResult.CRUSHING_BLOW, result)
    }

    @Test
    fun `Crushing blow cannot happen when roll is above its 10 percent chance`() {
        // Arrange
        val hitRoll = HitTableRoll(worldObjectBuilder.createUnit(), worldObjectBuilder.createUnit(), 1001)

        // Expect
        assertThrows(EndOfHitTableException::class.java) {
            // Act
            CrushingBlowStep().execute(hitRoll, HitTableStepTester())
        }
    }

    @Test
    fun `Crushing blow cannot happen when attacker is a player`() {
        // Arrange
        val hitRoll = HitTableRoll(worldObjectBuilder.createPlayer(), worldObjectBuilder.createUnit(), 1)

        // Expect
        assertThrows(EndOfHitTableException::class.java) {
            // Act
            CrushingBlowStep().execute(hitRoll, HitTableStepTester())
        }
    }
}
