package fr.rob.game

import fr.rob.core.config.Config
import fr.rob.core.config.commons.configuration2.ConfigLoader
import fr.rob.core.config.database.DatabaseConfig
import fr.rob.game.config.GameConfig
import fr.rob.game.config.PhysicConfig
import fr.rob.game.config.ServerNodesConfig
import fr.rob.game.config.databaseModule
import fr.rob.game.config.globalModule
import fr.rob.game.config.mapModule
import fr.rob.game.config.opcodeModule
import fr.rob.game.config.CONFIG_FILE
import org.koin.core.context.startKoin
import org.koin.dsl.module
import java.io.File
import java.io.InputStream
import java.nio.file.Paths

class Main {

    lateinit var config: Config

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val configLoader = ConfigLoader()
            val globalConfig = configLoader.loadConfigFromFile(getConfigFile("config.properties"))
            val config = fromGlobal(globalConfig)

            startKoin {
                modules(module { single { config.physic } }, globalModule, databaseModule, mapModule, opcodeModule)
            }

            val app = App(config)
            app.run()
        }

        private fun fromGlobal(config: Config): GameConfig = GameConfig(
            DatabaseConfig(
                System.getProperty("mysql_game.host"),
                System.getProperty("mysql_game.tcp.3306").toLong(),
                requireNotNull(config.getString("database.user")) { "Missing config: database.user" },
                requireNotNull(config.getString("database.password")) { "Missing config: database.password" },
                requireNotNull(config.getString("database.name")) { "Missing config: database.name" },
            ),
            ServerNodesConfig(config),
            PhysicConfig(
                requireNotNull(config.getString("physic.host")) { "Missing config: physic.host" },
                requireNotNull(config.getInteger("physic.port")) { "Missing config: physic.port" },
            ),
        )

        private fun getConfigFile(configFileName: String?): File {
            if (configFileName != null) {
                return File(configFileName)
            }

            val stream: InputStream = requireNotNull(Main::class.java.classLoader.getResourceAsStream(CONFIG_FILE)) {
                "Config file not found: $CONFIG_FILE"
            }

            val tmpConfig = File.createTempFile("config", ".tmp", File(Paths.get("").toAbsolutePath().toString()))
            tmpConfig.writeBytes(stream.readAllBytes())

            tmpConfig.deleteOnExit()

            return tmpConfig
        }
    }
}
