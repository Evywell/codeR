package fr.rob.game.player.message

import com.google.protobuf.Message
import fr.raven.proto.message.game.AbilityProto.AbilityStateUpdate
import fr.rob.game.ability.Ability
import fr.rob.game.entity.guid.ObjectGuid
import fr.rob.game.network.opcode.SMSG_ABILITY_STATE_UPDATE

data class AbilityStateUpdateMessage(
    val caster: ObjectGuid,
    val ability: Ability,
    val state: Ability.AbilityState,
) : GameMessageInterface {
    override val opcode: Int = SMSG_ABILITY_STATE_UPDATE

    override fun toProto(): Message =
        AbilityStateUpdate.newBuilder()
            .setSourceGuid(caster.getRawValue())
            .setAbilityId(ability.entryId)
            .setAbilityInfoId(ability.info.identifier)
            .setAbilityState(state.value)
            .setCastingTimeMs(ability.info.castingTimeMs)
            .setElapsedCastingTimeMs(ability.getElapsedCastingTimeMs())
            .build()
}
