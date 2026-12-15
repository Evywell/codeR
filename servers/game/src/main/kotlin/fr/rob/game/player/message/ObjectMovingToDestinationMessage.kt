package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.MovementProto.ObjectMovingToDestination
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.map.maths.Vector3f
import fr.rob.game.network.opcode.SMSG_OBJECT_MOVING_TO_DESTINATION

class ObjectMovingToDestinationMessage(
    val objectId: ObjectGuid,
    val destination: Vector3f,
) : GameMessageInterface {
    override val opcode: Int = SMSG_OBJECT_MOVING_TO_DESTINATION

    override fun toProto(): Message =
        ObjectMovingToDestination.newBuilder()
            .setGuid(objectId.getRawValue())
            .setDestination(destination.toProtoVec3())
            .build()
}
