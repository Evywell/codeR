package fr.rob.game.ability.service.phase

import fr.rob.game.ability.Ability
import fr.rob.game.ability.trigger.AbilityTriggerType

class ResolvingPhaseHandler : AbilityPhaseHandlerInterface {
    override fun canHandle(ability: Ability): Boolean = ability.state == Ability.AbilityState.RESOLVING

    override fun handle(ability: Ability, deltaTime: Int) {
        ability.info.triggers[AbilityTriggerType.RESOLVING_TRIGGERED]?.trigger(ability)

        ability.setState(Ability.AbilityState.DONE)
    }
}
