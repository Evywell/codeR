package fr.rob.game.network.session

import fr.raven.log.LoggerInterface
import fr.raven.proto.message.game.GameProto
import fr.rob.game.network.opcode.OPCODES_MAP
import fr.rob.game.network.opcode.SMSG_MOVEMENT_HEARTBEAT
import fr.rob.game.player.message.GameMessageInterface
import fr.rob.game.player.session.GameSession
import fr.rob.game.player.session.SessionMessageSenderInterface

class GatewaySessionMessageSender(
    private val gatewaySession: GatewayGameSession,
    private val logger: LoggerInterface,
) : SessionMessageSenderInterface {
    override fun send(session: GameSession, message: GameMessageInterface) {
        val gamePacket = GameProto.Packet.newBuilder()
            .setSender(session.accountId)
            .setOpcode(message.opcode)
            .setBody(message.toProto().toByteString())
            .build()

        if (shouldLogMessageSending(message.opcode)) {
            logger.debug("Sending message ${OPCODES_MAP[message.opcode]} with size ${gamePacket.toByteArray().size} bytes")
        }

        gatewaySession.send(gamePacket)
    }

    private fun shouldLogMessageSending(opcode: Int): Boolean {
        return !opcodesToIgnore.contains(opcode)
    }

    companion object {
        private val opcodesToIgnore = arrayOf(SMSG_MOVEMENT_HEARTBEAT)
    }
}
