package fr.rob.game.test.unit.domain.game.world

import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.Position
import fr.rob.game.entity.OutOfBoundsException
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.instance.InstanceManager
import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.GridConstraintChecker
import fr.rob.game.map.Map
import fr.rob.game.map.MapInfo
import fr.rob.game.map.ZoneInfo
import fr.rob.game.test.unit.tools.WorldBuilder
import org.junit.jupiter.api.Assertions.assertEquals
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
class ObjectManagerTest {
    private val testInstanceManager = InstanceManager(GridBuilder(GridConstraintChecker()))

    @Test
    fun `As OM, I should successfully create an object in a specific instance`() {
        // Arrange
        val om = getObjectManager()
        val mapInfo = MapInfo("A testing map", 200, 200)
        val zoneInfo = ZoneInfo("A testing zone", 100, 100, 0f, 0f)
        val instance = testInstanceManager.create(13, Map(1, 1, mapInfo, zoneInfo))
        val position = Position(10f, 0f, 15f, 0f)

        // Act
        val obj = om.spawnObject(1u, position, instance)

        // Assert
        assertTrue(obj.isInWorld)
        assertEquals(13, obj.mapInstance.id)

        assertEquals(10f, obj.position.x)
        assertEquals(0f, obj.position.y)
        assertEquals(15f, obj.position.z)
        assertEquals(0f, obj.position.orientation)
    }

    @Test
    fun `As OM, spawning the same entry twice should create two objects`() {
        // Arrange
        val worldBuilder = WorldBuilder()
        val instance = worldBuilder.buildBasicWorld()
        val position = Position(10f, 10f, 0f, 0f)

        // Act
        val first = worldBuilder.objectManager.spawnObject(25u, position, instance)
        val second = worldBuilder.objectManager.spawnObject(25u, position, instance)

        // Assert
        assertNotEquals(first.guid, second.guid)
        assertEquals(25u, first.guid.getEntry())
        assertEquals(25u, second.guid.getEntry())
        assertEquals(first, instance.findObjectByGuid(first.guid))
        assertEquals(second, instance.findObjectByGuid(second.guid))
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsDataProvider")
    fun `I should not be able to create an object if it's out of bounds of the map`(zoneInfo: ZoneInfo, position: Position) {
        // Arrange
        val om = getObjectManager()
        val mapInfo = MapInfo("A testing map", 200, 200)
        val instance = testInstanceManager.create(13, Map(1, 1, mapInfo, zoneInfo))

        // Act & Assert
        assertThrows(OutOfBoundsException::class.java) { om.spawnObject(1u, position, instance) }
    }

    @Test
    fun `As OM, relocating an in-world object that is not registered in a chunk should fail loudly`() {
        // Arrange
        val worldBuilder = WorldBuilder()
        val instance = worldBuilder.buildBasicWorld()
        val obj = WorldObject(ObjectGuidGenerator().createForPlayer(1))
        obj.enterInstance(instance, Position(-45f, -45f, 0f, 0f))
        instance.addToGrid(obj)

        // Act & Assert
        assertThrows(IllegalStateException::class.java) { worldBuilder.objectManager.relocate(obj) }
    }

    fun outOfBoundsDataProvider(): Stream<Arguments> = Stream.of(
        Arguments.of(
            ZoneInfo("A testing zone", 100, 100, 0f, 0f),
            Position(800f, 0f, 15f, 0f) // X too big
        ),
        Arguments.of(
            ZoneInfo("A testing zone", 100, 100, 0f, 0f),
            Position(-10f, 7f, 15f, 0f) // Negative X
        ),
        Arguments.of(
            ZoneInfo("A testing zone", 100, 100, 0f, 0f),
            Position(5f, 789f, 15f, 0f) // Y too big
        ),
        Arguments.of(
            ZoneInfo("A testing zone", 100, 100, 0f, 0f),
            Position(5f, -61f, 15f, 0f) // Negative Y
        ),
        Arguments.of(
            ZoneInfo("A testing zone", 100, 100, -100f, 100f),
            Position(5f, -61f, 15f, 0f) // X too big with offset -100
        )
    )

    private fun getObjectManager(): ObjectManager = ObjectManager(ObjectGuidGenerator(), testInstanceManager)
}
