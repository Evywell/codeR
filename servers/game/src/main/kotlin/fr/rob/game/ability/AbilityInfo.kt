package fr.rob.game.ability

import fr.rob.game.ability.launch.LaunchType
import fr.rob.game.ability.trigger.AbilityTriggerInterface
import fr.rob.game.ability.trigger.AbilityTriggerType
import java.util.EnumSet

data class AbilityInfo(
    val identifier: Int,
    val type: AbilityType,
    val abilityRequirement: AbilityRequirements,
    val castingTimeMs: Int,
    val launchType: LaunchType,
    val triggers: Map<AbilityTriggerType, AbilityTriggerInterface> = emptyMap(),
    val flags: EnumSet<Flags> = EnumSet.noneOf(Flags::class.java),
) {
    enum class Flags {
        ALLOW_CAST_WHILE_MOVING,
    }

    companion object {
        const val INSTANT_CASTING_TIME = 0
    }
}
