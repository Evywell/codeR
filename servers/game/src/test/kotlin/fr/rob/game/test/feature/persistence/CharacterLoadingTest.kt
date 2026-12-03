package fr.rob.game.test.feature.persistence

import fr.rob.game.character.CharacterService
import fr.rob.game.test.feature.DatabaseTestApplication
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.koin.test.get

class CharacterLoadingTest : DatabaseTestApplication() {
    @Test
    fun `As an account, I can load one of my own characters`() {
        // Arrange
        databaseConnection.executeStatement("INSERT INTO accounts (id, user_id, is_administrator, name) VALUES (10, 10, 0, 'Owner#0010')")
        databaseConnection.executeStatement("INSERT INTO characters (id, account_id, name, level, position_x, position_y, position_z, orientation, last_selected_at) VALUES (10, 10, 'Owned', 3, 1, 2, 3, 0.5, '2022-09-14 00:00:00')")

        // Act
        val character = get<CharacterService>().loadFromCharacterIdForAccountId(10, 10)

        // Assert
        assertEquals("Owned", character?.name)
        assertEquals(3, character?.level)
    }

    @Test
    fun `As an account, I cannot load a character belonging to another account`() {
        // Arrange
        databaseConnection.executeStatement("INSERT INTO accounts (id, user_id, is_administrator, name) VALUES (20, 20, 0, 'Owner#0020')")
        databaseConnection.executeStatement("INSERT INTO accounts (id, user_id, is_administrator, name) VALUES (21, 21, 0, 'Intruder#0021')")
        databaseConnection.executeStatement("INSERT INTO characters (id, account_id, name, level, position_x, position_y, position_z, orientation, last_selected_at) VALUES (20, 20, 'Victim', 1, 0, 0, 0, 0, '2022-09-14 00:00:00')")

        // Act
        val character = get<CharacterService>().loadFromCharacterIdForAccountId(21, 20)

        // Assert
        assertNull(character)
    }

    @Test
    fun `As an account, loading an unknown character returns nothing`() {
        // Act
        val character = get<CharacterService>().loadFromCharacterIdForAccountId(10, 999)

        // Assert
        assertNull(character)
    }
}
