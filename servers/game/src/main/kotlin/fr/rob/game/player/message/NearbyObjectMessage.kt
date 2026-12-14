package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.NearbyObjectOpcodeProto.NearbyObjectOpcode
import fr.rob.game.entity.Position
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_NEARBY_OBJECT_UPDATE

data class NearbyObjectMessage(
    val objectId: ObjectGuid,
    val position: Position,
) : GameMessageInterface {
    override val opcode: Int = SMSG_NEARBY_OBJECT_UPDATE

    override fun toProto(): Message =
        NearbyObjectOpcode.newBuilder()
            .setGuid(objectId.getRawValue())
            .setPosX(position.x)
            .setPosY(position.y)
            .setPosZ(position.z)
            .setOrientation(position.orientation)
            .build()
}
