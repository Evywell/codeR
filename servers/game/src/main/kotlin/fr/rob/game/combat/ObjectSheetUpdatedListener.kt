package fr.rob.game.combat

import fr.rob.game.component.resource.HealthComponent
import fr.rob.game.entity.visibility.VisibilityService
import fr.rob.game.player.message.HealthMessage
import fr.rob.game.event.DomainEventInterface
import fr.rob.game.event.DomainEventListenerInterface

class ObjectSheetUpdatedListener(
    private val visibilityService: VisibilityService,
) : DomainEventListenerInterface {
    override fun supports(event: DomainEventInterface): Boolean = event is ObjectSheetUpdated

    override fun invoke(event: DomainEventInterface) {
        event as ObjectSheetUpdated

        val worldObject = event.subject

        assert(worldObject.isInWorld)

        val health = worldObject.getComponent<HealthComponent>() ?: return
        val message = HealthMessage(worldObject.guid, health.value)

        visibilityService.observersIncludingSelf(worldObject).forEach { player ->
            player.controlledByGameSession?.send(message)
        }
    }
}
