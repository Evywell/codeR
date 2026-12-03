package fr.rob.game.map.grid.chunk

import fr.rob.game.entity.ObjectManager
import fr.rob.game.entity.movement.WorldObjectMovedEvent
import fr.rob.game.event.DomainEventInterface
import fr.rob.game.event.DomainEventListenerInterface

class ChunkTransitionListener(
    private val objectManager: ObjectManager,
) : DomainEventListenerInterface {

    override fun supports(event: DomainEventInterface): Boolean = event is WorldObjectMovedEvent

    override fun invoke(event: DomainEventInterface) {
        event as WorldObjectMovedEvent

        objectManager.relocate(event.worldObject)
    }
}
