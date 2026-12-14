package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.MovementProto.ObjectMovingToDestination
import fr.raven.proto.message.game.PositionProto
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
            .setDestination(
                PositionProto.PositionVec3.newBuilder()
                    .setPosX(destination.x)
                    .setPosY(destination.y)
                    .setPosZ(destination.z),
            )
            .build()
}
