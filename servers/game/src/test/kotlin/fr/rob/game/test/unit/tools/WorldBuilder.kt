package fr.rob.game.test.unit.tools

import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.Position
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.instance.InstanceManager
import fr.rob.game.instance.MapInstance
import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.GridConstraintChecker
import fr.rob.game.map.grid.chunk.ChunkManager
import fr.rob.game.map.Map
import fr.rob.game.map.MapInfo
import fr.rob.game.map.ZoneInfo

class WorldBuilder(
    private val shutdownMs: Int = ChunkManager.DEFAULT_SHUTDOWN_DURATION_MS,
    private val chunkSize: Int = ChunkManager.DEFAULT_CHUNK_SIZE,
) {
    val instanceManager = InstanceManager(GridBuilder(GridConstraintChecker()))
    val objectManager = ObjectManager(ObjectGuidGenerator(), instanceManager)

    /**
     * Zone of zoneSize x zoneSize centered on the world origin, with 10m cells.
     */
    fun buildBasicWorld(
        instanceId: Int = 13,
        zoneSize: Int = 100,
        shutdownMs: Int = this.shutdownMs,
    ): MapInstance {
        val mapInfo = MapInfo("A testing map", zoneSize * 2, zoneSize * 2)
        val zoneInfo = ZoneInfo("A testing zone", zoneSize, zoneSize, 0f, 0f)

        return instanceManager.create(instanceId, Map(1, 1, mapInfo, zoneInfo), chunkSize, shutdownMs)
    }

    fun addIntoInstance(worldObject: WorldObject, instance: MapInstance, position: Position) {
        objectManager.addEntityIntoInstance(worldObject, instance, position)
    }

    fun getChunkManager(instanceId: Int): ChunkManager = instanceManager.getChunkManager(instanceId)
}
