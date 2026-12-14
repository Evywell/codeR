package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.ObjectSheetProto.ObjectSheetUpdate
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_OBJECT_HEALTH_UPDATED

data class HealthMessage(val objectId: ObjectGuid, val health: Int) : GameMessageInterface {
    override val opcode: Int = SMSG_OBJECT_HEALTH_UPDATED

    override fun toProto(): Message =
        ObjectSheetUpdate.newBuilder()
            .setGuid(objectId.getRawValue())
            .setHealth(health)
            .build()
}
