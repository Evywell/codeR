package fr.rob.game.instance

import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.chunk.ChunkManager
import fr.rob.game.map.Map

class InstanceManager(private val gridBuilder: GridBuilder) {

    private val instances = ArrayList<MapInstance>()
    private val chunkManagers = mutableMapOf<Int, ChunkManager>()

    fun create(
        id: Int,
        map: Map,
        chunkSize: Int = ChunkManager.DEFAULT_CHUNK_SIZE,
        shutdownDurationMs: Int = ChunkManager.DEFAULT_SHUTDOWN_DURATION_MS,
    ): MapInstance {
        val grid = gridBuilder.buildGrid(GridBuilder.DEFAULT_CELL_SIZE, map.zoneInfo.width, map.zoneInfo.height)

        val instance = MapInstance(id, map, grid)
        instances.add(instance)
        chunkManagers[id] = ChunkManager(grid, chunkSize, shutdownDurationMs)

        return instance
    }

    /**
     * @throws InstanceNotFoundException
     */
    fun getChunkManager(instanceId: Int): ChunkManager =
        chunkManagers[instanceId] ?: throw InstanceNotFoundException("No instance with id $instanceId")

    /**
     * @throws InstanceNotFoundException
     */
    fun retrieve(id: Int): MapInstance =
        instances.firstOrNull { it.id == id } ?: throw InstanceNotFoundException("No instance with id $id")

    fun getAllInstances(): List<MapInstance> = instances
}
