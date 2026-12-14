package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.ObjectDestroyProto.ObjectDestroy
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_OBJECT_DESTROY

data class ObjectDestroyMessage(val objectId: ObjectGuid) : GameMessageInterface {
    override val opcode: Int = SMSG_OBJECT_DESTROY

    override fun toProto(): Message =
        ObjectDestroy.newBuilder()
            .setGuid(objectId.getRawValue())
            .build()
}
