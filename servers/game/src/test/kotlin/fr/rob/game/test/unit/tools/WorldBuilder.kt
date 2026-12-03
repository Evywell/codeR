package fr.rob.game.test.unit.tools

import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.Position
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.instance.InstanceManager
import fr.rob.game.instance.MapInstance
import fr.rob.game.map.grid.Grid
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

    fun buildBasicWorld(): MapInstance {
        val mapInfo = MapInfo("A testing map", 200, 200)
        val zoneInfo = ZoneInfo("A testing zone", 100, 100, 0f, 0f)
        val map = Map(1, 1, mapInfo, zoneInfo)
        val gridBuilder = GridBuilder(GridConstraintChecker())
        val grid = gridBuilder.buildGrid(10, zoneInfo.width, zoneInfo.height)
        val chunkManager = ChunkManager(grid, chunkSize, shutdownMs)

        val instance = MapInstance(13, map, grid)
        instanceManager.registerChunkManager(instance.id, chunkManager)

        return instance
    }

    fun buildInstanceWithChunkManager(
        grid: Grid,
        chunkManager: ChunkManager,
        instanceId: Int = 99,
    ): MapInstance {
        val mapInfo = MapInfo("Test map", 200, 200)
        val zoneInfo = ZoneInfo("Test zone", 100, 100, 0f, 0f)
        val map = Map(1, 1, mapInfo, zoneInfo)

        val instance = MapInstance(instanceId, map, grid)
        instanceManager.registerChunkManager(instanceId, chunkManager)

        return instance
    }

    fun addIntoInstance(worldObject: WorldObject, instance: MapInstance, position: Position) {
        objectManager.addEntityIntoInstance(worldObject, instance, position)
    }

    fun getChunkManager(instanceId: Int): ChunkManager = instanceManager.getChunkManager(instanceId)
}
