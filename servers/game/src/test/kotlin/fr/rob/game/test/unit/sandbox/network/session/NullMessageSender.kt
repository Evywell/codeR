package fr.rob.game.test.unit.sandbox.network.session

import fr.rob.game.player.message.GameMessageInterface
import fr.rob.game.player.session.GameSession
import fr.rob.game.player.session.SessionMessageSenderInterface

class NullMessageSender : SessionMessageSenderInterface {
    override fun send(session: GameSession, message: GameMessageInterface) { }
}
