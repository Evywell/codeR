package fr.rob.game.test.unit.domain.game.world.grid

import fr.rob.game.entity.Position
import fr.rob.game.entity.WorldObject
import fr.rob.game.entity.guid.ObjectGuidGenerator
import fr.rob.game.instance.MapInstance
import fr.rob.game.map.Map
import fr.rob.game.map.MapInfo
import fr.rob.game.map.ZoneInfo
import fr.rob.game.map.grid.Cell
import fr.rob.game.map.grid.GridBuilder
import fr.rob.game.map.grid.GridConstraintChecker
import fr.rob.game.test.unit.tools.DummyWorldObjectBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GridObjectIndexTest {
    // 100x100 zone, cell size 10, centered on 0
    private val grid = GridBuilder(GridConstraintChecker()).buildGrid(GridBuilder.DEFAULT_CELL_SIZE, 100, 100)
    private val instance = MapInstance(1, Map(1, 1, MapInfo("A testing map", 200, 200), ZoneInfo("A testing zone", 100, 100, 0f, 0f)), grid)
    private val objectBuilder = DummyWorldObjectBuilder(ObjectGuidGenerator())

    // Grid only: no chunk, unlike ObjectManager.addEntityIntoInstance
    private fun place(worldObject: WorldObject, position: Position) {
        worldObject.enterInstance(instance, position)
        instance.addToGrid(worldObject)
    }

    @Test
    fun `an object moving to another cell is re-indexed`() {
        val unit = objectBuilder.createUnit()
        place(unit, Position(1f, 1f, 0f, 0f))
        val startCell = grid.getRegisteredCell(unit)!!

        unit.setPosition(35f, 35f, 0f, 0f)
        val newCell = grid.getRegisteredCell(unit)!!

        assertEquals(grid.getCellFromWorldPosition(unit.position), newCell)
        assertFalse(grid.getObjectsOfCell(startCell).contains(unit))
        assertTrue(grid.getObjectsOfCell(newCell).contains(unit))
    }

    @Test
    fun `removing a moved object clears every index`() {
        val unit = objectBuilder.createUnit()
        place(unit, Position(1f, 1f, 0f, 0f))
        unit.setPosition(35f, 35f, 0f, 0f)

        grid.removeWorldObject(unit)

        assertNull(grid.getRegisteredCell(unit))
        assertTrue(grid.cells.none { grid.getObjectsOfCell(it).contains(unit) })
    }

    @Test
    fun `a position outside the grid keeps the previous cell`() {
        val unit = objectBuilder.createUnit()
        place(unit, Position(1f, 1f, 0f, 0f))
        val startCell = grid.getRegisteredCell(unit)

        unit.setPosition(Float.NaN, 1f, 0f, 0f)

        assertEquals(startCell, grid.getRegisteredCell(unit))
    }

    @Test
    fun `radius query spans as many cells as the radius covers`() {
        val near = objectBuilder.createUnit()
        val twoCellsAway = objectBuilder.createUnit()
        val outside = objectBuilder.createUnit()
        place(near, Position(1f, 1f, 0f, 0f))
        place(twoCellsAway, Position(19f, 1f, 0f, 0f))
        place(outside, Position(25f, 1f, 0f, 0f))

        val result = grid.findObjectsInsideRadius(Position(1f, 1f, 0f, 0f), 18f).toSet()

        assertEquals(setOf(near, twoCellsAway), result)
    }

    @Test
    fun `players of a cell come from the cell index`() {
        val player = objectBuilder.createPlayer()
        val unit = objectBuilder.createUnit()
        place(player, Position(1f, 1f, 0f, 0f))
        place(unit, Position(2f, 2f, 0f, 0f))

        val cell = grid.getRegisteredCell(player)!!

        assertEquals(listOf(player), grid.getPlayersOfCell(cell))
        assertTrue(grid.getPlayersOfCell(Cell(0, 0)).isEmpty())
    }
}
