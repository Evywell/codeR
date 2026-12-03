package fr.rob.game.test.unit.domain.combat

import fr.rob.game.behavior.ObjectSheetBehavior
import fr.rob.game.component.attribute.CriticalAttributeComponent
import fr.rob.game.test.unit.tools.DummyWorldObjectBuilder
import fr.rob.game.test.unit.tools.RiggedDiceEngine
import fr.rob.game.test.unit.tools.TestCaseWithContainer
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.koin.test.inject

class CriticalHitChanceTest : TestCaseWithContainer() {
    private val worldObjectBuilder: DummyWorldObjectBuilder by inject()

    @Test
    fun `Critical chance cannot go below 1 percent when reduction exceeds base chance`() {
        // Arrange
        val caster = worldObjectBuilder.createUnit()
        caster.addComponent(CriticalAttributeComponent(baseCriticalChance = 100, criticalChanceReduction = 500))
        val behavior = ObjectSheetBehavior(RiggedDiceEngine(100))

        // Act & Assert
        assertTrue(behavior.isCriticalHit(caster))
    }

    @Test
    fun `Critical hit should not happen when roll is above the 1 percent floor`() {
        // Arrange
        val caster = worldObjectBuilder.createUnit()
        caster.addComponent(CriticalAttributeComponent(baseCriticalChance = 100, criticalChanceReduction = 500))
        val behavior = ObjectSheetBehavior(RiggedDiceEngine(101))

        // Act & Assert
        assertFalse(behavior.isCriticalHit(caster))
    }
}
