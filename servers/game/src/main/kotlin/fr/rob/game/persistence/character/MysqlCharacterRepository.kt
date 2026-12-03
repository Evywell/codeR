package fr.rob.game.persistence.character

import fr.rob.core.database.Connection
import fr.rob.core.database.returnAndClose
import fr.rob.game.character.Character
import fr.rob.game.character.CharacterRepositoryInterface
import fr.rob.game.entity.Position

class MysqlCharacterRepository(private val db: Connection) : CharacterRepositoryInterface {
    override fun findForAccount(accountId: Int, characterId: Int): Character? {
        val stmt = db.createPreparedStatement(
            """
            SELECT id, name, level, position_x, position_y, position_z, orientation 
            FROM characters 
            WHERE id = ? AND account_id = ?
            """.trimIndent(),
        )!!

        stmt.setInt(1, characterId)
        stmt.setInt(2, accountId)
        db.execute(stmt)

        val rs = stmt.resultSet

        val character = if (rs.next()) {
            Character(
                id = rs.getInt(1),
                name = rs.getString(2),
                level = rs.getInt(3),
                position = Position(rs.getFloat(4), rs.getFloat(5), rs.getFloat(6), rs.getFloat(7)),
            )
        } else {
            null
        }

        return returnAndClose(character, rs, stmt)
    }
}
