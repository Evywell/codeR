package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.PlayerProto.PlayerDescription
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_PLAYER_DESCRIPTION

data class PlayerDescriptionMessage(val guid: ObjectGuid, val name: String) : GameMessageInterface {
    override val opcode: Int = SMSG_PLAYER_DESCRIPTION

    override fun toProto(): Message =
        PlayerDescription.newBuilder()
            .setGuid(guid.getRawValue())
            .setName(name)
            .build()
}
