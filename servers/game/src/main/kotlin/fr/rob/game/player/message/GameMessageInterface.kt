package fr.rob.game.player.message

import com.google.protobuf.Message

/**
 * Message sent to a game client.
 */
interface GameMessageInterface {
    val opcode: Int

    fun toProto(): Message
}
