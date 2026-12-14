package fr.rob.game.player.session

import fr.rob.game.player.message.GameMessageInterface

interface SessionMessageSenderInterface {
    fun send(session: GameSession, message: GameMessageInterface)
}
