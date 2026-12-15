package fr.rob.game.test.unit.domain.game.world

import fr.rob.game.entity.guid.InvalidObjectGuidException
import fr.rob.game.entity.guid.ObjectGuid.GUID_TYPE
import fr.rob.game.entity.guid.ObjectGuidGenerator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ObjectGuidGeneratorTest {

    @Test
    fun `As generator, objects sharing an entry should get different counters starting at 1`() {
        // Arrange
        val generator = ObjectGuidGenerator()

        // Act
        val first = generator.next(GUID_TYPE.GAME_OBJECT, 25u)
        val second = generator.next(GUID_TYPE.GAME_OBJECT, 25u)

        // Assert
        assertEquals(25u, first.getEntry())
        assertEquals(1u, first.getCounter())
        assertEquals(25u, second.getEntry())
        assertEquals(2u, second.getCounter())
    }

    @Test
    fun `As generator, the counter should be shared by every entry and type`() {
        // Arrange
        val generator = ObjectGuidGenerator()

        // Act
        val gameObject = generator.next(GUID_TYPE.GAME_OBJECT, 25u)
        val scriptableObject = generator.next(GUID_TYPE.SCRIPTABLE_OBJECT, 7u)

        // Assert
        assertEquals(1u, gameObject.getCounter())
        assertEquals(2u, scriptableObject.getCounter())
        assertEquals(GUID_TYPE.SCRIPTABLE_OBJECT, scriptableObject.getType())
    }

    @Test
    fun `As generator, I should not allocate a player guid`() {
        // Arrange
        val generator = ObjectGuidGenerator()

        // Act & Assert
        assertThrows(InvalidObjectGuidException::class.java) {
            generator.next(GUID_TYPE.PLAYER, 0u)
        }
    }

    @Test
    fun `As generator, I should generate identifier for player`() {
        // Arrange
        val generator = ObjectGuidGenerator()

        // Act
        val guid = generator.createForPlayer(554)

        // Assert
        assertTrue(guid.isPlayer())
        assertEquals(554, guid.getCounter().toInt())
    }

    @Test
    fun `As generator, I should keep a player id above 16 bits as counter`() {
        // Arrange
        val generator = ObjectGuidGenerator()

        // Act
        val guid = generator.createForPlayer(70000)

        // Assert
        assertEquals(70000u, guid.getCounter())
        assertEquals(0u, guid.getEntry())
    }
}
