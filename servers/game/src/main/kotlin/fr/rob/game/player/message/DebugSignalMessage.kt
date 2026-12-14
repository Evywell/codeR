package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.DebugProto.DebugSignal
import fr.rob.game.network.opcode.SMSG_DEBUG_SIGNAL

data class DebugSignalMessage(val signalName: String, val signalValue: Int) : GameMessageInterface {
    override val opcode: Int = SMSG_DEBUG_SIGNAL

    override fun toProto(): Message =
        DebugSignal.newBuilder()
            .setName(signalName)
            .setValue(signalValue)
            .build()
}
