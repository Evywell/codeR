package fr.rob.game.test.unit.domain.game.world.entity.guid

import fr.rob.game.entity.guid.InvalidObjectGuidException
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.entity.guid.ObjectGuid.GUID_TYPE
import fr.rob.game.entity.guid.ObjectGuid.LowGuid
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ObjectGuidTest {

    @Test
    fun `As ObjectGuid, I should pack type, entry and counter as 8, 24 and 32 bits`() {
        // Arrange & Act
        val guid = ObjectGuid(LowGuid(25u, 250u), GUID_TYPE.SCRIPTABLE_OBJECT)

        // Assert
        assertEquals((2L shl 56) or (25L shl 32) or 250L, guid.getRawValue())
        assertEquals(GUID_TYPE.SCRIPTABLE_OBJECT, guid.getType())
        assertEquals(25u, guid.getEntry())
        assertEquals(250u, guid.getCounter())
    }

    @Test
    fun `As ObjectGuid built from a raw value, I should keep the same entry, counter and type`() {
        // Arrange
        val original = ObjectGuid(LowGuid(0xFFFFFFu, 0xFFFFFFFFu), GUID_TYPE.SCRIPTABLE_OBJECT)

        // Act
        val rebuilt = ObjectGuid(original.getRawValue())

        // Assert
        assertEquals(original, rebuilt)
        assertEquals(0xFFFFFFu, rebuilt.getEntry())
        assertEquals(0xFFFFFFFFu, rebuilt.getCounter())
        assertEquals(GUID_TYPE.SCRIPTABLE_OBJECT, rebuilt.getType())
    }

    @Test
    fun `As ObjectGuid, a counter above 16 bits should not overlap the entry`() {
        // Arrange & Act
        val first = ObjectGuid(LowGuid(25u, 65536u), GUID_TYPE.GAME_OBJECT)
        val second = ObjectGuid(LowGuid(26u, 0u), GUID_TYPE.GAME_OBJECT)

        // Assert
        assertNotEquals(first, second)
        assertEquals(25u, first.getEntry())
        assertEquals(65536u, first.getCounter())
    }

    @Test
    fun `As ObjectGuid, a player and an object with the same counter should be different`() {
        // Arrange & Act
        val player = ObjectGuid(LowGuid(0u, 30u), GUID_TYPE.PLAYER)
        val gameObject = ObjectGuid(LowGuid(0u, 30u), GUID_TYPE.GAME_OBJECT)

        // Assert
        assertNotEquals(player, gameObject)
    }

    @Test
    fun `As LowGuid, an entry above 24 bits should be rejected`() {
        assertThrows(InvalidObjectGuidException::class.java) {
            LowGuid(0x1000000u, 1u)
        }
    }

    @Test
    fun `As ObjectGuid, I should tell if I'm for player`() {
        // Arrange & Act
        val playerGuid = ObjectGuid(LowGuid(0u, 1u), GUID_TYPE.PLAYER)
        val gameObjectGuid = ObjectGuid(LowGuid(0u, 1u), GUID_TYPE.GAME_OBJECT)

        // Assert
        assertTrue(playerGuid.isPlayer())
        assertFalse(playerGuid.isGameObject())

        assertTrue(gameObjectGuid.isGameObject())
        assertFalse(gameObjectGuid.isPlayer())
    }

    @ParameterizedTest
    @MethodSource("worldObjectTypeProvider")
    fun `As valid world object type, I should return the right type`(guidType: GUID_TYPE) {
        // Arrange
        val guid = ObjectGuid(LowGuid(0u, 0u), guidType)

        // Act
        val type = guid.getType()

        // Assert
        assertEquals(guidType, type)
    }

    fun worldObjectTypeProvider(): Stream<Arguments> = Stream.of(
        Arguments.of(GUID_TYPE.GAME_OBJECT),
        Arguments.of(GUID_TYPE.PLAYER),
        Arguments.of(GUID_TYPE.SCRIPTABLE_OBJECT),
    )

    @Test
    fun `As invalid world object type, when reading type, an exception should be thrown`() {
        // Arrange
        val guid = ObjectGuid(0x7FL shl 56)

        // Act & Assert
        assertThrows(InvalidObjectGuidException::class.java) {
            guid.getType()
        }
    }
}
