package fr.rob.gateway.extension.realm

import fr.raven.log.LoggerInterface
import fr.raven.proto.message.game.grpc.character.CharacterInfo
import fr.raven.proto.message.realm.RealmProto.BindCharacterToNode
import fr.rob.gateway.extension.game.GameNode
import fr.rob.gateway.extension.game.GameNodeBuilder
import fr.rob.gateway.extension.realm.gamenode.GameNodes
import fr.rob.gateway.network.Gateway

class RealmService(
    private val gateway: Gateway,
    private val logger: LoggerInterface,
    private val gameNodeBuilder: GameNodeBuilder,
    private val characterRepository: CharacterRepository
) {
    fun bindCharacterToNode(characterStruct: BindCharacterToNode, gameNodes: GameNodes) {
        val gameNode = retrieveGameNodeOrCreate(
            characterStruct.nodeLabel,
            characterStruct.hostname,
            characterStruct.port,
            gameNodes
        )

        val session = gateway.findSessionByAccountId(characterStruct.userId)
        session.currentGameNode = gameNode

        logger.debug("Game node attributed")
    }

    private fun retrieveGameNodeOrCreate(nodeLabel: String, hostname: String, port: Int, gameNodes: GameNodes): GameNode {
        return gameNodes.findByLabel(nodeLabel) ?: run {
            val gameNode = gameNodeBuilder.build(nodeLabel, hostname, port)
            gameNodes.addNode(gameNode)
            gameNode
        }
    }

    fun retrieveCharacter(characterId: Int): CharacterInfo {
        if (!characterRepository.exists(characterId)) {
            throw RuntimeException("Cannot find character $characterId")
        }

        return CharacterInfo.newBuilder().setCharacterId(characterId).build()
    }
}
