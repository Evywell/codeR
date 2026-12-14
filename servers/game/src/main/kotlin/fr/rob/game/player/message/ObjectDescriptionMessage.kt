package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.ObjectDescriptionProto.ObjectDescription
import fr.raven.proto.message.game.PositionProto
import fr.rob.game.entity.WorldObject
import fr.rob.game.network.opcode.SMSG_OBJECT_DESCRIPTION

data class ObjectDescriptionMessage(val worldObject: WorldObject) : GameMessageInterface {
    override val opcode: Int = SMSG_OBJECT_DESCRIPTION

    override fun toProto(): Message {
        val descriptionBuilder = ObjectDescription.newBuilder()
            .setGuid(worldObject.guid.getRawValue())
            .setPosition(
                PositionProto.Position.newBuilder()
                    .setPosX(worldObject.position.x)
                    .setPosY(worldObject.position.y)
                    .setPosZ(worldObject.position.z)
                    .setOrientation(worldObject.position.orientation),
            )

        worldObject.getOngoingAbilities().forEach {
            val ability = ObjectDescription.Ability.newBuilder()
                .setAbilityId(it.entryId)
                .setAbilityInfoId(it.info.identifier)
                .setAbilityState(it.state.value)
                .setIsInProgress(it.isInProgress())
                .setRemainingCastingTimeMs(it.getRemainingCastingTimeMs())

            if (it.target.targetGuid != null) {
                ability.setExplicitTargetGuid(it.target.targetGuid.getRawValue())
            }

            descriptionBuilder.addOngoingAbilities(ability)
        }

        return descriptionBuilder.build()
    }
}
