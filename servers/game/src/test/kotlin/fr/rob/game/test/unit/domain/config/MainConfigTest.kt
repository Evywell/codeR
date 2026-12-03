package fr.rob.game.test.unit.domain.config

import fr.rob.core.config.commons.configuration2.ConfigLoader
import fr.rob.game.Main
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.File

class MainConfigTest {
    private val config = ConfigLoader().loadConfigFromFile(
        File(requireNotNull(javaClass.classLoader.getResource("config.properties")).toURI()),
    )

    @Test
    fun `Database host and port are read from system properties`() {
        // Arrange
        val properties = mapOf("mysql_game.host" to "db", "mysql_game.tcp.3306" to "3307")

        // Act
        val gameConfig = Main.fromGlobal(config, properties::get)

        // Assert
        assertEquals("db", gameConfig.database.host)
        assertEquals(3307L, gameConfig.database.port)
    }

    @Test
    fun `Missing database host fails with an explicit message`() {
        val properties = mapOf("mysql_game.tcp.3306" to "3307")

        val exception = assertThrows<IllegalArgumentException> { Main.fromGlobal(config, properties::get) }

        assertEquals("Missing system property: -Dmysql_game.host", exception.message)
    }

    @Test
    fun `Missing database port fails with an explicit message`() {
        val properties = mapOf("mysql_game.host" to "db")

        val exception = assertThrows<IllegalArgumentException> { Main.fromGlobal(config, properties::get) }

        assertEquals("Missing system property: -Dmysql_game.tcp.3306", exception.message)
    }

    @Test
    fun `Invalid database port fails with an explicit message`() {
        val properties = mapOf("mysql_game.host" to "db", "mysql_game.tcp.3306" to "abc")

        val exception = assertThrows<IllegalArgumentException> { Main.fromGlobal(config, properties::get) }

        assertEquals("Invalid system property: -Dmysql_game.tcp.3306 must be a number, got 'abc'", exception.message)
    }
}
