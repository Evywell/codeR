package fr.rob.game.test.unit.domain.game.world

import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.entity.visibility.VisibilityService
import fr.rob.game.entity.notifier.WorldObjectUpdatedNotifier
import fr.raven.log.NullLogger
import fr.rob.game.instance.InstanceManager
import fr.rob.game.instance.InstanceUpdateService
import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.GridConstraintChecker
import fr.rob.game.world.UpdatableInterface
import fr.rob.game.world.World
import fr.rob.game.world.WorldTaskQueue
import fr.rob.game.world.WorldUpdater
import fr.rob.game.world.clock.WorldTime
import fr.rob.game.test.unit.tools.ManualGameClock
import fr.rob.game.world.function.WorldFunctionRegistry
import fr.rob.game.world.packet.WorldPacketQueue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WorldUpdaterTest {
    @Test
    fun `tick survives exceptions from world and updatables`() {
        val instanceManager = InstanceManager(GridBuilder(GridConstraintChecker()))
        val taskQueue = WorldTaskQueue()
        val world = World(
            instanceManager,
            InstanceUpdateService(instanceManager, ObjectManager(ObjectGuidGenerator(), instanceManager), VisibilityService()),
            WorldPacketQueue(WorldFunctionRegistry(arrayOf()), NullLogger()),
            taskQueue,
            WorldObjectUpdatedNotifier(VisibilityService()),
            ObjectManager(ObjectGuidGenerator(), instanceManager),
            VisibilityService(),
        )
        var updated = 0
        val failing = object : UpdatableInterface {
            override fun update(deltaTime: Int) = throw IllegalStateException("boom")
        }
        val counting = object : UpdatableInterface {
            override fun update(deltaTime: Int) {
                updated++
            }
        }
        val updater = WorldUpdater(world, arrayOf(failing, counting), NullLogger(), ManualGameClock(), WorldTime())

        taskQueue.enqueue { throw IllegalStateException("boom") }
        updater.tick()
        updater.tick()

        assertEquals(2, updated)
    }
}
