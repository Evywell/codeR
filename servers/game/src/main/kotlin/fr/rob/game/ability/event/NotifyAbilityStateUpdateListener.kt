package fr.rob.game.ability.event

import fr.rob.game.entity.visibility.VisibilityService
import fr.rob.game.event.DomainEventInterface
import fr.rob.game.event.DomainEventListenerInterface
import fr.rob.game.player.message.AbilityStateUpdateMessage

class NotifyAbilityStateUpdateListener(
    private val visibilityService: VisibilityService,
) : DomainEventListenerInterface {
    override fun supports(event: DomainEventInterface): Boolean = event is AbilityStateUpdateEvent

    override fun invoke(event: DomainEventInterface) {
        event as AbilityStateUpdateEvent

        val worldObject = event.ability.source

        assert(worldObject.isInWorld)

        val message = AbilityStateUpdateMessage(worldObject.guid, event.ability, event.newState)

        visibilityService.observersIncludingSelf(worldObject).forEach { player ->
            player.controlledByGameSession?.send(message)
        }
    }
}
